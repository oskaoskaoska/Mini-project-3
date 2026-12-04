package com.example.com

import kotlin.test.*

class UserRolesTest {

    @Test
    fun testPostgradCanLogIn() {
        assertTrue(UserRepository.checkPassword("carol", "test789"))
        assertEquals("postgrad", UserRepository.getRole("carol"))
    }

    @Test
    fun testSupportStaffCanLogIn() {
        assertTrue(UserRepository.checkPassword("dave", "test000"))
        assertEquals("support", UserRepository.getRole("dave"))
    }
}
