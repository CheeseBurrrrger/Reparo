package com.example.reparo.ui.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.reparo.R
data class BottomNavItems(
    val label: String,
    @DrawableRes val icon: Int,
    @DrawableRes val activeIcon: Int,
    val route: Any?  // Made nullable for Upload
)

@Composable
fun BottomNavigationBar(
    navController: NavController,
    onUploadClick: () -> Unit = {}  // Added upload callback
) {
    val bottomNavItems = listOf(
        BottomNavItems(
            label = "Home",
            icon = R.drawable.home_deactive,
            activeIcon = R.drawable.home_active,
            route = Explore
        ),
        BottomNavItems(
            label = "Manual",
            icon = R.drawable.wrench_deactive,
            activeIcon = R.drawable.wrench_active,
            route = Manual
        ),
        BottomNavItems(
            label = "Upload",
            icon = R.drawable.upload_deactive,
            activeIcon = R.drawable.upload_active,
            route = null  // No route - triggers dialog instead
        ),
        BottomNavItems(
            label = "Profile",
            icon = R.drawable.profile_deactive,
            activeIcon = R.drawable.profile_active,
            route = Profile
        )
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = if (item.route != null) {
                currentDestination?.hierarchy?.any {
                    it.route == item.route::class.qualifiedName
                } == true
            } else {
                false  // Upload is never selected
            }

            NavigationBarItem(
                icon = {
                    Icon(
                        painter = painterResource(
                            id = if (selected) item.activeIcon else item.icon
                        ),
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 12.sp
                    )
                },
                selected = selected,
                onClick = {
                    if (item.route != null) {
                        // Normal navigation
                        if (!selected) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    } else {
                        // Upload button - trigger dialog
                        onUploadClick()
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF6200EE),
                    selectedTextColor = Color(0xFF6200EE),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0xFFE8E8E8)
                )
            )
        }
    }
}
//
//data class BottomNavItems(
//    val label: String,
//    @DrawableRes val icon: Int,
//    @DrawableRes val activeIcon: Int,
//    val route: Any
//)
//
//@Composable
//fun BottomNavigationBar(
//    navController: NavController
//) {
//    val bottomNavItems = listOf(
//        BottomNavItems(
//            label = "Home",
//            icon = R.drawable.home_deactive,
//            activeIcon = R.drawable.home_active,
//            route = Explore
//        ),
//        BottomNavItems(
//            label = "Manual",
//            icon = R.drawable.wrench_deactive,
//            activeIcon = R.drawable.wrench_active,
//            route = Manual
//        ),
//        BottomNavItems(
//            label = "Upload",
//            icon = R.drawable.upload_deactive,
//            activeIcon = R.drawable.upload_active,
//            route = Upload
//        ),
//        BottomNavItems(
//            label = "Profile",
//            icon = R.drawable.profile_deactive,
//            activeIcon = R.drawable.profile_active,
//            route = Profile
//        )
//    )
//
//    val navBackStackEntry by navController.currentBackStackEntryAsState()
//    val currentDestination = navBackStackEntry?.destination
//
//    NavigationBar(
//        containerColor = Color.White,
//        tonalElevation = 8.dp
//    ) {
//        bottomNavItems.forEach { item ->
//            val selected = currentDestination?.hierarchy?.any {
//                it.route == item.route::class.qualifiedName
//            } == true
//
//            NavigationBarItem(
//                icon = {
//                    Icon(
//                        painter = painterResource(
//                            id = if (selected) item.activeIcon else item.icon
//                        ),
//                        contentDescription = item.label,
//                        modifier = Modifier.size(24.dp)
//                    )
//                },
//                label = {
//                    Text(
//                        text = item.label,
//                        fontSize = 12.sp
//                    )
//                },
//                selected = selected,
//                onClick = {
//                    if (!selected) {
//                        navController.navigate(item.route) {
//                            popUpTo(navController.graph.startDestinationId) {
//                                saveState = true
//                            }
//                            launchSingleTop = true
//                            restoreState = true
//                        }
//                    }
//                },
//                colors = NavigationBarItemDefaults.colors(
//                    selectedIconColor = Color(0xFF6200EE),
//                    selectedTextColor = Color(0xFF6200EE),
//                    unselectedIconColor = Color.Gray,
//                    unselectedTextColor = Color.Gray,
//                    indicatorColor = Color(0xFFE8E8E8)
//                )
//            )
//        }
//    }
//}