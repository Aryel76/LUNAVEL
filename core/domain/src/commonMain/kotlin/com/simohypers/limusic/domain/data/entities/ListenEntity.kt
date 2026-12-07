package com.simohypers.limusic.domain.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One play in the listening log, after desktop's `listens` table (#396): kept for good, the user's
 * own data rather than a cache. The song itself is the `song` row with the same [videoId].
 */
@Entity(
    tableName = "listens",
    indices = [
        Index(value = ["origin", "videoId", "playedAt"], unique = true),
        Index(value = ["playedAt"]),
    ],
)
data class ListenEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: String,
    /** Unix seconds, when it counted as a play. */
    val playedAt: Long,
    /** Seconds actually heard. Grows while the song plays on. */
    val secs: Long,
    /** The linked device the play came from; empty for this phone. Part of the key, so device
     * sync can merge plays without a later migration rebuilding the index. */
    @ColumnInfo(defaultValue = "''") val origin: String = "",
)
