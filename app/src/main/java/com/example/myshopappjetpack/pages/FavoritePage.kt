package com.example.myshopappjetpack.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myshopappjetpack.AppUtil
import com.example.myshopappjetpack.R
import com.example.myshopappjetpack.components.ProductItemView
import com.example.myshopappjetpack.model.ProductModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun FavoritePage(modifier: Modifier = Modifier) {
    val productsList = remember { mutableStateOf<List<ProductModel>>(emptyList()) }
    val context = LocalContext.current
    val isLoading = remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val favList = AppUtil.getFavList(context)
        if (favList.isEmpty()) {
            productsList.value = emptyList()
        } else {
            Firebase.firestore.collection("data").document("stock")
                .collection("products")
                .whereIn("id", favList.toList())
                .get().addOnCompleteListener {
                    if (it.isSuccessful) {
                        productsList.value = it.result.documents.mapNotNull { doc ->
                            doc.toObject(ProductModel::class.java)
                        }
                    }
                    isLoading.value=false
                }
        }
    }

    if (isLoading.value) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8F8F8))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                "Your wishlist",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        }

        if (productsList.value.isNotEmpty()) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
                items(productsList.value) { item ->
                    ProductItemView(Modifier.fillMaxWidth(), item)
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Your wishlist is empty...", fontSize = 20.sp, color = Color.Gray)
                Spacer(Modifier.height(16.dp))
                Image(
                    painter = painterResource(id = R.drawable.minion),
                    contentDescription = "Minion",
                    modifier = Modifier.size(250.dp)
                )
            }
        }
    }
    }
}