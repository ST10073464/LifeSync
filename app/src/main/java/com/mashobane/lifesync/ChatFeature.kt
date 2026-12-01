package com.mashobane.lifesync

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.text.DateFormat
import java.util.Date

private val ChatInk = Color(0xFF20302B)
private val ChatMuted = Color(0xFF78847E)
private val ChatGreen = Color(0xFF197B54)
private val ChatMint = Color(0xFFE6F2EC)
private val ChatCard = Color(0xFFFFFFFF)

private data class ChatThread(
    val id: String,
    val memberIds: List<String>,
    val memberNames: Map<String, String>,
    val lastMessage: String,
    val lastMessageAt: Timestamp?
)

private data class ChatLine(
    val id: String,
    val senderUid: String,
    val text: String,
    val createdAt: Timestamp?
)

private data class ChatInvite(
    val id: String,
    val senderUid: String,
    val senderName: String,
    val recipientUid: String,
    val recipientName: String
)

@Composable
internal fun CircleChatScreen(modifier: Modifier = Modifier) {
    val auth = remember { FirebaseAuth.getInstance() }
    var uid by remember { mutableStateOf(auth.currentUser?.uid) }
    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { uid = it.currentUser?.uid }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }
    if (uid == null) {
        ChatAccountScreen(modifier = modifier, auth = auth)
    } else {
        ChatHomeScreen(modifier = modifier, uid = uid!!, onSignOut = { auth.signOut() })
    }
}

@Composable
private fun ChatAccountScreen(modifier: Modifier, auth: FirebaseAuth) {
    val db = remember { FirebaseFirestore.getInstance() }
    val scope = rememberCoroutineScope()
    var creatingAccount by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    val usernameFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(12.dp))
        Text(if (creatingAccount) "Join your circle" else "Sign in to LifeSync", color = ChatInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(
            "Use an email and password for this first chat version. Your username is how people find you.",
            color = ChatMuted,
            fontSize = 14.sp
        )
        if (creatingAccount) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Your name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { usernameFocus.requestFocus() }),
                modifier = Modifier.fillMaxWidth().focusRequester(nameFocus)
            )
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' }.take(24) },
                label = { Text("Username") },
                prefix = { Text("@") },
                singleLine = true,
                supportingText = { Text("3–24 letters, numbers or underscores") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { emailFocus.requestFocus() }),
                modifier = Modifier.fillMaxWidth().focusRequester(usernameFocus)
            )
        }
        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }),
            modifier = Modifier.fillMaxWidth().focusRequester(emailFocus)
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
            trailingIcon = {
                TextButton(onClick = { showPassword = !showPassword }) {
                    Text(if (showPassword) "Hide" else "Show", color = ChatGreen)
                }
            },
            modifier = Modifier.fillMaxWidth().focusRequester(passwordFocus)
        )
        error?.let { Text(it, color = Color(0xFF9B3F35), fontSize = 13.sp) }
        Button(
            enabled = !busy && email.contains("@") && password.length >= 6 && (!creatingAccount || (displayName.isNotBlank() && username.length >= 3)),
            onClick = {
                error = null
                busy = true
                if (!creatingAccount) {
                    auth.signInWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { busy = false }
                        .addOnFailureListener { busy = false; error = chatAuthError(it) }
                } else {
                    val normalizedUsername = username.trim().lowercase()
                    auth.createUserWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { result ->
                            val newUid = result.user?.uid
                            if (newUid == null) {
                                busy = false
                                error = "Account created, but LifeSync could not load it. Sign in and try again."
                                return@addOnSuccessListener
                            }
                            scope.launch {
                                try {
                                    db.runBatch { batch ->
                                        batch.set(db.collection("usernames").document(normalizedUsername), mapOf(
                                            "uid" to newUid,
                                            "username" to normalizedUsername,
                                            "createdAt" to FieldValue.serverTimestamp()
                                        ))
                                        batch.set(db.collection("users").document(newUid), mapOf(
                                            "displayName" to displayName.trim(),
                                            "username" to normalizedUsername,
                                            "createdAt" to FieldValue.serverTimestamp()
                                        ))
                                    }.awaitResult()
                                    busy = false
                                } catch (e: Exception) {
                                    auth.signOut()
                                    busy = false
                                    error = if (e.message?.contains("PERMISSION_DENIED", true) == true) "That username is already taken. Choose another one." else (e.localizedMessage ?: "Could not finish setting up the account.")
                                }
                            }
                        }
                        .addOnFailureListener { busy = false; error = chatAuthError(it) }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChatGreen),
            modifier = Modifier.fillMaxWidth()
        ) { if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp) else Text(if (creatingAccount) "Create account" else "Sign in", color = Color.White) }
        TextButton(onClick = { creatingAccount = !creatingAccount; error = null }) {
            Text(if (creatingAccount) "Already have an account? Sign in" else "New to LifeSync? Create an account", color = ChatGreen)
        }
        Text("Real phone verification and push notifications will be added in a later step.", color = ChatMuted, fontSize = 12.sp)
    }
}

