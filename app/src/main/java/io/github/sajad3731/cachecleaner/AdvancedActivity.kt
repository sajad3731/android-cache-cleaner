package io.github.sajad3731.cachecleaner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.format.DateUtils
import android.text.format.Formatter
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/** Cleaning service state, appearance, what Clean all skips, the reminder and the history. */
class AdvancedActivity : ThemedActivity() {
    private lateinit var prefs: Prefs
    private lateinit var serviceStatus: TextView
    private lateinit var serviceButton: MaterialButton
    private lateinit var skipAppsButton: MaterialButton
    private lateinit var scheduleNote: TextView
    private lateinit var historyTotal: TextView
    private lateinit var historyList: TextView

    private val io: ExecutorService = Executors.newSingleThreadExecutor()

    // The reminder is a notification: Android 13+ asks for it when the reminder is turned on.
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { showReminderNote() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_advanced)
        prefs = Prefs(this)
        findViewById<MaterialToolbar>(R.id.toolbar).setNavigationOnClickListener { finish() }

        serviceStatus = findViewById(R.id.serviceStatus)
        serviceButton = findViewById(R.id.serviceButton)
        skipAppsButton = findViewById(R.id.skipAppsButton)
        scheduleNote = findViewById(R.id.scheduleNote)
        historyTotal = findViewById(R.id.historyTotal)
        historyList = findViewById(R.id.historyList)

