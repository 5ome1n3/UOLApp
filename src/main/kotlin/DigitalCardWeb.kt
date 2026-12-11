package com.example

import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.client.j2se.MatrixToImageWriter
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.*
import io.ktor.server.routing.*

// from what ive seen all studnet ids are encapsulated by 201+id+00.
fun fullStudentId(id: String): String = "201" + id + "00"

data class Student(val name: String, val username: String, val id: String)


fun Route.digitalCardRoutes() {
    // The card page: http://localhost:8080/card
        get("/card") {
        // Step 6: who is asking?
        val token = call.request.cookies["UserToken"]
        if (token == null) {
            call.respondRedirect("/")
            return@get
        }

        val email = SessionHandler.getEmailByToken(token)
        if (email == null) {
            call.respondRedirect("/")
            return@get
        }

        // Step 7: load the real student
        val user = getUserByEmail(email)
        if (user.isEmpty()) {
            call.respondRedirect("/")
            return@get
        }

        val student = Student(
            name = user[0] + " " + user[1],          
            username = user[3].substringBefore("@"),
            id = user[4]                             
        )

        call.respondText(digitalCardHtml(student), ContentType.Text.Html)
    }

    get("/barcode/{studentId}") {
        val studentId = call.parameters["studentId"].orEmpty()
        if (studentId.isEmpty() || studentId.length > 32 || !studentId.all { it in '0'..'9' }) {
            return@get call.respond(HttpStatusCode.BadRequest, "Student ID must be digits only")
        }
        val matrix = MultiFormatWriter().encode(studentId, BarcodeFormat.CODE_128, 600, 150)
        call.respondOutputStream(ContentType.Image.PNG) {
            MatrixToImageWriter.writeToStream(matrix, "PNG", this)
        }
    }
}

private fun digitalCardHtml(student: Student): String {
    val name = student.name.escapeHtml()
    val username = student.username.escapeHtml()
    val studentId = fullStudentId(student.id).escapeHtml()

    return """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <title>Digital Card – $name</title>
          <style>
            body {
              margin: 0;
              min-height: 100vh;
              display: grid;
              place-items: center;
              background: #f2f2f2;
              font-family: system-ui, sans-serif;
            }
            .card {
              width: 340px;
              padding: 20px 24px;
              background: #e0e0e0;
              color: #212121;
              text-align: center;
            }
            .name { margin: 0; font-size: 1.3rem; font-weight: 600; }
            .username { margin: 4px 0 0; }
            .id { margin: 8px 0 12px; }
            .barcode { display: block; width: 100%; height: auto; background: #fff; }
          </style>
        </head>
        <body>
          <div class="card">
            <h1 class="name">$name</h1>
            <p class="username">$username</p>
            <p class="id">$studentId</p>
            <img class="barcode" src="/barcode/$studentId" alt="Barcode for student ID $studentId">
          </div>
        </body>
        </html>
    """.trimIndent()
}

// Stops names like "<script>" from being treated as HTML once the data comes from users.
private fun String.escapeHtml(): String =
    replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")
