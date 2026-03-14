package com.example.console

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

fun main() = runBlocking {
    println("Задание 1: Параллельная загрузка данных (Supervisor версия)")
    println("=".repeat(50))

    val repository = MockRepository()

    val totalTime = measureTimeMillis {
        coroutineScope {
            val supervisorJob = SupervisorJob()
            val scope = CoroutineScope(coroutineContext + supervisorJob)

            val usersDeferred = scope.async {
                try { repository.fetchUsers() }
                catch (e: Exception) {
                    println("⚠️ Ошибка пользователей: ${e.message}")
                    emptyList<String>()
                }
            }

            val salesDeferred = scope.async {
                try { repository.fetchSales() }
                catch (e: Exception) {
                    println("⚠️ Ошибка продаж: ${e.message}")
                    emptyMap<String, Int>()
                }
            }

            val weatherDeferred = scope.async {
                try { repository.fetchWeather() }
                catch (e: Exception) {
                    println("⚠️ Ошибка погоды: ${e.message}")
                    emptyList<String>()
                }
            }

            val users = usersDeferred.await()
            val sales = salesDeferred.await()
            val weather = weatherDeferred.await()

            println("\n" + "=".repeat(50))
            println("РЕЗУЛЬТАТЫ:")
            println("Пользователи: ${if (users.isEmpty()) "нет данных" else users}")
            println("Продажи: ${if (sales.isEmpty()) "нет данных" else sales}")
            println("Погода: ${if (weather.isEmpty()) "нет данных" else weather}")

            supervisorJob.complete()
        }
    }

    println("\nОбщее время выполнения: ${totalTime / 1000.0} секунд")
    println("=".repeat(50))
}