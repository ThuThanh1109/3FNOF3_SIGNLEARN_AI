package com.ute.signlearnai

// Giao diện trong res/layout
// chung_chonvaitro.xml  —  Chọn vai trò trước khi đăng nhập

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

/** Chọn vai trò trước khi đăng nhập, dùng bố cục linh hoạt cho nhiều cỡ điện thoại. */
class ManHinhChonVaiTro : AppCompatActivity() {

    private val bg by lazy { getColor(R.color.intro_bg) }
    private var selectedRole = "LEARNER"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        selectedRole = savedInstanceState?.getString("selectedRole") ?: "LEARNER"
        buildScreen()
    }

    private fun buildScreen() {
        setContentView(R.layout.chung_chonvaitro)
        onTap(R.id.back) {
            startActivity(Intent(this, ManHinhChaoMung::class.java))
            finish()
        }
        onTap(R.id.learner_card) {
            selectedRole = "LEARNER"
            refreshSelection()
        }
        onTap(R.id.deaf_card) {
            selectedRole = "DEAF"
            refreshSelection()
        }
        onTap(R.id.next_role) { openLogin(selectedRole) }
        onTap(R.id.admin_login) { openLogin("ADMIN") }
        refreshSelection()
    }

    private fun refreshSelection() {
        val learnerSelected = selectedRole == "LEARNER"
        bind<View>(R.id.learner_card).isSelected = learnerSelected
        bind<View>(R.id.deaf_card).isSelected = !learnerSelected
        bind<View>(R.id.learner_check).visibility =
            if (learnerSelected) View.VISIBLE else View.INVISIBLE
        bind<View>(R.id.deaf_check).visibility =
            if (!learnerSelected) View.VISIBLE else View.INVISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("selectedRole", selectedRole)
        super.onSaveInstanceState(outState)
    }

    private fun openLogin(role: String) {
        startActivity(
            Intent(this, ManHinhXacThuc::class.java).apply {
                putExtra("vai_tro_da_chon", role)
            }
        )
    }
}
