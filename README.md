# LifeSync

Android lifestyle app built with Kotlin and Jetpack Compose.

## First chat version

The Circle area contains Chats and People. Chats use Firebase Authentication with email/password accounts, one-time usernames, recipient-approved one-to-one invitations, and live text messages stored in Cloud Firestore. The Firestore rules restrict each conversation to its two members.

To enable the account flow in Firebase, open **Authentication → Sign-in method → Email/Password**, enable it, and save. This provider works on the Firebase Spark plan. Real phone verification, deployed Cloud Functions, and background push notifications are not part of this first chat version.

On Spark, Firestore remains subject to its free daily limits. Chat messages are not end-to-end encrypted in this version. Usernames are reserved once; username changes will be added with the server-backed 30-day cooldown in a later phase.
