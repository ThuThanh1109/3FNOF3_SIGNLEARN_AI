package com.ute.signlearnai

import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class SignScoreResult(
    val score: Int,
    val isPassed: Boolean,
    val feedback: String
)

object SignEvaluator {

    private data class Point2D(val x: Float, val y: Float)

    fun evaluateLetter(
        letter: String,
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int,
        passThreshold: Int = 75
    ): SignScoreResult {
        return when (letter.trim().uppercase()) {
            "A" -> evaluateLetterA(landmarks, imageWidth, imageHeight, passThreshold)
            "B" -> evaluateLetterB(landmarks, imageWidth, imageHeight, passThreshold)
            "C" -> evaluateLetterC(landmarks, imageWidth, imageHeight, passThreshold)
            "D" -> evaluateLetterD(landmarks, imageWidth, imageHeight, passThreshold)
            else -> SignScoreResult(0, false, "Chưa hỗ trợ chấm điểm cho chữ $letter")
        }
    }

    fun evaluateLetterA(
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int,
        passThreshold: Int = 75
    ): SignScoreResult {
        if (landmarks.size < 21 || imageWidth <= 0 || imageHeight <= 0) {
            return SignScoreResult(0, false, "Không phát hiện đủ 21 khớp tay")
        }

        val pts = toPixelPoints(landmarks, imageWidth, imageHeight)
        val wrist = pts[0]
        val middleMcp = pts[9]
        val palmSize = distance(wrist, middleMcp)
        if (palmSize < 1e-3f) return SignScoreResult(0, false, "Bàn tay quá nhỏ trong khung hình")

        val fingerIndices = listOf(
            Triple(5, 6, 8),
            Triple(9, 10, 12),
            Triple(13, 14, 16),
            Triple(17, 18, 20)
        )
        val fingerNames = listOf("ngón trỏ", "ngón giữa", "ngón áp út", "ngón út")

        val fingerScores = fingerIndices.map { (mcp, pip, tip) ->
            fingerCurlScore(pts[mcp], pts[pip], pts[tip], wrist)
        }
        val fingersMin = fingerScores.minOrNull() ?: 0f
        val curledFingersScore = 0.7f * fingerScores.average().toFloat() + 0.3f * fingersMin

        val thumbStraightCos = cosineSimilarity(
            Point2D(pts[3].x - pts[2].x, pts[3].y - pts[2].y),
            Point2D(pts[4].x - pts[3].x, pts[4].y - pts[3].y)
        )
        val thumbStraightScore = scoreMinBetter(thumbStraightCos, idealMin = 0.80f, failMax = 0.35f)

        val thumbUprightCos = cosineSimilarity(
            Point2D(middleMcp.x - wrist.x, middleMcp.y - wrist.y),
            Point2D(pts[4].x - pts[2].x, pts[4].y - pts[2].y)
        )
        val thumbUprightScore = scoreMinBetter(thumbUprightCos, idealMin = 0.65f, failMax = 0.15f)

        val distThumbToIndexSide = min(distance(pts[4], pts[5]), distance(pts[4], pts[6])) / palmSize
        val nearIndexScore = scoreMaxBetter(distThumbToIndexSide, idealMax = 0.75f, failMin = 1.15f)
        val notCrossedScore = if (distance(pts[4], pts[14]) > distance(pts[4], pts[6])) 1.0f else 0.4f
        val thumbPositionScore = 0.7f * nearIndexScore + 0.3f * notCrossedScore

        val finalScore = ((0.50f * curledFingersScore +
                0.15f * thumbStraightScore +
                0.20f * thumbUprightScore +
                0.15f * thumbPositionScore) * 100f).toInt().coerceIn(0, 100)
        val isPassed = finalScore >= passThreshold

        val feedback = when {
            isPassed -> "Tư thế chữ A chuẩn"
            fingersMin < 0.6f -> "Hãy gập gọn ${fingerNames[fingerScores.indexOf(fingersMin)]} vào lòng bàn tay"
            thumbStraightScore < 0.6f -> "Giữ ngón cái duỗi thẳng"
            thumbUprightScore < 0.6f || thumbPositionScore < 0.6f -> "Dựng ngón cái áp sát cạnh ngoài ngón trỏ"
            else -> "Điều chỉnh nắm tay gọn hơn một chút"
        }

        return SignScoreResult(finalScore, isPassed, feedback)
    }

