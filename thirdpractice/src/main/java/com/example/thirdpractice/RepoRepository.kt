package com.example.thirdpractice

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class RepoRepository(private val context: Context) {

    private var allRepos: List<RepoUiModel> = emptyList()

    suspend fun loadRepos(): List<RepoUiModel> = withContext(Dispatchers.IO) {
        if (allRepos.isNotEmpty()) {
            return@withContext allRepos
        }

        delay(500)

        try {
            val jsonString = context.assets.open("github_repos.json")
                .bufferedReader().use { it.readText() }

            val repos = Json.decodeFromString<List<GithubRepo>>(jsonString)
            allRepos = repos.map { RepoUiModel.fromGithubRepo(it) }
            allRepos
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun searchRepos(query: String): List<RepoUiModel> = withContext(Dispatchers.Default) {
        delay(800)

        if (query.isBlank()) {
            return@withContext emptyList()
        }

        val searchQuery = query.lowercase()
        allRepos.filter { repo ->
            repo.name.lowercase().contains(searchQuery) ||
                    repo.description.lowercase().contains(searchQuery) ||
                    repo.language.lowercase().contains(searchQuery)
        }
    }
}