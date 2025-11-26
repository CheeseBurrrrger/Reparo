package com.example.reparo.ui.view

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.reparo.domain.model.Manual
import com.example.reparo.ui.navigation.Login
import com.example.reparo.ui.viewmodel.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyUploadsScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    manualViewModel: ManualViewModel
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedManual by remember { mutableStateOf<Manual?>(null) }

    val authState = authViewModel.authState.observeAsState()
    val manualsState by manualViewModel.manualsState.collectAsState()
    val updateState by manualViewModel.updateState.collectAsState()
    val deleteState by manualViewModel.deleteState.collectAsState()

    val currentUserEmail = authViewModel.getCurrentUserEmail()

    // Load manuals on screen start
    LaunchedEffect(currentUserEmail) {
        currentUserEmail?.let {
            manualViewModel.loadManualsByUser(it)
        }
    }

    // Handle auth state
    LaunchedEffect(authState.value) {
        when(authState.value) {
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }

    // Handle update state
    LaunchedEffect(updateState) {
        when(updateState) {
            is UploadState.Success -> {
                Toast.makeText(context, "Manual updated successfully!", Toast.LENGTH_SHORT).show()
                manualViewModel.resetUpdateState()
                // Reload manuals
                currentUserEmail?.let {
                    delay(500)
                    manualViewModel.loadManualsByUser(it)
                }
            }
            is UploadState.Error -> {
                Toast.makeText(
                    context,
                    "Update failed: ${(updateState as UploadState.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
                manualViewModel.resetUpdateState()
            }
            else -> Unit
        }
    }

    // Handle delete state
    LaunchedEffect(deleteState) {
        when(deleteState) {
            is UploadState.Success -> {
                Toast.makeText(context, "Manual deleted successfully!", Toast.LENGTH_SHORT).show()
                manualViewModel.resetDeleteState()
                // Reload manuals
                currentUserEmail?.let {
                    delay(500)
                    manualViewModel.loadManualsByUser(it)
                }
            }
            is UploadState.Error -> {
                Toast.makeText(
                    context,
                    "Delete failed: ${(deleteState as UploadState.Error).message}",
                    Toast.LENGTH_SHORT
                ).show()
                manualViewModel.resetDeleteState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Uploads") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        when(val state = manualsState) {
            is ManualsState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF6B2C91))
                }
            }
            is ManualsState.Success -> {
                val manuals = state.manuals

                if (manuals.isEmpty()) {
                    // Empty State
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = Color(0xFFBDBDBD)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No Uploads Yet",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF8E8E93)
                            )
                            Text(
                                text = "Your uploaded manuals will appear here",
                                fontSize = 14.sp,
                                color = Color(0xFFBDBDBD),
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8F8F8))
                            .padding(paddingValues)
                    ) {
                        item {
                            // Stats Summary
                            UploadStats(
                                totalUploads = manuals.size,
                                totalDownloads = 0 // You can add download tracking later
                            )
                        }

                        items(
                            items = manuals,
                            key = { manual -> manual.id!! }
                        ) { manual ->
                            MyUploadItem(
                                manual = manual,
                                onEditClick = {
                                    selectedManual = manual
                                    showEditDialog = true
                                },
                                onDeleteClick = {
                                    selectedManual = manual
                                    showDeleteDialog = true
                                },
                                onClick = {
                                    // Navigate to manual viewer
                                }
                            )
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
            is ManualsState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(80.dp),
                            tint = Color.Red
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Error Loading Manuals",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF8E8E93)
                        )
                        Text(
                            text = state.message,
                            fontSize = 14.sp,
                            color = Color(0xFFBDBDBD),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Button(
                            onClick = {
                                currentUserEmail?.let {
                                    manualViewModel.loadManualsByUser(it)
                                }
                            },
                            modifier = Modifier.padding(top = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6B2C91)
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && selectedManual != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red
                )
            },
            title = {
                Text(
                    text = "Delete Manual",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to delete \"${selectedManual?.unitName}\"? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedManual?.let { manual ->
                            manual.id?.let { id ->
                                manualViewModel.deleteManual(id, manual.pdfUrl)
                            }
                        }
                        showDeleteDialog = false
                        selectedManual = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        selectedManual = null
                    }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Edit Dialog
    if (showEditDialog && selectedManual != null) {
        EditManualDialog(
            manual = selectedManual!!,
            onDismiss = {
                showEditDialog = false
                selectedManual = null
            },
            onSave = { updatedUnitName, updatedCategory ->
                selectedManual?.let { manual ->
                    manual.id?.let { id ->
                        manualViewModel.updateManual(id, updatedUnitName, updatedCategory)
                    }
                }
                showEditDialog = false
                selectedManual = null
            }
        )
    }
}

@Composable
fun UploadStats(totalUploads: Int, totalDownloads: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF6B2C91))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = totalUploads.toString(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Total Uploads",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.width(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = totalDownloads.toString(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Total Downloads",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
fun MyUploadItem(
    manual: Manual,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    // Map brand to logo - gunakan drawable yang ada
    val brandLogo = when(manual.carBrand.lowercase()) {
        "bmw" -> com.example.reparo.R.drawable.bmw_logo
        "toyota" -> com.example.reparo.R.drawable.toyota_logo
        else -> com.example.reparo.R.drawable.bmw_logo // default
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = brandLogo),
                contentDescription = manual.carBrand,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF2F2F7))
                    .padding(10.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = manual.unitName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Text(
                    text = "${manual.carBrand} • ${manual.category}",
                    fontSize = 14.sp,
                    color = Color(0xFF3A3A3C),
                    modifier = Modifier.padding(top = 2.dp)
                )

                Text(
                    text = manual.coreSystem,
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = Color(0xFF8E8E93)
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Edit")
                            }
                        },
                        onClick = {
                            showMenu = false
                            onEditClick()
                        }
                    )

                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    modifier = Modifier.size(20.dp),
                                    tint = Color.Red
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Delete", color = Color.Red)
                            }
                        },
                        onClick = {
                            showMenu = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun EditManualDialog(
    manual: Manual,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var unitName by remember { mutableStateOf(manual.unitName) }
    var category by remember { mutableStateOf(manual.category) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Manual",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = unitName,
                    onValueChange = { unitName = it },
                    label = { Text("Unit Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(unitName, category) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6B2C91)
                ),
                enabled = unitName.isNotBlank() && category.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp)
    )
}