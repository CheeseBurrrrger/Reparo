package com.example.reparo.ui.view

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.reparo.ui.navigation.Login
import com.example.reparo.ui.viewmodel.AuthState
import com.example.reparo.ui.viewmodel.AuthViewModel
import com.example.reparo.ui.viewmodel.ManualViewModel

data class ManualDetail(
    val id: String,
    val title: String,
    val brand: String,
    val model: String,
    val category: String,
    val coreSystem: String,
    val uploadedBy: String,
    val uploadDate: String,
    val fileSize: String,
    val downloads: Int,
    val pdfUrl: String,
    val isSaved: Boolean = false
)

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ManualViewerScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    manualViewModel: ManualViewModel = hiltViewModel(),
    manualId: Long?
) {
    val context = LocalContext.current
    var isSaved by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }
    var isDownloading by remember { mutableStateOf(false) }
    val selectedManual by manualViewModel.selectedManual.collectAsState()

    val finalManual = selectedManual?.let { m ->
        ManualDetail(
            id = m.id.toString(),
            title = m.unitName,
            brand = m.carBrand,
            model = m.unitName,
            category = m.category,
            coreSystem = m.coreSystem,
            uploadedBy = m.uploadedBy,
            uploadDate = m.createdAt ?: "Unknown",
            fileSize = "N/A",
            downloads = 0,
            pdfUrl = m.pdfUrl,
            isSaved = false
        )
    } ?: ManualDetail(
        id = manualId.toString(),
        title = "Engine Mechanical",
        brand = "BMW",
        model = "G20 M340i",
        category = "Repair Manual",
        coreSystem = "Powertrain / Engine",
        uploadedBy = "dorotssxky",
        uploadDate = "Nov 20, 2024",
        fileSize = "12.5 MB",
        downloads = 1234,
        pdfUrl = "sample_url",
        isSaved = false
    )
    isSaved = finalManual.isSaved
    val authState = authViewModel.authState.observeAsState()
    LaunchedEffect(manualId) {
        manualId?.let {
            manualViewModel.loadManualById(it)
        }
    }
    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            ManualViewerTopBar(
                onBackClick = { navController.popBackStack() },
                onSaveClick = { isSaved = !isSaved },
                isSaved = isSaved
            )
        },
        bottomBar = {
            ManualViewerBottomBar(
                onDownloadClick = { showDownloadDialog = true },
                onOpenPdfClick = {
                    openPdf(context, finalManual.pdfUrl)
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F8F8))
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Manual Header
            ManualHeader(manual = finalManual)

            Spacer(modifier = Modifier.height(16.dp))

            // Manual Info Card
            ManualInfoCard(manual = finalManual)

            Spacer(modifier = Modifier.height(16.dp))

            // PDF Preview/Placeholder
            PDFPreviewCard(manual = finalManual)

            Spacer(modifier = Modifier.height(16.dp))

            // About Section
            AboutSection(manual = finalManual)

            Spacer(modifier = Modifier.height(100.dp))
        }
    }

    // Download Confirmation Dialog
    if (showDownloadDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Download",
                    tint = Color(0xFF6B2C91)
                )
            },
            title = {
                Text(
                    text = "Download Manual",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("${finalManual.title}")
                    Text(
                        "File size: ${finalManual.fileSize}",
                        fontSize = 14.sp,
                        color = Color(0xFF8E8E93),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDownloading = true
                        showDownloadDialog = false
                        // Download PDF file
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6B2C91)
                    )
                ) {
                    Text("Download")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDownloadDialog = false }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }

    if (isDownloading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF6B2C91)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Downloading...")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualViewerTopBar(
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit,
    isSaved: Boolean
) {
    TopAppBar(
        title = { Text("Manual Details") },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back"
                )
            }
        },
        actions = {
            IconButton(onClick = onSaveClick) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = if (isSaved) "Saved" else "Save",
                    tint = if (isSaved) Color(0xFF6B2C91) else Color.Gray
                )
            }
            IconButton(onClick = { /* Share */ }) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White
        )
    )
}

@Composable
fun ManualViewerBottomBar(
    onDownloadClick: () -> Unit,
    onOpenPdfClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onDownloadClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF6B2C91)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color(0xFF6B2C91)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Download",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download")
            }

            Button(
                onClick = onOpenPdfClick,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6B2C91)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = "Open",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open PDF")
            }
        }
    }
}

@Composable
fun ManualHeader(manual: ManualDetail) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand Badge
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF2F2F7)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = manual.brand.first().toString(),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6B2C91)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = manual.brand,
                        fontSize = 14.sp,
                        color = Color(0xFF8E8E93)
                    )
                    Text(
                        text = manual.model,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = manual.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { },
                    label = { Text(manual.category, fontSize = 12.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFFE8E8FF),
                        labelColor = Color(0xFF6B2C91)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Color(0xFF8E8E93)
                )
                Text(
                    text = "${manual.downloads} downloads",
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93),
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ManualInfoCard(manual: ManualDetail) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            InfoRow(label = "Core System", value = manual.coreSystem)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            InfoRow(label = "File Size", value = manual.fileSize)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            InfoRow(label = "Uploaded By", value = manual.uploadedBy)
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            InfoRow(label = "Upload Date", value = manual.uploadDate)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF8E8E93)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black
        )
    }
}

@Composable
fun PDFPreviewCard(manual: ManualDetail) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF",
                    modifier = Modifier.size(64.dp),
                    tint = Color(0xFF6B2C91)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PDF Preview",
                    fontSize = 16.sp,
                    color = Color(0xFF8E8E93)
                )
                Text(
                    text = "Click 'Open PDF' to view full document",
                    fontSize = 12.sp,
                    color = Color(0xFFBDBDBD)
                )
            }
        }
    }
}
fun openPdf(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(Uri.parse(url), "application/pdf")
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    context.startActivity(intent)
}

@Composable
fun AboutSection(manual: ManualDetail) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = "About this Manual",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "This ${manual.category.lowercase()} provides comprehensive information about the ${manual.coreSystem.lowercase()} for ${manual.brand} ${manual.model}. It includes detailed diagrams, specifications, and step-by-step procedures.",
                fontSize = 14.sp,
                color = Color(0xFF3A3A3C),
                lineHeight = 20.sp
            )
        }
    }
}