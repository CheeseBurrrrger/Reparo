package com.example.reparo.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.reparo.ui.view.ExploreScreen
import com.example.reparo.ui.view.LoginScreen
import com.example.reparo.ui.view.ManualScreen
import com.example.reparo.ui.view.ManualViewerScreen
import com.example.reparo.ui.view.MyUploadsScreen
import com.example.reparo.ui.view.ProfileScreen
import com.example.reparo.ui.view.SignUpScreen
import com.example.reparo.ui.view.SplashScreenPager
import com.example.reparo.ui.viewmodel.AuthViewModel
import kotlinx.serialization.Serializable

@Serializable
object Registration
@Serializable
object Login
@Serializable
object Explore
@Serializable
object Manual
@Serializable
object Upload
@Serializable
object Profile
@Serializable
object Start
@Serializable
object ManualViewer
@Serializable
object MyManual

@Composable
fun AppNavigation(){
    val authViewModel = viewModel<AuthViewModel>()
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Start,
        enterTransition = {
            fadeIn(
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            ) + slideInHorizontally(
                initialOffsetX = { (it * 0.10f).toInt() },
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            ) + scaleIn(
                initialScale = 0.985f,
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            )
        },
        exitTransition = {
            fadeOut(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            ) + slideOutHorizontally(
                targetOffsetX = { -(it * 0.06f).toInt() },
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popEnterTransition = {
            fadeIn(
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            ) + slideInHorizontally(
                initialOffsetX = { -(it * 0.10f).toInt() },
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            ) + scaleIn(
                initialScale = 0.985f,
                animationSpec = tween(
                    durationMillis = 450,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popExitTransition = {
            fadeOut(
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            ) + slideOutHorizontally(
                targetOffsetX = { (it * 0.06f).toInt() },
                animationSpec = tween(
                    durationMillis = 300,
                    easing = FastOutSlowInEasing
                )
            )
        }
        ){
        composable<Start>{
            SplashScreenPager(onGetStarted = {
                navController.navigate(Registration){
                    popUpTo( Start ) {inclusive=true}
                }
            })
        }
        composable<Registration>{
//            val authViewModel = viewModel<AuthViewModel>()
            SignUpScreen(
                navController,
                authViewModel
            )
        }
        composable<Login>{
            LoginScreen(
                navController,
                authViewModel
            )
        }
        composable<Manual>{
            ManualScreen(
                navController,
                authViewModel
            )
        }
//        composable<Upload>{
//            SignUpScreen(
//                navController
//            )
//        }
        composable<Profile>{
            ProfileScreen(
                navController,
                authViewModel
            )
        }
        composable<Explore> {
            ExploreScreen(
                navController,
                authViewModel
            )
        }
        composable<MyManual> {
            MyUploadsScreen(
                navController,
                authViewModel
            )
        }

        composable<ManualViewer> {
            ManualViewerScreen(
                navController,
                authViewModel,
                ""
            )
        }
    }
}