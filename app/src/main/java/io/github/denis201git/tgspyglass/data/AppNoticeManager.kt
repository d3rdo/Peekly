package io.github.denis201git.tgspyglass.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class AppNotice(
    val id: Long,
    val message: String
)

object AppNoticeManager {

    var current by mutableStateOf<AppNotice?>(null)
        private set

    private var dismissJob: Job? = null

    fun show(
        message: String,
        durationMillis: Long = 1800L
    ) {
        val notice = AppNotice(
            id = System.nanoTime(),
            message = message
        )
        current = notice
        dismissJob?.cancel()
        dismissJob = AppScope.scope.launch {
            delay(durationMillis)
            if (current?.id == notice.id) {
                current = null
            }
        }
    }
}
