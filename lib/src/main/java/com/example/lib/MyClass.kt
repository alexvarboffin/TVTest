package com.example.lib

import netscape.javascript.JSObject
import java.nio.file.Files
import java.nio.file.Paths
import kotlin.io.encoding.ExperimentalEncodingApi

class MyClass {
    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
//            val x = 10.99f
//            print(formatTime(x, x))

            val path = Paths.get("../Documentation\\program_tv\\A1.ndx")
            val path2 = Paths.get("../Documentation\\program_tv\\A1.pdt")

            val bytes = Files.readAllBytes(path)
            val pdtbytes = Files.readAllBytes(path2)


            JtvParser.parseJtvFiles("@@@@", bytes, pdtData = pdtbytes)

        }
    }
}

object JtvParser {
    private const val WINDOWS_EPOCH_DIFF = 11644473600L // Разница между Windows и Unix эпохами в секундах

    /**
     * Парсит JTV файлы (.ndx и .pdt) и возвращает список программ для канала
     */
    fun parseJtvFiles(channelName: String, ndxData: ByteArray, pdtData: ByteArray): List<TvProgram> {
        val programs = mutableListOf<TvProgram>()

        try {
            var ndxOffset = 0
            // Проверяем сигнатуру PDT файла
            val signature = pdtData.sliceArray(ndxOffset until 26).decodeToString()
            if (!signature.startsWith("JTV 3.x TV Program Data")) {
                println("Неверный формат PDT файла для канала $channelName: неверная сигнатура")
                return emptyList()
            }

            // Читаем количество передач из NDX файла
            val programCount = readShort(ndxData, 0)

            ndxOffset = 2 // После количества программ
            var lastStartTime = 0L



            for (i in 0 until programCount) {
                // Чтение смещения в PDT файле
                val pdtOffset = readShort(ndxData, ndxOffset)//<--- тут ошибка тут всегда 0
                ndxOffset += 2

                // Чтение времени начала передачи (FILETIME - 64 бита)
                val fileTimeBytes = ndxData.sliceArray(ndxOffset until ndxOffset + 8)
                ndxOffset += 8
                val fileTime = fileTimeToUnixTime(fileTimeBytes)

                // Чтение длины данных в PDT файле
                val dataLength = readShort(ndxData, ndxOffset)
                ndxOffset += 2

                // Чтение названия передачи из PDT файла
                val titleOffset = 26 + pdtOffset // 26 - длина сигнатуры
                val titleLength = readShort(pdtData, titleOffset)
                val titleBytes = pdtData.sliceArray((titleOffset + 2) until (titleOffset + 2 + titleLength))

                // Декодируем строку из Windows-1251
                val title = decodeWindows1251(titleBytes)
                println("@@JTV@@== $i $titleOffset $channelName $programCount ||  $title $signature")

                // Если это не первая программа, устанавливаем время окончания предыдущей программы
                if (i > 0 && programs.isNotEmpty()) {
                    val prevProgram = programs.last()
                    programs[programs.size - 1] = prevProgram.copy(endTime = fileTime)
                }

                // Добавляем программу
                val program = TvProgram(
                    title = title,
                    startTime = fileTime,
                    endTime = 0, // Временно, будет заполнено позже
                    channelName = channelName
                )

                programs.add(program)
                lastStartTime = fileTime
            }

            // Для последней программы устанавливаем время окончания + 1 час (примерно)
            if (programs.isNotEmpty()) {
                val lastProgram = programs.last()
                programs[programs.size - 1] = lastProgram.copy(
                    endTime = lastStartTime + 3600000 // +1 час в миллисекундах
                )
            }

        } catch (e: Exception) {
            println("Ошибка при парсинге JTV файлов для канала $channelName: ${e.message}")
            e.printStackTrace()
        }

        return programs
    }

    /**
     * Чтение unsigned short в little-endian порядке
     */
    private fun readShort(data: ByteArray, offset: Int): Int {
        val mm = ((data[offset].toInt() and 0xFF) or ((data[offset + 1].toInt() and 0xFF) shl 8)) and 0xFFFF

        println("@@@@@ RS: ${data.size} $offset $mm")

        return mm
    }

