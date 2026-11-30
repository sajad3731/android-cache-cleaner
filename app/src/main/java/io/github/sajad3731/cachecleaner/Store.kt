package io.github.sajad3731.cachecleaner

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Store links and shared system-settings helpers across activities. */
object Store {
    private const val BAZAAR_PACKAGE = "com.farsitel.bazaar"
    private const val EXTRA_FRAGMENT_ARG_KEY = ":settings:fragment_args_key"
    private const val EXTRA_SHOW_FRAGMENT_ARGS = ":settings:show_fragment_args"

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

    /**
     * The Accessibility disclosure, then Accessibility settings. From Android 13, Android may
     * block the switch for an app it calls sideloaded until "Allow restricted settings" is
     * picked from the app's own App info page, so the dialog also leads there.
     * [onUnavailable] runs when Settings refused to open.
     */
    fun showAccessibilityDisclosure(context: Context, onUnavailable: () -> Unit) {
        val body = LayoutInflater.from(context).inflate(R.layout.dialog_accessibility, null)
        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.enable_title)
            .setView(body)
            .setPositiveButton(R.string.enable_turn_on) { _, _ ->
                if (!openAccessibilitySettings(context)) onUnavailable()
            }
            .setNegativeButton(R.string.not_now, null)
            .show()
        val appInfo = body.findViewById<View>(R.id.disclosureAppInfo)
        // Restricted settings exist from Android 13, and Play installs are never restricted.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && BuildConfig.STORE != "play") {
            appInfo.setOnClickListener {
                dialog.dismiss()
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null),
                )
                if (!tryStart(context, intent)) onUnavailable()
            }
        } else {
            appInfo.visibility = View.GONE
        }
    }

    /**
     * The per-service details page is reserved for system apps, so this opens the list. The
     * fragment arguments make AOSP-based Settings scroll to and highlight this app's row;
     * Settings that do not know them just ignore them.
     */
    private fun openAccessibilitySettings(context: Context): Boolean {
        val service = ComponentName(context, CacheCleanerService::class.java).flattenToString()
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            .putExtra(EXTRA_FRAGMENT_ARG_KEY, service)
            .putExtra(EXTRA_SHOW_FRAGMENT_ARGS, Bundle().apply { putString(EXTRA_FRAGMENT_ARG_KEY, service) })
        return tryStart(context, intent)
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
