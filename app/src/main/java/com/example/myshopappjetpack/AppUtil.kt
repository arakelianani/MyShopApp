package com.example.myshopappjetpack

import android.widget.Toast
import android.content.Context
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.edit
import java.util.Locale
import com.android.identity.util.UUID
import com.example.myshopappjetpack.model.OrderModel
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import java.text.SimpleDateFormat

object AppUtil {
    fun showToast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }


    fun removeFromCart(productId: String, context: Context, removeAll: Boolean = false) {

        val uid = Firebase.auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val userDoc = Firebase.firestore
            .collection("users")
            .document(uid)

        userDoc.get().addOnSuccessListener { document ->
            val currentCart = document.get("cartItem") as? Map<String, Long> ?: emptyMap()
            val currentQty = currentCart[productId] ?: 0

            if (currentQty <= 1 || removeAll) {
                userDoc.update("cartItem.$productId", FieldValue.delete())
                    .addOnSuccessListener {
                        Toast.makeText(context, "Removed from cart", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Log.e("Cart", "Delete failed: ${e.message}")
                        Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                    }
            } else {
                val updatedCart = currentCart.toMutableMap()
                updatedCart[productId] = currentQty - 1

                userDoc.set(mapOf("cartItem" to updatedCart), SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(context, "Removed from cart", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Log.e("Cart", "Set failed: ${e.message}")
                        Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                    }
            }
        }.addOnFailureListener { e ->
            Log.e("Cart", "Get failed: ${e.message}")
            Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
        }
    }

    fun getDiscountPercentage(): Float {
        return 10.0f
    }

    fun getDeliveryPercentage(): Float {
        return 3.0f
    }

    //    fun addToCart(productId: String, context: Context) {
//
//        val uid = Firebase.auth.currentUser?.uid
//
//        if (uid == null) {
//            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
//            return
//        }
//
//        val userDoc = Firebase.firestore
//            .collection("users")
//            .document(uid)
//
//        val update = mapOf(
//            "cartItem.$productId" to FieldValue.increment(1)
//        )
//
//        userDoc.set(update, SetOptions.merge())
//            .addOnSuccessListener {
//                Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
//            }
//            .addOnFailureListener {
//                Toast.makeText(context, "Failed", Toast.LENGTH_SHORT).show()
//            }
//    }
    fun addToCart(productId: String, context: Context) {
        val uid = Firebase.auth.currentUser?.uid
        if (uid == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }
        val userDoc = Firebase.firestore
            .collection("users")
            .document(uid)
        userDoc.get().addOnSuccessListener { document ->
            val currentCart = document.get("cartItem") as? Map<String, Long> ?: emptyMap()
            val currentQty = currentCart[productId] ?: 0
            val updatedCart = currentCart.toMutableMap()
            updatedCart[productId] = currentQty + 1
            val update = mapOf("cartItem" to updatedCart)
            userDoc.set(update, SetOptions.merge())
                .addOnSuccessListener {
                    Toast.makeText(context, "Added to cart", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Log.e("Cart", "Set failed: ${e.message}")
                    Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                }
        }.addOnFailureListener { e ->
            Log.e("Cart", "Get failed: ${e.message}")
            Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
        }
    }

    fun clearCartAddToOrders(context: Context) {
        val userDoc = Firebase.firestore.collection("users")
            .document(Firebase.auth.currentUser?.uid!!)
        userDoc.get().addOnCompleteListener {
            if (it.isSuccessful) {
                val currentCart = it.result.get("cartItem") as? Map<String, Long> ?: emptyMap()
                val order = OrderModel(
                    id = UUID.randomUUID().toString(),
                    date = Timestamp.now(),
                    userId = Firebase.auth.currentUser?.uid!!,
                    items = currentCart,
                    status = "ORDERED",
                    address = it.result.get("address") as String
                )
                Firebase.firestore.collection("orders")
                    .document(order.id).set(order)
                    .addOnCompleteListener {
                        if (it.isSuccessful) {
                            userDoc.update("cartItem", FieldValue.delete())
                            showToast(context, "Successfully paid")
                        }
                    }

            }
        }
    }

    fun formatDate(timestamp: Timestamp): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(timestamp.toDate().time)
    }

    private const val PREF_NAME = "favorite_product"
    private const val KEY_FAVORITES = "favorite_list"

    fun addOrRemoveFromFav(context: Context, productId: String) {
        val list = getFavList(context).toMutableSet()
        if (list.contains(productId)) {
            list.remove(productId)
        } else {
            list.add(productId)
        }
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putStringSet(KEY_FAVORITES, list)
        }
    }

    fun checkFav(context: Context, productId: String): Boolean {
        if (getFavList(context).contains(productId)) {
            return true
        }
        return false
    }

    fun getFavList(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }
}


//    fun addToCart(productId:String, context: Context){
//        val userDoc= Firebase.firestore.collection("users")
//            .document(Firebase.auth.currentUser?.uid!!)
//        userDoc.get().addOnCompleteListener {
//            if(it.isSuccessful){
//                val currentCart=it.result.get("cartItems") as? Map<String,Long>?: emptyMap()
//                val currentCount=currentCart[productId]?:0
//                val updatedCount=currentCount+1
//                val updatedCart=mapOf("cartItems.$productId" to updatedCount)
//            userDoc.update(updatedCart).addOnCompleteListener {
//                if(it.isSuccessful){
//                    showToast(context, "Item added to the cart")
//                }
//                else{
//                    showToast(context, "Failed adding to the cart")
//                }
//            }
//            }
//        }
//    }
//}