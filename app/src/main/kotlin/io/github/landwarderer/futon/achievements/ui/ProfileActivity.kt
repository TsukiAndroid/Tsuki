package io.github.landwarderer.futon.achievements.ui

import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.achievements.domain.AchievementCategory
import io.github.landwarderer.futon.achievements.domain.AchievementProgress
import io.github.landwarderer.futon.core.ui.BaseActivity
import io.github.landwarderer.futon.databinding.ActivityProfileBinding
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/** The reader's local profile: avatar, level and every achievement. */
@AndroidEntryPoint
class ProfileActivity : BaseActivity<ActivityProfileBinding>() {

    private val viewModel by viewModels<ProfileViewModel>()
    private lateinit var adapter: ProfileAdapter

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.setAvatar(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ActivityProfileBinding.inflate(layoutInflater))
        setDisplayHomeAsUp(isEnabled = true, showUpAsClose = false)

        adapter = ProfileAdapter(
            onEditName = ::showNameDialog,
            onChangePhoto = { pickImage.launch("image/*") },
        )
        viewBinding.recyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.filterNotNull().collect(::render) }
                launch {
                    viewModel.errors.collect { message ->
                        Snackbar.make(viewBinding.recyclerView, message, Snackbar.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onRestart() {
        super.onRestart()
        viewModel.refresh()
    }

    override fun onApplyWindowInsets(v: View, insets: WindowInsetsCompat): WindowInsetsCompat {
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        viewBinding.appbar.updatePadding(left = bars.left, top = bars.top, right = bars.right)
        viewBinding.recyclerView.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
        return WindowInsetsCompat.Builder(insets)
            .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
            .build()
    }

    private fun render(state: ProfileState) {
        val rows = ArrayList<ProfileRow>()
        rows += ProfileRow.Header(state)
        val byCategory = state.snapshot.items.groupBy { it.achievement.category }
        for (category in AchievementCategory.entries) {
            val items = byCategory[category].orEmpty()
            if (items.isEmpty()) continue
            rows += ProfileRow.Section(category, items.count { it.isUnlocked }, items.size)
            for (item in items.sortedWith(ACHIEVEMENT_ORDER)) {
                rows += ProfileRow.Entry(item)
            }
        }
        adapter.submit(rows)

        val fresh = state.snapshot.newlyUnlocked
        if (fresh.isNotEmpty()) {
            val text = if (fresh.size == 1) {
                getString(R.string.profile_unlocked_one, getString(fresh.first().titleRes))
            } else {
                getString(R.string.profile_unlocked_many, fresh.size)
            }
            Snackbar.make(viewBinding.recyclerView, text, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun showNameDialog(current: String) {
        val density = resources.displayMetrics.density
        val input = EditText(this).apply {
            setText(current)
            setSelection(text.length)
            hint = getString(R.string.profile_name_hint)
            maxLines = 1
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            filters = arrayOf(InputFilter.LengthFilter(24))
        }
        val container = FrameLayout(this).apply {
            val side = (24 * density).toInt()
            setPadding(side, (8 * density).toInt(), side, 0)
            addView(input)
        }
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.profile_edit_name)
            .setView(container)
            .setPositiveButton(R.string.profile_save) { _, _ -> viewModel.setName(input.text.toString()) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private companion object {
        /** Unlocked first, then the locked ones closest to completion, hidden ones last. */
        val ACHIEVEMENT_ORDER: Comparator<AchievementProgress> = compareByDescending<AchievementProgress> { it.isUnlocked }
            .thenBy { it.achievement.isHidden && !it.isUnlocked }
            .thenByDescending { if (it.isUnlocked) 0f else it.fraction }
    }
}
