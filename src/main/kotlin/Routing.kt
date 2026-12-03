package com.example.com

import io.ktor.server.application.*
import io.ktor.server.pebble.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(PebbleContent("index.html" , mapOf("name" to "Alex")))
        }
        get("/login") {
            call.respond(PebbleContent("login.html" , emptyMap()))
        }
        get("/timetable") {
            call.respond(PebbleContent("timetable.html" , emptyMap()))
        }
    }}
        
