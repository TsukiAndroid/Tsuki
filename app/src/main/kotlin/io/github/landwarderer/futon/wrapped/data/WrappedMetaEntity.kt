package io.github.landwarderer.futon.moonlog.data
import androidx.room.Entity
import androidx.room.PrimaryKey
/** Local flags for one-time Wrapped onboarding. */
@Entity(tableName = "wrapped_meta")
data class MoonlogMetaEntity(@PrimaryKey val key: String, val value: String)
