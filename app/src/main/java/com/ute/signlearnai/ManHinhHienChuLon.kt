package com.ute.signlearnai

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout

/** Chữ khổ lớn, hỗ trợ giao tiếp bằng cách đưa điện thoại cho người đối diện đọc. */
class ManHinhHienChuLon:ManHinhCanTaiKhoan(){
    companion object {const val EXTRA_TEXT="noi_dung_hien_chu_lon"}
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        val d=GiaoDien
        window.statusBarColor=d.navy
        window.navigationBarColor=d.navy
        val root=d.col(this,22).apply{setBackgroundColor(d.navy);fitsSystemWindows=true}
        val top=d.row(this)
        top.addView(d.text(this,"SignLearn AI",18f,d.white,true),LinearLayout.LayoutParams(0,-2,1f))
        top.addView(d.pill(this,"CHỮ LỚN",0xFF385697.toInt(),d.white))
        d.add(root,top,10)
        val content=d.text(this,intent.getStringExtra(EXTRA_TEXT).orEmpty().ifBlank{"Vui lòng viết ra giúp tôi."},36f,d.white,true).apply{
            gravity=Gravity.CENTER
            setPadding(d.dp(this@ManHinhHienChuLon,12),d.dp(this@ManHinhHienChuLon,24),d.dp(this@ManHinhHienChuLon,12),d.dp(this@ManHinhHienChuLon,24))
            androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this,23,46,2,android.util.TypedValue.COMPLEX_UNIT_SP
            )
        }
        root.addView(content,LinearLayout.LayoutParams(-1,0,1f))
        d.add(root,d.button(this,"←  Quay lại") {finish()}.apply{background=d.shape(this@ManHinhHienChuLon,d.white,13);setTextColor(d.navy)},0,12)
        setContentView(root)
    }
}
