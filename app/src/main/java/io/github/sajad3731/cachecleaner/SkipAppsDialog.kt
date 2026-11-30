package io.github.sajad3731.cachecleaner

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.AccessibilityDelegateCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

/**
 * Picks the apps Clean all skips: searchable, with icons, skipped apps first. Save hands the
 * new set to [onSave]; Cancel and Back keep the old one.
 */
object SkipAppsDialog {
    fun show(context: Context, apps: List<SkipCandidate>, skipped: Set<String>, onSave: (Set<String>) -> Unit) {
        val chosen = skipped.toMutableSet()
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_skip_apps, null)
        val list = view.findViewById<RecyclerView>(R.id.skipList)
        val empty = view.findViewById<TextView>(R.id.skipEmpty)
        val adapter = Adapter(apps, chosen)
        list.layoutManager = LinearLayoutManager(context)
        list.adapter = adapter
        // A dialog sizes a list to its content; a fixed height keeps the search field in place.
        list.layoutParams.height = (context.resources.displayMetrics.heightPixels * LIST_HEIGHT).toInt()

        view.findViewById<TextInputEditText>(R.id.skipSearch).doAfterTextChanged { text ->
            adapter.filter(text?.toString().orEmpty())
            empty.visibility = if (adapter.itemCount == 0) View.VISIBLE else View.GONE
        }

        MaterialAlertDialogBuilder(context)
            .setTitle(R.string.skip_dialog_title)
            .setView(view)
            .setPositiveButton(R.string.save) { _, _ -> onSave(chosen) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private class Adapter(
        private val all: List<SkipCandidate>,
        private val chosen: MutableSet<String>,
    ) : RecyclerView.Adapter<Adapter.Holder>() {
        private var shown = all

        // Every keystroke can change the whole list.
        @Suppress("NotifyDataSetChanged")
        fun filter(query: String) {
            val q = query.trim().lowercase()
            shown = if (q.isEmpty()) all else all.filter {
                q in it.label.lowercase() || q in it.packageName.lowercase()
            }
            notifyDataSetChanged()
        }

        override fun getItemCount() = shown.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_skip_app, parent, false))

        override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(shown[position])

        inner class Holder(private val row: View) : RecyclerView.ViewHolder(row) {
            private val icon: ImageView = row.findViewById(R.id.skipIcon)
            private val label: TextView = row.findViewById(R.id.skipLabel)
            private val check: CheckBox = row.findViewById(R.id.skipCheck)

            fun bind(app: SkipCandidate) {
                icon.setImageDrawable(app.icon)
                label.text = app.label
                check.isChecked = app.packageName in chosen
                row.setOnClickListener {
                    if (!chosen.add(app.packageName)) chosen.remove(app.packageName)
                    check.isChecked = app.packageName in chosen
                }
                // The row is the control, so screen readers hear one checkbox with the app's name.
                ViewCompat.setAccessibilityDelegate(row, object : AccessibilityDelegateCompat() {
                    override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfoCompat) {
                        super.onInitializeAccessibilityNodeInfo(host, info)
                        info.className = CheckBox::class.java.name
                        info.isCheckable = true
                        info.isChecked = app.packageName in chosen
                    }
                })
            }
        }
    }

    /** Share of the screen height the app list takes. */
    private const val LIST_HEIGHT = 0.5f
}