    fun evaluateLetterB(
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int,
        passThreshold: Int = 75
    ): SignScoreResult {
        if (landmarks.size < 21 || imageWidth <= 0 || imageHeight <= 0) {
            return SignScoreResult(0, false, "Không phát hiện đủ 21 khớp tay")
        }

        val pts = toPixelPoints(landmarks, imageWidth, imageHeight)
        val wrist = pts[0]
        val palmSize = distance(wrist, pts[9])
        if (palmSize < 1e-3f) return SignScoreResult(0, false, "Bàn tay quá nhỏ trong khung hình")

        // 1. 4 ngón duỗi thẳng
        val fingerIndices = listOf(
            Triple(5, 6, 8),
            Triple(9, 10, 12),
            Triple(13, 14, 16),
            Triple(17, 18, 20)
        )
        val fingerNames = listOf("ngón trỏ", "ngón giữa", "ngón áp út", "ngón út")
        val extScores = fingerIndices.map { (mcp, pip, tip) ->
            fingerExtendScore(pts[mcp], pts[pip], pts[tip], wrist)
        }
        val minExt = extScores.minOrNull() ?: 0f
        val fourFingersStraight = 0.7f * extScores.average().toFloat() + 0.3f * minExt

        // 2. 4 ngón khép sát nhau (không xòe rộng)
        val gap1 = distance(pts[8], pts[12]) / palmSize
        val gap2 = distance(pts[12], pts[16]) / palmSize
        val gap3 = distance(pts[16], pts[20]) / palmSize
        val avgGap = (gap1 + gap2 + gap3) / 3f
        val fingersTogetherScore = scoreMaxBetter(avgGap, idealMax = 0.38f, failMin = 0.72f)

        // 3. Ngón cái gập vào lòng bàn tay (gần gốc ngón giữa/áp út)
        val thumbInPalmDist = min(distance(pts[4], pts[9]), distance(pts[4], pts[13])) / palmSize
        val thumbTuckedScore = scoreMaxBetter(thumbInPalmDist, idealMax = 0.45f, failMin = 0.90f)

        val finalScore = ((0.50f * fourFingersStraight +
                0.20f * fingersTogetherScore +
                0.30f * thumbTuckedScore) * 100f).toInt().coerceIn(0, 100)
        val isPassed = finalScore >= passThreshold

        val feedback = when {
            isPassed -> "Tư thế chữ B chuẩn"
            minExt < 0.6f -> "Hãy duỗi thẳng ${fingerNames[extScores.indexOf(minExt)]}"
            fingersTogetherScore < 0.6f -> "Khép sát 4 ngón tay lại với nhau"
            thumbTuckedScore < 0.6f -> "Gập ngón cái ngang vào lòng bàn tay"
            else -> "Giữ 4 ngón thẳng và khép gọn hơn"
        }

        return SignScoreResult(finalScore, isPassed, feedback)
    }

