package com.ute.signlearnai.khiemthinh

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import com.ute.signlearnai.*

internal object SaoChepVanBan {
    fun saoChep(a: ManHinhChinh, s: String) {
        (a.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText("SignLearn AI", s))
        Toast.makeText(a, "Đã sao chép", Toast.LENGTH_SHORT).show()
    }
}
