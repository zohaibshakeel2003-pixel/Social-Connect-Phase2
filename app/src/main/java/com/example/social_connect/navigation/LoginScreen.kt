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
import com.example.social_connect.models.ProfileViewModel
import com.example.social_connect.ui.theme.components.PrimaryButton
import com.example.social_connect.ui.theme.components.SocialTextField

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel,profileViewModel: ProfileViewModel) {
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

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
                        radius = 800f
                    ),
                    center = androidx.compose.ui.geometry.Offset(x = 200f, y = 200f)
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
                Text(
                    text = "Welcome\nBack.",
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black, lineHeight = 52.sp, letterSpacing = (-1).sp)
                )

                Text(
                    text = "Sign in to continue to Social Connect",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 12.dp, bottom = 36.dp)
                )

                SocialTextField(value = email, onValueChange = { email = it; emailError = null }, hint = "Email Address", leadingIcon = Icons.Default.Email, errorText = emailError)
                SocialTextField(value = password, onValueChange = { password = it; passwordError = null }, hint = "Password", leadingIcon = Icons.Default.Lock, isPassword = true, errorText = passwordError)

                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(text = "Forgot Password?", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    // LoginScreen.kt ke andar PrimaryButton ke onClick mein:

                    PrimaryButton(
                        text = "Sign In",
                        onClick = {
                            if (email.isEmpty()) emailError = "Email required"
                            if (password.isEmpty()) passwordError = "Password required"

                            if (emailError == null && passwordError == null) {
                                viewModel.loginWithEmail(
                                    email = email.trim(),
                                    javaScriptPassword = password,
                                    onSuccess = {
                                        // Direct Home jaane ke bajaye pehle Profile Status Check karein
                                        // Yahan hum ProfileViewModel ka instance use karenge
                                        profileViewModel.checkUserProfileExists { exists ->
                                            if (exists) {
                                                Toast.makeText(context, "Welcome Back!", Toast.LENGTH_SHORT).show()
                                                navController.navigate(Screen.Home.route) {
                                                    popUpTo(Screen.Login.route) { inclusive = true }
                                                }
                                            } else {
                                                Toast.makeText(context, "Please complete your profile setup", Toast.LENGTH_SHORT).show()
                                                navController.navigate(Screen.SetupProfile.route) {
                                                    popUpTo(Screen.Login.route) { inclusive = true }
                                                }
                                            }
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

                Spacer(modifier = Modifier.height(40.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("New to the platform? ", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(
                        "Create Account",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable { navController.navigate(Screen.SignUp.route) }
                    )
                }
            }
        }
    }
}