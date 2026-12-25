package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_sos.xml  —  SOS khẩn cấp, gọi hỗ trợ và chia sẻ vị trí
// khiemthinh_mau_sos.xml  —  Thẻ số điện thoại hỗ trợ trên trang SOS

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.ute.signlearnai.*

internal object KhiemThinhSOS {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_sos)
        val text = v.bind<TextView>(R.id.location)
        val numbers = v.bind<LinearLayout>(R.id.numbers)
        v.onTap(R.id.speak) {
            a.speak("Tôi là người khiếm thính. Tôi cần giúp đỡ. Vui lòng hỗ trợ tôi.")
        }
        v.onTap(R.id.close) { a.back() }
        listOf("113 · Công an" to "113", "114 · Cứu hỏa" to "114", "115 · Cấp cứu" to "115")
            .forEach { (label, num) ->
                numbers.feature(
                    label,
                    "Mở trình quay số · không tự gọi điện",
                    "☎",
                    R.layout.khiemthinh_mau_sos,
                ) {
                    a.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$num")))
                }
            }

        var coords = ""
        v.onTap(R.id.locate) {
            val fine =
                ContextCompat.checkSelfPermission(a, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
            val coarse =
                ContextCompat.checkSelfPermission(a, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
            if (!fine && !coarse) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    a,
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                    115,
                )
                Toast.makeText(
                        a,
                        "Đã hỏi quyền. Nhấn lại để đọc vị trí khi được cấp.",
                        Toast.LENGTH_LONG,
                    )
                    .show()
            } else
                try {
                    val manager =
                        a.getSystemService(android.content.Context.LOCATION_SERVICE)
                            as LocationManager
                    @Suppress("MissingPermission")
                    val pos =
                        manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    if (pos != null) {
                        coords = "${pos.latitude},${pos.longitude}"
                        text.text = "Vị trí gần nhất: $coords (có thể không chính xác)"
                    } else text.text = "Chưa có vị trí. Bật GPS và thử lại."
                } catch (e: Exception) {
                    text.text = "Không đọc được vị trí: ${e.localizedMessage}"
                }
        }
        v.onTap(R.id.share) {
            val msg =
                "Tôi là người khiếm thính. Tôi cần giúp đỡ." +
                    if (coords.isNotEmpty()) "\nVị trí gần nhất: https://maps.google.com/?q=$coords"
                    else ""
            a.startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, msg)
                    },
                    "Chọn ứng dụng gửi SOS",
                )
            )
        }
    }
}
