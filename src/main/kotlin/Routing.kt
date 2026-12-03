package com.example.com

import io.ktor.server.application.*
import io.ktor.server.pebble.*
import io.ktor.server.response.*
import io.ktor.server.request.receiveParameters
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.http.*
import com.example.com.UserRepository
import com.example.com.TimetableRepository

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(PebbleContent("index.html" , mapOf("name" to "Alex")))
        }
        get("/login") {
            call.respond(PebbleContent("login.html" , emptyMap()))
        }
        post("/api/login") {
            val params = call.receiveParameters()
            val username = params["username"]
            val password = params["password"]
            
            if (username.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(HttpStatusCode.BadRequest, "Missing credentials")
            }

            if (!UserRepository.checkPassword(username!! , password!!)) {
                call.respond(HttpStatusCode.Unauthorized , "Incorrect Username or Password")
            }

            call.response.cookies.append(
                Cookie(
                    name = "username",
                    value = username,
                    path = "/",
                    secure = false
                )
            )
            call.respondRedirect("/timetable")
        }
        get("/timetable") {
            val username = call.request.cookies["username"]

            if (username.isNullOrBlank()) {
                call.respondRedirect("/login")
            }

            
            val entries = TimetableRepository.getTimeTableEntriesForUser(username!!)
            call.respond(PebbleContent("timetable.html" , mapOf("entries" to entries)))
        }
    }}
        
