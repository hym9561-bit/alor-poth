package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.ChampagneGoldBright
import com.example.ui.theme.IslamicGreenDark
import com.example.ui.theme.IslamicGreenPrimary
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
): Job {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return scope.launch {}
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return scope.launch {}
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return scope.launch {}
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return scope.launch {}
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    return scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent auto sign-in skipped: ${e.javaClass.simpleName}: ${e.message}")
            onUnauthenticated()
        }
    }
}

private fun formatFirebaseAuthError(e: FirebaseAuthException): String {
    return when (e.errorCode) {
        "ERROR_OPERATION_NOT_ALLOWED" ->
            "Firebase-এ Google Sign-In প্রোভাইডার চালু নেই। দয়া করে Firebase কনসোল থেকে Google Sign-In সক্রিয় করুন।"
        "ERROR_INVALID_CREDENTIAL" ->
            "Google ক্রেডেনশিয়াল যাচাই করা যায়নি। আবার চেষ্টা করুন।"
        "ERROR_USER_DISABLED" ->
            "এই Google অ্যাকাউন্টটি নিষ্ক্রিয় করা হয়েছে।"
        "ERROR_NETWORK_REQUEST_FAILED" ->
            "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
        "ERROR_INVALID_API_KEY" ->
            "Firebase API কনফিগারেশনে সমস্যা রয়েছে।"
        else ->
            e.localizedMessage ?: "Firebase লগইন ব্যর্থ হয়েছে (${e.errorCode})।"
    }
}

private fun formatCancellationHint(e: GetCredentialCancellationException): String {
    val raw = e.message.orEmpty()
    val lower = raw.lowercase()
    return when {
        "developer" in lower || "28444" in lower || "10:" in lower || "sha" in lower ->
            "Google সাইন-ইন কনফিগারেশনে অমিল পাওয়া গেছে (SHA-1/OAuth)। দয়া করে কিছুক্ষণ পর আবার চেষ্টা করুন বা অ্যাপটি পুনরায় বিল্ড করুন।"
        "network" in lower ->
            "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
        raw.isNotBlank() ->
            "Google সাইন-ইন বাতিল হয়েছে বা অ্যাকাউন্ট নির্বাচন করা যায়নি। আবার চেষ্টা করুন।\n($raw)"
        else ->
            "Google সাইন-ইন বাতিল হয়েছে বা অ্যাকাউন্ট নির্বাচন করা যায়নি। আবার চেষ্টা করুন।"
    }
}

