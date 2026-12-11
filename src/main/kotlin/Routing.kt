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
        
        digitalCardRoutes()
        get("/") {
            //addUser("zayan", "akram", "123456", "hbsv0232@leeds.ac.uk")
            call.respondResource("templates/Authentication.html")
        }

        post("/login") {
            val parameters = call.receiveParameters()

            val email = parameters["email"]
            val password = parameters["password"]

            if (email.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Email and password are required.")
                return@post
            } else {

                val valid: Boolean = checkCredentials(email, password)
                if (valid) {
                    val session = SessionHandler.createSession(email)
                    call.response.cookies.append(
                        name="UserToken",
                        maxAge=3600L,
                        value=session,
                        path="/"
                    )

                    call.respondResource("templates/home.html")
                } else {
                    call.respondResource("templates/Authentication.html")
                }

            }

        }
        get("/timetable") {
            val token = call.request.cookies["UserToken"]
            if (token != null) {
                val email = SessionHandler.getEmailByToken(token)
                    if (email != null) {
                        val user = getUserByEmail(email)
                        val timetableData = getTimeTableById(user[5])
                        // returns a 2d array, each array stores the hours of the day, 1 for occupied, 0 for free
                        call.respondText(timetableHTML(timetableData),ContentType.Text.Html)
                        return@get 
                    }
                    call.respond("token invalid")
                    return@get 
                }
                call.respond("token not found")
                return@get 
            }
            get("/home"){
                val token = call.request.cookies["UserToken"]
                    if (token != null) {
                        val email = SessionHandler.getEmailByToken(token)
                        call.respondResource("templates/home.html")
                }
                else{
                    call.respondRedirect("/")
                    return@get 
                }
            
    }
}
}