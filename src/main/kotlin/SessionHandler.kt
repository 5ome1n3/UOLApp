package com.example
import kotlin.random.Random

fun generateToken(): String {
    return hashFunc((1..9999999999).random().toString())

}


object SessionHandler {
    var sessions = hashMapOf<String, String>()

    fun createSession(email: String): String {
        val token = generateToken()
        sessions[token] = email
        return token
    }

    fun removeSession(token: String) {
        sessions.remove(token)
    }

    fun getEmailByToken(token: String): String? {
        if (sessions.containsKey(token)) {
            return sessions[token]
        }
        return null
    }

}