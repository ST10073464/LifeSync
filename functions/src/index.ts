import { createHmac } from "node:crypto";
import { initializeApp } from "firebase-admin/app";
import { FieldValue, Timestamp, getFirestore } from "firebase-admin/firestore";
import { defineSecret } from "firebase-functions/params";
import { HttpsError, onCall } from "firebase-functions/v2/https";

initializeApp();
const db = getFirestore();
const statusDedupeSecret = defineSecret("STATUS_DEDUPE_SECRET");
const USERNAME_COOLDOWN_MS = 30 * 24 * 60 * 60 * 1000;

function requireUid(request: { auth?: { uid: string; token: Record<string, unknown> } | null }): string {
  if (!request.auth) throw new HttpsError("unauthenticated", "Sign in to continue.");
  if (typeof request.auth.token.phone_number !== "string") {
    throw new HttpsError("failed-precondition", "Verify a phone number before using LifeSync chat.");
  }
  return request.auth.uid;
}

function usernameFrom(value: unknown): string {
  const username = String(value ?? "").trim().replace(/^@/, "").toLowerCase();
  if (!/^[a-z0-9_]{3,24}$/.test(username)) {
    throw new HttpsError("invalid-argument", "Usernames must be 3–24 characters using letters, numbers, or underscores.");
  }
  return username;
}

function normalizedStatus(value: unknown): string {
  const status = String(value ?? "").normalize("NFKC").trim().replace(/\s+/g, " ");
  if (status.length < 1 || status.length > 140) {
    throw new HttpsError("invalid-argument", "A status must contain 1–140 characters.");
  }
  return status;
}

function statusClaimId(status: string): string {
  return createHmac("sha256", statusDedupeSecret.value())
    .update(status.toLocaleLowerCase("en-US"))
    .digest("hex");
}

export const claimUsername = onCall(async (request) => {
  const uid = requireUid(request);
  const username = usernameFrom(request.data?.username);
  const userRef = db.collection("users").doc(uid);
  const nextRef = db.collection("usernames").doc(username);
  const now = Date.now();

  await db.runTransaction(async (tx) => {
    const [userSnap, nextSnap] = await Promise.all([tx.get(userRef), tx.get(nextRef)]);
    const currentUsername = userSnap.get("username") as string | undefined;
    if (currentUsername === username) return;

    const changedAt = userSnap.get("usernameChangedAt") as Timestamp | undefined;
    if (changedAt && now - changedAt.toMillis() < USERNAME_COOLDOWN_MS) {
      const daysLeft = Math.ceil((USERNAME_COOLDOWN_MS - (now - changedAt.toMillis())) / (24 * 60 * 60 * 1000));
      throw new HttpsError("failed-precondition", `You can change your username again in ${daysLeft} days.`);
    }

    const nextOwner = nextSnap.get("uid") as string | undefined;
    if (nextOwner && nextOwner !== uid) {
      const retiredUntil = nextSnap.get("retiredUntil") as Timestamp | undefined;
      if (!retiredUntil || retiredUntil.toMillis() > now) {
        throw new HttpsError("already-exists", "That username is already in use.");
      }
    }

    if (currentUsername) {
      const oldRef = db.collection("usernames").doc(currentUsername);
      tx.set(oldRef, {
        uid,
        active: false,
        retiredUntil: Timestamp.fromMillis(now + USERNAME_COOLDOWN_MS),
        updatedAt: FieldValue.serverTimestamp(),
      });
    }

    tx.set(nextRef, { uid, active: true, updatedAt: FieldValue.serverTimestamp() });
    tx.set(userRef, {
      username,
      usernameChangedAt: currentUsername ? FieldValue.serverTimestamp() : null,
      updatedAt: FieldValue.serverTimestamp(),
    }, { merge: true });
  });

  return { username };
});

