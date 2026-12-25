package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_yeuthich.xml  —  Các ký hiệu đã lưu vào mục yêu thích

import android.widget.LinearLayout
import com.ute.signlearnai.*

internal object NguoiHocYeuThich {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_yeuthich)
        val list = v.bind<LinearLayout>(R.id.favorites)
        val saved = SignDataRepository.getAllLessons().filter { it.id in AppProgress.favorites(a) }
        v.show(R.id.empty, saved.isEmpty())
        saved.forEach { l ->
            list.feature(l.title, l.topicTitle, "★") {
                a.lessonId = l.id
                a.topicId = l.topicId
                a.go("HOC_CHI_TIET")
            }
        }
        v.onTap(R.id.explore) { a.go("HOC_KHAM_PHA") }
    }
}
