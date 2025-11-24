package com.example.test_application_app.Api_activity

class ApiRepository {

    private val apiService = RetrofitClient.apiService

    suspend fun getPosts(): Result<List<Post>> {
        return try {
            val posts = apiService.getPosts()
            Result.Success(posts)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun getUsers(): Result<List<User>> {
        return try {
            val users = apiService.getUsers()
            Result.Success(users)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    suspend fun createPost(post: Post): Result<Post> {
        return try {
            val newPost = apiService.createPost(post)
            Result.Success(newPost)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    sealed class Result<out T> {
        data class Success<out T>(val data: T) : Result<T>()
        data class Error(val exception: Exception) : Result<Nothing>()
    }
}