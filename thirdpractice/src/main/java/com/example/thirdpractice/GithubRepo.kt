package com.example.thirdpractice

import kotlinx.serialization.Serializable

@Serializable
data class GithubRepo(
    val id: Int,
    val full_name: String,
    val description: String?,
    val stargazers_count: Int,
    val language: String?
)

data class RepoUiModel(
    val id: Int,
    val name: String,
    val description: String,
    val stars: String,
    val language: String,
    val isVisible: Boolean = true
) {
    companion object {
        fun fromGithubRepo(repo: GithubRepo): RepoUiModel = RepoUiModel(
            id = repo.id,
            name = repo.full_name,
            description = repo.description ?: "No description",
            stars = formatStars(repo.stargazers_count),
            language = repo.language ?: "Unknown"
        )

        private fun formatStars(count: Int): String {
            return when {
                count >= 1000 -> "${count / 1000}K"
                else -> count.toString()
            }
        }
    }
}