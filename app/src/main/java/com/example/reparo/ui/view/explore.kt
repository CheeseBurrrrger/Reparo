package com.example.reparo.ui.view

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.reparo.domain.model.Manual
import com.example.reparo.ui.viewmodel.ManualViewModel
import com.example.reparo.ui.viewmodel.ManualsState
import com.example.reparo.ui.viewmodel.UploadState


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
    authViewModel: AuthViewModel,
    manualViewModel: ManualViewModel = hiltViewModel()


) {
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val bottomBarVisible = remember { mutableStateOf(true) }
    var showUploadDialog by remember { mutableStateOf(false) }
    val authState = authViewModel.authState.observeAsState()
    val supabaseUser by authViewModel.currentSupabaseUser.collectAsState()
    val uploadState by manualViewModel.uploadState.collectAsState()
    val manualsState by manualViewModel.manualsState.collectAsState()
    val context = LocalContext.current
    val displayName = when {
        !supabaseUser?.username.isNullOrBlank() -> supabaseUser!!.username!!
        supabaseUser?.email != null -> supabaseUser!!.email.split("@").first()
        else -> "User"
    }
    LaunchedEffect(uploadState) {
        Log.d("ExploreScreen", "Upload state changed: $uploadState")
        when (uploadState) {
            is UploadState.Success -> {
                Toast.makeText(
                    context,
                    "Manual uploaded successfully!",
                    Toast.LENGTH_SHORT
                ).show()
                showUploadDialog = false
                manualViewModel.resetUploadState()
            }
            is UploadState.Error -> {
                val errorMsg = (uploadState as UploadState.Error).message
                Log.e("ExploreScreen", "Upload error: $errorMsg")
                Toast.makeText(
                    context,
                    (uploadState as UploadState.Error).message,
                    Toast.LENGTH_LONG
                ).show()
                manualViewModel.resetUploadState()
                manualViewModel.loadManuals()

            }
            is UploadState.Loading -> {
                Log.d("ExploreScreen", "Upload in progress...")
            }
            else -> {
                Log.d("ExploreScreen", "Upload state: Idle")
            }
        }
    }
    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }
    LaunchedEffect(Unit) {
        authViewModel.whoIam()
        manualViewModel.loadManuals()
    }
    val manuals = when (manualsState) {
        is ManualsState.Success -> (manualsState as ManualsState.Success).manuals
        else -> emptyList()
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
                    displayName,
                    onSearchChange = { searchQuery = it }
                )
            }

            item(key = "spacer1") { Spacer(modifier = Modifier.height(24.dp)) }

            when (manualsState) {
                is ManualsState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF6B2C91))
                        }
                    }
                }
                is ManualsState.Error -> {
                    item {
                        Text(
                            text = "Error: ${(manualsState as ManualsState.Error).message}",
                            color = Color.Red,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is ManualsState.Success -> {
                    if (manuals.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No manuals uploaded yet",
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        item(key = "new_uploads_header") {
                            SectionHeader(title = "New Uploads", onExploreClick = { })
                        }

                        items(
                            items = manuals.take(5), // Show only first 5
                            key = { manual -> "new_${manual.id}" }
                        ) { manual ->
                            ManualListItem(
                                manual = manual,
                                onClick = {
                                    manualViewModel.loadManualById(manual.id!!)
                                    navController.navigate(ManualViewer(manualId = manual.id!!))
                                }
                            )
                        }
                    }
                }
                else -> {}
            }
            item(key = "spacer4") { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
    UploadDialog(
        isOpen = showUploadDialog,
        onDismiss = {
            Log.d("ExploreScreen", "Upload dialog dismissed")
            if (uploadState !is UploadState.Loading) {
                showUploadDialog = false
            }
        },
        onUpload = { brand, coreSystem, unitName, category, selectedFileUri ->
            Log.d("ExploreScreen", "onUpload callback triggered")
            Log.d("ExploreScreen", "FileUri: $selectedFileUri")
            if (selectedFileUri != null) {
                val fileName = getFileNameFromUri(context, selectedFileUri)
                Log.d("ExploreScreen", "Extracted fileName: $fileName")
                manualViewModel.uploadManual(
                    uri = selectedFileUri,
                    fileName = fileName,
                    carBrand = brand,
                    coreSystem = coreSystem,
                    unitName = unitName,
                    category = category,
                    context = context
                )
            } else Log.e("ExploreScreen", "FileUri is null!")

        },
        isUploading = uploadState is UploadState.Loading
    )
}
private fun getFileNameFromUri(context: Context, uri: Uri): String {
    var fileName = "manual.pdf"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                fileName = cursor.getString(nameIndex)
            }
        }
    }
    return fileName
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
    name:String?,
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
                text = "Welcome Back, ${name}",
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
@Composable
fun ManualListItem(
    manual: Manual,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFfFAFA))
            .border(
                width = 0.1.dp,
                color = Color(0x1F000000),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Brand logo placeholder
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFFF2F2F7)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = manual.carBrand.first().toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6B2C91)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = manual.carBrand,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111111)
            )

            Text(
                text = manual.unitName,
                fontSize = 15.sp,
                color = Color(0xFF3A3A3C),
                modifier = Modifier.padding(top = 2.dp)
            )

            Text(
                text = manual.coreSystem,
                fontSize = 13.sp,
                color = Color(0xFF8E8E93),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}