        setUpAppearance()
        setUpMinSize()
        setUpSchedule()
        skipAppsButton.setOnClickListener { chooseSkippedApps() }
        findViewById<MaterialButton>(R.id.privacyPolicyButton).setOnClickListener { Store.showPrivacyPolicy(this) }
        findViewById<MaterialButton>(R.id.storeListingButton).setOnClickListener { Store.openListing(this) }
        findViewById<MaterialButton>(R.id.clearHistoryButton).setOnClickListener {
            prefs.clearHistory()
            showHistory()
        }
        serviceButton.setOnClickListener {
            Store.showAccessibilityDisclosure(this, onTurnOn = {
                if (!Store.tryStart(this, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))) {
                    serviceStatus.setText(R.string.settings_unavailable)
                }
            })
        }
    }

    override fun onResume() {
        super.onResume()
        // The service or notifications may have been turned on or off in Settings.
        showService()
        showSkipped()
        showReminderNote()
        showHistory()
    }

    override fun onDestroy() {
        io.shutdownNow()
        super.onDestroy()
    }

    private fun showService() {
        val on = CacheCleanerService.isEnabled(this)
        serviceStatus.setText(if (on) R.string.service_on else R.string.service_off)
        serviceButton.visibility = if (on) View.GONE else View.VISIBLE
    }

    private fun showSkipped() {
        val skipped = prefs.excluded.size
        skipAppsButton.text = resources.getQuantityString(R.plurals.skip_apps_button, skipped, skipped)
    }

    private fun showReminderNote() {
        val blocked = prefs.schedule != Schedule.OFF && !ReminderJobService.canNotify(this)
        scheduleNote.setText(if (blocked) R.string.schedule_note_blocked else R.string.schedule_note)
    }

    private fun setUpAppearance() {
        val themes = listOf(
            R.id.themeSystem to ThemeMode.SYSTEM,
            R.id.themeLight to ThemeMode.LIGHT,
            R.id.themeDark to ThemeMode.DARK,
        )
        val group = findViewById<MaterialButtonToggleGroup>(R.id.themeGroup)
        group.check(themes.first { it.second == prefs.themeMode }.first)
        group.addOnButtonCheckedListener { _, id, checked ->
            val mode = themes.firstOrNull { it.first == id }?.second
            if (!checked || mode == null || mode == prefs.themeMode) return@addOnButtonCheckedListener
            prefs.themeMode = mode
            // AppCompat recreates open activities with the new night mode.
            Appearance.applyNightMode(prefs)
        }

        val languages = listOf(
            R.id.languageSystem to "",
            R.id.languageEnglish to "en",
            R.id.languageFarsi to "fa",
        )
        val current = AppCompatDelegate.getApplicationLocales().let { if (it.isEmpty) "" else it[0]?.language.orEmpty() }
        val languageGroup = findViewById<MaterialButtonToggleGroup>(R.id.languageGroup)
        languageGroup.check((languages.firstOrNull { it.second == current } ?: languages.first()).first)
        languageGroup.addOnButtonCheckedListener { _, id, checked ->
            val tag = languages.firstOrNull { it.first == id }?.second
            if (!checked || tag == null || tag == current) return@addOnButtonCheckedListener
            // AppCompat saves the choice and recreates open activities in the new language.
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }

        findViewById<MaterialSwitch>(R.id.pureBlackSwitch).apply {
            isChecked = prefs.pureBlack
            setOnCheckedChangeListener { _, checked ->
                prefs.pureBlack = checked
                recreate()
            }
        }
        findViewById<MaterialSwitch>(R.id.dynamicColorSwitch).apply {
            // Wallpaper colours exist from Android 12.
            val available = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && DynamicColors.isDynamicColorAvailable()
            visibility = if (available) View.VISIBLE else View.GONE
            this@AdvancedActivity.findViewById<View>(R.id.dynamicColorNote).visibility = visibility
            isChecked = prefs.dynamicColor
            setOnCheckedChangeListener { _, checked ->
                prefs.dynamicColor = checked
                recreate()
            }
        }
    }

    /** 0 to 50 MB in 1 MB steps; 0 cleans every size. */
    private fun setUpMinSize() {
        val value = findViewById<TextView>(R.id.minSizeValue)
        fun describe(mb: Int) = if (mb == 0) getString(R.string.min_size_any) else getString(R.string.min_size_mb, mb)
        val current = (prefs.minCleanBytes / Prefs.MB).toInt().coerceIn(0, Prefs.MAX_MIN_MB)
        value.text = describe(current)
        findViewById<Slider>(R.id.minSizeSlider).apply {
            valueTo = Prefs.MAX_MIN_MB.toFloat()
            this.value = current.toFloat()
            setLabelFormatter { describe(it.toInt()) }
            addOnChangeListener { _, mb, _ ->
                value.text = describe(mb.toInt())
                prefs.minCleanBytes = mb.toLong() * Prefs.MB
            }
        }
    }

    private fun setUpSchedule() {
        val options = listOf(
            R.id.scheduleOff to Schedule.OFF,
            R.id.scheduleDaily to Schedule.DAILY,
            R.id.scheduleWeekly to Schedule.WEEKLY,
        )
        val group = findViewById<MaterialButtonToggleGroup>(R.id.scheduleGroup)
        group.check(options.first { it.second == prefs.schedule }.first)
        group.addOnButtonCheckedListener { _, id, checked ->
            val schedule = options.firstOrNull { it.first == id }?.second
            if (!checked || schedule == null || schedule == prefs.schedule) return@addOnButtonCheckedListener
            if (schedule != Schedule.OFF && needsNotificationPermission()) {
                val previousId = options.first { it.second == prefs.schedule }.first
                MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.reminder_permission_title)
                    .setMessage(R.string.reminder_permission_message)
                    .setPositiveButton(R.string.allow) { _, _ ->
                        applySchedule(schedule)
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    .setNegativeButton(R.string.not_now) { _, _ -> group.check(previousId) }
                    .setOnCancelListener { group.check(previousId) }
                    .show()
                return@addOnButtonCheckedListener
            }
            applySchedule(schedule)
        }
    }

    private fun applySchedule(schedule: Schedule) {
        prefs.schedule = schedule
        ReminderJobService.apply(this)
        if (schedule == Schedule.OFF) ReminderJobService.cancel(this)
        showReminderNote()
    }

    private fun needsNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    private fun chooseSkippedApps() {
        skipAppsButton.isEnabled = false
        io.execute {
            val apps = CacheScanner(this).appLabels()
            runOnUiThread {
                skipAppsButton.isEnabled = true
                if (!isFinishing && !isDestroyed) showSkipDialog(apps)
            }
        }
    }

    private fun showSkipDialog(apps: List<Pair<String, String>>) {
        val chosen = prefs.excluded.toMutableSet()
        val labels = apps.map { it.second }.toTypedArray()
        val checked = apps.map { it.first in chosen }.toBooleanArray()
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.skip_dialog_title)
            .setMultiChoiceItems(labels, checked) { _, which, isChecked ->
                if (isChecked) chosen.add(apps[which].first) else chosen.remove(apps[which].first)
            }
            .setPositiveButton(R.string.save) { _, _ ->
                prefs.excluded = chosen
                showSkipped()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showHistory() {
        val history = prefs.history()
        if (history.isEmpty()) {
            historyTotal.visibility = View.GONE
            historyList.setText(R.string.history_empty)
            return
        }
        val total = history.filter { it.freedBytes > 0 }.sumOf { it.freedBytes }
        historyTotal.visibility = View.VISIBLE
        historyTotal.text = getString(R.string.history_total, Formatter.formatFileSize(this, total))
        historyList.text = history.joinToString("\n") { describe(it) }
    }

    private fun describe(entry: HistoryEntry): String {
        val parts = mutableListOf(
            DateUtils.formatDateTime(
                this,
                entry.time,
                DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
            )
        )
        if (entry.freedBytes >= 0) parts += Formatter.formatFileSize(this, entry.freedBytes)
        parts += resources.getQuantityString(R.plurals.history_apps, entry.apps, entry.apps)
        if (entry.outcome == Outcome.STOPPED) parts += getString(R.string.history_stopped)
        if (entry.fromReminder) parts += getString(R.string.history_from_reminder)
        return parts.joinToString(" · ")
    }
}
