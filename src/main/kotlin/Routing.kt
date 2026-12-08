package com.example

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveParameters
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.respondResource

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respondResource("templates/Authentication.html")
        }

        get("/a") {
            val doc = "<a href='/b'> shut </a>"
            call.respondText(doc, ContentType.parse("text/html"))
        }

        get("/b") {
            call.respondText("up", ContentType.Text.Html)
        }

        post("/login") {
            val parameters = call.receiveParameters()

            val email = parameters["email"]
            val password = parameters["password"]

            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Email and password are required.")
                return@post
            }

            call.respondText("Login request received!")
        }
    }
}