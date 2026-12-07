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
import com.example.com.TimetableEntry

fun Application.configureRouting() {
    routing {
        get("/") {
            val username = call.request.cookies["username"]
            val displayname = if (username.isNullOrBlank()) "" else username
            val nextClass = if (username.isNullOrBlank()) {
                "Sign in to view upcoming classes."
            } else {
                getNextClass(username)
            }
            call.respond(
                PebbleContent(
                    "index.html",
                    mapOf(
                        "activeTab" to "home",
                        "name" to displayname,
                        "nextClass" to nextClass,
                        "errorMessage" to ""
                    )
                )
            )
        }
        get("/login") {
            call.respond(PebbleContent("login.html", emptyMap()))
        }
        post("/api/login") {
            val params = call.receiveParameters()
            val username = params["username"]
            val password = params["password"]

            if (username.isNullOrBlank() || password.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    PebbleContent("login.html", mapOf("error" to "Please enter a username and password"))
                )
                return@post
            }

            if (!UserRepository.checkPassword(username, password)) {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    PebbleContent("login.html", mapOf("error" to "Wrong username or password"))
                )
                return@post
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
        get("/logout") {
            call.response.cookies.append(Cookie(name = "username", value = "", path = "/", maxAge = 0))
            call.respondRedirect("/login")
        }
        get("/timetable") {
            val username = call.request.cookies["username"]

            if (username.isNullOrBlank()) {
                call.respondRedirect("/login")
            }

            val class_entries = TimetableRepository.getTimeTableEntriesForUser(username!!)

            /*
            Format entries so the gaps are filled with entries that have no module so frontend knows
            that it is a free time
            */

            val entries = mutableListOf<TimetableEntry>()
            var pointer = 0
            for (entry in class_entries) {
                if (entry.start_time < pointer) {
                    entries.add(TimetableEntry("" , "free" , 0 , 1 , 1))    
                }
                entries.add(entry)
                pointer = entry.start_time + (entry.duration / 60)
            }
            
            val nextClass = getNextClass(username)
            call.respond(
                PebbleContent(
                    "timetable.html",
                    mapOf("entries" to entries, "nextClass" to nextClass, "activeTab" to "timetable")
                )
            )
        }
    }
}
