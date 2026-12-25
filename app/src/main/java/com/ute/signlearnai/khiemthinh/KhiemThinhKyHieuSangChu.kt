package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_kyhieusangchu.xml  —  Chuyển ký hiệu thành chữ và xem kết quả gần nhất

import android.content.Intent
import android.widget.ImageView
import com.ute.signlearnai.*

internal object KhiemThinhKyHieuSangChu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_kyhieusangchu)
        v.bind<ImageView>(R.id.photo).clipToOutline = true
        if (a.cameraText.isNotBlank()) {
            v.show(R.id.recent, true)
            v.label(R.id.note_text, "Chuỗi gần đây: ${a.cameraText}")
            v.onTap(R.id.copy) { SaoChepVanBan.saoChep(a, a.cameraText) }
            v.onTap(R.id.speak) { a.speak(a.cameraText) }
        }
        v.onTap(R.id.start) { a.go("POP_CAMERA") }
        v.onTap(R.id.lookup) { a.go("KT_VAN_BAN_SANG_KY_HIEU") }
        v.onTap(R.id.large_text) {
            a.startActivity(
                Intent(a, ManHinhHienChuLon::class.java)
                    .putExtra(
                        ManHinhHienChuLon.EXTRA_TEXT,
                        a.cameraText.ifBlank { "Chưa nhận được ký hiệu" },
                    )
            )
        }
    }
}
