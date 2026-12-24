package io.github.landwarderer.futon.achievements.ui

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import io.github.landwarderer.futon.R
import io.github.landwarderer.futon.achievements.domain.AchievementCategory
import io.github.landwarderer.futon.achievements.domain.AchievementProgress
import io.github.landwarderer.futon.databinding.ItemAchievementBinding
import io.github.landwarderer.futon.databinding.ItemProfileHeaderBinding
import io.github.landwarderer.futon.databinding.ItemProfileSectionBinding
import java.util.Locale
import kotlin.math.roundToInt

sealed interface ProfileRow {
    data class Header(val state: ProfileState) : ProfileRow
    data class Section(val category: AchievementCategory, val unlocked: Int, val total: Int) : ProfileRow
    data class Entry(val progress: AchievementProgress) : ProfileRow
}

class ProfileAdapter(
    private val onEditName: (String) -> Unit,
    private val onChangePhoto: () -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var rows: List<ProfileRow> = emptyList()

    fun submit(newRows: List<ProfileRow>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = rows.size

    override fun getItemViewType(position: Int): Int = when (rows[position]) {
        is ProfileRow.Header -> TYPE_HEADER
        is ProfileRow.Section -> TYPE_SECTION
        is ProfileRow.Entry -> TYPE_ENTRY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderHolder(ItemProfileHeaderBinding.inflate(inflater, parent, false))
            TYPE_SECTION -> SectionHolder(ItemProfileSectionBinding.inflate(inflater, parent, false))
            else -> EntryHolder(ItemAchievementBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val row = rows[position]) {
            is ProfileRow.Header -> (holder as HeaderHolder).bind(row.state)
            is ProfileRow.Section -> (holder as SectionHolder).bind(row)
            is ProfileRow.Entry -> (holder as EntryHolder).bind(row.progress)
        }
    }

    private inner class HeaderHolder(
        private val binding: ItemProfileHeaderBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(state: ProfileState) {
            val context = itemView.context
            val snapshot = state.snapshot
            val level = snapshot.level
            val stats = snapshot.stats

            if (state.avatar != null) {
                binding.profileAvatar.setImageBitmap(state.avatar)
            } else {
                binding.profileAvatar.setImageResource(R.drawable.ic_user)
            }
            binding.profileName.text = state.name.ifBlank { context.getString(R.string.profile_default_name) }
            binding.profileRank.text = context.getString(
                R.string.profile_level_format,
                level.level,
            ) + " \u00B7 " + context.getString(RANK_TITLES[level.rankIndex.coerceIn(0, RANK_TITLES.lastIndex)])
            binding.profileXpBar.setProgressCompat((level.progress * 100f).roundToInt(), false)
            binding.profileXpText.text = context.getString(
                R.string.profile_xp_format,
                level.xpIntoLevel.toInt(),
                level.xpForLevel.toInt(),
            )

            binding.statChaptersValue.text = formatCount(stats.chapters)
            binding.statHoursValue.text = if (stats.minutes < 600) {
                String.format(Locale.getDefault(), "%.1f", stats.minutes / 60f)
            } else {
                (stats.minutes / 60).toString()
            }
            binding.statStreakValue.text = stats.currentStreak.toString()
            binding.statStreakSub.text = context.getString(R.string.profile_stat_best_streak, stats.bestStreak)
            binding.statLibraryValue.text = formatCount(stats.library)

            binding.profileAvatarFrame.setOnClickListener { onChangePhoto() }
            binding.profileEditName.setOnClickListener { onEditName(state.name) }
            binding.profileName.setOnClickListener { onEditName(state.name) }
        }
    }

    private class SectionHolder(
        private val binding: ItemProfileSectionBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: ProfileRow.Section) {
            binding.sectionTitle.setText(row.category.titleRes)
            binding.sectionCount.text = itemView.context.getString(
                R.string.profile_section_count,
                row.unlocked,
                row.total,
            )
        }
    }

    private class EntryHolder(
        private val binding: ItemAchievementBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(progress: AchievementProgress) {
            val context = itemView.context
            val achievement = progress.achievement
            val unlocked = progress.isUnlocked
            val concealed = achievement.isHidden && !unlocked

            binding.achievementMedal.setBackgroundResource(
                if (unlocked) R.drawable.bg_achievement_medal_unlocked else R.drawable.bg_achievement_medal_locked,
            )
            binding.achievementEmoji.text = if (concealed) "\u2753" else achievement.emoji
            binding.achievementEmoji.alpha = if (unlocked) 1f else 0.45f

            if (concealed) {
                binding.achievementTitle.setText(R.string.profile_hidden_title)
                binding.achievementDesc.setText(R.string.profile_hidden_desc)
            } else {
                binding.achievementTitle.setText(achievement.titleRes)
                binding.achievementDesc.setText(achievement.descriptionRes)
            }

            binding.achievementProgress.isVisible = !unlocked && !concealed
            binding.achievementProgress.setProgressCompat((progress.fraction * 100f).roundToInt(), false)

            binding.achievementStatus.text = when {
                unlocked -> context.getString(
                    R.string.profile_unlocked_on,
                    DateUtils.formatDateTime(
                        context,
                        progress.unlockedAt ?: System.currentTimeMillis(),
                        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_YEAR,
                    ),
                )
                concealed -> ""
                else -> context.getString(R.string.profile_progress_format, progress.shownValue, achievement.target)
            }
            binding.achievementStatus.isVisible = binding.achievementStatus.text.isNotEmpty()
            binding.root.alpha = if (unlocked) 1f else 0.92f
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_SECTION = 1
        const val TYPE_ENTRY = 2

        val RANK_TITLES = intArrayOf(
            R.string.profile_rank_0,
            R.string.profile_rank_1,
            R.string.profile_rank_2,
            R.string.profile_rank_3,
            R.string.profile_rank_4,
            R.string.profile_rank_5,
        )

        fun formatCount(value: Int): String = when {
            value >= 10_000 -> String.format(Locale.getDefault(), "%.1fk", value / 1000f)
            else -> value.toString()
        }
    }
}
