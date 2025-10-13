package com.example.fit5046assignment

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fit5046assignment.data.AppDatabase
import com.example.fit5046assignment.data.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Register(
    modifier: Modifier = Modifier,
    onRegister: () -> Unit,
    onGoToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisibility by remember { mutableStateOf(false) }
    var confirmPasswordVisibility by remember { mutableStateOf(false) }

    var gender by remember { mutableStateOf("Select gender") }
    var expanded by remember { mutableStateOf(false) }

    var nickname by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }

    // Coroutine scope to launch database operations
    val scope = rememberCoroutineScope()
    // Context to get database instance and show Toasts
    val context = LocalContext.current
    // Get database instance
    val db = remember { AppDatabase.getDatabase(context) }

    val icon = if (passwordVisibility) Icons.Default.Visibility else Icons.Default.VisibilityOff
    val confirmIcon =
        if (confirmPasswordVisibility) Icons.Default.Visibility else Icons.Default.VisibilityOff

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding() // Avoid system gesture bar
                    .imePadding()            // Avoid keyboard overlap
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ElevatedButton(
                    onClick = {
                        // Basic input validation
                        if (name.isBlank() || email.isBlank() || password.isBlank()) {
                            Toast.makeText(context, "Please fill all required fields.", Toast.LENGTH_SHORT).show()
                            return@ElevatedButton
                        }
                        if (password != confirmPassword) {
                            Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_SHORT).show()
                            return@ElevatedButton
                        }

                        // Launch a coroutine for database operation
                        scope.launch {
                            val existingUser = db.userDao().getUserByEmail(email)
                            if (existingUser != null) {
                                // Show error if email already exists
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Email already registered.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                // Create User object and insert into database
                                val user = User(
                                    name = name,
                                    email = email,
                                    password = password, // In a real app, hash the password!
                                    nickname = nickname.takeIf { it.isNotBlank() },
                                    gender = gender.takeIf { it != "Select gender" },
                                    age = age.toIntOrNull(),
                                    height = height.toDoubleOrNull(),
                                    weight = weight.toDoubleOrNull()
                                )
                                db.userDao().insertUser(user)

                                // Switch to Main thread for UI operations (Toast, Navigation)
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(context, "Registration successful!", Toast.LENGTH_SHORT).show()
                                    onRegister() // Navigate to the next screen
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF70DB93))
                ) {
                    Image(
                        painter = painterResource(R.drawable.running),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Register", color = Color.Black, modifier = Modifier.padding(start = 10.dp))
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    )
                    Text(
                        "Or continue with",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    )
                }

                ElevatedButton(
                    onClick = { /* TODO: Google sign-in */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 50.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.googleicon),
                        contentDescription = "Google",
                        modifier = Modifier.size(20.dp)
                    )
                    Text("Google", modifier = Modifier.padding(start = 10.dp))
                }

                Spacer(Modifier.height(16.dp))
                Row {
                    Text(
                        "Already have an account?",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        " Sign in",
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable(onClick = onGoToLogin)
                    )
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(top = 40.dp, bottom = 16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = "logo",
                        modifier = Modifier.size(100.dp),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        text = "Create your Account?"
                    )
                    Text(
                        modifier = Modifier.padding(top = 10.dp),
                        text = "Create an Account to build a healthy world!",
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            item {
                Text("Full name*", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Kobe Brant") },
                    singleLine = true
                )
            }
            item {
                Text("Email address*", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("example@gmail.com") },
                    singleLine = true
                )
            }
            item {
                Text("Password*", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { passwordVisibility = !passwordVisibility }) {
                            Icon(icon, contentDescription = "toggle")
                        }
                    },
                    visualTransformation = if (passwordVisibility) VisualTransformation.None
                    else PasswordVisualTransformation()
                )
            }
            item {
                Text("Confirm Password*", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            confirmPasswordVisibility = !confirmPasswordVisibility
                        }) {
                            Icon(confirmIcon, contentDescription = "Confirm Password Visibility")
                        }
                    },
                    visualTransformation = if (confirmPasswordVisibility) VisualTransformation.None
                    else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
            }

            // Gender Dropdown
            item {
                Text("Gender", fontWeight = FontWeight.Medium)
                Box {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = true },
                        readOnly = true
                    )
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("Male", "Female", "Other").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    gender = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                Text("Nickname", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. EcoWalker") },
                    singleLine = true
                )
            }
            item {
                Text("Height (cm)", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 170") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            item {
                Text("Weight (kg)", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 65") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            item {
                Text("Age", fontWeight = FontWeight.Medium)
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it.filter { ch -> ch.isDigit() } },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. 25") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}