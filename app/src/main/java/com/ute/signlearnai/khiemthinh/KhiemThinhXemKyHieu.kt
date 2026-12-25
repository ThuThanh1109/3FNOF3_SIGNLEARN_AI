package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_khongtimthay.xml  —  Thông báo không tìm thấy ký hiệu đã lưu
// khiemthinh_xemkyhieu.xml  —  Xem hoặc xóa ký hiệu đã lưu
// khiemthinh_mau_videocanhan.xml  —  Video của ký hiệu trong từ điển cá nhân

import android.widget.LinearLayout
import android.widget.VideoView
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*
import java.io.File

internal object KhiemThinhXemKyHieu {
    fun hienThi(a: ManHinhChinh) {
        val item = AppProgress.dictionary(a).optJSONObject(a.historyIndex)
        if (item == null) {
            a.showPage(R.layout.khiemthinh_khongtimthay).onTap(R.id.back) { a.go("KT_TU_DIEN") }
            return
        }
        val v = a.showPage(R.layout.khiemthinh_xemkyhieu)
        v.label(R.id.page_title, item.optString("name"))
        v.label(R.id.page_desc, "Ký hiệu cá nhân · ${item.optString("region")}")
        v.label(R.id.description, item.optString("description").ifBlank { "Chưa có ghi chú" })
        val path = item.optString("video")
        if (path.isNotBlank() && File(path).exists()) {
            v.show(R.id.no_video, false)
            val video =
                v.bind<LinearLayout>(R.id.video_holder).inflateItem(R.layout.khiemthinh_mau_videocanhan)
                    as VideoView
            video.setVideoPath(path)
            video.setOnPreparedListener { player ->
                player.isLooping = true
                video.start()
            }
        }
        v.onTap(R.id.copy) { SaoChepVanBan.saoChep(a, item.optString("name")) }
        v.onTap(R.id.delete) {
            AlertDialog.Builder(a)
                .setTitle("Xóa ký hiệu?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa") { _, _ ->
                    AppProgress.removeWord(a, a.historyIndex)
                    a.go("KT_TU_DIEN")
                }
                .show()
        }
    }
}
