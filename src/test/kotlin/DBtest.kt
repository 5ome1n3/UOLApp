package com.example

import io.ktor.client.request.get

import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlin.test.*

class DBtest {
    @Test
    fun `test adding user to db`() {
        addUser("zayan", "akram", "123456", "coollaser123@gmail.com")
        val array = getUserByEmail("coollaser123@gmail.com")
        removeUser("coollaser123@gmail.com")
        print(array)
        assertEquals("akram", array[1])
    }
}