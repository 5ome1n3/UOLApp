package com.example
import kotlin.random.Random

fun generateToken(): String {
    return hashFunc((1..9999999999).random().toString())

}


class SessionHandler {
    var sessions = hashMapOf<String, String>()



    fun createSession(email: String): Pair<String, String> {
        val token = generateToken()
        sessions[email] = token
        return Pair<String, String>(email, token)
    }

    fun removeSession(token: String) {
        sessions.remove(token)
    }


}