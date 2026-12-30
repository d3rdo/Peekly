package io.github.denis201git.tgspyglass.data

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest

object CustomFontManager {

    private const val FONT_DIR = "custom_fonts"
    private const val LEGACY_FONT_FILE = "custom_font.ttf"
    private const val MAX_FONT_BYTES = 16L * 1024L * 1024L

    fun fontFile(context: Context, fileName: String): File {
        return File(File(context.filesDir, FONT_DIR), File(fileName).name)
    }

    fun displayName(context: Context, uri: Uri): String {
        val name = runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) cursor.getString(index) else null
                } else {
                    null
                }
            }
        }.getOrNull()

        return name?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "Custom font"
    }

    fun importFont(context: Context, uri: Uri): CustomFontEntry? {
        val originalName = displayName(context, uri)
        val extension = originalName.substringAfterLast('.', "").lowercase()
        if (extension.isNotEmpty() && extension != "ttf" && extension != "otf") {
            return null
        }

        val directory = File(context.filesDir, FONT_DIR).apply { mkdirs() }
        val temporary = File(directory, "import.tmp")
        val digest = MessageDigest.getInstance("SHA-256")

        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            var total = 0L

            input.use { source ->
                temporary.outputStream().use { destination ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_FONT_BYTES) return null
                        digest.update(buffer, 0, read)
                        destination.write(buffer, 0, read)
                    }
                }
            }

            if (total <= 0L || !hasFontSignature(temporary)) {
                return null
            }

            runCatching { Typeface.createFromFile(temporary) }
                .getOrNull()
                ?: return null

            val id = digest.digest().toHex().take(16)
            val fileName = "$id.ttf"
            val target = fontFile(context, fileName)

            if (target.exists() && target.length() > 0L) {
                temporary.delete()
            } else if (!temporary.renameTo(target)) {
                temporary.copyTo(target, overwrite = true)
                temporary.delete()
            }

            val fontName = readFontName(target)
                ?: originalName.substringBeforeLast('.', originalName).ifBlank { "Custom font" }

            CustomFontEntry(
                id = id,
                name = fontName,
                fileName = fileName
            )
        } catch (_: Exception) {
            null
        } finally {
            if (temporary.exists()) {
                temporary.delete()
            }
        }
    }

    fun migrateLegacyFont(context: Context): CustomFontEntry? {
        val directory = File(context.filesDir, FONT_DIR)
        val legacy = File(directory, LEGACY_FONT_FILE)
        if (!legacy.exists() || legacy.length() <= 0L) return null

        return try {
            val id = digestOf(legacy).take(16)
            val fileName = "$id.ttf"
            val target = fontFile(context, fileName)

            if (!target.exists() || target.length() <= 0L) {
                if (!legacy.renameTo(target)) {
                    legacy.copyTo(target, overwrite = true)
                    legacy.delete()
                }
            } else {
                legacy.delete()
            }

            CustomFontEntry(
                id = id,
                name = readFontName(target) ?: "Custom font",
                fileName = fileName
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun digestOf(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().toHex()
    }

    private fun ByteArray.toHex(): String {
        return joinToString("") { byte ->
            "%02x".format(byte.toInt() and 0xff)
        }
    }

    private fun hasFontSignature(file: File): Boolean {
        val header = ByteArray(4)
        val count = file.inputStream().use { it.read(header) }
        if (count < 4) return false

        val tag = String(header, Charsets.ISO_8859_1)
        val sfnt = header[0].toInt() == 0 &&
            header[1].toInt() == 1 &&
            header[2].toInt() == 0 &&
            header[3].toInt() == 0

        return sfnt || tag == "OTTO" || tag == "ttcf" || tag == "true"
    }

    internal fun readFontName(file: File): String? {
        return runCatching {
            RandomAccessFile(file, "r").use { raf ->
                val fileLength = raf.length()
                if (fileLength < 12L) return null

                val header = ByteArray(12)
                raf.readFully(header)
                if (String(header, 0, 4, Charsets.ISO_8859_1) == "ttcf") {
                    return null
                }

                val tableCount = minOf(readU16(header, 4), 4096)
                var nameOffset = -1L
                var nameLength = 0
                val record = ByteArray(16)

                repeat(tableCount) {
                    raf.readFully(record)
                    if (String(record, 0, 4, Charsets.ISO_8859_1) == "name") {
                        nameOffset = readU32(record, 8).toLong()
                        nameLength = readU32(record, 12)
                    }
                }

                if (nameOffset < 0L || nameOffset + 6L > fileLength) return null

                val tableSize = minOf(nameLength, 4 * 1024 * 1024)
                if (tableSize < 6 || nameOffset + tableSize > fileLength) return null

                val table = ByteArray(tableSize)
                raf.seek(nameOffset)
                raf.readFully(table)

                val count = readU16(table, 2)
                val stringOffset = readU16(table, 4)

                data class Candidate(
                    val nameId: Int,
                    val platform: Int,
                    val language: Int,
                    val text: String
                )

                val candidates = mutableListOf<Candidate>()

                for (index in 0 until count) {
                    val position = 6 + index * 12
                    if (position + 12 > table.size) break

                    val platform = readU16(table, position)
                    val language = readU16(table, position + 4)
                    val nameId = readU16(table, position + 6)
                    val length = readU16(table, position + 8)
                    val offset = readU16(table, position + 10)

                    if (nameId != 1 && nameId != 4 && nameId != 16) continue

                    val start = stringOffset + offset
                    val end = start + length
                    if (length <= 0 || start < 0 || end > table.size) continue

                    val text = when (platform) {
                        0, 3 -> {
                            if (length % 2 != 0) continue
                            String(table, start, length, Charsets.UTF_16BE)
                        }
                        1 -> String(table, start, length, Charsets.ISO_8859_1)
                        else -> continue
                    }.trim('\u0000', ' ', '\t', '\n', '\r')

                    if (text.isNotBlank()) {
                        candidates += Candidate(nameId, platform, language, text)
                    }
                }

                fun find(
                    nameId: Int,
                    platform: Int? = null,
                    english: Boolean = false
                ): String? {
                    return candidates.firstOrNull {
                        it.nameId == nameId &&
                            (platform == null || it.platform == platform) &&
                            (!english || (it.platform == 3 && it.language == 0x0409))
                    }?.text
                }

                find(16, 3, english = true)
                    ?: find(1, 3, english = true)
                    ?: find(4, 3, english = true)
                    ?: find(16, 3)
                    ?: find(1, 3)
                    ?: find(4, 3)
                    ?: find(16, 0)
                    ?: find(1, 0)
                    ?: find(4, 0)
                    ?: find(16)
                    ?: find(1)
                    ?: find(4)
            }
        }.getOrNull()
    }

    private fun readU16(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0xff) shl 8) or
            (data[offset + 1].toInt() and 0xff)
    }

    private fun readU32(data: ByteArray, offset: Int): Int {
        return ((data[offset].toInt() and 0xff) shl 24) or
            ((data[offset + 1].toInt() and 0xff) shl 16) or
            ((data[offset + 2].toInt() and 0xff) shl 8) or
            (data[offset + 3].toInt() and 0xff)
    }
}
