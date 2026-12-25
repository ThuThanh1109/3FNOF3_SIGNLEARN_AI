package com.ute.signlearnai

import android.content.Intent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/** ADMIN is verified by Firestore; user selection never grants privileges. */
object DieuHuongVaiTro {
    fun moSauXacThuc(activity:AppCompatActivity,roleHint:String="",error:(()->Unit)?=null){
        val user=FirebaseAuth.getInstance().currentUser
        if(user==null || user.isAnonymous){FirebaseAuth.getInstance().signOut();ManHinhCanTaiKhoan.veDangNhap(activity);return}
        FirebaseFirestore.getInstance().collection("users").document(user.uid).get()
            .addOnSuccessListener{ doc->
                if(activity.isFinishing || activity.isDestroyed)return@addOnSuccessListener
                if(FirebaseAuth.getInstance().currentUser?.uid!=user.uid){ManHinhCanTaiKhoan.veDangNhap(activity);return@addOnSuccessListener}
                val admin=doc.getString("userRole")=="ADMIN"
                if(roleHint=="ADMIN"&&!admin){
                    Toast.makeText(activity,"Tài khoản chưa được cấp quyền quản trị.",Toast.LENGTH_LONG).show()
                    error?.invoke();return@addOnSuccessListener
                }
                if(admin){
                    ManHinhChinh.open(activity,"QTR_TONG_QUAN");activity.finish()
                } else {
                    val chosen=when(roleHint){"LEARNER","DEAF"->roleHint
                        else -> if(doc.getString("experienceRole")=="DEAF")"DEAF" else "LEARNER"}
                    AppProgress.saveRole(activity,chosen)
                    FirebaseFirestore.getInstance().collection("users").document(user.uid)
                        .set(mapOf("experienceRole" to chosen),SetOptions.merge())
                    ManHinhChinh.open(activity,if(chosen=="DEAF")"KT_TRANG_CHU" else "HOC_TRANG_CHU")
                    activity.finish()
                }
            }.addOnFailureListener{
                Toast.makeText(activity,"Chưa đọc được quyền từ Firebase. Hãy kiểm tra kết nối.",Toast.LENGTH_LONG).show()
                error?.invoke()
            }
    }
}
