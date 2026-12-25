package com.ute.signlearnai

// Giao diện trong res/layout
// chung_mau_thetrang.xml  —  Thẻ chức năng nền trắng
// chung_mau_dongloi.xml  —  Dòng báo lỗi khi tải dữ liệu
// chung_mau_dongthongbao.xml  —  Dòng thông báo trong danh sách
// chung_mau_nutdieuhuong.xml  —  Nút biểu tượng và nhãn ở thanh điều hướng dưới

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.annotation.IdRes
import androidx.annotation.LayoutRes

/** Kết nối Activity và các trang con với View đã khai báo trong res/layout. */
fun <T : View> Activity.bind(@IdRes id: Int): T = checkNotNull(findViewById<T>(id))

fun <T : View> View.bind(@IdRes id: Int): T = checkNotNull(findViewById<T>(id))

fun Activity.onTap(@IdRes id: Int, action: () -> Unit) {
    bind<View>(id).setOnClickListener { action() }
}

fun View.onTap(@IdRes id: Int, action: () -> Unit) {
    bind<View>(id).setOnClickListener { action() }
}

fun View.label(@IdRes id: Int, value: CharSequence) {
    bind<TextView>(id).text = value
}

fun View.show(@IdRes id: Int, visible: Boolean) {
    bind<View>(id).visibility = if (visible) View.VISIBLE else View.GONE
}

fun View.setProgressValue(@IdRes id: Int, value: Int, total: Int) {
    bind<ProgressBar>(id).apply {
        max = total.coerceAtLeast(1)
        progress = value.coerceIn(0, max)
    }
}

/** Dùng đúng LayoutParams của phần tử cha, kể cả các thẻ có trọng số. */
fun ViewGroup.inflateItem(@LayoutRes layout: Int): View {
    val item = LayoutInflater.from(context).inflate(layout, this, false)
    addView(item)
    return item
}

fun LinearLayout.feature(
    title: String,
    description: String,
    icon: String,
    @LayoutRes layout: Int = R.layout.chung_mau_thetrang,
    top: Int = 0,
    bottom: Int = 10,
    action: () -> Unit,
) {
    val item = inflateItem(layout)
    item.label(R.id.feature_title, title)
    item.label(R.id.feature_icon, icon)
    item.label(R.id.feature_desc, description)
    item.show(R.id.feature_desc, description.isNotBlank())
    val params = item.layoutParams as LinearLayout.LayoutParams
    params.topMargin = GiaoDien.dp(context, top)
    params.bottomMargin = GiaoDien.dp(context, bottom)
    item.layoutParams = params
    item.setOnClickListener { action() }
}

fun LinearLayout.message(value: String, size: Float = 13f, error: Boolean = false, top: Int = 0) {
    val item =
        inflateItem(if (error) R.layout.chung_mau_dongloi else R.layout.chung_mau_dongthongbao) as TextView
    item.text = value
    item.textSize = size
    (item.layoutParams as LinearLayout.LayoutParams).topMargin = GiaoDien.dp(context, top)
}

object GiaoDien {
    val bg = Color.rgb(244, 247, 252)
    val navy = Color.rgb(43, 69, 154)
    val white = Color.WHITE

    fun dp(c: Context, n: Int) = (n * c.resources.displayMetrics.density + .5f).toInt()

    fun bindNavigation(
        nav: LinearLayout,
        items: List<Triple<String, String, String>>,
        selected: String,
        select: (String) -> Unit,
    ) {
        items.forEach { (id, icon, label) ->
            val active = id == selected
            val slot = nav.inflateItem(R.layout.chung_mau_nutdieuhuong)
            val color = nav.context.getColor(if (active) R.color.teal else R.color.muted)
            val iconId =
                when (icon) {
                    "⌂" -> R.drawable.nav_home
                    "⌕" -> R.drawable.nav_search
                    "◎" -> R.drawable.nav_camera
                    "▥" -> R.drawable.nav_chart
                    "♙" -> R.drawable.nav_person
                    "▦" -> R.drawable.nav_grid
                    "✓" -> R.drawable.nav_check
                    else -> R.drawable.nav_book
                }
            slot.bind<ImageView>(R.id.nav_icon).apply {
                setImageResource(iconId)
                setColorFilter(color)
                if (active) setBackgroundResource(R.drawable.bg_mint_14)
            }
            slot.bind<TextView>(R.id.nav_label).apply {
                text = label
                setTextColor(color)
                if (active) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            }
            slot.contentDescription = label
            slot.isSelected = active
            slot.setOnClickListener { select(id) }
        }
    }
}
