package com.example.myshopappjetpack.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myshopappjetpack.components.ProductItemView
import com.example.myshopappjetpack.model.ProductModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@Composable
fun SearchPage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val searchQuery = remember { mutableStateOf("") }
    val allProducts = remember { mutableStateOf<List<ProductModel>>(emptyList()) }
    val filteredProducts = remember { mutableStateOf<List<ProductModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        Firebase.firestore.collection("data").document("stock")
            .collection("products")
            .get().addOnCompleteListener {
                if (it.isSuccessful) {
                    allProducts.value = it.result.documents.mapNotNull { doc ->
                        doc.toObject(ProductModel::class.java)
                    }
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 40.dp, start = 12.dp, end = 12.dp)
    ) {
        Text("Search", style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.height(12.dp))
        TextField(
            value = searchQuery.value,
            onValueChange = {
                searchQuery.value = it
                filteredProducts.value = allProducts.value.filter { product ->
                    product.title.contains(it, ignoreCase = true) ||
                            product.brand.contains(it, ignoreCase = true) ||
                            product.category.contains(it, ignoreCase = true)
                }
            },
            placeholder = { Text("Search products...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) }
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.fillMaxSize()) {
            items(filteredProducts.value.chunked(2)) { item ->
                Row {
                    item.forEach {
                        ProductItemView(Modifier.weight(1f), it)
                    }
                    if (item.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}