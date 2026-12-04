package com.example.myshopappjetpack.viewmodel


import androidx.lifecycle.ViewModel
import com.example.myshopappjetpack.model.UserModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class AuthViewModel : ViewModel() {
    private val auth= Firebase.auth
    private val firestore=Firebase.firestore
    //firestore chi pahum password, ayn pahvuma auth-i mej
//    fun signup(email:String, name:String, password:String, onResult: (Boolean, String?)-> Unit){
//        auth.createUserWithEmailAndPassword(email,password)
//            .addOnCompleteListener { //katareluc heto ani gorcoxutyun
//                if(it.isSuccessful){
//                    var userId=it.result?.user?.uid
//                    val userModel= UserModel(name, email, userId!!)
//                    //pahel bazayum vorpes document
//                    firestore.collection("users").document()
//                        .set(userModel)
//                        .addOnCompleteListener { dbTask->
//                            if(dbTask.isSuccessful){
//                               onResult(true,null)
//                            }
//                            else{
//                                onResult(false,"Something went wrong")
//                            }
//                        }
//                }
//                else{
//                    onResult(false, it.exception?.localizedMessage)
//                }
//            }
//    }
    fun signup(email: String, name: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    val userId = it.result?.user?.uid
                    val userModel = UserModel(name, email, userId!!)
                    Firebase.firestore.collection("users")
                        .document(userId)
                        .set(userModel)
                    onResult(true, null)
                } else {
                    onResult(false, it.exception?.localizedMessage)
                }
            }
    }
    fun login(email:String, password:String, onResult: (Boolean, String?)-> Unit){
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if(it.isSuccessful){
                    onResult(true,null)
                }
                else{
                    onResult(false, it.exception?.localizedMessage)

                }
            }
    }
}