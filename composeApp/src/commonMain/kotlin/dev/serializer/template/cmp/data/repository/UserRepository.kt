package dev.serializer.template.cmp.data.repository

import dev.serializer.template.cmp.data.local.dao.UserDao
import dev.serializer.template.cmp.data.local.entity.UserEntity
import dev.serializer.template.cmp.domain.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class UserRepository(
    private val userDao: UserDao
) {
    fun getAllUsers(): Flow<List<User>> {
        return userDao.getAllUsers().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getUserById(id: Long): User? {
        return userDao.getUserById(id)?.toDomain()
    }

    suspend fun insertUser(user: User): Long {
        return userDao.insertUser(user.toEntity())
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user.toEntity())
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user.toEntity())
    }

    suspend fun deleteAllUsers() {
        userDao.deleteAllUsers()
    }

    private fun UserEntity.toDomain(): User {
        return User(
            id = id,
            name = name,
            email = email,
            createdAt = createdAt
        )
    }

    private fun User.toEntity(): UserEntity {
        return UserEntity(
            id = id,
            name = name,
            email = email,
            createdAt = createdAt
        )
    }
}
