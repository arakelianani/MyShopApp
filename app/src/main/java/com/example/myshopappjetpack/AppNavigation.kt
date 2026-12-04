package com.example.myshopappjetpack

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myshopappjetpack.pages.CategoryProductsPage
import com.example.myshopappjetpack.components.ProductDetailsPage
import com.example.myshopappjetpack.pages.CheckoutPage
import com.example.myshopappjetpack.pages.OrdersPage
import com.example.myshopappjetpack.pages.SearchPage
import com.example.myshopappjetpack.screen.AuthScreen
import com.example.myshopappjetpack.screen.HomeScreen
import com.example.myshopappjetpack.screen.LoginScreen
import com.example.myshopappjetpack.screen.SignUpScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController() //ejeri ancumneri karavarum
    GlobalNavigation.navController=navController
//    ete null chi u ka current user uremn logged in enq u kgnanq miangamic home
    val isLoggedIn = Firebase.auth.currentUser != null
    val firstPage = if (isLoggedIn) "home" else "auth"
    NavHost(navController = navController, startDestination = firstPage) {
        composable("auth") {
            AuthScreen(modifier, navController)
        }
        composable("login") {
            LoginScreen(modifier, navController)
        }
        composable("signup") {
            SignUpScreen(modifier, navController)
        }
        composable("home") {
            HomeScreen(modifier, navController)
        }
        composable("categoryProducts/{categoryId}") {
            var categoryId=it.arguments?.getString("categoryId")
            CategoryProductsPage(modifier, categoryId?:"")
        }
        composable("productDetails/{productId}") {
            var productId=it.arguments?.getString("productId")
            ProductDetailsPage(modifier, productId?:"")
        }
        composable("checkout") {
            CheckoutPage(modifier, navController)
        }
        composable("orders") {
            OrdersPage(modifier, navController)
        }
        composable("search") {
            SearchPage()
        }
    }
}

object GlobalNavigation{
    lateinit var navController: NavHostController
}