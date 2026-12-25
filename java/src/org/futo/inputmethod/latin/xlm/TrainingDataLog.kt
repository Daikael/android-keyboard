package org.futo.inputmethod.latin.xlm

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.futo.inputmethod.latin.uix.isDirectBootUnlocked
import java.io.File

@Serializable
data class HistoryLogForTraining(
    val key: String, // (committedNgramCtx + word), used for unlearning

    val priorContext: String,
    val ngramContext: String,
    val misspelledWord: String?, // null if word was not misspelled but was chosen prediction
    val committedWord: String,

    val importance: Int, // 0 if autocorrected, 1 if manually selected, 3 if third option,

    val locale: String,

    val timeStamp: Long
)

internal const val HISTORY_LOG_FILE_NAME = "historyLog.json"
internal const val MAX_HISTORY_LOG_ENTRIES = 4000

internal fun historyLogFile(context: Context): File = File(context.filesDir, HISTORY_LOG_FILE_NAME)

internal fun legacyHistoryLogFile(context: Context): File = File(context.cacheDir, HISTORY_LOG_FILE_NAME)

internal fun trimHistoryLog(
    log: List<HistoryLogForTraining>,
    maxEntries: Int = MAX_HISTORY_LOG_ENTRIES
): List<HistoryLogForTraining> {
    if(maxEntries <= 0) return emptyList()
    if(log.size <= maxEntries) return log
    return log.takeLast(maxEntries)
}

fun saveHistoryLogBackup(context: Context, log: List<HistoryLogForTraining>) {
    if(!context.isDirectBootUnlocked) return

    val trimmed = trimHistoryLog(log)
    val json = Json.encodeToString(trimmed)

    val file = historyLogFile(context)
    file.writeText(json)

    val legacy = legacyHistoryLogFile(context)
    if(legacy.exists()) {
        legacy.delete()
    }
}

fun loadHistoryLogBackup(context: Context, to: MutableList<HistoryLogForTraining>) {
    if(!context.isDirectBootUnlocked) return

    try {
        val file = historyLogFile(context)
        val legacy = legacyHistoryLogFile(context)
        val source = when {
            file.exists() -> file
            legacy.exists() -> legacy
            else -> return
        }

        val reader = source.bufferedReader()
        val inputString = reader.use { it.readText() }

        val data = Json.decodeFromString<List<HistoryLogForTraining>>(inputString)

        to.clear()
        to.addAll(trimHistoryLog(data))

        if(source == legacy) {
            saveHistoryLogBackup(context, to)
        }
    } catch(e: Exception) {
        e.printStackTrace()
    }
}
