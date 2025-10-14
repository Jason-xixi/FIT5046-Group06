package com.example.fit5046assignment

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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ForgetPassword(
    modifier: Modifier = Modifier,
    onSendCode: () -> Unit,
    onGoToLogin: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }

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
            Text(fontSize = 30.sp, fontWeight = FontWeight.Bold, text = "Forget your password?")
            Text(
                modifier = Modifier.padding(10.dp),
                textAlign = TextAlign.Center,
                fontSize = 15.sp,
                text = "Enter your email and we'll send a 5-digit verification code instantly.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                "Email address*",
                modifier = Modifier.align(Alignment.Start).padding(start = 20.dp, bottom = 5.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("example@gmail.com") },
                singleLine = true
            )


//                keyboardOptions = KeyboardOptions(
//                    keyboardType = KeyboardType.Password
//                ),

            ElevatedButton(
                onClick = {
                    if (email.isBlank()) {
                        Toast.makeText(context, "Email cannot be empty.", Toast.LENGTH_SHORT).show()
                        return@ElevatedButton
                    }
                    auth.sendPasswordResetEmail(email.trim())
                        .addOnSuccessListener {
                            Toast.makeText(context, "Reset email sent.", Toast.LENGTH_SHORT).show()
                            onSendCode()
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, e.localizedMessage ?: "Failed to send email.", Toast.LENGTH_SHORT).show()
                        }
                }, modifier = Modifier.fillMaxWidth().padding(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF70DB93),
                )
            )
            {
                Image(painter = painterResource(R.drawable.running),
                    modifier = Modifier.size(20.dp),
                    contentDescription = "running")
                Text(text = "Send Code", color = Color(0xFF000000),
                    modifier = Modifier.padding(start = 10.dp))
            }

            Spacer(modifier = Modifier.height(315.dp))

            Row (modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.Center)
            {
                Text(
                    modifier = Modifier.padding(end = 10.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 15.sp,
                    text = "Already have an account?",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    modifier = Modifier.clickable(onClick = onGoToLogin),
                    text = "Sign in",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
