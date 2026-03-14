package task2

import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.system.measureTimeMillis

fun main() = runBlocking {
    println("Задание 2: Поиск дубликатов JSON-файлов")
    println("==================================================")

    val rootPath = createTestFiles()

    val timeoutSeconds = 5L

    println("Директория: $rootPath")
    println("Таймаут: ${timeoutSeconds} сек")
    println("==================================================")

    val finder = DuplicateFinder()

    val totalTime = measureTimeMillis {
        val result = finder.findDuplicates(rootPath, timeoutSeconds)

        if (result == null) {
            println("\nПОИСК ПРЕРВАН ПО ТАЙМАУТУ ($timeoutSeconds сек)")
        } else {
            printDuplicates(result)
        }
    }

    println("\nОбщее время: ${totalTime / 1000.0} сек")
    println("==================================================")
}

private fun printDuplicates(duplicates: Map<String, List<File>>) {
    if (duplicates.isEmpty()) {
        println("\nДубликаты не найдены")
        return
    }

    println("\nНАЙДЕНЫ ДУБЛИКАТЫ:")
    println("=".repeat(50))

    duplicates.forEach { (hash, files) ->
        println("\nХэш: ${hash.take(16)}...")
        println("   Размер: ${files.first().length()} байт")
        println("   Копии:")
        files.forEachIndexed { index, file ->
            println("     ${index + 1}. ${file.absolutePath}")
        }
    }

    println("\nВсего групп дубликатов: ${duplicates.size}")
}

private fun createTestFiles(): String {
    val testDir = File(System.getProperty("java.io.tmpdir"), "kotlin_duplicates_test")
    testDir.mkdirs()

    println("Создаем тестовые файлы в: $testDir")

    val subDir1 = File(testDir, "subdir1").apply { mkdirs() }
    val subDir2 = File(testDir, "subdir2").apply { mkdirs() }

    File(testDir, "unique1.json").writeText("""{"data": "unique1"}""")
    File(testDir, "unique2.json").writeText("""{"data": "unique2"}""")

    val content1 = """{"user": "Alice", "age": 25, "city": "Moscow"}"""
    File(testDir, "duplicate1.json").writeText(content1)
    File(testDir, "duplicate1_copy.json").writeText(content1)

    val content2 = """{"product": "Coffee", "price": 4.99, "inStock": true}"""
    File(subDir1, "product.json").writeText(content2)
    File(subDir2, "product_copy.json").writeText(content2)

    val content3 = """[1, 2, 3, 4, 5]"""
    File(testDir, "array1.json").writeText(content3)
    File(subDir1, "array1.json").writeText(content3)
    File(subDir2, "array1.json").writeText(content3)

    val bigContent = StringBuilder()
    repeat(100000) { bigContent.append("""{"id":$it,"value":"x"}""") }
    File(testDir, "big.json").writeText(bigContent.toString())

    return testDir.absolutePath
}