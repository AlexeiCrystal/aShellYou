package `in`.hridayan.ashell.core.common.domain.shell

object ShellOutputClassifier {

    private const val CURSOR_HOME_PATTERN = "\u001b\\[(?:H|1;1H|;H|f|1;1f|;f)"
    private const val ERASE_TO_END_PATTERN = "\u001b\\[(?:J|0J)"
    private val CLEAR_SEQUENCE_REGEX = Regex(
        listOf(
            "\u001b\\[2J",
            "\u001b\\[3J",
            "\u001bc",
            "$CURSOR_HOME_PATTERN$ERASE_TO_END_PATTERN",
            "$ERASE_TO_END_PATTERN$CURSOR_HOME_PATTERN"
        ).joinToString("|")
    )
    private val CLEAR_FOLLOW_UP_REGEX = Regex(
        "\u001b\\[(?:H|1;1H|;H|f|1;1f|;f|J|0J|3J)"
    )

    fun containsClearSequence(text: String): Boolean =
        CLEAR_SEQUENCE_REGEX.containsMatchIn(text)

    /**
     * Returns the output after the last clear sequence, dropping the sequence itself and the
     * cursor-home/erase/scrollback sequences that `clear` emits along with it.
     */
    fun textAfterClearSequence(text: String): String {
        val lastClear = CLEAR_SEQUENCE_REGEX.findAll(text).lastOrNull() ?: return text
        return text.substring(lastClear.range.last + 1)
            .replace(CLEAR_FOLLOW_UP_REGEX, "")
    }

    fun isAndroid17SystemUninstallBlocked(text: String): Boolean =
        text.contains(ShellCompatConstants.ANDROID17_SYSTEM_UNINSTALL_BLOCK, ignoreCase = true)

    fun isPmHidePermissionDenied(text: String): Boolean =
        text.contains(ShellCompatConstants.PM_MANAGE_USERS_PERMISSION)

    fun isPmPermissionDenied(text: String): Boolean {
        val lower = text.lowercase()
        return lower.contains("securityexception") &&
            (lower.contains("neither user") || lower.contains("permission"))
    }
}
