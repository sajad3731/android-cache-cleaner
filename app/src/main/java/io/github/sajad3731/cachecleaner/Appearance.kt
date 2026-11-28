package io.github.sajad3731.cachecleaner

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.view.ContextThemeWrapper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.DynamicColorsOptions
import com.google.android.material.shape.ShapeAppearanceModel

/** Light, dark or system theme, pure black for OLED, and wallpaper colours. */
object Appearance {
    fun init(app: Application) {
        applyNightMode(Prefs(app))
        DynamicColors.applyToActivitiesIfAvailable(
            app,
            DynamicColorsOptions.Builder().setPrecondition { activity, _ -> Prefs(activity).dynamicColor }.build(),
        )
    }

    fun applyNightMode(prefs: Prefs) {
        AppCompatDelegate.setDefaultNightMode(
            when (prefs.themeMode) {
                ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
                ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
            }
        )
    }

    /** Settings that need an activity to be recreated when they change. */
    fun key(prefs: Prefs): String = "${prefs.pureBlack}/${prefs.dynamicColor}"

    fun isNight(context: Context): Boolean =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    /**
     * A themed context for views outside an activity (the cleaning overlay), following the same
     * theme choice, pure black and wallpaper colours as the app.
     */
    fun themedContext(context: Context): Context {
        val prefs = Prefs(context)
        val config = Configuration(context.resources.configuration)
        val nightBits = when (prefs.themeMode) {
            ThemeMode.SYSTEM -> config.uiMode and Configuration.UI_MODE_NIGHT_MASK
            ThemeMode.LIGHT -> Configuration.UI_MODE_NIGHT_NO
            ThemeMode.DARK -> Configuration.UI_MODE_NIGHT_YES
        }
        config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or nightBits
        var themed: Context = ContextThemeWrapper(context.createConfigurationContext(config), R.style.AppTheme)
        if (prefs.dynamicColor) themed = DynamicColors.wrapContextIfAvailable(themed)
        if (prefs.pureBlack && isNight(themed)) themed.theme.applyStyle(R.style.ThemeOverlay_CacheCleaner_PureBlack, true)
        return themed
    }
}

/**
 * Corner shapes of a segmented list: round outer corners at the ends of a block, small ones
 * between rows. Built once per list instead of once per bound row.
 */
class SegmentShapes(resources: Resources) {
    private val outer = resources.getDimension(R.dimen.list_corner_outer)
    private val inner = resources.getDimension(R.dimen.list_corner_inner)
    private val shapes = Array(4) { i ->
        val top = if (i and FIRST != 0) outer else inner
        val bottom = if (i and LAST != 0) outer else inner
        ShapeAppearanceModel.builder()
            .setTopLeftCornerSize(top).setTopRightCornerSize(top)
            .setBottomLeftCornerSize(bottom).setBottomRightCornerSize(bottom)
            .build()
    }

    fun of(first: Boolean, last: Boolean): ShapeAppearanceModel =
        shapes[(if (first) FIRST else 0) or (if (last) LAST else 0)]

    private companion object {
        const val FIRST = 1
        const val LAST = 2
    }
}

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        Appearance.init(this)
        ReminderJobService.ensureScheduled(this)
    }
}

/** Applies pure black and recreates itself when an appearance setting changed elsewhere. */
abstract class ThemedActivity : AppCompatActivity() {
    private var appliedKey = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        appliedKey = Appearance.key(prefs)
        // After super: AppCompat has resolved night mode and dynamic colours by now, and views
        // are not inflated yet, so this overlay still wins over both.
        if (prefs.pureBlack && Appearance.isNight(this)) {
            theme.applyStyle(R.style.ThemeOverlay_CacheCleaner_PureBlack, true)
            window.decorView.setBackgroundColor(android.graphics.Color.BLACK)
        }
    }

    override fun onResume() {
        super.onResume()
        if (Appearance.key(Prefs(this)) != appliedKey) recreate()
    }
}
