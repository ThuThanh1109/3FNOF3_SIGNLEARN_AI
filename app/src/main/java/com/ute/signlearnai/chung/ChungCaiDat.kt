package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_caidat.xml  —  Cài đặt âm thanh, rung và độ nhạy camera

import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.ute.signlearnai.*

internal object ChungCaiDat {
    @Suppress("DEPRECATION")
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_caidat)
        v.onTap(R.id.faq) { a.go("CHUNG_FAQ") }
        v.onTap(R.id.offline) { a.go("POP_OFFLINE") }
        listOf(R.id.sound to "sound", R.id.vibration to "vibration").forEach { (id, key) ->
            v.bind<Switch>(id).apply {
                isChecked = AppProgress.boolean(a, key, true)
                setOnCheckedChangeListener { _, checked ->
                    AppProgress.saveBoolean(a, key, checked)
                }
            }
        }
        val label = v.bind<TextView>(R.id.threshold)
        label.text = "Mức hiện tại: ${NguongNhanDien.get(a)} / 100"
        v.bind<SeekBar>(R.id.slider).apply {
            this.max = 30
            this.progress = NguongNhanDien.get(a) - 65
            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) {
                            NguongNhanDien.set(a, p + 65)
                            label.text = "Mức hiện tại: ${p+65} / 100"
                        }
                    }

                    override fun onStartTrackingTouch(s: SeekBar?) {}

                    override fun onStopTrackingTouch(s: SeekBar?) {}
                }
            )
        }
    }
}