@Composable
private fun ChatHomeScreen(modifier: Modifier, uid: String, onSignOut: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val threads = remember { mutableStateListOf<ChatThread>() }
    val invites = remember { mutableStateListOf<ChatInvite>() }
    var profileName by remember { mutableStateOf("LifeSync member") }
    var profileUsername by remember { mutableStateOf("") }
    var selectedThread by remember { mutableStateOf<ChatThread?>(null) }
    var showNewChat by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }

    DisposableEffect(uid) {
        val regs = mutableListOf<ListenerRegistration>()
        regs += db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            if (snap != null && snap.exists()) {
                profileName = snap.getString("displayName") ?: "LifeSync member"
                profileUsername = snap.getString("username") ?: ""
            }
        }
        regs += db.collection("chats").whereArrayContains("memberIds", uid).addSnapshotListener { snaps, error ->
            if (error != null) statusMessage = error.localizedMessage
            if (snaps != null) {
                threads.clear()
                threads.addAll(snaps.documents.mapNotNull { it.toThread() }.sortedByDescending { it.lastMessageAt?.toDate()?.time ?: 0L })
            }
            loading = false
        }
        regs += db.collection("chatInvites").whereEqualTo("recipientUid", uid).addSnapshotListener { snaps, error ->
            if (error != null) statusMessage = error.localizedMessage
            if (snaps != null) {
                invites.clear()
                invites.addAll(snaps.documents.filter { it.getString("state") == "pending" }.mapNotNull { doc ->
                    val sender = doc.getString("senderUid") ?: return@mapNotNull null
                    ChatInvite(doc.id, sender, doc.getString("senderName") ?: "LifeSync member", uid, profileName)
                })
            }
        }
        onDispose { regs.forEach { it.remove() } }
    }

    if (selectedThread != null) {
        ConversationScreen(
            modifier = modifier,
            thread = selectedThread!!,
            uid = uid,
            onBack = { selectedThread = null }
        )
        return
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Chats", color = ChatInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(if (profileUsername.isBlank()) "Welcome, $profileName" else "@$profileUsername", color = ChatMuted, fontSize = 13.sp)
            }
            TextButton(onClick = onSignOut) { Text("Sign out", color = ChatGreen) }
        }
        statusMessage?.let { Text(it, color = Color(0xFF9B3F35), fontSize = 12.sp) }
        Button(onClick = { showNewChat = true }, colors = ButtonDefaults.buttonColors(containerColor = ChatGreen), modifier = Modifier.fillMaxWidth()) {
            Text("Start a chat by username", color = Color.White)
        }
        if (invites.isNotEmpty()) {
            Text("Chat invitations", color = ChatInk, fontWeight = FontWeight.SemiBold)
            invites.forEach { invite ->
                Card(colors = CardDefaults.cardColors(containerColor = ChatMint), shape = RoundedCornerShape(18.dp)) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(invite.senderName, color = ChatInk, fontWeight = FontWeight.SemiBold)
                            Text("wants to start a chat", color = ChatMuted, fontSize = 12.sp)
                        }
                        TextButton(onClick = { respondToInvite(db, invite, uid, profileName, true) { statusMessage = it } }) { Text("Accept", color = ChatGreen) }
                        TextButton(onClick = { respondToInvite(db, invite, uid, profileName, false) { statusMessage = it } }) { Text("Decline", color = ChatMuted) }
                    }
                }
            }
        }
        Text("Your conversations", color = ChatInk, fontWeight = FontWeight.SemiBold)
        if (loading) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = ChatGreen) }
        } else if (threads.isEmpty()) {
            Column(Modifier.fillMaxWidth().weight(1f).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("Your chats will appear here", color = ChatInk, fontWeight = FontWeight.SemiBold)
                Text("Search for someone by username to send a chat invitation.", color = ChatMuted, fontSize = 13.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(threads, key = { it.id }) { thread ->
                    val otherUid = thread.memberIds.firstOrNull { it != uid }.orEmpty()
                    val displayName = thread.memberNames[otherUid].orEmpty().ifBlank { "LifeSync member" }
                    ChatThreadRow(thread, displayName) { selectedThread = thread }
                }
            }
        }
    }
    if (showNewChat) {
        NewChatDialog(db, uid, profileName, { showNewChat = false }) { statusMessage = it }
    }
}

