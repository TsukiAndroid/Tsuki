package io.github.landwarderer.futon.explore.ui

import android.net.Uri
import android.text.InputType
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.core.view.MenuProvider
import androidx.fragment.app.FragmentManager
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.core.nav.AppRouter
import io.github.landwarderer.futon.customsource.ui.AddCustomSourceSheet
import io.github.landwarderer.futon.browsersource.ui.AddBrowserSourceSheet
import io.github.landwarderer.futon.customsource.ui.visualpicker.VisualRuleBuilderActivity
import io.github.landwarderer.futon.webviewsource.ui.AddWebViewSourceSheet

class ExploreMenuProvider(
        private val router: AppRouter,
        private val fragmentManager: FragmentManager,
        private val onFilterLanguages: () -> Unit,
) : MenuProvider {

        override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.opt_explore, menu)
        }

        override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                        R.id.action_filter_language -> {
                                onFilterLanguages()
                                true
                        }

                        R.id.action_manage -> {
                                router.openSourcesSettings()
                                true
                        }

                        R.id.action_add_custom_source -> {
                                AddCustomSourceSheet.newInstance()
                                        .show(fragmentManager, AddCustomSourceSheet.TAG)
                                true
                        }

                        R.id.action_manage_extensions -> {
                                router.openExtensions()
                                true
                        }

                        R.id.action_add_browser_source -> {
                                AddBrowserSourceSheet.newInstance()
                                        .show(fragmentManager, AddBrowserSourceSheet.TAG)
                                true
                        }

                        R.id.action_add_source_visually -> {
                                showVisualSourceUrlDialog()
                                true
                        }

                        R.id.action_manage_plugins -> {
                                router.openManagePlugins()
                                true
                        }

                        R.id.action_add_webview_source -> {
                                AddWebViewSourceSheet.newInstance()
                                        .show(fragmentManager, AddWebViewSourceSheet.TAG)
                                true
                        }

                        R.id.action_view_webview_sources -> {
                                router.openWebViewSourceList()
                                true
                        }

                        else -> false
                }
        }

        private fun showVisualSourceUrlDialog() {
                val context = fragmentManager.fragments.firstOrNull()?.context ?: return
                val urlInput = EditText(context).apply {
                        hint = "https://example.com"
                        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
                        setSingleLine(true)
                }

                AlertDialog.Builder(context)
                        .setTitle(R.string.visual_rule_builder_title)
                        .setMessage("Enter the website URL you want to build a visual source for.")
                        .setView(urlInput)
                        .setPositiveButton(android.R.string.ok) { _, _ ->
                                val enteredUrl = urlInput.text.toString().trim()
                                if (enteredUrl.isBlank()) return@setPositiveButton

                                val normalizedUrl = if (Uri.parse(enteredUrl).scheme.isNullOrBlank()) {
                                        "https://$enteredUrl"
                                } else {
                                        enteredUrl
                                }
                                val host = Uri.parse(normalizedUrl).host
                                if (host.isNullOrBlank()) {
                                        android.widget.Toast.makeText(
                                                context,
                                                "Please enter a valid website URL.",
                                                android.widget.Toast.LENGTH_SHORT,
                                        ).show()
                                        return@setPositiveButton
                                }

                                val sourceName = host.removePrefix("www.")
                                context.startActivity(
                                        VisualRuleBuilderActivity.createIntent(
                                                context,
                                                normalizedUrl,
                                                sourceName,
                                        )
                                )
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
        }
}
