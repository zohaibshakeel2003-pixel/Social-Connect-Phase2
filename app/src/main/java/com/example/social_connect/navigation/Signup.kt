package com.example.social_connect.navigation

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.social_connect.navigation.Screen
import com.example.social_connect.auth.AuthViewModel
import com.example.social_connect.ui.theme.components.PrimaryButton
import com.example.social_connect.ui.theme.components.SocialTextField

@Composable
fun SignUpScreen(navController: NavController, viewModel: AuthViewModel) {
    val context = LocalContext.current

    // ViewModel se loading state observe karein
    val isLoading by viewModel.isLoading.collectAsState()

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            // Background Glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.12f), Color.Transparent),
                        radius = 900f
                    ),
                    center = androidx.compose.ui.geometry.Offset(x = size.width - 200f, y = 200f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(30.dp))

                Text(
                    text = "Create\nAccount.",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black, lineHeight = 52.sp, letterSpacing = (-1).sp)
                )

                Text(
                    text = "Sign up to start sharing your journey with the world.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 12.dp, bottom = 28.dp)
                )

                SocialTextField(value = fullName, onValueChange = { fullName = it; nameError = null }, hint = "Full Name", leadingIcon = Icons.Default.Person, errorText = nameError)
                SocialTextField(value = email, onValueChange = { email = it; emailError = null }, hint = "Email Address", leadingIcon = Icons.Default.Email, errorText = emailError)
                SocialTextField(value = password, onValueChange = { password = it; passwordError = null }, hint = "Password", leadingIcon = Icons.Default.Lock, isPassword = true, errorText = passwordError)
                SocialTextField(value = confirmPassword, onValueChange = { confirmPassword = it; confirmPasswordError = null }, hint = "Confirm Password", leadingIcon = Icons.Default.Lock, isPassword = true, errorText = confirmPasswordError)

                Spacer(modifier = Modifier.height(24.dp))

                // Agar load ho raha hai to progress bar dikhayein, nahi to button
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    PrimaryButton(
                        text = "Create Account",
                        onClick = {
                            // Validations
                            if (fullName.isEmpty()) nameError = "Name is required"
                            if (email.isEmpty()) emailError = "Email is required"
                            if (password.isEmpty()) passwordError = "Password is required"
                            if (password != confirmPassword) confirmPasswordError = "Passwords do not match"

                            if (nameError == null && emailError == null && passwordError == null && confirmPasswordError == null) {
                                // FIREBASE CALL
                                // FIREBASE CALL (SignUpScreen ke andar Button ke onClick mein)
                                viewModel.signUpWithEmail(
                                    email = email.trim(),
                                    javaScriptPassword = password,
                                    onSuccess = {
                                        Toast.makeText(context, "Account Created Successfully! Please Sign In.", Toast.LENGTH_LONG).show()

                                        // HOME par jaane ke bajaye wapas LOGIN screen par le kar jayein
                                        navController.navigate(Screen.Login.route) {
                                            // Poore backstack ko clear kar dein taake user back daba kar dubara signup form pe na jaa sake
                                            popUpTo(Screen.SignUp.route) { inclusive = true }
                                        }
                                    },
                                    onError = { errorMsg ->
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Already have an account? ", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(
                        "Sign In",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}