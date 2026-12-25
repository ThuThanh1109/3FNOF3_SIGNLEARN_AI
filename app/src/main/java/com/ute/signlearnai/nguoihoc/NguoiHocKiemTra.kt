package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_kiemtra.xml  —  Bài kiểm tra nhanh 10 câu
// nghoc_mau_dapandachon.xml  —  Đáp án đang được chọn trong bài kiểm tra
// nghoc_mau_dapan.xml  —  Đáp án chưa được chọn trong bài kiểm tra

import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocKiemTra {
    fun hienThi(a: ManHinhChinh) {

        val names = listOf("A", "B", "C", "D")
        if (a.quizIndex !in 0..9) {
            a.startQuiz()
            return
        }
        val letter = a.quizLetters[a.quizIndex]
        val l = SignDataRepository.getLessonById("alpha_${letter.lowercase()}")
        val step = l.steps[a.quizIndex % l.steps.size]
        val v = a.showPage(R.layout.nghoc_kiemtra)
        val options = v.bind<LinearLayout>(R.id.options)
        v.label(R.id.page_desc, "Câu ${a.quizIndex+1} / 10    •    Bảng chữ cái A–D")
        v.setProgressValue(R.id.quiz_progress, a.quizIndex + 1, 10)
        v.label(R.id.question, step.description)
        names.forEach { choice ->
            val selected = a.selectedQuizAnswer == choice
            val opt =
                options.inflateItem(
                    if (selected) R.layout.nghoc_mau_dapandachon else R.layout.nghoc_mau_dapan
                )
            opt.label(R.id.answer, "Chữ $choice")
            opt.setOnClickListener {
                a.selectedQuizAnswer = choice
                a.draw()
            }
        }
        v.onTap(R.id.check_answer) {
            if (a.selectedQuizAnswer.isBlank())
                Toast.makeText(a, "Chọn một đáp án trước khi tiếp tục", Toast.LENGTH_SHORT).show()
            else {
                val correct = a.selectedQuizAnswer == letter
                if (correct) a.quizScore++
                AlertDialog.Builder(a)
                    .setTitle(if (correct) "✓ Chính xác" else "Chưa chính xác")
                    .setMessage("Đáp án đúng là chữ $letter.\n\n${step.description}")
                    .setPositiveButton(if (a.quizIndex == 9) "Xem điểm" else "Câu tiếp theo") { _, _
                        ->
                        a.quizIndex++
                        a.selectedQuizAnswer = ""
                        if (a.quizIndex == 10) {
                            AppProgress.saveQuiz(a, a.quizScore)
                            AppProgress.markStudy(a)
                            a.quizFinished = true
                            a.go("HOC_HOAN_THANH")
                        } else a.draw()
                    }
                    .setCancelable(false)
                    .show()
            }
        }
        v.onTap(R.id.quit) { a.go("POP_THOAT_KIEM_TRA") }
    }
}
