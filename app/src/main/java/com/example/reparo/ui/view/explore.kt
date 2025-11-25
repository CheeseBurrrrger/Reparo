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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.reparo.ui.navigation.BottomNavigationBar
import com.example.reparo.ui.navigation.Login
import com.example.reparo.ui.navigation.ManualViewer
import com.example.reparo.ui.view.UploadDialog
import com.example.reparo.ui.viewmodel.AuthState
import com.example.reparo.ui.viewmodel.AuthViewModel


data class CarItem(
    val brandLogo: Int,
    val brandName: String,
    val model: String,
    val system: String
)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ExploreScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val bottomBarVisible = remember { mutableStateOf(true) }
    var showUploadDialog by remember { mutableStateOf(false) }
    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }
    val newUploads = remember {
        listOf(
            CarItem(
                brandLogo = com.example.reparo.R.drawable.toyota_logo,
                brandName = "Toyota",
                model = "Hilux GUN156",
                system = "ABS, SRS, Restraint System"
            ),
            CarItem(
                brandLogo = com.example.reparo.R.drawable.bmw_logo,
                brandName = "BMW",
                model = "G20 M340i",
                system = "Drivetrain System"
            ),
            CarItem(
                brandLogo = com.example.reparo.R.drawable.mazda_logo,
                brandName = "MAZDA",
                model = "CX-60",
                system = "Engine Control System"
            )
        )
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
        Modifier.background(Color(0xFFFEF5F5)),
        bottomBar = {
            AnimatedVisibility(
                visible = bottomBarVisible.value,
                enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
            ) {
                BottomNavigationBar(
                    navController,
                    onUploadClick = { showUploadDialog = true }
                )
            }
        }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            item(key = "header") {
                HeaderSection(
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it }
                )
            }

            item(key = "spacer1") { Spacer(modifier = Modifier.height(24.dp)) }

            item(key = "new_uploads_header") {
                SectionHeader(title = "New Uploads", onExploreClick = { })
            }

            items(
                items = newUploads,
                key = { car -> "new_${car.brandName}_${car.model}" }
            ) { car ->
                CarListItem(car,navController)
            }

            item(key = "spacer2") { Spacer(modifier = Modifier.height(24.dp)) }

            item(key = "find_manual_header") {
                SectionHeader(title = "Find Manual", onExploreClick = { })
            }

            items(
                items = newUploads,
                key = { car -> "manual_${car.brandName}_${car.model}" }
            ) { car ->
                CarListItem(car,navController)
            }

            item(key = "spacer3") { Spacer(modifier = Modifier.height(24.dp)) }

            item(key = "recently_header") {
                SectionHeader(title = "Recently Opened", onExploreClick = { })
            }

            items(
                items = newUploads,
                key = { car -> "recent_${car.brandName}_${car.model}" }
            ) { car ->
                CarListItem(car,navController)
            }

            item(key = "spacer4") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
    UploadDialog(
        isOpen = showUploadDialog,
        onDismiss = { showUploadDialog = false },
        onUpload = { brand, coreSystem, unitName, category, selectedFileUri ->
            // Handle upload logic here
            // You can add API call or data save logic
        }
    )
}

@Composable
fun SectionHeader(
    title: String,
    onExploreClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Explore More >",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.clickable { onExploreClick() }
        )
    }
}


@Composable
private fun HeaderSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        Image(
            painter = painterResource(id = com.example.reparo.R.drawable.car_header),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Welcome Back, Akhtar",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "Search make, model, or category",
                        color = Color.Gray
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
        }
    }
}

@Composable
fun CarListItem(
    car: CarItem,
    navController: NavController) {
    val itemModifier = remember {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFfFAFA))
            .border(
                width = 0.1.dp,
                color = Color(0x1F000000),
                shape = RoundedCornerShape(18.dp)
            )
    }
    Row(
        modifier = itemModifier
            .clickable {
                navController.navigate(ManualViewer)
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = car.brandLogo),
            contentDescription = car.brandName,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFFF2F2F7))
                .padding(10.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = car.brandName,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111111)
            )

            Text(
                text = car.model,
                fontSize = 15.sp,
                color = Color(0xFF3A3A3C),
                modifier = Modifier.padding(top = 2.dp)
            )

            Text(
                text = car.system,
                fontSize = 13.sp,
                color = Color(0xFF8E8E93),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
