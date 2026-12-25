package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_tudien.xml  —  Từ điển cá nhân và ký hiệu cộng đồng
// khiemthinh_mau_tudiencongdong.xml  —  Khung tải ký hiệu cộng đồng

import android.content.Intent
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object KhiemThinhTuDien {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_tudien)
        val search = v.bind<EditText>(R.id.search)
        val list = v.bind<LinearLayout>(R.id.dictionary)
        v.onTap(R.id.new_sign) { a.go("KT_THEM_KY_HIEU") }
        fun show(q: String) {
            list.removeAllViews()
            val arr = AppProgress.dictionary(a)
            var count = 0
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val title = item.optString("name")
                if (!title.contains(q, true)) continue
                count++
                val index = i
                list.feature(
                    title,
                    "${item.optString("region")} · ${if(item.optString("video").isNotEmpty())"Có video" else "Ghi chú"}",
                    "▤",
                    bottom = 9,
                ) {
                    a.historyIndex = index
                    a.go("KT_XEM_KY_HIEU")
                }
            }
            if (count == 0) list.message("Chưa có ký hiệu nào phù hợp. Hãy thêm một mục mới.")
        }
        show("")
        search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    show(s?.toString()?.trim().orEmpty())
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
        v.onTap(R.id.published) {
            val temp = list.inflateItem(R.layout.khiemthinh_mau_tudiencongdong) as LinearLayout
            a.db
                .collection("custom_signs")
                .whereEqualTo("status", "PUBLISHED")
                .limit(30)
                .get()
                .addOnSuccessListener { snapshot ->
                    temp.removeAllViews()
                    if (snapshot.isEmpty) temp.message("Chưa có ký hiệu cộng đồng được xuất bản.")
                    for (doc in snapshot.documents) temp.feature(
                        doc.getString("title") ?: "Ký hiệu",
                        doc.getString("region") ?: "Chưa xác định",
                        "▶",
                        bottom = 7,
                    ) {
                        val url = doc.getString("videoUrl").orEmpty()
                        if (url.startsWith("https://"))
                            a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        else
                            AlertDialog.Builder(a)
                                .setTitle(doc.getString("title"))
                                .setMessage(doc.getString("description"))
                                .setPositiveButton("Đóng", null)
                                .show()
                    }
                }
                .addOnFailureListener { e ->
                    temp.removeAllViews()
                    temp.message("Không tải được Firestore: ${e.localizedMessage}", 12f, true)
                }
        }
    }
}
