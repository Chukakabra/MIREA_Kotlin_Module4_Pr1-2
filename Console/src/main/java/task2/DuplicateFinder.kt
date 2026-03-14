package task2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.security.MessageDigest

class DuplicateFinder {

    suspend fun findDuplicates(rootPath: String, timeoutSeconds: Long): Map<String, List<File>>? {
        return withTimeoutOrNull(timeoutSeconds * 1000) {
            println("Начинаем поиск JSON-файлов в: $rootPath")

            val jsonFiles = findJsonFiles(File(rootPath))
            println("Найдено JSON-файлов: ${jsonFiles.size}")

            if (jsonFiles.isEmpty()) {
                println("⚠️ JSON-файлы не найдены")
                return@withTimeoutOrNull emptyMap()
            }

            println("Вычисляем SHA-256 хэши...")
            val filesWithHashes = computeHashesParallel(jsonFiles)

            val duplicates = filesWithHashes
                .filter { it.second != null }
                .groupBy({ it.second!! }, { it.first })
                .filter { it.value.size > 1 }

            println("✅ Поиск завершен успешно")
            duplicates
        }
    }

    private fun findJsonFiles(directory: File): List<File> {
        if (!directory.exists() || !directory.isDirectory) {
            return emptyList()
        }

        return directory.walk()
            .filter { it.isFile && it.extension.equals("json", ignoreCase = true) }
            .toList()
    }

    private suspend fun computeHashesParallel(files: List<File>): List<Pair<File, String?>> = coroutineScope {
        val deferredList = files.map { file ->
            async(Dispatchers.IO) {
                try {
                    file to computeSha256(file)
                } catch (e: Exception) {
                    println("⚠️ Ошибка при обработке ${file.name}: ${e.message}")
                    file to null
                }
            }
        }

        return@coroutineScope deferredList.awaitAll()
    }

    private suspend fun computeSha256(file: File): String {
        return withContext(Dispatchers.IO) {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { inputStream ->
                val buffer = ByteArray(8192)
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    digest.update(buffer, 0, bytesRead)
                    if (file.length() > 1024 * 1024) {
                        delay(1)
                    }
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}