export const setStatus = onCall({ secrets: [statusDedupeSecret] }, async (request) => {
  const uid = requireUid(request);
  const text = normalizedStatus(request.data?.text);
  const kind = request.data?.kind;
  if (kind !== "lifesync" && kind !== "personal") {
    throw new HttpsError("invalid-argument", "Choose a LifeSync or personal status.");
  }
  const audienceUids = Array.isArray(request.data?.audienceUids)
    ? [...new Set(request.data.audienceUids.map(String))].filter((id) => id !== uid).slice(0, 500)
    : [];
  const userRef = db.collection("users").doc(uid);
  const statusRef = userRef.collection("status").doc("current");
  const nextClaimRef = db.collection("statusClaims").doc(statusClaimId(text));

  await db.runTransaction(async (tx) => {
    const [statusSnap, nextClaimSnap] = await Promise.all([tx.get(statusRef), tx.get(nextClaimRef)]);
    const oldClaimId = statusSnap.get("claimId") as string | undefined;
    const oldClaimRef = oldClaimId ? db.collection("statusClaims").doc(oldClaimId) : null;
    const oldClaimSnap = oldClaimRef ? await tx.get(oldClaimRef) : null;
    const claimedBy = nextClaimSnap.get("uid") as string | undefined;
    if (claimedBy && claimedBy !== uid) {
      throw new HttpsError("already-exists", "That status is already being used. Choose different wording.");
    }

    if (oldClaimRef && oldClaimId !== nextClaimRef.id && oldClaimSnap?.get("uid") === uid) tx.delete(oldClaimRef);
    tx.set(nextClaimRef, { uid, updatedAt: FieldValue.serverTimestamp() });
    tx.set(statusRef, {
      text,
      kind,
      audienceUids,
      claimId: nextClaimRef.id,
      updatedAt: FieldValue.serverTimestamp(),
    });
  });

  return { text, kind };
});

export const clearStatus = onCall({ secrets: [statusDedupeSecret] }, async (request) => {
  const uid = requireUid(request);
  const statusRef = db.collection("users").doc(uid).collection("status").doc("current");
  await db.runTransaction(async (tx) => {
    const statusSnap = await tx.get(statusRef);
    if (!statusSnap.exists) return;
    const claimId = statusSnap.get("claimId") as string | undefined;
    if (claimId) {
      const claimRef = db.collection("statusClaims").doc(claimId);
      const claimSnap = await tx.get(claimRef);
      if (claimSnap.get("uid") === uid) tx.delete(claimRef);
    }
    tx.delete(statusRef);
  });
  return { cleared: true };
});

export const getStatusByUsername = onCall(async (request) => {
  const viewerUid = requireUid(request);
  const username = usernameFrom(request.data?.username);
  const usernameSnap = await db.collection("usernames").doc(username).get();
  if (!usernameSnap.exists || usernameSnap.get("active") !== true) {
    throw new HttpsError("not-found", "No LifeSync account uses that username.");
  }
  const ownerUid = usernameSnap.get("uid") as string;
  const [viewerBlock, ownerBlock] = await Promise.all([
    db.collection("users").doc(viewerUid).collection("blocks").doc(ownerUid).get(),
    db.collection("users").doc(ownerUid).collection("blocks").doc(viewerUid).get(),
  ]);
  if (viewerBlock.exists || ownerBlock.exists) throw new HttpsError("not-found", "This person has no active status.");
  const [ownerSnap, statusSnap] = await Promise.all([
    db.collection("users").doc(ownerUid).get(),
    db.collection("users").doc(ownerUid).collection("status").doc("current").get(),
  ]);
  if (!statusSnap.exists) throw new HttpsError("not-found", "This person has no active status.");
  const audienceUids = statusSnap.get("audienceUids") as string[];
  if (ownerUid !== viewerUid && !audienceUids.includes(viewerUid)) {
    throw new HttpsError("permission-denied", "You can’t view this status.");
  }
  return {
    username,
    displayName: ownerSnap.get("displayName") ?? username,
    text: statusSnap.get("text"),
    kind: statusSnap.get("kind"),
    updatedAtMillis: (statusSnap.get("updatedAt") as Timestamp | undefined)?.toMillis() ?? null,
  };
});

