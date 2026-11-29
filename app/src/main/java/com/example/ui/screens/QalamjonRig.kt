package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp

/**
 * Starter cutout rig from the approved pencil artwork.
 * Body, two arms, two eyes and mouth move independently.
 * This is real layer animation, NOT a 3D mesh or 100 manually authored clips.
 */
internal data class QalamjonCutout(
    val background: Bitmap,
    val body: Bitmap,
    val leftArm: Bitmap,
    val rightArm: Bitmap,
    val leftEye: Bitmap,
    val rightEye: Bitmap,
    val mouth: Bitmap
)

internal object QalamjonRigFactory {
    private const val REF_W = 1223f
    private const val REF_H = 580f
    private val bodyPoly = intArrayOf(
        171,105,174,83,185,67,204,50,242,38,299,40,346,55,377,78,
        393,100,409,125,415,164,407,203,416,255,423,335,417,392,
        402,437,374,489,343,547,328,545,293,499,266,466,248,436,
        232,394,220,343,209,293,201,247,191,213,176,191,168,157
    )
    private val leftPoly = intArrayOf(
        237,337,216,339,199,353,180,371,174,385,166,398,163,424,
        171,441,187,455,207,453,226,439,230,413,215,394,220,383,
        241,374,254,368,256,351,250,343
    )
    private val rightPoly = intArrayOf(
        414,333,430,337,445,345,465,362,470,376,485,389,492,410,
        487,436,474,448,456,457,437,444,433,423,434,402,447,388,
        430,374,418,366,406,349
    )
    private fun polygon(points: IntArray, w: Float, h: Float): Path {
        val p = Path()
        for (i in points.indices step 2) {
            val x = points[i] * w / REF_W
            val y = points[i + 1] * h / REF_H
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }
    private fun cut(
        source: Bitmap, bounds: Rect, poly: IntArray? = null, oval: RectF? = null
    ): Bitmap {
        val sw = source.width.toFloat()
        val sh = source.height.toFloat()
        val target = Bitmap.createBitmap(
            (bounds.width() * sw / REF_W).toInt().coerceAtLeast(1),
            (bounds.height() * sh / REF_H).toInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val c = Canvas(target)
        val x = bounds.left * sw / REF_W
        val y = bounds.top * sh / REF_H
        c.save()
        c.translate(-x, -y)
        if (poly != null) c.clipPath(polygon(poly, sw, sh))
        if (oval != null) {
            val scaled = RectF(
                oval.left * sw / REF_W, oval.top * sh / REF_H,
                oval.right * sw / REF_W, oval.bottom * sh / REF_H
            )
            val path = Path().apply { addOval(scaled, Path.Direction.CW) }
            c.clipPath(path)
        }
        c.drawBitmap(source, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        c.restore()
        return target
    }
    fun create(source: Bitmap): QalamjonCutout {
        val sw = source.width
        val sh = source.height
        val bg = source.copy(Bitmap.Config.ARGB_8888, true)
        val unionMask = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
        val maskCanvas = Canvas(unionMask)
        val white = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
        for (poly in listOf(bodyPoly, leftPoly, rightPoly)) {
            maskCanvas.drawPath(polygon(poly, sw.toFloat(), sh.toFloat()), white)
        }
        // Replace only the silhouette with interpolated purple wall/floor colors.
        // Maintains the original classroom frame and chalkboard as fixed background.
        val lo = (145f * sw / REF_W).toInt().coerceIn(0, sw - 1)
        val hi = (510f * sw / REF_W).toInt().coerceIn(0, sw - 1)
        for (y in 0 until sh) {
            val a = source.getPixel(lo, y)
            val b = source.getPixel(hi, y)
            for (x in lo..hi) {
                val maskA = AndroidColor.alpha(unionMask.getPixel(x, y))
                if (maskA == 0) continue
                val t = ((x - lo).toFloat() / (hi - lo).coerceAtLeast(1))
                val rr = (AndroidColor.red(a) * (1f - t) + AndroidColor.red(b) * t).toInt()
                val gg = (AndroidColor.green(a) * (1f - t) + AndroidColor.green(b) * t).toInt()
                val bb = (AndroidColor.blue(a) * (1f - t) + AndroidColor.blue(b) * t).toInt()
                val original = source.getPixel(x, y)
                val opacity = maskA / 255f
                bg.setPixel(x, y, AndroidColor.rgb(
                    (AndroidColor.red(original) * (1f-opacity) + rr*opacity).toInt(),
                    (AndroidColor.green(original) * (1f-opacity) + gg*opacity).toInt(),
                    (AndroidColor.blue(original) * (1f-opacity) + bb*opacity).toInt()
                ))
            }
        }
        val bodyBounds = Rect(162, 32, 430, 554)
        val body = cut(source, bodyBounds, bodyPoly).copy(Bitmap.Config.ARGB_8888, true)
        // Fill behind independently articulated facial features.
        val c = Canvas(body)
        val swBody = body.width / bodyBounds.width().toFloat()
        val shBody = body.height / bodyBounds.height().toFloat()
        fun clearFace(l: Float, top: Float, r: Float, bottom: Float, sampleX: Int, sampleY: Int) {
            val pixel = source.getPixel(
                (sampleX * sw / REF_W).toInt().coerceIn(0, sw - 1),
                (sampleY * sh / REF_H).toInt().coerceIn(0, sh - 1)
            )
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pixel }
            c.drawOval(
                (l - bodyBounds.left) * swBody, (top - bodyBounds.top) * shBody,
                (r - bodyBounds.left) * swBody, (bottom - bodyBounds.top) * shBody, paint
            )
        }
        clearFace(248f,225f,328f,319f,330,267)
        clearFace(352f,225f,420f,315f,344,282)
        clearFace(306f,306f,386f,347f,348,352)
        return QalamjonCutout(
            background = bg,
            body = body,
            leftArm = cut(source, Rect(157,331,263,462),leftPoly),
            rightArm = cut(source, Rect(400,327,499,464),rightPoly),
            leftEye = cut(source, Rect(244,221,333,326),
                oval=RectF(250f,227f,326f,319f)),
            rightEye = cut(source, Rect(345,221,426,322),
                oval=RectF(352f,227f,420f,315f)),
            mouth = cut(source, Rect(299,298,390,349),
                oval=RectF(305f,304f,383f,344f))
        )
    }
}

@Composable
internal fun QalamjonRig(
    motion: Qalamjon700.Preset,
    playing: Boolean,
    modifier: Modifier = Modifier,
    @DrawableRes sourceDrawable: Int = com.example.ui.R.drawable.qalamjon_classroom
) {
    val context = LocalContext.current
    val rig = remember(sourceDrawable) {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        QalamjonRigFactory.create(
            requireNotNull(BitmapFactory.decodeResource(context.resources, sourceDrawable, opts))
        )
    }
    val transition = rememberInfiniteTransition(label = "qalamjon-rig")
    val wave by transition.animateFloat(
        -1f,1f, infiniteRepeatable(tween(700, easing=FastOutSlowInEasing),
            RepeatMode.Reverse), label="arms"
    )
    val breathe by transition.animateFloat(
        -1f,1f, infiniteRepeatable(tween(1550, easing=FastOutSlowInEasing),
            RepeatMode.Reverse),label="body"
    )
    val blink by transition.animateFloat(
        1f,0.08f, infiniteRepeatable(
            keyframes {
                durationMillis=3200
                1f at 0
                1f at 2800
                .08f at 2940
                1f at 3090
            }, RepeatMode.Restart
        ),label="blink"
    )
    val mouth by transition.animateFloat(
        .75f,1.25f,infiniteRepeatable(tween(220),RepeatMode.Reverse),
        label="mouth"
    )
    val isTalk = playing && motion.gesture !in setOf(
        Qalamjon700.Gesture.LISTEN, Qalamjon700.Gesture.ASK
    )
    val isWriting = motion.gesture in setOf(
        Qalamjon700.Gesture.POINT,
        Qalamjon700.Gesture.WRITE,
        Qalamjon700.Gesture.COUNT
    )
    BoxWithConstraints(modifier.aspectRatio(1223f/580f)) {
        fun unit(v: Float): Dp = maxWidth * (v / 1223f)
        @Composable fun part(bitmap: Bitmap, x: Float, y: Float, width: Float, height: Float,
                             turn: Float = 0f, bob: Float = 0f,
                             eyeScale: Float = 1f, origin: TransformOrigin = TransformOrigin.Center) {
            Image(
                bitmap = bitmap.asImageBitmap(), contentDescription = null,
                modifier = Modifier.offset(x = unit(x), y = unit(y))
                    .size(unit(width),unit(height))
                    .graphicsLayer {
                        rotationZ = turn
                        translationY = unit(bob).toPx()
                        scaleY = eyeScale
                        transformOrigin = origin
                    },
                contentScale = ContentScale.FillBounds
            )
        }
        Image(
            bitmap=rig.background.asImageBitmap(),
            contentDescription="Sinfxona va interaktiv doska",
            modifier=Modifier.fillMaxSize(),
            contentScale=ContentScale.FillBounds
        )
        val activeBob = if (playing) breathe*3f else 0f
        val tilt = if (!playing) 0f else if (isWriting) 3f else breathe*1.3f
        // Parent group moves together; eyes and mouth retain face alignment.
        Box(
            Modifier.offset(x=unit(162f),y=unit(32f))
                .size(unit(268f),unit(522f))
                .graphicsLayer {
                    rotationZ = tilt
                    translationY = unit(activeBob).toPx()
                    transformOrigin = TransformOrigin(.5f,.56f)
                }
        ) {
            @Composable fun facePart(bitmap: Bitmap, x: Float, y: Float, w:Float, h:Float,
                                     sy:Float=1f) {
                Image(bitmap=bitmap.asImageBitmap(),contentDescription=null,
                    contentScale=ContentScale.FillBounds,
                    modifier=Modifier.offset(unit(x),unit(y)).size(unit(w),unit(h))
                        .graphicsLayer { scaleY=sy })
            }
            facePart(rig.body,0f,0f,268f,522f)
            facePart(rig.leftEye,82f,189f,89f,105f,
                if (playing) blink else 1f)
            facePart(rig.rightEye,183f,189f,81f,101f,
                if (playing) blink else 1f)
            facePart(rig.mouth,137f,266f,91f,51f,
                if (isTalk) mouth else .85f)
        }
        val leftTurn = if (!playing) 0f else when(motion.gesture) {
            Qalamjon700.Gesture.GREET, Qalamjon700.Gesture.CELEBRATE -> wave*22f-12f
            Qalamjon700.Gesture.EXPLAIN -> wave*8f
            else -> wave*3f
        }
        val rightTurn = if (!playing) 0f else when {
            isWriting -> -20f+wave*13f
            motion.gesture==Qalamjon700.Gesture.CELEBRATE -> wave*25f+10f
            else -> wave*7f
        }
        part(rig.leftArm,157f,331f,106f,131f,leftTurn,activeBob,
            origin=TransformOrigin(.83f,.18f))
        part(rig.rightArm,400f,327f,99f,137f,rightTurn,activeBob,
            origin=TransformOrigin(.14f,.18f))
    }
}