private suspend fun completeFirebaseSignIn(
    credential: androidx.credentials.Credential,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit
) {
    if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val tokenCredential = try {
            GoogleIdTokenCredential.createFrom(credential.data)
        } catch (e: GoogleIdTokenParsingException) {
            Log.e(TAG, "Invalid Google ID token response", e)
            onAuthError("Google টোকেন পড়া যায়নি। আবার চেষ্টা করুন।")
            return
        }
        val firebaseCred = GoogleAuthProvider.getCredential(tokenCredential.idToken, null)
        Firebase.auth.signInWithCredential(firebaseCred).await()
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess()
        } else {
            onAuthError("সাইন-ইন সম্পন্ন হয়নি। আবার চেষ্টা করুন।")
        }
    } else {
        onAuthError("অপ্রত্যাশিত ক্রেডেনশিয়াল টাইপ: ${credential.type}")
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: (String?) -> Unit = {}
): Job {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return scope.launch {}
    }
    val activity = context.findActivity() ?: run {
        onAuthError("সাইন-ইন শুরু করা যায়নি: Activity কনটেক্সট পাওয়া যায়নি।")
        return scope.launch {}
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In কনফিগারেশন পাওয়া যায়নি (default_web_client_id)।")
        return scope.launch {}
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In Web Client ID খালি রয়েছে।")
        return scope.launch {}
    }

    // One credential option per request keeps the API 36 Credential Manager bottom sheet responsive.
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    return scope.launch {
        try {
            Log.d(TAG, "Launching Google Sign-In picker with GetSignInWithGoogleOption")
            val response = credentialManager.getCredential(context = activity, request = primaryRequest)
            completeFirebaseSignIn(response.credential, onAuthSuccess, onAuthError)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "NoCredentialException on primary request; retrying with GetGoogleIdOption(filterByAuthorizedAccounts=false)", e)
            try {
                val fallbackOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(fallbackOption)
                    .build()
                val fallbackResponse = credentialManager.getCredential(context = activity, request = fallbackRequest)
                completeFirebaseSignIn(fallbackResponse.credential, onAuthSuccess, onAuthError)
            } catch (fe: GetCredentialCancellationException) {
                Log.w(TAG, "Google Sign-In fallback cancelled: type=${fe.type}, msg=${fe.message}", fe)
                onAuthCancelled(formatCancellationHint(fe))
            } catch (fe: NoCredentialException) {
                Log.w(TAG, "No Google accounts available on device", fe)
                onAuthError("এই ডিভাইস বা ইমুলেটরে কোনো Google অ্যাকাউন্ট পাওয়া যায়নি। Settings → Accounts থেকে একটি Google অ্যাকাউন্ট যোগ করে আবার চেষ্টা করুন।")
            } catch (fe: CancellationException) {
                throw fe
            } catch (fe: FirebaseAuthException) {
                Log.e(TAG, "Firebase Auth error during fallback sign-in: ${fe.errorCode}", fe)
                onAuthError(formatFirebaseAuthError(fe))
            } catch (fe: Exception) {
                Log.e(TAG, "Fallback Google Sign-In failed", fe)
                onAuthError(fe.localizedMessage ?: "সাইন-ইন ব্যর্থ হয়েছে। আবার চেষ্টা করুন।")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: type=${e.type}, msg=${e.message}", e)
            onAuthCancelled(formatCancellationHint(e))
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.e(TAG, "Credential provider configuration error", e)
            onAuthError("Google Play Services Credential Manager কনফিগার করা নেই বা আপডেট প্রয়োজন।")
        } catch (e: GetCredentialUnsupportedException) {
            Log.e(TAG, "Credential Manager unsupported on this device", e)
            onAuthError("এই ডিভাইসে Google Sign-In সমর্থিত নয়।")
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential Manager error: type=${e.type}, msg=${e.message}", e)
            onAuthError("Google সাইন-ইন শুরু করা যায়নি (${e.type})। ${e.message ?: "আবার চেষ্টা করুন।"}")
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthException) {
            Log.e(TAG, "Firebase Auth error during Google Sign-In: ${e.errorCode}", e)
            onAuthError(formatFirebaseAuthError(e))
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "সাইন-ইন ব্যর্থ হয়েছে। আবার চেষ্টা করুন।")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(activity, context) {
        CredentialManager.create(activity ?: context)
    }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }
    var signInJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        autoSignInJob = attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_mosque) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(IslamicGreenDark, IslamicGreenPrimary, Color(0xFF072B1C))
                )
            )
    ) {
        AsyncImage(
            model = R.drawable.img_hero_mosque,
            contentDescription = "আলোর পথ মসজিদ ব্যানার",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, ChampagneGoldBright.copy(alpha = 0.7f)),
                    modifier = Modifier.size(92.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.ic_alorpoth_logo_fg,
                        contentDescription = "আলোর পথ লোগো",
                        placeholder = if (LocalInspectionMode.current) painterResource(R.drawable.ic_alorpoth_logo_fg) else null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 24.sp,
                    color = ChampagneGoldBright,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "আলোর পথ",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "সম্পূর্ণ বাংলা ইসলামিক মাল্টিমিডিয়া ও লার্নিং অ্যাপ",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(Modifier.height(28.dp))

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AuthFeatureRow(Icons.Rounded.MenuBook, "১১৪টি সূরা — আরবি, বাংলা উচ্চারণ ও অনুবাদ")
                        AuthFeatureRow(Icons.Rounded.Headphones, "কুরআন তিলাওয়াত, গজল, ওয়াজ ও শিশুদের কার্টুন")
                        AuthFeatureRow(Icons.Rounded.Mosque, "নামাজ, অজু শিক্ষা, নামাজের সময় ও কিবলা কম্পাস")
                        AuthFeatureRow(Icons.Rounded.AutoAwesome, "ফেভারিট, প্লেলিস্ট, কুইজ স্কোর ও ক্লাউড সিঙ্ক")
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                errorMsg?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("auth_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        // Cancel any pending silent auto sign-in so it never collides with the interactive picker
                        autoSignInJob?.cancel()
                        signInJob?.cancel()
                        errorMsg = null
                        isLoading = true
                        signInJob = onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMsg = msg
                            },
                            scope = scope,
                            onAuthCancelled = { hint ->
                                isLoading = false
                                if (!hint.isNullOrBlank()) {
                                    errorMsg = hint
                                }
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGoldBright,
                        contentColor = Color(0xFF1F1600),
                        disabledContainerColor = ChampagneGoldBright.copy(alpha = 0.7f),
                        disabledContentColor = Color(0xFF1F1600)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color(0xFF1F1600),
                            strokeWidth = 2.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Google অ্যাকাউন্ট খোলা হচ্ছে...",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    } else {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Google দিয়ে সাইন-ইন করুন",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "নিরাপদ লগইনের মাধ্যমে আপনার ফেভারিট, প্লেলিস্ট ও কুইজ স্কোর সংরক্ষিত থাকবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = ChampagneGoldBright.copy(alpha = 0.22f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = ChampagneGoldBright, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.94f)
        )
    }
}
