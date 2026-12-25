package com.ute.signlearnai

/** Thực sự ảnh hưởng ngưỡng nhận dạng camera, lưu theo tài khoản. */
object NguongNhanDien {
    private fun prefs(c: android.content.Context): android.content.SharedPreferences {
        val uid =
            requireNotNull(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid)
        return c.getSharedPreferences("dieu_khien_camera_44_$uid", 0)
    }

    fun get(c: android.content.Context) = prefs(c).getInt("nguong", 80).coerceIn(65, 95)

    fun set(c: android.content.Context, value: Int) {
        prefs(c).edit().putInt("nguong", value.coerceIn(65, 95)).apply()
    }
}
