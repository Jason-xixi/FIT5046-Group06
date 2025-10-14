package com.example.fit5046assignment.data


class UserRepository(private val dao: UserDao) {

    // 读取（一次性）
    suspend fun loadByUid(uid: String): User? = dao.getByUid(uid)

    // 可选：按邮箱找（比如从 Firebase 取到 email 时用）
    suspend fun loadByEmail(email: String): User? = dao.getByEmail(email)

    // 保存/更新（存在则替换）
    suspend fun save(user: User) = dao.upsert(user)
}