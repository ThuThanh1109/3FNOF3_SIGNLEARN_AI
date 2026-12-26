package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_chitietbaihoc.xml  —  Chi tiết bài học, video và hướng dẫn từng bước
// nghoc_mau_video.xml  —  Video mẫu và nút phát hoặc tạm dừng
// nghoc_mau_sodo.xml  —  Khung sơ đồ động tác và nguồn tham khảo
// nghoc_mau_dongtac.xml  —  Một hình động tác và lời hướng dẫn
// nghoc_mau_anhchude.xml  —  Ảnh chủ đề thay cho video trong bài học
// nghoc_mau_buochoc.xml  —  Một bước hướng dẫn trong bài học

import android.net.Uri
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import com.ute.signlearnai.*

internal object NguoiHocChiTietBaiHoc {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_chitietbaihoc)
        val video = v.bind<LinearLayout>(R.id.media_holder)
        val steps = v.bind<LinearLayout>(R.id.steps)
        val save = v.bind<TextView>(R.id.save)
        val l = SignDataRepository.getLessonById(a.lessonId)
        v.label(R.id.page_title, l.title)
        v.label(R.id.page_desc, "${l.topicTitle} · ${l.levelLabel}")
        if (l.id in AppProgress.favorites(a)) save.text = "★  Đã lưu · Bỏ lưu"
        save.setOnClickListener {
            val added = AppProgress.toggleFavorite(a, l.id)
            save.text = if (added) "★  Đã lưu · Bỏ lưu" else "☆  Lưu ký hiệu yêu thích"
        }

        val raw = a.resources.getIdentifier(l.videoResName, "raw", a.packageName)
        val id = if (raw != 0) raw else if (l.id == "alpha_a") R.raw.sign_sample else 0
        v.label(
            R.id.media_type,
            when {
                id != 0 -> "VIDEO MẪU · ${l.durationText}"
                V8Catalog.rules(l.id) != null -> "SƠ ĐỒ TỪNG ĐỘNG TÁC"
                else -> "HƯỚNG DẪN BẰNG CHỮ"
            },
        )
        if (id != 0) {
            val playerView = video.inflateItem(R.layout.nghoc_mau_video)
            val vv = playerView.bind<VideoView>(R.id.video)
            vv.setVideoURI(Uri.parse("android.resource://${a.packageName}/$id"))
            val controller = android.widget.MediaController(a)
            controller.setAnchorView(vv)
            vv.setMediaController(controller)
            vv.setOnPreparedListener { player ->
                player.isLooping = true
                vv.seekTo(1)
            }
            vv.setOnErrorListener { _, _, _ ->
                Toast.makeText(a, "Không phát được video mẫu", Toast.LENGTH_SHORT).show()
                true
            }
            playerView.onTap(R.id.play) { if (vv.isPlaying) vv.pause() else vv.start() }
        } else {
            val entry = V8Catalog.entry(l.id)
            if (V8Catalog.rules(l.id) != null) {
                val diagram = video.inflateItem(R.layout.nghoc_mau_sodo)
                val poses = diagram.bind<LinearLayout>(R.id.poses)
                V8Catalog.rules(l.id)!!.forEachIndexed { i, stage ->
                    val art =
                        a.resources.getIdentifier("pose_${l.id}_${i+1}", "drawable", a.packageName)
                    val pose = poses.inflateItem(R.layout.nghoc_mau_dongtac)
                    pose.show(R.id.pose_image, art != 0)
                    if (art != 0)
                        pose.bind<ImageView>(R.id.pose_image).apply {
                            scaleType = ImageView.ScaleType.FIT_CENTER
                            setImageResource(art)
                            clipToOutline = true
                            contentDescription = stage.hint
                        }
                    pose.label(R.id.hint, "${i + 1}. ${stage.hint}")
                }
                diagram.show(R.id.region, entry != null)
                diagram.show(R.id.source, entry != null)
                diagram.show(R.id.no_source, entry == null)
                if (entry != null) {
                    diagram.label(R.id.region, "Tham khảo: ${entry.region}")
                    diagram.onTap(R.id.source) {
                        try {
                            a.startActivity(
                                android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    Uri.parse(entry.source),
                                )
                            )
                        } catch (_: Exception) {
                            Toast.makeText(a, "Không có ứng dụng mở liên kết", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }
            } else {
                val illustration = video.inflateItem(R.layout.nghoc_mau_anhchude)
                AnhChuDe.bind(illustration.bind(R.id.topic_image), l.topicId)
            }
        }
        l.steps.forEachIndexed { i, step ->
            val item = steps.inflateItem(R.layout.nghoc_mau_buochoc)
            item.label(R.id.step_title, "${(i + 1).toString().padStart(2, '0')}  ${step.title}")
            item.label(R.id.step_desc, step.description)
        }
        val supported = V8Catalog.supported(l.id)
        v.show(R.id.unsupported, !supported)
        v.show(R.id.experimental, supported && !V8Catalog.legacy(l.id))
        v.show(R.id.practice, supported)
        v.onTap(R.id.practice) { a.go("HOC_SAN_SANG") }
        if (AppProgress.viewed(a, l.id)) v.label(R.id.complete, "✓  Đã học · Xem tiếp")
        v.onTap(R.id.complete) { a.finishLesson() }
        v.show(R.id.uyen_chuahoc, AppProgress.viewed(a, l.id))

        v.onTap(R.id.uyen_chuahoc) {
            AppProgress.uncomplete(a, l.id)
            v.label(R.id.complete, "Đánh dấu đã học")
            v.show(R.id.uyen_chuahoc, false)
            Toast.makeText(a, "Đã chuyển sang chưa học", Toast.LENGTH_SHORT).show()
        }

    }
}
