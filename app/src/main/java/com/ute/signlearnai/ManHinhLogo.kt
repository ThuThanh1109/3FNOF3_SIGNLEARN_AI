package com.ute.signlearnai

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/** First of three Figma intro screens; real lightweight logo screen. */
class ManHinhLogo:AppCompatActivity(){
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        if(FirebaseAuth.getInstance().currentUser?.isAnonymous==true) FirebaseAuth.getInstance().signOut()
        if(FirebaseAuth.getInstance().currentUser!=null){
            val d=GiaoDien
            val (root,content,_)=d.screenRoot(this)
            d.add(content,d.title(this,"SignLearn AI","Đang kiểm tra tài khoản…"),24)
            setContentView(root)
            DieuHuongVaiTro.moSauXacThuc(this,"") {
                if(!isFinishing&&!isDestroyed){
                    content.removeAllViews();d.add(content,d.title(this,"Chưa kết nối được","Bạn có thể thử lại hoặc đăng nhập bằng tài khoản khác."),24)
                    d.add(content,d.button(this,"Thử lại"){recreate()},20)
                    d.add(content,d.outline(this,"Về màn hình chọn vai trò") {FirebaseAuth.getInstance().signOut();startActivity(Intent(this,ManHinhChonVaiTro::class.java));finish()},10)
                }
            };return
        }
        val d=GiaoDien
        window.statusBarColor=d.bg;window.navigationBarColor=d.bg
        val root=d.col(this,24).apply{setBackgroundColor(d.bg);fitsSystemWindows=true}
        root.addView(View(this),LinearLayout.LayoutParams(1,0,1f))
        val logo=android.widget.ImageView(this).apply{
            setImageResource(R.drawable.ic_hand_sparkle);scaleType=android.widget.ImageView.ScaleType.FIT_CENTER
            setPadding(d.dp(this@ManHinhLogo,23),d.dp(this@ManHinhLogo,23),d.dp(this@ManHinhLogo,23),d.dp(this@ManHinhLogo,23))
            background=d.gradient(this@ManHinhLogo,29);contentDescription="Logo SignLearn AI"
        }
        val center=d.col(this)
        center.addView(logo,LinearLayout.LayoutParams(d.dp(this,120),d.dp(this,120)).apply{gravity=Gravity.CENTER_HORIZONTAL})
        d.add(center,d.text(this,"SignLearn AI",29f,d.navy,true).apply{gravity=Gravity.CENTER},24)
        d.add(center,d.text(this,"Hiểu cử chỉ. Kết nối yêu thương.",15f,d.muted).apply{gravity=Gravity.CENTER},12)
        d.add(root,center)
        root.addView(View(this),LinearLayout.LayoutParams(1,0,1f))
        d.add(root,d.text(this,"Giao tiếp không khoảng cách",13f,d.teal,true).apply{gravity=Gravity.CENTER},0,17)
        d.add(root,d.button(this,"Khám phá SignLearn AI   →"){
            startActivity(Intent(this,ManHinhChaoMung::class.java));finish()
        },0,20)
        setContentView(root)
    }
}
