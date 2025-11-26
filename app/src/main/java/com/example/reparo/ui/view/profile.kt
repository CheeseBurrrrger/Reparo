package com.example.reparo.ui.view

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.reparo.ui.navigation.BottomNavigationBar
import com.example.reparo.ui.navigation.Login
import com.example.reparo.ui.navigation.MyManual
import com.example.reparo.ui.view.UploadDialog
import com.example.reparo.ui.viewmodel.AuthState
import com.example.reparo.ui.viewmodel.AuthViewModel


data class UserStats(
    val uploads: Int,
    val downloads: Int,
    val contributions: Int
)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel) {
    val listState = rememberLazyListState()
    val bottomBarVisible = remember { mutableStateOf(true) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val supabaseUser by authViewModel.currentSupabaseUser.collectAsState()
    LaunchedEffect(Unit) {
        authViewModel.whoIam()
    }
    val userName = supabaseUser?.username?.takeIf { it.isNotBlank() } ?: "Not set"
    val userEmail = supabaseUser?.email ?: "No email"
    val userStats = UserStats(
        uploads = supabaseUser?.upload?.toInt() ?: 0,
        downloads = supabaseUser?.download?.toInt() ?: 0,
        contributions = (supabaseUser?.upload?.toInt() ?: 0) + (supabaseUser?.download?.toInt() ?: 0) * 2
    )
    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }
    LaunchedEffect(listState) {
        var previousIndex = 0
        var previousScrollOffset = 0

        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            val isScrollingDown = index > previousIndex ||
                    (index == previousIndex && offset > previousScrollOffset + 50)
            val isScrollingUp = index < previousIndex ||
                    (index == previousIndex && offset < previousScrollOffset - 20)

            when {
                isScrollingDown -> bottomBarVisible.value = false
                isScrollingUp -> bottomBarVisible.value = true
            }

            previousIndex = index
            previousScrollOffset = offset
        }
    }

    Scaffold(
        Modifier.background(Color(0xFFF8F8F8)),
        bottomBar = {
            AnimatedVisibility(
                visible = bottomBarVisible.value,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                BottomNavigationBar(
                    navController = navController,
                    onUploadClick = { showUploadDialog = true }
                )
            }
        }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F8F8))
        ) {
            // Header with Profile Info
            item(key = "profile_header") {
                ProfileHeader(
                    userName = userName,
                    userEmail = userEmail
                )
            }

            // Stats Section
            item(key = "stats") {
                StatsSection(userStats = userStats)
            }

            item(key = "spacer_after_stats") {
                Spacer(modifier = Modifier.height(24.dp))
            }
            // Account Section
            item(key = "account_title") {
                SectionTitle(title = "Account")
            }

            item(key = "edit_profile") {
                ProfileMenuItem(
                    icon = Icons.Default.Person,
                    title = "Edit Profile",
                    subtitle = "Update your personal information",
                    onClick = { /* Navigate to edit profile */ }
                )
            }

            item(key = "change_password") {
                ProfileMenuItem(
                    icon = Icons.Default.Lock,
                    title = "Change Password",
                    subtitle = "Update your password",
                    onClick = { /* Navigate to change password */ }
                )
            }

            // Content Section
            item(key = "content_title") {
                SectionTitle(title = "My Content")
            }

            item(key = "my_uploads") {
                ProfileMenuItem(
                    icon = Icons.Default.UploadFile,
                    title = "My Uploads",
                    subtitle = "${userStats.uploads} diagrams uploaded",
                    onClick = { navController.navigate(MyManual) }
                )
            }

            item(key = "saved_manuals") {
                ProfileMenuItem(
                    icon = Icons.Default.BookmarkBorder,
                    title = "Saved Manuals",
                    subtitle = "Your bookmarked manuals",
                    onClick = { /* Navigate to saved manuals */ }
                )
            }

            item(key = "history") {
                ProfileMenuItem(
                    icon = Icons.Default.History,
                    title = "History",
                    subtitle = "Recently viewed manuals",
                    onClick = { /* Navigate to history */ }
                )
            }

            // App Settings
            item(key = "settings_title") {
                SectionTitle(title = "Settings")
            }

            item(key = "notifications") {
                ProfileMenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    subtitle = "Manage notification preferences",
                    onClick = { /* Navigate to notifications settings */ }
                )
            }

            item(key = "language") {
                ProfileMenuItem(
                    icon = Icons.Default.Language,
                    title = "Language",
                    subtitle = "English",
                    onClick = { /* Navigate to language settings */ }
                )
            }

            item(key = "about") {
                ProfileMenuItem(
                    icon = Icons.Default.Info,
                    title = "About",
                    subtitle = "App version & information",
                    onClick = { /* Navigate to about */ }
                )
            }

            // Logout
            item(key = "logout") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6B2C91)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }

    // Upload Dialog
    UploadDialog(
        isOpen = showUploadDialog,
        onDismiss = { showUploadDialog = false },
        onUpload = { brand, coreSystem, unitName, category, selectedFileUri ->
            // Handle upload logic
        }
    )

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Logout",
                    tint = Color(0xFF6B2C91)
                )
            },
            title = {
                Text(
                    text = "Logout",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to logout?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.signout()
                        // Handle logout logic here
                        // navController.navigate(Login) { ... }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color(0xFF6B2C91)
                    )
                ) {
                    Text("Logout", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

@Composable
fun ProfileHeader(
    userName: String,
    userEmail: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Profile Picture
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF6B2C91)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.first().uppercase(),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = userName,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = userEmail,
            fontSize = 14.sp,
            color = Color(0xFF8E8E93),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun StatsSection(userStats: UserStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem(
            count = userStats.uploads,
            label = "Uploads"
        )

        VerticalDivider(
            modifier = Modifier
                .height(50.dp)
                .width(1.dp),
            color = Color(0xFFE0E0E0)
        )

        StatItem(
            count = userStats.downloads,
            label = "Downloads"
        )

        VerticalDivider(
            modifier = Modifier
                .height(50.dp)
                .width(1.dp),
            color = Color(0xFFE0E0E0)
        )

        StatItem(
            count = userStats.contributions,
            label = "Points"
        )
    }
}

@Composable
fun StatItem(count: Int, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6B2C91)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color(0xFF8E8E93),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF8E8E93),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            modifier = Modifier
                .size(24.dp),
            tint = Color(0xFF6B2C91)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            if (subtitle != null) {
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Go",
            tint = Color(0xFFBDBDBD),
            modifier = Modifier.size(20.dp)
        )
    }

    HorizontalDivider(
        modifier = Modifier.padding(start = 60.dp),
        color = Color(0xFFF0F0F0),
        thickness = 1.dp
    )
}
