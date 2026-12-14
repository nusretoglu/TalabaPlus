package uz.buxdtu.talabaplus

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.PathInterpolator

/**
 * Ekranga kirish animatsiyasi: elementlar navbatma-navbat pastdan siljib, shaffoflikdan chiqadi.
 * Faqat transform va opacity o'zgaradi (layout qayta hisoblanmaydi).
 * Tizimda animatsiyalar o'chirilgan bo'lsa (Accessibility), hech narsa harakatlanmaydi.
 */
object EntranceMotion {

    private const val DURATION_MS = 480L
    private const val STAGGER_MS = 70L
    private const val ORBIT_PERIOD_MS = 24_000L
    private val emphasizedDecelerate = PathInterpolator(0.05f, 0.7f, 0.1f, 1f)

    fun isEnabled(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled()
        }
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        return scale > 0f
    }

    fun play(views: List<View>) {
        if (views.isEmpty() || !isEnabled(views.first().context)) return
        val offset = views.first().resources.displayMetrics.density * 24f
        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = offset
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * STAGGER_MS)
                .setDuration(DURATION_MS)
                .setInterpolator(emphasizedDecelerate)
                .withLayer()
                .start()
        }
    }

    /** Logotip atrofidagi orbitaning sekin aylanishi. Qaytarilgan animatorni onStop'da to'xtatish kerak. */
    fun startOrbit(view: View): ObjectAnimator? {
        if (!isEnabled(view.context)) return null
        return ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 360f).apply {
            duration = ORBIT_PERIOD_MS
            interpolator = LinearInterpolator()
            repeatCount = ValueAnimator.INFINITE
            start()
        }
    }
}
