package haruki.peekly.utils

import haruki.peekly.data.ChannelImportSummary
import haruki.peekly.ui.localization.AppStrings

fun formatImportSummary(
    summary: ChannelImportSummary,
    strings: AppStrings
): String {
    return "${strings.importSummaryAdded}: ${summary.added}, " +
        "${strings.importSummarySkipped}: ${summary.skipped}, " +
        "${strings.importSummaryErrors}: ${summary.errors}"
}
