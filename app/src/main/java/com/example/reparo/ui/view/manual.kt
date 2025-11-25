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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.reparo.ui.viewmodel.AuthState
import com.example.reparo.ui.viewmodel.AuthViewModel

data class ManualItem(
    val icon: Int,
    val title: String,
    val category: String,
    val uploadedBy: String,
    val type: ManualType
)

enum class ManualType {
    REPAIR_MANUAL,
    WIRING_DIAGRAM
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun ManualScreen(
    navController: NavController,
    authViewModel: AuthViewModel) {
    var selectedBrand by remember { mutableStateOf("BMW") }
    var selectedSeries by remember { mutableStateOf("3 Series") }
    var selectedModel by remember { mutableStateOf("G20") }
    var selectedEngine by remember { mutableStateOf("B48") }
    var selectedTab by remember { mutableStateOf(ManualType.REPAIR_MANUAL) }
    var showUploadDialog by remember { mutableStateOf(false) }

    val authState = authViewModel.authState.observeAsState()

    LaunchedEffect(authState.value) {
        when(authState.value){
            is AuthState.Unauthenticated -> navController.navigate(Login)
            else -> Unit
        }
    }
    val listState = rememberLazyListState()
    val bottomBarVisible = remember { mutableStateOf(true) }

    val manualItems = remember {
        listOf(
            ManualItem(
                icon = com.example.reparo.R.drawable.bmw_logo,
                title = "Engine Mechanical",
                category = "Engine",
                uploadedBy = "dorotssxky",
                type = ManualType.REPAIR_MANUAL
            ),
            ManualItem(
                icon = com.example.reparo.R.drawable.bmw_logo,
                title = "Fuel System",
                category = "Engine",
                uploadedBy= "dorotssxky",
                type = ManualType.REPAIR_MANUAL
            ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "Intake/Exhaust System",
            category = "Engine",
            uploadedBy = "dorotssxky",
            type = ManualType.REPAIR_MANUAL
            ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "Lubrication",
            category = "Engine",
            uploadedBy = "dorotssxky",
            type = ManualType.REPAIR_MANUAL
            ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "GS7D36SG Dual-Clutch Transmission",
            category = "Drivetrain",
            uploadedBy = "dorotssxky",
            type = ManualType.REPAIR_MANUAL
            ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "GA8HP90Z Automatic Transmission",
            category = "Drivetrain",
            uploadedBy = "dorotssxky",
            type = ManualType.REPAIR_MANUAL
        ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "EFI Electrical",
            category = "Engine",
            uploadedBy = "dorotssxky",
            type = ManualType.WIRING_DIAGRAM
        ),
            ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "Fuel System Electrical",
            category = "Engine",
            uploadedBy = "dorotssxky",
            type = ManualType.WIRING_DIAGRAM
        ),
        ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "Intake Electrical System",
            category = "Engine",
            uploadedBy = "dorotssxky",
            type = ManualType.WIRING_DIAGRAM
        ),
        ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "GS7D36SG Wiring",
            category = "Drivetrain",
            uploadedBy = "dorotssxky",
            type = ManualType.WIRING_DIAGRAM
        ),
        ManualItem(
            icon = com.example.reparo.R.drawable.bmw_logo,
            title = "GA8HP90Z Wiring",
            category = "Drivetrain",
            uploadedBy = "dorotssxky",
            type = ManualType.WIRING_DIAGRAM
        )
        )
    }

    val filteredItems = manualItems.filter { it.type == selectedTab }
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
                .background(Color.White)
        ) {
            item(key = "filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(20.dp)
                ) {
                    FilterDropdown(
                        label = "Car Brand",
                        value = selectedBrand,
                        onValueChange = { selectedBrand = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FilterDropdown(
                        label = "Car Series",
                        value = selectedSeries,
                        onValueChange = { selectedSeries = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FilterDropdown(
                        label = "Car Models",
                        value = selectedModel,
                        onValueChange = { selectedModel = it }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    FilterDropdown(
                        label = "Car Engine",
                        value = selectedEngine,
                        onValueChange = { selectedEngine = it }
                    )
                }
            }

            item(key = "car_card") {
                CarDisplayCard(
                    model = "BMW 318i, 320i, 330i",
                    imageRes = com.example.reparo.R.drawable.car_header
                )
            }

            item(key = "tabs") {
                ManualTabs(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
            }

            if (filteredItems.isEmpty()) {
                item(key = "empty_state") {
                    EmptyManualState()
                }
            } else {
                items(
                    items = filteredItems,
                    key = { item -> "${item.type}_${item.title}" }
                ) { item ->
                    ManualListItem(item,navController)
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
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
fun FilterDropdown(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    // Sample options based on label
    val options = remember(label) {
        when (label) {
            "Car Brand" -> listOf("BMW", "Toyota", "MAZDA", "Audi", "Mercedes-Benz")
            "Car Series" -> listOf("3 Series", "5 Series", "7 Series", "X Series", "M Series")
            "Car Models" -> listOf("G20", "F30", "E90", "E46", "E36")
            "Car Engine" -> listOf("B48", "B58", "N55", "N20", "S55")
            else -> listOf(value)
        }
    }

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
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE8E8E8))
                .clickable { expanded = true }
                .padding(horizontal = 16.dp),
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
                    tint = Color(0xFF6B6B6B)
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
//
//@Composable
//fun FilterDropdown(
//    label: String,
//    value: String,
//    onValueChange: (String) -> Unit
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    Column {
//        Text(
//            text = label,
//            fontSize = 14.sp,
//            fontWeight = FontWeight.Medium,
//            color = Color.Black,
//            modifier = Modifier.padding(bottom = 8.dp)
//        )
//
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp)
//                .clip(RoundedCornerShape(12.dp))
//                .background(Color(0xFFE8E8E8))
//                .clickable { expanded = true }
//                .padding(horizontal = 16.dp),
//            contentAlignment = Alignment.CenterStart
//        ) {
//            Row(
//                modifier = Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = value,
//                    fontSize = 16.sp,
//                    color = Color(0xFF6B6B6B)
//                )
//
//                Icon(
//                    imageVector = Icons.Default.KeyboardArrowDown,
//                    contentDescription = "Dropdown",
//                    tint = Color(0xFF6B6B6B)
//                )
//            }
//        }
//
//        // Dropdown menu would be implemented here
//        DropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false }
//        ) {
//            // Add dropdown items here based on the filter type
//        }
//    }
//}

@Composable
fun CarDisplayCard(
    model: String,
    imageRes: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = model,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Image(
                painter = painterResource(id = imageRes),
                contentDescription = model,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
fun ManualTabs(
    selectedTab: ManualType,
    onTabSelected: (ManualType) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        TabButton(
            text = "Repair Manual",
            isSelected = selectedTab == ManualType.REPAIR_MANUAL,
            onClick = { onTabSelected(ManualType.REPAIR_MANUAL) },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(12.dp))

        TabButton(
            text = "Wiring Diagram",
            isSelected = selectedTab == ManualType.WIRING_DIAGRAM,
            onClick = { onTabSelected(ManualType.WIRING_DIAGRAM) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) Color.Black else Color.Transparent
    val textColor = if (isSelected) Color.White else Color(0xFF8E8E93)
    val borderColor = if (isSelected) Color.Transparent else Color(0xFFE0E0E0)

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}


@Composable
fun ManualListItem(
    item: ManualItem,
    navController: NavController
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
            .clickable {
                // Navigate to manual viewer
                // navController.navigate("manual_viewer/${item.title}")
                navController.navigate(ManualViewer)
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = item.icon),
            contentDescription = item.title,
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFFF2F2F7))
                .padding(10.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF111111)
            )

            Text(
                text = item.category,
                fontSize = 14.sp,
                color = Color(0xFF3A3A3C),
                modifier = Modifier.padding(top = 2.dp)
            )

            Text(
                text = "Uploaded by: ${item.uploadedBy}",
                fontSize = 12.sp,
                color = Color(0xFF8E8E93),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun EmptyManualState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5F5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Zero diagrams",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4A4A4A)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Be the first legend to drop a pro-level\nfix or a backyard hack.",
                    fontSize = 14.sp,
                    color = Color(0xFF6B6B6B),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "⚡ Upload Yours!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFFD0E8E8), RoundedCornerShape(12.dp))
                ) {
                    Text(
                        text = "🚗",
                        fontSize = 64.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}