package com.example.com

import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlin.test.*

class LoginTest {

    @Test
    fun testLoginPageLoads() = testApplication {
        configure()
        val response = client.get("/login")
        assertEquals(HttpStatusCode.OK, response.status)
        assertContains(response.bodyAsText(), "/api/login")
    }

    @Test
    fun testCorrectLogin() = testApplication {
        configure()
        val client = createClient { followRedirects = false }
        val response = client.submitForm("/api/login", parameters {
            append("username", "alice")
            append("password", "test123")
        })
        assertEquals(HttpStatusCode.Found, response.status)
        assertEquals("alice", response.setCookie().find { it.name == "username" }?.value)
    }

    @Test
    fun testWrongPassword() = testApplication {
        configure()
        val response = client.submitForm("/api/login", parameters {
            append("username", "alice")
            append("password", "wrong")
        })
        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertContains(response.bodyAsText(), "Wrong username or password")
    }

    @Test
    fun testEmptyLogin() = testApplication {
        configure()
        val response = client.submitForm("/api/login", parameters {
            append("username", "")
            append("password", "")
        })
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun testHeaderRowIsNotAUser() {
        assertFalse(UserRepository.checkPassword("username", "password"))
    }

    @Test
    fun testLogout() = testApplication {
        configure()
        val client = createClient { followRedirects = false }
        val response = client.get("/logout")
        assertEquals("/login", response.headers[HttpHeaders.Location])
    }
}