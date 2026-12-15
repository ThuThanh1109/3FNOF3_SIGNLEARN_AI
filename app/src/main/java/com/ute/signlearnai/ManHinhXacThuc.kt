package com.ute.signlearnai

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue

/** Shared auth layouts (login/register/forgot), chosen role is passed in by the role chooser. */
class ManHinhXacThuc:AppCompatActivity(){
    private val d=GiaoDien
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private var role="LEARNER"
    private var mode="DANG_NHAP"
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        role=intent.getStringExtra("vai_tro_da_chon")?:"LEARNER"
        mode=intent.getStringExtra("che_do")?:"DANG_NHAP"
        ve()
    }
    private fun ve(){
        window.statusBarColor=d.bg;window.navigationBarColor=d.bg
        val root=d.col(this).apply {setBackgroundColor(d.bg);fitsSystemWindows=true}
        val header=d.row(this).apply{setPadding(d.dp(this@ManHinhXacThuc,22),d.dp(this@ManHinhXacThuc,12),d.dp(this@ManHinhXacThuc,22),d.dp(this@ManHinhXacThuc,13))}
        header.addView(d.text(this,"‹",30f,d.navy,true).apply{setOnClickListener{finish()}})
        header.addView(d.text(this,"    SignLearn",19f,d.navy,true))
        header.addView(d.text(this," AI",19f,d.teal,true))
        d.add(root,header)
        val scroll=ScrollView(this).apply{isFillViewport=true}
        val content=d.col(this,22)
        val isAdmin=role=="ADMIN"
        val title=when(mode){"DANG_KY"->"Tạo tài khoản mới";"QUEN_MAT_KHAU"->"Quên mật khẩu?";else->if(isAdmin)"Đăng nhập quản trị" else "Chào mừng trở lại"}
        val sub=when(mode){"DANG_KY"->"Bắt đầu hành trình kết nối của bạn."
            "QUEN_MAT_KHAU"->"Nhập email đã đăng ký để nhận đường dẫn đặt lại mật khẩu."
            else->if(isAdmin)"Xác minh quyền quản trị với Firebase." else "Tiếp tục hành trình kết nối và học tập của bạn."}
        d.add(content,d.pill(this,if(isAdmin)"QUẢN TRỊ VIÊN" else "DÀNH RIÊNG CHO BẠN"),18)
        d.add(content,d.title(this,title,sub),20,25)
        val fullName=if(mode=="DANG_KY") d.input(this,"Nhập họ và tên") else null
        if(fullName!=null){d.add(content,d.text(this,"Họ tên",13f,d.ink,true),0,8);d.add(content,fullName,0,15)}
        d.add(content,d.text(this,"Địa chỉ email",13f,d.ink,true),0,8)
        val email=d.input(this,"Nhập địa chỉ email").apply{inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS}
        d.add(content,email,0,16)
        val password=if(mode!="QUEN_MAT_KHAU") d.input(this,"Mật khẩu (ít nhất 8 ký tự)").apply{inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD} else null
        if(password!=null){d.add(content,d.text(this,"Mật khẩu",13f,d.ink,true),0,8);d.add(content,password,0,13)}
        val confirm=if(mode=="DANG_KY")d.input(this,"Nhập lại mật khẩu").apply{inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD} else null
        if(confirm!=null){d.add(content,d.text(this,"Xác nhận mật khẩu",13f,d.ink,true),0,8);d.add(content,confirm,0,11)}
        if(mode=="DANG_NHAP"){
            d.add(content,d.text(this,"Quên mật khẩu?",13f,d.navy,true).apply{gravity=Gravity.END;setOnClickListener{switch("QUEN_MAT_KHAU")}},0,17)
        }
        val action=when(mode){"DANG_KY"->"Đăng ký";"QUEN_MAT_KHAU"->"Gửi email khôi phục";else->"Đăng nhập"}
        d.add(content,d.button(this,action){
            val e=email.text.toString().trim()
            if(!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()){email.error="Email chưa hợp lệ";return@button}
            if(mode=="QUEN_MAT_KHAU"){
                auth.sendPasswordResetEmail(e).addOnSuccessListener{
                    Toast.makeText(this,"Hãy kiểm tra email để đặt lại mật khẩu.",Toast.LENGTH_LONG).show();switch("DANG_NHAP")
                }.addOnFailureListener{Toast.makeText(this,"Không gửi được: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
                return@button
            }
            val pwd=password?.text?.toString().orEmpty()
            if(pwd.isEmpty()){password?.error="Nhập mật khẩu";return@button}
            if(mode=="DANG_KY"){
                val name=fullName?.text?.toString()?.trim().orEmpty()
                if(name.isEmpty()){fullName?.error="Nhập họ tên";return@button}
                if(pwd.length<8 || pwd.all{it.isLetter()} || pwd.all{it.isDigit()}){password?.error="Tối thiểu 8 ký tự gồm cả chữ và số";return@button}
                if(pwd!=confirm?.text?.toString()){confirm?.error="Mật khẩu không khớp";return@button}
                auth.createUserWithEmailAndPassword(e,pwd).addOnSuccessListener{result->
                    val uid=result.user?.uid ?: return@addOnSuccessListener
                    db.collection("users").document(uid).set(mapOf(
                        "uid" to uid,"fullName" to name,"email" to e,
                        "experienceRole" to (if(role=="DEAF")"DEAF" else "LEARNER"),
                        "createdAt" to FieldValue.serverTimestamp()
                    )).addOnSuccessListener{DieuHuongVaiTro.moSauXacThuc(this,role){auth.signOut()}}
                        .addOnFailureListener{auth.signOut();Toast.makeText(this,"Chưa tạo được hồ sơ: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
                }.addOnFailureListener{Toast.makeText(this,"Đăng ký lỗi: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
            }else{
                auth.signInWithEmailAndPassword(e,pwd).addOnSuccessListener{
                    DieuHuongVaiTro.moSauXacThuc(this,role){auth.signOut()}
                }.addOnFailureListener{Toast.makeText(this,"Đăng nhập thất bại: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
            }
        },4,15)
        if(mode=="DANG_NHAP"){
            if(!isAdmin){
                d.add(content,d.text(this,"Chưa có tài khoản?  Đăng ký",13f,d.navy,true).apply{
                    gravity=Gravity.CENTER;setPadding(0,d.dp(this@ManHinhXacThuc,12),0,d.dp(this@ManHinhXacThuc,12));setOnClickListener{switch("DANG_KY")}
                })
                d.add(content,d.text(this,"Bạn cần đăng nhập để học và sử dụng các công cụ.",12f,d.muted),15)
            }
        }else d.add(content,d.outline(this,"←  Quay lại đăng nhập") {switch("DANG_NHAP")},8)
        if(mode=="DANG_KY")d.add(content,d.text(this,"Khi đăng ký, bạn đồng ý sử dụng ứng dụng theo nguyên tắc bảo vệ quyền riêng tư.",11f,d.muted),15)
        scroll.addView(content)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }
    private fun switch(to:String){mode=to;ve()}
}