@Composable
private fun ChatThreadRow(thread: ChatThread, displayName: String, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = ChatCard), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = ChatMint, shape = CircleShape, modifier = Modifier.size(46.dp)) {
                Box(contentAlignment = Alignment.Center) { Text(displayName.firstOrNull()?.uppercase() ?: "?", color = ChatGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(displayName, color = ChatInk, fontWeight = FontWeight.SemiBold)
                Text(thread.lastMessage.ifBlank { "Chat started — say hello" }, color = ChatMuted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(thread.lastMessageAt?.toDate()?.let(::formatChatTime).orEmpty(), color = ChatMuted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ConversationScreen(modifier: Modifier, thread: ChatThread, uid: String, onBack: () -> Unit) {
    val db = remember { FirebaseFirestore.getInstance() }
    val messages = remember(thread.id) { mutableStateListOf<ChatLine>() }
    val scope = rememberCoroutineScope()
    val otherUid = thread.memberIds.firstOrNull { it != uid }.orEmpty()
    val displayName = thread.memberNames[otherUid].orEmpty().ifBlank { "LifeSync member" }
    var draft by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var sending by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    DisposableEffect(thread.id) {
        val registration = db.collection("chats").document(thread.id).collection("messages")
            .orderBy("createdAt")
            .addSnapshotListener { snaps, e ->
                if (e != null) error = e.localizedMessage
                if (snaps != null) {
                    messages.clear()
                    messages.addAll(snaps.documents.mapNotNull { doc ->
                        val sender = doc.getString("senderUid") ?: return@mapNotNull null
                        val text = doc.getString("text") ?: return@mapNotNull null
                        ChatLine(doc.id, sender, text, doc.getTimestamp("createdAt"))
                    })
                }
            }
        onDispose { registration.remove() }
    }
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex) }

    Column(modifier.fillMaxSize().imePadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹  Chats", color = ChatGreen) }
            Column(Modifier.weight(1f)) {
                Text(displayName, color = ChatInk, fontWeight = FontWeight.Bold)
                Text("LifeSync chat", color = ChatMuted, fontSize = 11.sp)
            }
        }
        if (error != null) Text(error!!, modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFF9B3F35), fontSize = 12.sp)
        if (messages.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Say hello to start the conversation.", color = ChatMuted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp), state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(messages, key = { it.id }) { message ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.senderUid == uid) Arrangement.End else Arrangement.Start) {
                        Column(
                            Modifier.clip(RoundedCornerShape(18.dp))
                                .background(if (message.senderUid == uid) ChatMint else ChatCard)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(message.text, color = ChatInk, fontSize = 15.sp)
                            message.createdAt?.let { Text(formatChatTime(it.toDate()), color = ChatMuted, fontSize = 10.sp, modifier = Modifier.align(Alignment.End)) }
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.take(4000) },
                placeholder = { Text("Write a message") },
                maxLines = 4,
                modifier = Modifier.weight(1f)
            )
            Button(
                enabled = draft.isNotBlank() && !sending,
                onClick = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        draft = ""
                        sending = true
                        scope.launch {
                            try {
                                val chatRef = db.collection("chats").document(thread.id)
                                db.runBatch { batch ->
                                    batch.set(chatRef.collection("messages").document(), mapOf(
                                        "senderUid" to uid,
                                        "text" to text,
                                        "createdAt" to FieldValue.serverTimestamp()
                                    ))
                                    batch.update(chatRef, mapOf(
                                        "lastMessage" to text,
                                        "lastMessageAt" to FieldValue.serverTimestamp(),
                                        "lastSenderUid" to uid
                                    ))
                                }.awaitResult()
                                error = null
                            } catch (e: Exception) {
                                draft = text
                                error = e.localizedMessage ?: "Message could not be sent."
                            } finally { sending = false }
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChatGreen),
                shape = CircleShape,
                modifier = Modifier.height(54.dp)
            ) { Text(if (sending) "…" else "Send", color = Color.White) }
        }
    }
}

