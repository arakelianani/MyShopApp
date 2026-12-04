package com.example.myshopappjetpack.model

data class UserModel(
    val name: String="",
    val email: String="",
    val uid: String="",
    val address:String="",
    val cartItem: Map<String, Long> =emptyMap()
) {
}