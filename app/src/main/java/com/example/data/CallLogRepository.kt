package com.example.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CallLog
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CallDirection(val label: String) {
    INCOMING("Recebida"),
    OUTGOING("Efetuada"),
    MISSED("Perdida"),
    REJECTED("Rejeitada"),
    OTHER("Ligação")
}

data class CallLogItem(
    val id: String,
    val displayName: String,
    val number: String,
    val direction: CallDirection,
    val timestampMillis: Long,
    val formattedDate: String,
    val formattedDuration: String
)

class CallLogRepository(private val context: Context) {

    fun hasCallLogPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALL_LOG
        ) == PackageManager.PERMISSION_GRANTED

    suspend fun loadRecentCalls(limit: Int = 60): List<CallLogItem> = withContext(Dispatchers.IO) {
        if (!hasCallLogPermission()) return@withContext emptyList()

        val items = mutableListOf<CallLogItem>()
        val projection = arrayOf(
            CallLog.Calls._ID,
            CallLog.Calls.CACHED_NAME,
            CallLog.Calls.NUMBER,
            CallLog.Calls.TYPE,
            CallLog.Calls.DATE,
            CallLog.Calls.DURATION
        )

        val dateFmt = SimpleDateFormat("dd/MM HH:mm", Locale("pt", "BR"))

        runCatching {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                projection,
                null,
                null,
                "${CallLog.Calls.DATE} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(CallLog.Calls._ID)
                val nameIdx = cursor.getColumnIndex(CallLog.Calls.CACHED_NAME)
                val numIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER)
                val typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE)
                val dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE)
                val durIdx = cursor.getColumnIndex(CallLog.Calls.DURATION)

                while (cursor.moveToNext() && items.size < limit) {
                    val id = if (idIdx >= 0) cursor.getString(idIdx).orEmpty() else items.size.toString()
                    val number = if (numIdx >= 0) cursor.getString(numIdx).orEmpty().ifBlank { "Número privado" } else "Desconhecido"
                    val cachedName = if (nameIdx >= 0) cursor.getString(nameIdx)?.takeIf { it.isNotBlank() } else null
                    val rawType = if (typeIdx >= 0) cursor.getInt(typeIdx) else 0
                    val dateMs = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                    val durationSec = if (durIdx >= 0) cursor.getLong(durIdx) else 0L

                    val direction = when (rawType) {
                        CallLog.Calls.INCOMING_TYPE -> CallDirection.INCOMING
                        CallLog.Calls.OUTGOING_TYPE -> CallDirection.OUTGOING
                        CallLog.Calls.MISSED_TYPE -> CallDirection.MISSED
                        CallLog.Calls.REJECTED_TYPE -> CallDirection.REJECTED
                        else -> CallDirection.OTHER
                    }

                    val durLabel = when {
                        durationSec <= 0L -> if (direction == CallDirection.MISSED) "Não atendida" else "0s"
                        durationSec < 60L -> "${durationSec}s"
                        else -> "${durationSec / 60}m ${durationSec % 60}s"
                    }

                    items.add(
                        CallLogItem(
                            id = id,
                            displayName = cachedName ?: number,
                            number = number,
                            direction = direction,
                            timestampMillis = dateMs,
                            formattedDate = dateFmt.format(Date(dateMs)),
                            formattedDuration = durLabel
                        )
                    )
                }
            }
        }
        items
    }
}
