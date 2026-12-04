package com.example.myshopappjetpack.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.myshopappjetpack.components.ProductItemView
import com.example.myshopappjetpack.model.CategoryModel
import com.example.myshopappjetpack.model.ProductModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun CategoryProductsPage(modifier: Modifier = Modifier, categoryID: String) {
    val productsList = remember {
        mutableStateOf<List<ProductModel>>(emptyList())
    }
    val isLoading = remember { mutableStateOf(true) }

    //bazayi zaprosy katarvelua 1 angam
    LaunchedEffect(Unit) {
        Firebase.firestore.collection("data").document("stock")
            .collection("products")
            .whereEqualTo("category", categoryID) //kategoriayov sortavorelu hamar
            .get().addOnCompleteListener {
                if (it.isSuccessful) {
                    //kberi firebasayic categorianery
                    val resultList = it.result.documents.mapNotNull { doc ->
                        doc.toObject(ProductModel::class.java)
                    }
                    productsList.value = resultList
                        .plus(resultList).plus(resultList) //nuyn listy avelacnuma vor shat ereva
                }
                isLoading.value=false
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
        LazyColumn(
            modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            items(productsList.value.chunked(2)) { item ->
                Row {
                    item.forEach {
                        ProductItemView(Modifier.weight(1f), it)
                    }
                    if (item.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}