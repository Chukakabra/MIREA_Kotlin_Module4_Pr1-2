package com.example.console

import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlin.random.Random

class MockRepository {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchUsers(): List<String> {
        println("Начинаем загрузку пользователей...")
        delay(1800)

        if (Random.nextInt(100) < 30) {
            throw Exception("Ошибка загрузки пользователей: сервер не отвечает")
        }

        val jsonString = """
            [
                {"id":1, "name":"Alice"},
                {"id":2, "name":"Bob"},
                {"id":3, "name":"Ivan"},
                {"id":4, "name":"Olga"}
            ]
        """.trimIndent()

        val users = json.decodeFromString<List<User>>(jsonString)
        println("✅ Пользователи загружены: ${users.size} чел.")
        return users.map { it.name }
    }

    suspend fun fetchSales(): Map<String, Int> {
        println("Начинаем загрузку статистики продаж...")
        delay(1200)

        if (Random.nextInt(100) < 30) {
            throw Exception("Ошибка загрузки продаж: база данных недоступна")
        }

        val jsonString = """
            {
                "today": "2025-12-01",
                "items": [
                    {"product": "Coffee", "qty": 42, "revenue": 1680},
                    {"product": "Tea", "qty": 19, "revenue": 475}
                ]
            }
        """.trimIndent()

        val sales = json.decodeFromString<SalesResponse>(jsonString)
        println("✅ Продажи загружены: ${sales.items.size} товаров")
        return sales.items.associate { it.product to it.qty }
    }

    suspend fun fetchWeather(): List<String> {
        println("Начинаем загрузку погоды...")
        delay(2500)

        if (Random.nextInt(100) < 30) {
            throw Exception("Ошибка загрузки погоды: метеостанция не отвечает")
        }

        val jsonString = """
            [
                {"city": "Moscow", "temp": -18, "condition": "snow"},
                {"city": "New York", "temp": -5, "condition": "cloudy"},
                {"city": "Tokyo", "temp": 11, "condition": "rain"}
            ]
        """.trimIndent()

        val weatherList = json.decodeFromString<List<Weather>>(jsonString)
        println("✅ Погода загружена: ${weatherList.size} города")
        return weatherList.map { "${it.city}: ${it.temp}°C, ${it.condition}" }
    }
}