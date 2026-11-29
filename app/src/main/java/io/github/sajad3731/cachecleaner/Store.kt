package io.github.sajad3731.cachecleaner

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Store links and shared system-settings helpers across activities. */
object Store {
    private const val BAZAAR_PACKAGE = "com.farsitel.bazaar"

    val hasJunkCleaner: Boolean get() = BuildConfig.STORE != "play"

    fun openListing(context: Context) {
        val pkg = context.packageName
        val (appIntent, webUrl) = if (BuildConfig.STORE == "bazaar") {
            Intent(Intent.ACTION_VIEW, Uri.parse("bazaar://details?id=$pkg"))
                .setPackage(BAZAAR_PACKAGE) to "https://cafebazaar.ir/app/$pkg"
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")) to
                "https://play.google.com/store/apps/details?id=$pkg"
        }
        if (!tryStart(context, appIntent)) {
            tryStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)))
        }
    }

    fun showAccessibilityDisclosure(
        context: Context,
        onTurnOn: () -> Unit,
        fallbackPackage: String? = null,
        onOpenAppSettings: ((String) -> Unit)? = null,
    ) {
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.enable_title)
            .setMessage(R.string.enable_message)
            .setPositiveButton(R.string.enable_turn_on) { _, _ -> onTurnOn() }
            .setNegativeButton(R.string.not_now, null)
        if (fallbackPackage != null && onOpenAppSettings != null) {
            dialog.setNeutralButton(R.string.open_app_settings) { _, _ ->
                onOpenAppSettings(fallbackPackage)
            }
        }
        dialog.show()
    }

    fun tryStart(context: Context, intent: Intent): Boolean =
        try {
            context.startActivity(intent)
            true
        } catch (ignored: ActivityNotFoundException) {
            false
        } catch (ignored: SecurityException) {
            false
        }
}