@Composable
private fun NewChatDialog(db: FirebaseFirestore, uid: String, senderName: String, onDismiss: () -> Unit, onStatus: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Start a chat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter their LifeSync username. They’ll need to accept before the conversation opens.", color = ChatMuted, fontSize = 13.sp)
                OutlinedTextField(value = username, onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' }.take(24) }, label = { Text("Username") }, prefix = { Text("@") }, singleLine = true)
                error?.let { Text(it, color = Color(0xFF9B3F35), fontSize = 12.sp) }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy && username.length >= 3, onClick = {
                busy = true
                error = null
                scope.launch {
                    try {
                        val normalized = username.trim().lowercase()
                        val usernameDoc = db.collection("usernames").document(normalized).get().awaitResult()
                        val recipient = usernameDoc.getString("uid") ?: throw IllegalStateException("No account uses that username.")
                        if (recipient == uid) throw IllegalArgumentException("You can’t start a chat with yourself.")
                        val recipientUser = db.collection("users").document(recipient).get().awaitResult()
                        if (!recipientUser.exists()) throw IllegalStateException("That LifeSync account is not ready yet.")
                        val recipientName = recipientUser.getString("displayName") ?: normalized
                        val chatId = listOf(uid, recipient).sorted().joinToString("_")
                        val inviteRef = db.collection("chatInvites").document()
                        inviteRef.set(mapOf(
                            "senderUid" to uid,
                            "senderName" to senderName,
                            "recipientUid" to recipient,
                            "recipientName" to recipientName,
                            "state" to "pending",
                            "chatId" to chatId,
                            "createdAt" to FieldValue.serverTimestamp()
                        )).awaitResult()
                        onStatus("Chat invitation sent to @$normalized.")
                        onDismiss()
                    } catch (e: Exception) {
                        error = e.localizedMessage ?: "Couldn’t send the invitation."
                    } finally { busy = false }
                }
            }) { Text(if (busy) "Sending…" else "Send invite", color = ChatGreen) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChatMuted) } }
    )
}

private fun respondToInvite(db: FirebaseFirestore, invite: ChatInvite, uid: String, recipientName: String, accept: Boolean, onError: (String?) -> Unit) {
    val inviteRef = db.collection("chatInvites").document(invite.id)
    val chatId = listOf(invite.senderUid, uid).sorted().joinToString("_")
    val chatRef = db.collection("chats").document(chatId)
    db.runBatch { batch ->
        batch.update(inviteRef, mapOf(
            "state" to if (accept) "accepted" else "declined",
            "respondedAt" to FieldValue.serverTimestamp()
        ))
        if (accept) {
            batch.set(chatRef, mapOf(
                "memberIds" to listOf(invite.senderUid, uid).sorted(),
                "memberNames" to mapOf(invite.senderUid to invite.senderName, uid to recipientName),
                "inviteId" to invite.id,
                "lastMessage" to "",
                "createdAt" to FieldValue.serverTimestamp(),
                "lastMessageAt" to FieldValue.serverTimestamp(),
                "lastSenderUid" to uid
            ))
        }
    }.addOnSuccessListener { onError(null) }
        .addOnFailureListener { onError(it.localizedMessage ?: "Could not respond to invitation.") }
}

private fun DocumentSnapshot.toThread(): ChatThread? {
    val memberIds = get("memberIds") as? List<*> ?: return null
    return ChatThread(
        id = id,
        memberIds = memberIds.filterIsInstance<String>(),
        memberNames = (get("memberNames") as? Map<*, *>)?.entries?.mapNotNull { (key, value) ->
            if (key is String && value is String) key to value else null
        }?.toMap().orEmpty(),
        lastMessage = getString("lastMessage").orEmpty(),
        lastMessageAt = getTimestamp("lastMessageAt")
    )
}

private fun formatChatTime(date: Date): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(date)

private fun chatAuthError(error: Exception): String {
    val authError = error as? FirebaseAuthException
    return when (authError?.errorCode) {
        "ERROR_OPERATION_NOT_ALLOWED" -> "Email/password sign-in is not enabled yet. In Firebase Console, open Authentication → Sign-in method, enable Email/Password, and try again."
        "ERROR_EMAIL_ALREADY_IN_USE" -> "An account already uses this email. Switch to Sign in, or use another email."
        "ERROR_INVALID_EMAIL" -> "Enter a valid email address."
        "ERROR_WEAK_PASSWORD" -> "Choose a password with at least 6 characters."
        "ERROR_NETWORK_REQUEST_FAILED" -> "Could not reach Firebase. Check your internet connection and try again."
        "ERROR_INTERNAL_ERROR" -> "Firebase returned an internal error. Check that Email/Password is enabled in Authentication → Sign-in method. If it is already enabled, share this code: ${authError.errorCode}."
        else -> authError?.localizedMessage ?: error.localizedMessage ?: "Firebase could not complete the request."
    }
}

private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitResult(): T =
    suspendCancellableCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (!continuation.isActive) return@addOnCompleteListener
            if (task.isSuccessful) continuation.resume(task.result)
            else continuation.resumeWithException(task.exception ?: IllegalStateException("Firebase request failed."))
        }
    }

