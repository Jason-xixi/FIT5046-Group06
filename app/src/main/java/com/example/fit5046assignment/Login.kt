package com.example.fit5046assignment

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.toFirestoreMap
import com.example.fit5046assignment.data.userFromFirestore
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Login(
    modifier: Modifier = Modifier,
    onLogin: (User) -> Unit,
    onGoToRegister: () -> Unit,
    onGoToForgetPassword: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisibility by remember { mutableStateOf(false) }
    var isCheck by remember { mutableStateOf(false) }
    var rememberedCredentials by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var emailMenuExpanded by remember { mutableStateOf(false) }
    val icon = if (passwordVisibility)
        Icons.Default.Visibility
    else
        Icons.Default.VisibilityOff

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val defaultWebClientId = stringResource(id = R.string.default_web_client_id)
    val googleSignInClient = remember(defaultWebClientId, context) {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(defaultWebClientId)
            .requestEmail()
            .requestScopes(Scope("https://www.googleapis.com/auth/calendar.events"))
            .build()
        GoogleSignIn.getClient(context, gso)
    }
    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential)
                .addOnSuccessListener { firebaseResult ->
                    val firebaseUser = firebaseResult.user
                    if (firebaseUser == null) {
                        Toast.makeText(context, "Login failed.", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }
                    scope.launch {
                        val profile = withContext(Dispatchers.IO) {
                            fetchRemoteUser(firebaseUser.uid)
                                ?: run {
                                    val fallbackEmail = firebaseUser.email
                                        ?: account.email
                                        ?: "${firebaseUser.uid}@unknown"
                                    val newUser = User(
                                        uid = firebaseUser.uid,
                                        name = firebaseUser.displayName ?: account.displayName ?: "Google User",
                                        email = fallbackEmail,
                                        nickname = null,
                                        gender = null,
                                        age = null,
                                        height = null,
                                        weight = null
                                    )
                                    val saveResult = runCatching {
                                        Firebase.firestore.collection("users")
                                            .document(firebaseUser.uid)
                                            .set(newUser.toFirestoreMap())
                                            .await()
                                    }
                                    if (saveResult.isFailure) null else newUser
                                }
                        }
                        if (profile == null) {
                            Toast.makeText(context, "Failed to load profile.", Toast.LENGTH_SHORT).show()
                            return@launch
                        }
                        rememberedCredentials = withContext(Dispatchers.IO) {
                            RememberMeStorage.loadAll(context)
                        }
                        Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                        onLogin(profile)
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(context, e.localizedMessage ?: "Google sign-in failed.", Toast.LENGTH_SHORT).show()
                }
        } catch (e: ApiException) {
            Toast.makeText(context, e.localizedMessage ?: "Google sign-in cancelled.", Toast.LENGTH_SHORT).show()
        }
    }

    Box(Modifier.fillMaxSize().padding(top = 80.dp))
    {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "season Image",
                modifier = Modifier.size(100.dp),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(fontSize = 30.sp, fontWeight = FontWeight.Bold, text = "Health2Earth!")
            Text(
                modifier = Modifier.padding(10.dp),
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                text = "Sign in to start a healthy journey,not only for you but also for the world!",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Email address*",
                modifier = Modifier.align(Alignment.Start).padding(start = 20.dp, bottom = 5.dp),
                fontWeight = FontWeight.Medium
            )
            ExposedDropdownMenuBox(
                expanded = emailMenuExpanded && rememberedCredentials.isNotEmpty(),
                onExpandedChange = { shouldExpand ->
                    if (rememberedCredentials.isNotEmpty()) {
                        emailMenuExpanded = shouldExpand
                    }
                }
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .menuAnchor(),
                    value = email,
                    onValueChange = { newValue ->
                        email = newValue
                        val trimmed = newValue.trim()
                        val savedPassword = rememberedCredentials[trimmed]
                        if (savedPassword != null) {
                            password = savedPassword
                            isCheck = true
                        } else {
                            password = ""
                            passwordVisibility = false
                            isCheck = false
                        }
                    },
                    placeholder = { Text("example@gmail.com") },
                    singleLine = true,
                    trailingIcon = {
                        if (rememberedCredentials.isNotEmpty()) {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = emailMenuExpanded)
                        }
                    }
                )
                ExposedDropdownMenu(
                    expanded = emailMenuExpanded && rememberedCredentials.isNotEmpty(),
                    onDismissRequest = { emailMenuExpanded = false }
                ) {
                    rememberedCredentials.keys.forEach { storedEmail ->
                        DropdownMenuItem(
                            text = { Text(storedEmail) },
                            onClick = {
                                email = storedEmail
                                password = rememberedCredentials[storedEmail].orEmpty()
                                isCheck = true
                                passwordVisibility = false
                                emailMenuExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(25.dp))
            Text(
                "Password*",
                modifier = Modifier.align(Alignment.Start).padding(start = 20.dp, bottom = 5.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                value = password,
                onValueChange = { password = it },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = {
                        passwordVisibility = !passwordVisibility
                    }) {
                        Icon(
                            imageVector = icon, contentDescription = "Password Visibility"
                        )
                    }
                },
//                keyboardOptions = KeyboardOptions(
//                    keyboardType = KeyboardType.Password
//                ),
                visualTransformation = if (passwordVisibility) VisualTransformation.None
                else PasswordVisualTransformation()
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isCheck, onCheckedChange = { isCheck = !isCheck },
                    modifier = Modifier.padding(start = 6.dp)
                )

                Text(
                    text = "Remember me",modifier = Modifier.padding(end = 105.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Text(text = "Forget password?",fontSize = 15.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onGoToForgetPassword))
            }

            ElevatedButton(
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Email and password cannot be empty.", Toast.LENGTH_SHORT).show()
                        return@ElevatedButton
                    }
                    auth.signInWithEmailAndPassword(email.trim(), password)
                        .addOnSuccessListener { result ->
                            val firebaseUser = result.user
                            if (firebaseUser == null) {
                                Toast.makeText(context, "Login failed.", Toast.LENGTH_SHORT).show()
                                return@addOnSuccessListener
                            }
                            scope.launch {
                                val profile = withContext(Dispatchers.IO) {
                                    fetchRemoteUser(firebaseUser.uid)
                                }
                                if (profile != null) {
                                    if (isCheck) {
                                        withContext(Dispatchers.IO) {
                                            RememberMeStorage.saveCredential(context, email.trim(), password)
                                        }
                                    } else {
                                        withContext(Dispatchers.IO) {
                                            RememberMeStorage.removeCredential(context, email.trim())
                                        }
                                    }
                                    rememberedCredentials = withContext(Dispatchers.IO) {
                                        RememberMeStorage.loadAll(context)
                                    }
                                    Toast.makeText(context, "Login successful!", Toast.LENGTH_SHORT).show()
                                    onLogin(profile)
                                } else {
                                    Toast.makeText(context, "Profile not found, please register again.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, e.localizedMessage ?: "Invalid email or password.", Toast.LENGTH_SHORT).show()
                        }
                },
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF70DB93),
                )
            )
            {
                Image(painter = painterResource(R.drawable.running),
                    modifier = Modifier.size(20.dp),
                    contentDescription = "running")
                Text(text = "Sign in", color = Color(0xFF000000),
                    modifier = Modifier.padding(start = 10.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    thickness = 1.dp
                )
                Text(
                    text = "Or continue with",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f),
                    thickness = 1.dp
                )
            }

            ElevatedButton(
                onClick = {
                    emailMenuExpanded = false
                    scope.launch {
                        runCatching { googleSignInClient.signOut().await() }
                        googleLauncher.launch(googleSignInClient.signInIntent)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp, start = 50.dp, end = 50.dp))
            {
                Image(
                    painter = painterResource(R.drawable.googleicon),
                    contentDescription = "Login by google",
                    modifier = Modifier.size(20.dp)
                )
                Text(text = "Google",modifier = Modifier.padding(start = 10.dp))
            }
            Spacer(modifier = Modifier.height(50.dp))

            Row (modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.Center)
            {
                Text(
                    modifier = Modifier.padding(end = 10.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp,
                    text = "Don't have an account?",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    modifier = Modifier.clickable(onClick = onGoToRegister),
                    text = "Sign up",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        rememberedCredentials = withContext(Dispatchers.IO) {
            RememberMeStorage.loadAll(context)
        }
        auth.currentUser?.uid?.let { uid ->
            val profile = withContext(Dispatchers.IO) {
                fetchRemoteUser(uid)
            }
            profile?.let { onLogin(it) }
        }
    }
}

private suspend fun fetchRemoteUser(uid: String): User? {
    return try {
        val snapshot = Firebase.firestore.collection("users")
            .document(uid)
            .get()
            .await()

        if (!snapshot.exists()) {
            return null
        }

        val data = snapshot.data ?: return null
        userFromFirestore(snapshot.id, data)
    } catch (e: Exception) {
        null
    }
}
