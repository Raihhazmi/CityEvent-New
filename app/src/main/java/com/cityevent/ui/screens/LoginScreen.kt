package com.cityevent.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cityevent.R
import com.cityevent.ui.auth.AuthViewModel

// --- WARNA KHUSUS SESUAI DESAIN ---
private val BrandBluePurple = Color(0xFF5F6FFF) // Warna tombol Login
private val TextDark = Color(0xFF1D1617)
private val TextGray = Color(0xFF7B6F72)
private val InputBg = Color(0xFFF7F8F8) // Abu-abu sangat muda untuk background input
private val BorderColor = Color(0xFFE8E8E8) // Warna garis pinggir input

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: () -> Unit
) {
    val loginState by viewModel.isLoggedIn.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var isLoginMode by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // Navigasi jika login sukses
    LaunchedEffect(loginState) {
        if (loginState == true) {
            onLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // --- 1. HEADER IMAGE DENGAN GRADASI ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp) // Tinggi gambar header
        ) {
            // FIX ERROR DISINI: Menghapus try-catch
            // Ganti R.drawable.ic_launcher_background dengan R.drawable.login_bg jika gambarnya sudah ada
            val imageResId = R.drawable.login_bg // <-- Ganti ini jadi R.drawable.login_bg

            Image(
                painter = painterResource(id = imageResId),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Overlay Gradasi: Transparan di atas -> Putih di bawah
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.4f),
                                Color.White
                            ),
                            startY = 300f
                        )
                    )
            )

            // Logo & Slogan di tengah gambar
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ikon Logo & Teks
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = Color.Blue,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CityEvent",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Text(
                    text = "Discover your city's pulse.",
                    fontSize = 16.sp,
                    color = Color.Black.copy(alpha = 0.9f)
                )
            }
        }

        // --- 2. FORM SECTION (SCROLLABLE) ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spacer transparan untuk mendorong form ke bawah gambar header
            Spacer(modifier = Modifier.height(280.dp))

            // Judul Halaman (Log In / Sign Up)
            Text(
                text = if (isLoginMode) "Log In" else "Sign Up",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // -- Input Nama (Khusus Register) --
            if (!isLoginMode) {
                CustomInputField(
                    label = "Full Name",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Enter your full name",
                    icon = Icons.Default.AccountCircle
                )
                Spacer(modifier = Modifier.height(20.dp))
            }

            // -- Input Email --
            CustomInputField(
                label = "Email Address",
                value = email,
                onValueChange = { email = it },
                placeholder = "john@example.com",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(20.dp))

            // -- Input Password --
            Text(
                text = "Password",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Enter your password", color = TextGray) },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(InputBg, CircleShape),
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBluePurple,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = InputBg,
                    unfocusedContainerColor = InputBg
                ),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = null, tint = TextGray)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true
            )

            // Forgot Password (Kanan)
            if (isLoginMode) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = { /* TODO: Reset Password */ }) {
                        Text(
                            text = "Forgot Password?",
                            color = TextGray,
                            fontSize = 12.sp,
                            style = LocalTextStyle.current.copy(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Error Message
            if (errorMessage != null) {
                Text(text = errorMessage!!, color = Color.Red, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(10.dp))

            // -- TOMBOL LOGIN UTAMA --
            Button(
                onClick = {
                    if (isLoginMode) viewModel.login(email, password)
                    else viewModel.register(email, password, name)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBluePurple),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (isLoginMode) "Log In" else "Sign Up",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // -- Text Register Link --
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isLoginMode) "Don't have an account? " else "Already have an account? ",
                    color = TextDark,
                    fontSize = 14.sp
                )
                Text(
                    text = if (isLoginMode) "Register" else "Log In",
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        isLoginMode = !isLoginMode
                        viewModel.checkUserSession()
                    }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))

            // -- Divider "Or continue with" --
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
                Text(
                    text = "Or continue with",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = TextGray,
                    fontSize = 12.sp
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // -- Social Icons Row --
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialLoginButton(text = "G")
                SocialLoginButton(text = "A")
                SocialLoginButton(icon = Icons.Default.AccountCircle)
            }

            Spacer(modifier = Modifier.height(30.dp))

            // -- Tombol Guest (Outline) --
            OutlinedButton(
                onClick = { onLoginSuccess() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor)
            ) {
                Text(
                    text = "Continue as Guest",
                    color = TextDark,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// --- KOMPONEN TAMBAHAN ---

@Composable
fun CustomInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextGray) },
            modifier = Modifier
                .fillMaxWidth()
                .background(InputBg, CircleShape),
            shape = CircleShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandBluePurple,
                unfocusedBorderColor = BorderColor,
                focusedContainerColor = InputBg,
                unfocusedContainerColor = InputBg
            ),
            trailingIcon = {
                Icon(imageVector = icon, contentDescription = null, tint = TextGray)
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}

@Composable
fun SocialLoginButton(text: String? = null, icon: ImageVector? = null) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .border(1.dp, BorderColor, CircleShape)
            .clip(CircleShape)
            .clickable { /* TODO: Social Login */ }
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = TextDark)
        } else if (text != null) {
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark)
        }
    }
}