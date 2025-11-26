package dev.serializer.template.cmp.data.remote

import dev.serializer.template.cmp.data.remote.model.PostDto
import dev.serializer.template.cmp.util.Result

class ApiService(
    private val networkClient: NetworkClient
) {
    suspend fun getPosts(): Result<List<PostDto>> {
        return networkClient.get("/posts")
    }

    suspend fun getPostById(id: Int): Result<PostDto> {
        return networkClient.get("/posts/$id")
    }

    suspend fun createPost(post: PostDto): Result<PostDto> {
        return networkClient.post("/posts", post)
    }

    suspend fun updatePost(id: Int, post: PostDto): Result<PostDto> {
        return networkClient.put("/posts/$id", post)
    }

    suspend fun deletePost(id: Int): Result<Unit> {
        return networkClient.delete("/posts/$id")
    }
}
