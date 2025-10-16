package com.example.fit5046assignment.data

data class User(
    val uid: String,        // Firebase Auth uid
    val name: String,
    val email: String,
    val nickname: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val height: Double? = null,
    val weight: Double? = null,
    val ecoPoints: Int = 0
)

fun User.toFirestoreMap(): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>(
        "uid" to uid,
        "name" to name,
        "email" to email,
        "ecoPoints" to ecoPoints
    )
    nickname?.let { map["nickname"] = it }
    gender?.let { map["gender"] = it }
    age?.let { map["age"] = it }
    height?.let { map["height"] = it }
    weight?.let { map["weight"] = it }
    return map
}

fun userFromFirestore(docId: String, data: Map<String, Any?>): User? {
    val name = data["name"] as? String ?: return null
    val email = data["email"] as? String ?: return null
    val ecoPoints = (data["ecoPoints"] as? Number)?.toInt() ?: 0
    val nickname = data["nickname"] as? String
    val gender = data["gender"] as? String

    val age = when (val raw = data["age"]) {
        is Number -> raw.toInt()
        else -> null
    }

    val height = when (val raw = data["height"]) {
        is Number -> raw.toDouble()
        else -> null
    }

    val weight = when (val raw = data["weight"]) {
        is Number -> raw.toDouble()
        else -> null
    }

    return User(
        uid = docId,
        name = name,
        email = email,
        ecoPoints = ecoPoints,
        nickname = nickname,
        gender = gender,
        age = age,
        height = height,
        weight = weight
    )
}
