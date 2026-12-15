package com.ute.signlearnai

import android.content.Intent
import android.content.res.ColorStateList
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

/** Chọn vai trò trước khi đăng nhập, dùng bố cục linh hoạt cho nhiều cỡ điện thoại. */
class ManHinhChonVaiTro : AppCompatActivity() {

    private val navy = Color.rgb(33, 60, 133)
    private val ink = Color.rgb(22, 40, 68)
    private val teal = Color.rgb(19, 155, 142)
    private val muted = Color.rgb(105, 119, 145)
    private val bg = Color.rgb(247, 249, 252)
    private val paleBlue = Color.rgb(237, 241, 253)
    private val paleMint = Color.rgb(231, 247, 244)
    private val border = Color.rgb(224, 231, 240)

    private var selectedRole = "LEARNER"
    private lateinit var learnerCard: LinearLayout
    private lateinit var deafCard: LinearLayout
    private lateinit var learnerCheck: TextView
    private lateinit var deafCheck: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        selectedRole = savedInstanceState?.getString("selectedRole") ?: "LEARNER"
        buildScreen()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun shape(color: Int, radius: Int, stroke: Int? = null): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = dp(radius).toFloat()
            setColor(color)
            if (stroke != null) setStroke(dp(1), stroke)
        }

    private fun label(text: String, size: Float, color: Int, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            includeFontPadding = true
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun add(
        column: LinearLayout,
        child: View,
        marginTop: Int = 0,
        marginBottom: Int = 0
    ) {
        column.addView(child, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(marginTop)
            bottomMargin = dp(marginBottom)
        })
    }

    private fun buildScreen() {
        // Khung gốc có HEADER / SCROLL / FOOTER riêng, không đẩy chữ ra mép.
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            fitsSystemWindows = true
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(9), dp(22), dp(7))
        }
        val back = label("‹", 32f, navy, true).apply {
            gravity = Gravity.CENTER
            contentDescription = "Quay lại màn hình giới thiệu"
            setOnClickListener {
                startActivity(Intent(this@ManHinhChonVaiTro, ManHinhChaoMung::class.java))
                finish()
            }
        }
        header.addView(back, LinearLayout.LayoutParams(dp(37), dp(45)))
        val brand = label("SignLearn", 18.5f, navy, true)
        header.addView(brand)
        header.addView(label(" AI", 18.5f, teal, true))
        root.addView(header, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(18), dp(24), dp(18))
        }

        val pill = label("DÀNH RIÊNG CHO BẠN", 11f, teal, true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(33)
            background = shape(paleMint, 23)
        }
        add(content, pill, marginBottom = 23)

        val heading = label("Bạn muốn sử dụng\nứng dụng với vai trò nào?", 24f, ink, true).apply {
            setLineSpacing(dp(3).toFloat(), 1f)
            setMaxLines(4)
            setBreakStrategy(android.text.Layout.BREAK_STRATEGY_HIGH_QUALITY)
        }
        add(content, heading, marginBottom = 12)

        val description = label(
            "Chọn trải nghiệm phù hợp với nhu cầu của bạn. " +
                "Bạn có thể chuyển đổi vai trò trong Tài khoản.",
            13.5f, muted
        ).apply { setLineSpacing(dp(3).toFloat(), 1f) }
        add(content, description, marginBottom = 23)

        learnerCard = makeRoleCard(
            R.drawable.bieu_tuong_hoc_tap,
            "Tôi muốn học ngôn ngữ ký hiệu",
            "Học bảng chữ cái, từ vựng và luyện tập với camera AI.",
            "LEARNER"
        ).also { learnerCheck = it.tag as TextView }
        add(content, learnerCard, marginBottom = 13)

        deafCard = makeRoleCard(
            R.drawable.bieu_tuong_ban_tay,
            "Tôi là người khiếm thính / cần hỗ trợ giao tiếp",
            "Phụ đề, giọng đọc, camera ký hiệu và SOS khẩn cấp.",
            "DEAF"
        ).also { deafCheck = it.tag as TextView }
        add(content, deafCard, marginBottom = 21)

        val note = label(
            "Bạn có thể đổi vai trò khi đã đăng nhập. Tiến độ học và " +
                "từ điển cá nhân vẫn được giữ lại.",
            12f, muted
        ).apply { setLineSpacing(dp(2).toFloat(), 1f) }
        add(content, note)
        scroll.addView(content, ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        // Footer đứng riêng và không che phần nội dung khi người dùng tăng cỡ chữ.
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(10), dp(24), dp(13))
            setBackgroundColor(bg)
        }
        val continueButton = label("Tiếp tục   →", 15f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(53)
            background = shape(navy, 14)
            isClickable = true
            isFocusable = true
            setOnClickListener { openLogin(selectedRole) }
        }
        add(footer, continueButton)
        val adminButton = label("Đăng nhập dành cho quản trị viên   ›", 12.5f, navy, true).apply {
            gravity = Gravity.CENTER
            minHeight = dp(42)
            setOnClickListener { openLogin("ADMIN") }
        }
        add(footer, adminButton, marginTop = 8)
        root.addView(footer, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        setContentView(root)
        refreshSelection()
    }

    private fun makeRoleCard(
        iconId: Int,
        title: String,
        description: String,
        role: String
    ): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(17), dp(13), dp(17))
            minimumHeight = dp(114)
            isClickable = true
            isFocusable = true
            contentDescription = "$title. $description"
        }
        val iconContainer = FrameLayout(this).apply {
            background = shape(paleBlue, 15)
        }
        val icon = ImageView(this).apply {
            setImageResource(iconId)
            imageTintList = ColorStateList.valueOf(navy)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = null
        }
        iconContainer.addView(icon, FrameLayout.LayoutParams(dp(29), dp(29), Gravity.CENTER))
        card.addView(iconContainer, LinearLayout.LayoutParams(dp(55), dp(55)).apply {
            marginEnd = dp(13)
        })

        val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        add(textColumn, label(title, 15.5f, navy, true).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
        }, marginBottom = 5)
        add(textColumn, label(description, 12.5f, muted).apply {
            setLineSpacing(dp(2).toFloat(), 1f)
        })
        card.addView(textColumn, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))

        val check = label("✓", 12f, teal, true).apply {
            gravity = Gravity.CENTER
            background = shape(paleMint, 99)
        }
        // Dấu chọn nằm trong góc biểu tượng để dành đủ chiều ngang cho chữ tiếng Việt.
        iconContainer.addView(check, FrameLayout.LayoutParams(dp(21), dp(21),
            Gravity.BOTTOM or Gravity.END))
        card.tag = check
        card.setOnClickListener {
            selectedRole = role
            refreshSelection()
        }
        return card
    }

    private fun refreshSelection() {
        val learnerSelected = selectedRole == "LEARNER"
        learnerCard.background = shape(if (learnerSelected) paleBlue else Color.WHITE, 19,
            if (learnerSelected) navy else border)
        deafCard.background = shape(if (!learnerSelected) paleMint else Color.WHITE, 19,
            if (!learnerSelected) teal else border)
        learnerCheck.visibility = if (learnerSelected) View.VISIBLE else View.INVISIBLE
        deafCheck.visibility = if (!learnerSelected) View.VISIBLE else View.INVISIBLE
        learnerCard.isSelected = learnerSelected
        deafCard.isSelected = !learnerSelected
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("selectedRole", selectedRole)
        super.onSaveInstanceState(outState)
    }

    private fun openLogin(role: String) {
        startActivity(Intent(this, ManHinhXacThuc::class.java).apply {
            putExtra("vai_tro_da_chon", role)
        })
    }
}
