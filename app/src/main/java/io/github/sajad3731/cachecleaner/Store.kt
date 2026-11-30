package io.github.sajad3731.cachecleaner

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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

    /** The full policy, inside the app. Closing it leaves the screen underneath untouched. */
    fun showPrivacyPolicy(context: Context) {
        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.privacy_policy_title)
            .setMessage(R.string.privacy_policy_content)
            .setPositiveButton(R.string.close, null)
            .setNeutralButton(R.string.view_online_policy) { _, _ ->
                if (!tryStart(context, Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.privacy_policy_url))))) {
                    Toast.makeText(context, R.string.privacy_link_unavailable, Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    /**
     * Prominent disclosure shown before any data is read. Only the Agree button counts as
     * consent: Back, outside taps and Home leave it unanswered; Decline closes the app.
     */
    fun showPrivacyConsent(context: Context, onAccept: () -> Unit, onDecline: () -> Unit) {
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.consent_title)
            .setMessage(R.string.consent_message)
            .setCancelable(false)
            .setPositiveButton(R.string.consent_agree) { _, _ -> onAccept() }
            .setNegativeButton(R.string.consent_decline) { _, _ -> onDecline() }
            .setNeutralButton(R.string.consent_read_policy, null)
            .create()
        dialog.setOnShowListener {
            // Keep the disclosure up while the policy is read.
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener { showPrivacyPolicy(context) }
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
