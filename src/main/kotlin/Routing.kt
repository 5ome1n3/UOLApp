package com.example
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receiveParameters
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.http.content.*
import org.jetbrains.exposed.v1.jdbc.Database



fun Application.configureRouting() {
    routing {
        get("/") {
            //call.respond(dbFile.exists().toString())
            call.respondResource("templates/Authentication.html")
        }

        post("/login") {
            val parameters = call.receiveParameters()

            val email = parameters["email"]
            val password = parameters["password"]

            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Email and password are required.")
                return@post
            }
            else {

                val valid: Boolean = checkCredentials(email, password)
                if (valid) {
                    //val userData: MutableList<String> = getUserByEmail(email)
                    call.respondResource("templates/home.html")
                }
                else {
                    call.respond("Email or password is incorrect")
                }

            }

        }
    }
}