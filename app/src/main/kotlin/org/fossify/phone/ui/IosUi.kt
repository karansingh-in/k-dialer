package org.fossify.phone.ui

import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.ViewPropertyAnimator
import android.view.animation.Interpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.annotation.StyleRes
import androidx.core.widget.TextViewCompat
import org.fossify.phone.R

/** Presentation-only helpers shared by the iOS-styled screens. */
object IosUi {
    fun dp(context: Context, value: Int): Int = (value * context.resources.displayMetrics.density).toInt()

    fun resolveColor(context: Context, @AttrRes attr: Int, fallback: Int): Int {
        val a = context.obtainStyledAttributes(intArrayOf(attr))
        return try {
            a.getColor(0, fallback)
        } finally {
            a.recycle()
        }
    }

    fun TextView.style(@StyleRes styleRes: Int) = TextViewCompat.setTextAppearance(this, styleRes)

    /** Light impact on keypad taps; the system/app haptic setting is respected. */
    fun View.tapHaptic(enabled: Boolean) {
        if (!enabled) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        } else {
            @Suppress("DEPRECATION")
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        }
    }

    fun View.selectionHaptic(enabled: Boolean) {
        if (!enabled) return
        @Suppress("DEPRECATION")
        performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
    }

    /** Spring-like, interruptible entrance used by sheets and revealed actions. */
    fun View.springIn(): ViewPropertyAnimator = animate()
        .alpha(1f)
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(260)
        .setInterpolator(SPRING)

    private val SPRING: Interpolator = OvershootInterpolator(0.8f)

    fun labelColor(context: Context) = resolveColor(context, R.attr.iosLabel, 0xFF000000.toInt())
    fun secondaryLabelColor(context: Context) = resolveColor(context, R.attr.iosSecondaryLabel, 0x99000000.toInt())
    fun tertiaryLabelColor(context: Context) = resolveColor(context, R.attr.iosTertiaryLabel, 0x4D000000.toInt())
    fun separatorColor(context: Context) = resolveColor(context, R.attr.iosSeparator, 0x4A3C3C43)
    fun backgroundColor(context: Context) = resolveColor(context, R.attr.iosSystemBackground, -1)
    fun groupedBackgroundColor(context: Context) =
        resolveColor(context, R.attr.iosSecondarySystemGroupedBackground, -1)
    fun blue(context: Context) = resolveColor(context, R.attr.iosBlue, 0xFF007AFF.toInt())
    fun green(context: Context) = resolveColor(context, R.attr.iosGreen, 0xFF34C759.toInt())
    fun red(context: Context) = resolveColor(context, R.attr.iosRed, 0xFFFF3B30.toInt())
}
