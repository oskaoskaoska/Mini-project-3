package com.example.com

import java.io.File

const val USER_PATH = "./data/users.csv"

data class User(val username : String , val password : String , val role : String) {

    companion object {
        fun fromCSVRaw(raw : String) : User {
            val parts = raw.split(",")
            return User(parts[0].trim(), parts[1].trim(), parts[2].trim())
        } 
    }
}

object UserRepository {
    private fun readUsers() : List<User> {
        return File(USER_PATH).readLines().drop(1).map { line : String -> User.fromCSVRaw(line) }
    }
    
    fun getRole(username : String) : String? {
        val users = readUsers()
        return users.find { it.username == username }?.role
    }

    fun checkPassword(username : String , password : String) : Boolean {
        val users = readUsers()
        return users.find { it.username == username }?.password == password
    }
    
}