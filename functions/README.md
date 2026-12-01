# LifeSync chat backend foundation

This Firebase Functions code establishes the server-owned identity and invitation layer. It does not store chat message bodies yet; message storage stays out until the Android client has an end-to-end encryption implementation.

## Current callable API

- `claimUsername({ username })`: requires a verified Firebase phone-auth session, claims a unique lowercase username, and enforces a 30-day cooldown after each change. A released username stays reserved for the same 30 days.
- `setStatus({ text, kind, audienceUids })`: sets one current status (`lifesync` or `personal`). Statuses are unique across all users after Unicode normalization, trimming, whitespace collapsing, and case folding. A private HMAC claim avoids storing a searchable plaintext copy for uniqueness checks.
- `clearStatus({})`: clears the current status and releases its uniqueness claim.
- `getStatusByUsername({ username })`: returns a status only to its owner or a UID included in its audience.
- `setUserBlocked({ username, blocked })`: blocks or unblocks a username; block checks prevent status viewing and new invites in either direction.
- `sendChatInvite({ username, source })`: sends or returns a pending one-to-one chat request. `source: "status"` requires the sender to be in the recipient's active status audience.
- `respondToChatInvite({ inviteId, accept })`: accepts or declines the request. Accepting creates a conversation with immutable Firebase UIDs as members.

The Firebase Auth phone number is never copied into a public username record. A phone-number change should use Firebase Auth's verified phone update flow while retaining the same UID; chat membership and username claims therefore remain attached to the same account.

## Setup

1. Create a Firebase project, add the Android app with application ID `com.mashobane.lifesync`, and enable Phone Authentication and Cloud Firestore.
2. Set up the Android Firebase config for the app. Do not commit project credentials.
3. Install the Firebase CLI and log in, then select the project with `firebase use --add`.
4. In `functions/`, run `npm install` and `npm run build`.
5. Set the server-only secret with `firebase functions:secrets:set STATUS_DEDUPE_SECRET`, using a long random value, then deploy Functions and Firestore rules.

## Deliberate next steps

- Add Firebase Android Auth UI for verified account creation and phone-number changes.
- Add audience selection and status viewing UI.
- Add reporting and server-side invite rate limits before opening the service beyond a small test group.
- Choose and integrate a reviewed end-to-end encryption protocol before adding message writes, local chat history sync, media, or notification previews.
- Add FCM device registration and generic "new message" notifications after the encrypted message path exists.

The default status audience is empty (private). The client must explicitly send the selected viewer UIDs. Firestore rules deny direct client writes to identities, statuses, invites, conversations, and messages; callable functions own those mutations.
