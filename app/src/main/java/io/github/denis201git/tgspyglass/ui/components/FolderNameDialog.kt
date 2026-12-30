package io.github.denis201git.tgspyglass.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.denis201git.tgspyglass.data.FolderOperationResult
import io.github.denis201git.tgspyglass.ui.localization.LocalStrings
import kotlinx.coroutines.launch

@Composable
fun FolderNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    onDismiss: () -> Unit,
    onSubmit: suspend (String) -> FolderOperationResult
) {
    val strings = LocalStrings.current
    val scope = rememberCoroutineScope()
    var name by remember(initialName) { mutableStateOf(initialName) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = {
            if (!isSaving) onDismiss()
        },
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(strings.folderName) },
                    shape = MaterialTheme.shapes.small
                )
                errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (isSaving) return@TextButton
                    isSaving = true
                    scope.launch {
                        val result = onSubmit(name)
                        isSaving = false
                        when (result) {
                            FolderOperationResult.SUCCESS -> onDismiss()
                            FolderOperationResult.EMPTY_NAME ->
                                errorMessage = strings.folderNameEmpty
                            FolderOperationResult.DUPLICATE ->
                                errorMessage = strings.folderNameDuplicate
                            FolderOperationResult.NOT_FOUND,
                            FolderOperationResult.FAILED ->
                                errorMessage = strings.folderOperationFailed
                        }
                    }
                },
                enabled = !isSaving
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text(strings.cancel)
            }
        }
    )
}