export const setUserBlocked = onCall(async (request) => {
  const uid = requireUid(request);
  const username = usernameFrom(request.data?.username);
  const blocked = request.data?.blocked === true;
  const usernameSnap = await db.collection("usernames").doc(username).get();
  if (!usernameSnap.exists || usernameSnap.get("active") !== true) {
    throw new HttpsError("not-found", "No LifeSync account uses that username.");
  }
  const blockedUid = usernameSnap.get("uid") as string;
  if (blockedUid === uid) throw new HttpsError("invalid-argument", "You can’t block yourself.");
  const blockRef = db.collection("users").doc(uid).collection("blocks").doc(blockedUid);
  if (blocked) {
    await blockRef.set({ createdAt: FieldValue.serverTimestamp() });
  } else {
    await blockRef.delete();
  }
  return { blocked };
});

export const sendChatInvite = onCall(async (request) => {
  const senderUid = requireUid(request);
  const username = usernameFrom(request.data?.username);
  const usernameSnap = await db.collection("usernames").doc(username).get();
  if (!usernameSnap.exists || usernameSnap.get("active") !== true) {
    throw new HttpsError("not-found", "No LifeSync account uses that username.");
  }
  const recipientUid = usernameSnap.get("uid") as string;
  if (recipientUid === senderUid) throw new HttpsError("invalid-argument", "You can’t invite yourself.");
  const [senderBlocked, recipientBlocked] = await Promise.all([
    db.collection("users").doc(senderUid).collection("blocks").doc(recipientUid).get(),
    db.collection("users").doc(recipientUid).collection("blocks").doc(senderUid).get(),
  ]);
  if (senderBlocked.exists || recipientBlocked.exists) {
    throw new HttpsError("permission-denied", "You can’t invite this person.");
  }

  const source = request.data?.source === "status" ? "status" : "username";
  if (source === "status") {
    const viewedStatus = await db.collection("users").doc(recipientUid).collection("status").doc("current").get();
    const audienceUids = viewedStatus.get("audienceUids") as string[] | undefined;
    if (!viewedStatus.exists || !audienceUids?.includes(senderUid)) {
      throw new HttpsError("permission-denied", "You can’t start a chat from a status you can’t view.");
    }
  }

  const inviteId = [senderUid, recipientUid].sort().join("_");
  const inviteRef = db.collection("chatInvites").doc(inviteId);
  const existing = await inviteRef.get();
  if (existing.exists && existing.get("state") === "accepted") {
    return { state: "accepted", chatId: existing.get("chatId") };
  }
  if (existing.exists && existing.get("state") === "pending") {
    return {
      state: "pending",
      inviteId,
      incoming: existing.get("senderUid") !== senderUid,
    };
  }

  await inviteRef.set({
    senderUid,
    recipientUid,
    state: "pending",
    source,
    createdAt: FieldValue.serverTimestamp(),
    updatedAt: FieldValue.serverTimestamp(),
  });
  return { state: "pending", inviteId };
});

export const respondToChatInvite = onCall(async (request) => {
  const uid = requireUid(request);
  const inviteId = String(request.data?.inviteId ?? "");
  const accept = request.data?.accept === true;
  if (!/^[A-Za-z0-9_-]{3,140}$/.test(inviteId)) throw new HttpsError("invalid-argument", "Invalid invite.");
  const inviteRef = db.collection("chatInvites").doc(inviteId);

  return db.runTransaction(async (tx) => {
    const inviteSnap = await tx.get(inviteRef);
    if (!inviteSnap.exists || inviteSnap.get("recipientUid") !== uid) {
      throw new HttpsError("not-found", "Invite not found.");
    }
    if (inviteSnap.get("state") !== "pending") {
      return { state: inviteSnap.get("state"), chatId: inviteSnap.get("chatId") ?? null };
    }

    if (!accept) {
      tx.update(inviteRef, { state: "declined", updatedAt: FieldValue.serverTimestamp() });
      return { state: "declined", chatId: null };
    }

    const senderUid = inviteSnap.get("senderUid") as string;
    const chatId = [senderUid, uid].sort().join("_");
    const chatRef = db.collection("chats").doc(chatId);
    tx.set(chatRef, {
      memberIds: [senderUid, uid].sort(),
      createdAt: FieldValue.serverTimestamp(),
      lastMessageAt: null,
    }, { merge: true });
    tx.update(inviteRef, { state: "accepted", chatId, updatedAt: FieldValue.serverTimestamp() });
    return { state: "accepted", chatId };
  });
});
