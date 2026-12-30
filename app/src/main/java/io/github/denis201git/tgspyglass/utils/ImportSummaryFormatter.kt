package io.github.denis201git.tgspyglass.utils

import io.github.denis201git.tgspyglass.data.ChannelImportSummary
import io.github.denis201git.tgspyglass.ui.localization.AppStrings

fun formatImportSummary(
    summary: ChannelImportSummary,
    strings: AppStrings
): String {
    return "${strings.importSummaryAdded}: ${summary.added}, " +
        "${strings.importSummarySkipped}: ${summary.skipped}, " +
        "${strings.importSummaryErrors}: ${summary.errors}"
}