    fun evaluateLetterC(
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int,
        passThreshold: Int = 75
    ): SignScoreResult {
        if (landmarks.size < 21 || imageWidth <= 0 || imageHeight <= 0) {
            return SignScoreResult(0, false, "Không phát hiện đủ 21 khớp tay")
        }

        val pts = toPixelPoints(landmarks, imageWidth, imageHeight)
        val wrist = pts[0]
        val palmSize = distance(wrist, pts[9])
        if (palmSize < 1e-3f) return SignScoreResult(0, false, "Bàn tay quá nhỏ trong khung hình")

        // 1. 4 ngón uốn cong vừa phải tạo cung chữ C (không nắm chặt như A, không thẳng đứng như B)
        val fingerIndices = listOf(
            Triple(5, 6, 8),
            Triple(9, 10, 12),
            Triple(13, 14, 16),
            Triple(17, 18, 20)
        )
        val curveScores = fingerIndices.map { (mcp, pip, tip) ->
            val wristRatio = distance(pts[tip], wrist) / max(distance(pts[pip], wrist), 1e-3f)
            val curveCos = cosineSimilarity(
                Point2D(pts[pip].x - pts[mcp].x, pts[pip].y - pts[mcp].y),
                Point2D(pts[tip].x - pts[pip].x, pts[tip].y - pts[pip].y)
            )
            val ratioScore = scoreInRange(wristRatio, idealMin = 1.05f, idealMax = 1.38f, failLow = 0.85f, failHigh = 1.60f)
            val arcScore = scoreInRange(curveCos, idealMin = -0.10f, idealMax = 0.78f, failLow = -0.65f, failHigh = 0.96f)
            0.55f * ratioScore + 0.45f * arcScore
        }
        val fingersCurveScore = curveScores.average().toFloat()

        // 2. Khoảng mở miệng chữ C giữa đầu ngón cái (4) và đầu ngón trỏ (8)
        val thumbIndexGap = distance(pts[4], pts[8]) / palmSize
        val cOpeningScore = scoreInRange(
            thumbIndexGap,
            idealMin = 0.40f,
            idealMax = 1.05f,
            failLow = 0.16f,
            failHigh = 1.50f
        )

        // 3. Các đầu ngón chụm theo vòng cung tương đối đều
        val fingerCluster = (distance(pts[8], pts[12]) + distance(pts[12], pts[16])) / (2f * palmSize)
        val clusterScore = scoreMaxBetter(fingerCluster, idealMax = 0.42f, failMin = 0.80f)

        val finalScore = ((0.50f * fingersCurveScore +
                0.35f * cOpeningScore +
                0.15f * clusterScore) * 100f).toInt().coerceIn(0, 100)
        val isPassed = finalScore >= passThreshold

        val feedback = when {
            isPassed -> "Tư thế chữ C chuẩn"
            thumbIndexGap < 0.30f -> "Mở rộng khoảng cách giữa ngón cái và ngón trỏ một chút"
            thumbIndexGap > 1.15f -> "Khép bớt ngón cái và ngón trỏ tạo vòng cung chữ C"
            fingersCurveScore < 0.6f -> "Uốn cong đều 4 ngón tay thành hình vòng cung"
            else -> "Chụm nhẹ 4 ngón tay cùng hướng theo hình chữ C"
        }

        return SignScoreResult(finalScore, isPassed, feedback)
    }

    fun evaluateLetterD(
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int,
        passThreshold: Int = 75
    ): SignScoreResult {
        if (landmarks.size < 21 || imageWidth <= 0 || imageHeight <= 0) {
            return SignScoreResult(0, false, "Không phát hiện đủ 21 khớp tay")
        }

        val pts = toPixelPoints(landmarks, imageWidth, imageHeight)
        val wrist = pts[0]
        val palmSize = distance(wrist, pts[9])
        if (palmSize < 1e-3f) return SignScoreResult(0, false, "Bàn tay quá nhỏ trong khung hình")

        // 1. Ngón trỏ duỗi thẳng
        val indexStraightScore = fingerExtendScore(pts[5], pts[6], pts[8], wrist)

        // 2. Ngón giữa, áp út, út gập xuống
        val middleCurled = fingerCurlScore(pts[9], pts[10], pts[12], wrist)
        val ringCurled = fingerCurlScore(pts[13], pts[14], pts[16], wrist)
        val pinkyCurled = fingerCurlScore(pts[17], pts[18], pts[20], wrist)
        val otherFingersCurled = (0.25f * middleCurled + 0.375f * ringCurled + 0.375f * pinkyCurled)

        // 3. Đầu ngón cái (4) chạm vòng với ngón giữa (11/12) và tách khỏi đầu ngón trỏ (8)
        val thumbToMiddle = min(distance(pts[4], pts[12]), distance(pts[4], pts[11])) / palmSize
        val loopClosedScore = scoreMaxBetter(thumbToMiddle, idealMax = 0.42f, failMin = 0.85f)

        val finalScore = ((0.35f * indexStraightScore +
                0.35f * otherFingersCurled +
                0.30f * loopClosedScore) * 100f).toInt().coerceIn(0, 100)
        val isPassed = finalScore >= passThreshold

        val feedback = when {
            isPassed -> "Tư thế chữ D chuẩn"
            indexStraightScore < 0.6f -> "Giơ thẳng ngón trỏ hướng lên trên"
            loopClosedScore < 0.6f -> "Chạm đầu ngón cái vào đầu ngón giữa tạo vòng tròn"
            ringCurled < 0.6f || pinkyCurled < 0.6f -> "Gập gọn ngón áp út và ngón út xuống"
            else -> "Chỉnh vòng tròn giữa ngón cái và ngón giữa rõ hơn"
        }

        return SignScoreResult(finalScore, isPassed, feedback)
    }

