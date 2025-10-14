package com.example.fit5046assignment.data

class UserRepository(private val dao: UserDao) {

    suspend fun loadByUid(uid: String): User? = dao.getByUid(uid)

    @Suppress("unused")
    suspend fun loadByEmail(email: String): User? = dao.getByEmail(email)

    suspend fun save(user: User) = dao.upsert(user)
}
