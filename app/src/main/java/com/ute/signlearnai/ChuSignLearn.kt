package com.ute.signlearnai

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.widget.EditText
import android.widget.TextView

/**
 * TextView thường làm tròn cỡ chữ XML thành pixel nguyên.
 * Giữ phần lẻ như khi gán textSize bằng Kotlin, kể cả khi người dùng đổi cỡ chữ.
 * Cỡ chữ vẫn được chỉnh bằng android:textSize trong layout hoặc style.
 */
private fun TextView.giuCoChu(attrs: AttributeSet?) {
    val a = context.obtainStyledAttributes(attrs, intArrayOf(android.R.attr.textSize))
    try {
        val px = a.getDimension(0, textSize)
        if (px != textSize) setTextSize(TypedValue.COMPLEX_UNIT_PX, px)
    } finally {
        a.recycle()
    }
}

@SuppressLint("AppCompatCustomView")
class SignTextView(context: Context, attrs: AttributeSet?) : TextView(context, attrs) {
    init {
        giuCoChu(attrs)
    }
}

@SuppressLint("AppCompatCustomView")
class SignEditText(context: Context, attrs: AttributeSet?) : EditText(context, attrs) {
    init {
        giuCoChu(attrs)
    }
}
