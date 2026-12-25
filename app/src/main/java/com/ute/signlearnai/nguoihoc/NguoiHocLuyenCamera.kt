package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_luyencamera.xml  —  Chọn bài luyện camera hoặc nhận diện tự do

import android.widget.ImageView
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocLuyenCamera {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_luyencamera)
        v.bind<ImageView>(R.id.photo).clipToOutline = true
        v.show(R.id.recent, a.cameraText.isNotBlank())
        v.label(R.id.note_text, "Chuỗi ký tự nhận gần nhất: ${a.cameraText}")
        v.onTap(R.id.select_topic) {
            val available = DanhSachChuDe.tatCa.filter { (_, id) ->
                SignDataRepository.getLessonsByTopic(id).any { V8Catalog.supported(it.id) }
            }
            AlertDialog.Builder(a)
                .setTitle("Chọn chủ đề")
                .setItems(available.map { it.first }.toTypedArray()) { _, i ->
                    val lessons =
                        SignDataRepository.getLessonsByTopic(available[i].second).filter {
                            V8Catalog.supported(it.id)
                        }
                    AlertDialog.Builder(a)
                        .setTitle(available[i].first)
                        .setItems(lessons.map { it.title }.toTypedArray()) { _, j ->
                            a.lessonId = lessons[j].id
                            a.topicId = lessons[j].topicId
                            a.go("HOC_SAN_SANG")
                        }
                        .show()
                }
                .show()
        }
        v.onTap(R.id.try_camera) { a.cameraPermissions(false) }
    }
}
