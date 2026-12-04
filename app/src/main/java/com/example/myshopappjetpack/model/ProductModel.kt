package com.example.myshopappjetpack.model

import android.icu.text.CaseMap

data class ProductModel(
    val id: String = "",
    val title: String="",
    val brand: String = "",
    val price: String="",
    val actualPrice: String="",
    val description:String="",
    val category: String="",
    val imageUrl: List<String> = emptyList(),
    val otherDetails: Map<String, String> = mapOf()
) {
    }