package com.example.reparo.ui.view

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.runtime.Composable

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Visibility
//import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.reparo.ui.navigation.Explore
import com.example.reparo.ui.navigation.Login
import com.example.reparo.ui.viewmodel.AuthState
import com.example.reparo.ui.viewmodel.AuthViewModel

@Composable
fun SignUpScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val authState = authViewModel.authState.observeAsState()
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isLoading = authState.value is AuthState.Loading


    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Authenticated -> navController.navigate(Explore)
            is AuthState.Error -> Toast.makeText(context,
                (authState.value as AuthState.Error).message, Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(71.dp))
        Text(
            text = "REPARO",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            letterSpacing = 4.sp
        )

        Text(
            text = "Pro Tools DIY Soul",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(60.dp))

        // Email Field
        Text(
            text = "Email",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        CustomTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = "Email here",
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Username",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        CustomTextField(
            value = username,
            onValueChange = { username = it },
            placeholder = "Username here",
            imeAction = ImeAction.Next
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Password",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        CustomPasswordField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Password here",
            passwordVisible = passwordVisible,
            onVisibilityToggle = { passwordVisible = !passwordVisible },
            onDone = { keyboardController?.hide() }
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Confirm Password",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        CustomPasswordField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Password here",
            passwordVisible = confirmPasswordVisible,
            onVisibilityToggle = { confirmPasswordVisible = !confirmPasswordVisible },
            onDone = { keyboardController?.hide() },
        )
        Spacer(modifier = Modifier.height(40.dp))
        val buttonWidth by animateDpAsState(
            targetValue = if (isLoading) 56.dp else 350.dp,
            label = "button_width_anim"
        )

        val buttonCorner by animateDpAsState(
            targetValue = if (isLoading) 28.dp else 28.dp,
            label = "button_corner_anim"
        )

        Button(
            onClick = {
                authViewModel.signup(email, password,username)
            },
            modifier = Modifier
                .width(buttonWidth)
                .height(56.dp)
                .align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(buttonCorner),
            contentPadding = PaddingValues(0.dp),
            enabled = !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6200EE),
                disabledContainerColor = Color(0xFF6200EE)
            )
        ) {
            AnimatedContent(
                targetState = isLoading,
                label = "button_content"
            ) { loading ->
                if (loading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            strokeWidth = 4.dp,
                            color = Color.White
                        )
                    }
                } else {
                    Text(
                        text = "Sign Up",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Already have an account? ",
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier
                    .offset(y=10.dp)
            )
            TextButton(
                onClick = { navController.navigate(Login)}
//                    onSignInClick
                ,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .offset(y=-7.dp)
            ) {
                Text(
                    text = "Sign In",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}
