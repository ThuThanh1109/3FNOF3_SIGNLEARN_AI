package com.ute.signlearnai

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/** Màn giới thiệu: ảnh tự điều chỉnh theo chiều cao điện thoại, không tràn chữ. */
class ManHinhChaoMung : AppCompatActivity() {
    private val navy = Color.rgb(33, 60, 133)
    private val teal = Color.rgb(19, 155, 142)
    private val ink = Color.rgb(22, 40, 68)
    private val muted = Color.rgb(105, 119, 145)
    private val bg = Color.rgb(247, 249, 252)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser != null) {
            DieuHuongVaiTro.moSauXacThuc(this, "")
            return
        }
        window.statusBarColor = bg
        window.navigationBarColor = bg
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        buildScreen()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun bgShape(color: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = value
            textSize = size
            setTextColor(color)
            includeFontPadding = true
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun add(column: LinearLayout, child: View, top: Int = 0, bottom: Int = 0) {
        column.addView(child, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(top)
            bottomMargin = dp(bottom)
        })
    }

    private fun openRoleChoice() {
        startActivity(Intent(this, ManHinhChonVaiTro::class.java))
        finish()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            fitsSystemWindows = true
        }
        val header = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(24), dp(13), dp(24), dp(9))
        }
        header.addView(text("SignLearn", 20f, navy, true))
        header.addView(text(" AI", 20f, teal, true))
        header.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        header.addView(text("Bỏ qua", 13f, muted, true).apply {
            setPadding(dp(7), dp(10), dp(7), dp(10))
            setOnClickListener { openRoleChoice() }
        })
        add(root, header)

        val scroll = ScrollView(this).apply {
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            isFillViewport = false
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(10), dp(24), dp(14))
        }

        val metrics = resources.displayMetrics
        val windowHeightDp = metrics.heightPixels / metrics.density
        val photoHeightDp = (windowHeightDp * 0.47f).toInt().coerceIn(235, 390)

        val photoCard = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(navy, Color.rgb(22, 45, 102))
            ).apply { cornerRadius = dp(24).toFloat() }
            clipToOutline = true
        }
        val personImage = ImageView(this).apply {
            setImageResource(R.drawable.anh_nguoi_ky_hieu_nu)
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = "Người thực hiện ký hiệu chào"
        }
        photoCard.addView(personImage, FrameLayout.LayoutParams(-1, -1).apply {
            leftMargin = dp(27)
            rightMargin = dp(27)
            topMargin = dp(18)
        })
        val badge = text("✦  HỌC CÙNG AI", 11f, navy, true).apply {
            gravity = Gravity.CENTER
            background = bgShape(Color.WHITE, 30)
            setPadding(dp(15), dp(8), dp(15), dp(8))
        }
        photoCard.addView(badge, FrameLayout.LayoutParams(-2, -2,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply { topMargin = dp(18) })
        content.addView(photoCard, LinearLayout.LayoutParams(-1, dp(photoHeightDp)))

        add(content, text("Học ký hiệu thông minh,\ntự tin mỗi ngày.", 24f, ink, true).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
        }, top = 22, bottom = 9)
        add(content, text(
            "Luyện ký hiệu với camera AI và kết nối bằng ngôn ngữ ký hiệu Việt Nam.",
            13.5f, muted
        ).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
        })

        val dots = LinearLayout(this).apply { gravity = Gravity.CENTER }
        repeat(3) { index ->
            val dot = View(this).apply {
                background = bgShape(if (index == 0) teal else Color.rgb(221, 229, 239), 30)
            }
            dots.addView(dot, LinearLayout.LayoutParams(dp(if (index == 0) 25 else 7), dp(7)).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            })
        }
        add(content, dots, top = 19)
        scroll.addView(content, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(9), dp(24), dp(13))
        }
        val next = text("Tiếp theo   →", 15f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(52)
            background = bgShape(navy, 14)
            isClickable = true
            isFocusable = true
            setOnClickListener { startActivity(Intent(this@ManHinhChaoMung,ManHinhGioiThieuGiaoTiep::class.java));finish() }
        }
        add(footer, next)
        add(root, footer)
        setContentView(root)
    }
}


/** Giới thiệu tĩnh, không truy cập chức năng hay dữ liệu tài khoản. */
class ManHinhGioiThieuGiaoTiep : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val d=GiaoDien
        val (root,content,footer)=d.screenRoot(this)
        d.add(content,d.title(this,"Thấu hiểu nhau, ngay trong khoảnh khắc.","Đọc lời nói bằng phụ đề, phát câu trả lời và nhận diện ký hiệu bằng camera."),12,14)
        val picture=d.card(this,d.navy,14,null,21)
        d.add(picture,d.image(this,R.drawable.anh_nguoi_ky_hieu_nam,300))
        d.add(picture,d.pill(this,"HỖ TRỢ GIAO TIẾP",d.mint,d.teal),11)
        d.add(content,picture)
        d.add(content,d.text(this,"Phiên dịch hiện chỉ thử nhận A–D. Hãy đăng nhập để sử dụng các chức năng.",13f,d.muted),14)
        d.add(footer,d.button(this,"Bắt đầu  →") {
            startActivity(Intent(this,ManHinhChonVaiTro::class.java));finish()
        })
        setContentView(root)
    }
}
