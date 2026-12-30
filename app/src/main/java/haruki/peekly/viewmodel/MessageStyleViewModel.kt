package haruki.peekly.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import haruki.peekly.data.preferences.MessageStyle
import haruki.peekly.data.preferences.MessageStylePreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MessageStyleViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val preferences =
        MessageStylePreferences(application)

    val style =
        preferences.style.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            MessageStyle.BORDERLESS
        )

    fun setStyle(
        style: MessageStyle
    ) {

        viewModelScope.launch {

            preferences.setStyle(style)

        }

    }

}
