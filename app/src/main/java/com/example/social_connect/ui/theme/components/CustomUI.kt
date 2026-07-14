package com.example.social_connect.ui.theme.components

import android.graphics.drawable.Icon
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.social_connect.ui.theme.SocialConnectTheme

// Baaqi imports same rahein gy

import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import java.nio.file.Files.size

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    errorText: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var isFocused by remember { mutableStateOf(false) }

    // Logo se match karta hua custom Gradient Blend (Pink -> Purple -> Indigo)
    val activeGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFEC4899), // Neon Pink
            Color(0xFF8B5CF6), // Purple
            Color(0xFF3B82F6)  // Electric Indigo
        )
    )

    // Smooth transition states borders aur colors ke liye
    val animatedBorderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 1.dp,
        animationSpec = tween(durationMillis = 200)
    )

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    isFocused = focusState.isFocused
                }
                // Agar field selected hai, to custom gradient border overlay lagao
                .then(
                    if (isFocused && errorText == null) {
                        Modifier.border(
                            width = animatedBorderWidth,
                            brush = activeGradient,
                            shape = RoundedCornerShape(20.dp)
                        )
                    } else Modifier
                ),
            placeholder = {
                Text(hint, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            },
            leadingIcon = {
                Icon(
                    leadingIcon,
                    contentDescription = null,
                    tint = if (isFocused && errorText == null) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            },
            trailingIcon = if (isPassword) {
                {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(image, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
                    }
                }
            } else null,
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            // Default border textfield se clear kar rahe hain taake hamara custom gradient sahi se dikhe
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None
        )
        if (errorText != null) {
            Text(
                text = errorText,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Text field ke borders wala exact premium logo gradient blend
    val fieldGradientBrush = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFEC4899), // Neon Pink
            Color(0xFF8B5CF6), // Purple
            Color(0xFF3B82F6)  // Electric Indigo
        )
    )

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = Color(0xFF8B5CF6).copy(alpha = 0.4f),
                spotColor = Color(0xFFEC4899).copy(alpha = 0.4f)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fieldGradientBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black, // Text ko thoda aur bold kiya taake gradient pe uthay
                    letterSpacing = 0.5.sp
                )
            )
        }
    }
}


@Composable
fun AppLogo(modifier: Modifier = Modifier, sizeDp: Float = 100f) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = Color(0xFF818CF8) // Soft Indigo

    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val width = size.width
        val height = size.height

        // Left Node Circle (User 1)
        drawCircle(
            brush = Brush.linearGradient(listOf(primaryColor, secondaryColor)),
            radius = width * 0.25f,
            center = androidx.compose.ui.geometry.Offset(x = width * 0.35f, y = height * 0.5f)
        )

        // Right Node Circle (User 2)
        drawCircle(
            brush = Brush.linearGradient(listOf(secondaryColor, Color(0xFF6366F1))),
            radius = width * 0.25f,
            center = androidx.compose.ui.geometry.Offset(x = width * 0.65f, y = height * 0.5f)
        )

        // Connecting Bridge / Link Ring
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(primaryColor, Color(0xFF6366F1))),
            topLeft = androidx.compose.ui.geometry.Offset(x = width * 0.25f, y = height * 0.45f),
            size = androidx.compose.ui.geometry.Size(width * 0.5f, height * 0.1f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
        )
    }
}