    private fun toPixelPoints(
        landmarks: List<NormalizedLandmark>,
        imageWidth: Int,
        imageHeight: Int
    ): List<Point2D> {
        return landmarks.map { Point2D(it.x() * imageWidth, it.y() * imageHeight) }
    }

    private fun fingerCurlScore(mcp: Point2D, pip: Point2D, tip: Point2D, wrist: Point2D): Float {
        val wristRatio = distance(tip, wrist) / max(distance(pip, wrist), 1e-3f)
        val segRatio = distance(tip, mcp) / max(distance(pip, mcp), 1e-3f)
        val wristScore = scoreMaxBetter(wristRatio, idealMax = 0.98f, failMin = 1.28f)
        val segScore = scoreMaxBetter(segRatio, idealMax = 1.45f, failMin = 2.05f)
        return 0.6f * wristScore + 0.4f * segScore
    }

    private fun fingerExtendScore(mcp: Point2D, pip: Point2D, tip: Point2D, wrist: Point2D): Float {
        val wristRatio = distance(tip, wrist) / max(distance(pip, wrist), 1e-3f)
        val straightCos = cosineSimilarity(
            Point2D(pip.x - mcp.x, pip.y - mcp.y),
            Point2D(tip.x - pip.x, tip.y - pip.y)
        )
        val ratioScore = scoreMinBetter(wristRatio, idealMin = 1.35f, failMax = 1.05f)
        val straightScore = scoreMinBetter(straightCos, idealMin = 0.85f, failMax = 0.40f)
        return 0.55f * ratioScore + 0.45f * straightScore
    }

    private fun scoreMaxBetter(value: Float, idealMax: Float, failMin: Float): Float {
        if (value <= idealMax) return 1f
        if (value >= failMin) return 0f
        return (failMin - value) / (failMin - idealMax)
    }

    private fun scoreMinBetter(value: Float, idealMin: Float, failMax: Float): Float {
        if (value >= idealMin) return 1f
        if (value <= failMax) return 0f
        return (value - failMax) / (idealMin - failMax)
    }

    private fun scoreInRange(
        value: Float,
        idealMin: Float,
        idealMax: Float,
        failLow: Float,
        failHigh: Float
    ): Float {
        if (value in idealMin..idealMax) return 1f
        if (value <= failLow || value >= failHigh) return 0f
        return if (value < idealMin) {
            (value - failLow) / (idealMin - failLow)
        } else {
            (failHigh - value) / (failHigh - idealMax)
        }
    }

    private fun distance(a: Point2D, b: Point2D): Float {
        return hypot(a.x - b.x, a.y - b.y)
    }

    private fun cosineSimilarity(v1: Point2D, v2: Point2D): Float {
        val norm1 = hypot(v1.x, v1.y)
        val norm2 = hypot(v2.x, v2.y)
        if (norm1 < 1e-5f || norm2 < 1e-5f) return 0f
        return (v1.x * v2.x + v1.y * v2.y) / (norm1 * norm2)
    }
}