    /**
     * Конвертирует Windows FILETIME в Unix timestamp
     */
    private fun fileTimeToUnixTime(bytes: ByteArray): Long {
        // FILETIME - это 64-битное число, представляющее количество 100-наносекундных
        // интервалов с 1 января 1601 года GMT
        var fileTime = 0L

        // Чтение FILETIME с учетом порядка байтов (little-endian)
        for (i in 0 until 8) {
            fileTime = fileTime or ((bytes[i].toInt() and 0xFF).toLong() shl (8 * i))
        }

        // Конвертация в Unix time (миллисекунды)
        return (fileTime / 10000000 - WINDOWS_EPOCH_DIFF) * 1000
    }

    /**
     * Декодирует строку в кодировке Windows-1251
     */
    @OptIn(ExperimentalEncodingApi::class)
    private fun decodeWindows1251(bytes: ByteArray): String {
        // Таблица соответствия для Windows-1251 (для символов 0x80-0xFF)
//        val win1251Table = charArrayOf(
//            '\u0402', '\u0403', '\u201A', '\u0453', '\u201E', '\u2026', '\u2020', '\u2021',
//            '\u20AC', '\u2030', '\u0409', '\u2039', '\u040A', '\u040C', '\u040B', '\u040F',
//            '\u0452', '\u2018', '\u2019', '\u201C', '\u201D', '\u2022', '\u2013', '\u2014',
//            '\u0000', '\u2122', '\u0459', '\u203A', '\u045A', '\u045C', '\u045B', '\u045F',
//            '\u00A0', '\u040E', '\u045E', '\u0408', '\u00A4', '\u0490', '\u00A6', '\u00A7',
//            '\u0401', '\u00A9', '\u0404', '\u00AB', '\u00AC', '\u00AD', '\u00AE', '\u0407',
//            '\u00B0', '\u00B1', '\u0406', '\u0456', '\u0491', '\u00B5', '\u00B6', '\u00B7',
//            '\u0451', '\u2116', '\u0454', '\u00BB', '\u0458', '\u0405', '\u0455', '\u0457',
//            '\u0410', '\u0411', '\u0412', '\u0413', '\u0414', '\u0415', '\u0416', '\u0417',
//            '\u0418', '\u0419', '\u041A', '\u041B', '\u041C', '\u041D', '\u041E', '\u041F',
//            '\u0420', '\u0421', '\u0422', '\u0423', '\u0424', '\u0425', '\u0426', '\u0427',
//            '\u0428', '\u0429', '\u042A', '\u042B', '\u042C', '\u042D', '\u042E', '\u042F',
//            '\u0430', '\u0431', '\u0432', '\u0433', '\u0434', '\u0435', '\u0436', '\u0437',
//            '\u0438', '\u0439', '\u043A', '\u043B', '\u043C', '\u043D', '\u043E', '\u043F',
//            '\u0440', '\u0441', '\u0442', '\u0443', '\u0444', '\u0445', '\u0446', '\u0447',
//            '\u0448', '\u0449', '\u044A', '\u044B', '\u044C', '\u044D', '\u044E', '\u044F'
//        )
//
//        val result = StringBuilder()
//        for (byte in bytes) {
//            val code = byte.toInt() and 0xFF
//            if (code < 0x80) {
//                result.append(code.toChar())
//            } else {
//                result.append(win1251Table[code - 0x80])
//            }
//        }
//        return result.toString()
        return bytes.decodeToString()
    }
}



fun formatTime(from: Float, to: Float? = null): String {
    fun Float.hour(): String = toInt().formatWithPrefix(2)
    fun Float.minutes(): String = ((this % 1) * 60).toInt().formatWithPrefix(2)

    val fromFormatted = "${from.hour()}:${from.minutes()}"
    return if (to != null) {
        val toFormatted = "${to.hour()}:${to.minutes()}"
        "$fromFormatted - $toFormatted"
    } else {
        fromFormatted
    }
}
private fun Int.formatWithPrefix(length: Int, prefix: Char = '0'): String {
    val number = toString()
    val prefixLength = (length - number.length).coerceAtLeast(0)
    val prefixFull = List(prefixLength) { prefix }.joinToString(separator = "")
    return "$prefixFull$number"
}