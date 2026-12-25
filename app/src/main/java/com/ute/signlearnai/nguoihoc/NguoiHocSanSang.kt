package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_sansang.xml  —  Hướng dẫn trước khi bắt đầu luyện tập

import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocSanSang {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_sansang)
        val tips = v.bind<LinearLayout>(R.id.tips)
        val l = SignDataRepository.getLessonById(a.lessonId)
        v.label(R.id.page_desc, "${l.title} · Camera AI")
        listOf(
                "Đặt điện thoại ngang tầm mắt",
                "Giữ bàn tay trong khung và đủ ánh sáng",
                "Không che bàn tay khi thực hiện",
            )
            .forEachIndexed { i, s ->
                tips.feature(s, "Bước ${i+1}", "✓") {
                    AlertDialog.Builder(a)
                        .setTitle("Mẹo trước khi luyện")
                        .setMessage(s)
                        .setPositiveButton("Đã hiểu", null)
                        .show()
                }
            }
        v.label(
            R.id.note_text,
            if (V8Catalog.legacy(l.id))
                "MediaPipe phát hiện 21 khớp bàn tay, chấm theo công thức A–D gốc."
            else
                "Camera đối chiếu từng mốc hình học. Giữ rõ mặt và thân trên nếu luyện từ vựng; thực hiện từ từ theo hướng dẫn.",
        )
        val supported = V8Catalog.supported(l.id)
        v.show(R.id.start, supported)
        v.show(R.id.unsupported, !supported)
        v.show(R.id.choose, !supported)
        v.onTap(R.id.start) { a.cameraPermissions(true) }
        v.onTap(R.id.choose) { a.go("HOC_NHAN_DIEN") }
    }
}
