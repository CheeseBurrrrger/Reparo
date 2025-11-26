package com.example.reparo.ui.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun UploadDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onUpload: (String, String, String, String, Uri?) -> Unit,
    isUploading: Boolean = false

) {
    var selectedBrand by remember { mutableStateOf("BMW") }
    var selectedCoreSystem by remember { mutableStateOf("Powertrain / Engine") }
    var unitName by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Wiring Diagram") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf("") }
    val context = LocalContext.current

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
        uri?.let {
            // Get file name from URI
            val cursor = context.contentResolver.query(it, null, null, null, null)
            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val nameIndex = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        selectedFileName = c.getString(nameIndex)
                    }
                }
            }
        }
    }

    if (isOpen) {
        Dialog(
            onDismissRequest = {
                if (!isUploading) onDismiss()
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnBackPress = !isUploading,
                dismissOnClickOutside = !isUploading
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable(
                        onClick = onDismiss,
                        indication = null,
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Upload Form
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            onClick = {},
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                            .background(Color.White)
                            .padding(24.dp)
                    ) {
                        // Top indicator
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFE0E0E0))
                                .align(Alignment.CenterHorizontally)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Title
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Upload your diagram",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Text(
                                text = "\"if it works, it belongs.\"",
                                fontSize = 12.sp,
                                color = Color(0xFF8E8E93),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Car Brand Dropdown
                        UploadDropdownField(
                            label = "Car brand",
                            value = selectedBrand,
                            onValueChange = { selectedBrand = it },
                            options = listOf("BMW", "Toyota", "MAZDA", "Audi", "Mercedes-Benz")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Core System Dropdown
                        UploadDropdownField(
                            label = "Core System",
                            value = selectedCoreSystem,
                            onValueChange = { selectedCoreSystem = it },
                            options = listOf(
                                "Powertrain / Engine",
                                "Transmission",
                                "Electrical System",
                                "Brake System",
                                "Suspension",
                                "Cooling System"
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Unit Name Text Field
                        UploadTextField(
                            label = "Unit Name",
                            value = unitName,
                            onValueChange = { unitName = it },
                            placeholder = "Type here unit name (transmission series)"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Category Dropdown
                        UploadDropdownField(
                            label = "Category",
                            value = selectedCategory,
                            onValueChange = { selectedCategory = it },
                            options = listOf("Wiring Diagram", "Repair Manual", "Service Manual")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // PDF File Upload
                        PDFUploadField(
                            fileName = selectedFileName,
                            onPickFile = { pdfPickerLauncher.launch("application/pdf") },
                            onRemoveFile = {
                                selectedFileUri = null
                                selectedFileName = ""
                            }
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        // Upload Button
                        Button(
                            onClick = {
                                onUpload(selectedBrand, selectedCoreSystem, unitName, selectedCategory, selectedFileUri)
                                onDismiss()
                                selectedFileUri = null
                                selectedFileName = ""
                                unitName = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6B2C91)
                            ),
                            enabled = unitName.isNotBlank() &&
                                    selectedFileUri != null &&
                                    !isUploading
                        ) {
                            if (isUploading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Upload",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
@Composable
fun PDFUploadField(
    fileName: String,
    onPickFile: () -> Unit,
    onRemoveFile: () -> Unit
) {
    Column {
        Text(
            text = "Upload PDF File",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (fileName.isEmpty()) {
            // Upload Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF5F5F5))
                    .border(
                        width = 2.dp,
                        color = Color(0xFF6B2C91),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onPickFile() },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = "Upload",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF6B2C91)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Click to upload PDF",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF6B2C91)
                    )
                    Text(
                        text = "Max file size: 50MB",
                        fontSize = 12.sp,
                        color = Color(0xFF8E8E93),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            // File Selected Display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE8E8FF))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "PDF",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF6B2C91)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fileName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            maxLines = 1
                        )
                        Text(
                            text = "Ready to upload",
                            fontSize = 12.sp,
                            color = Color(0xFF6B2C91),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    IconButton(onClick = onRemoveFile) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = Color(0xFF8E8E93)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun UploadDropdownField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    options: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFE8E8E8))
                .clickable { expanded = true }
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontSize = 16.sp,
                    color = Color(0xFF6B6B6B)
                )

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Dropdown",
                    tint = Color(0xFF9E9E9E)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(Color.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            fontSize = 16.sp,
                            color = if (option == value) Color.Black else Color(0xFF6B6B6B),
                            fontWeight = if (option == value) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    },
                    modifier = Modifier
                        .background(if (option == value) Color(0xFFF5F5F5) else Color.White)
                )
            }
        }
    }
}

@Composable
fun UploadTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xFFE8E8E8))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.weight(1f),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 16.sp,
                        color = Color(0xFF6B6B6B)
                    ),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                fontSize = 16.sp,
                                color = Color(0xFF9E9E9E)
                            )
                        }
                        innerTextField()
                    },
                    singleLine = true
                )

                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = Color(0xFF9E9E9E),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}