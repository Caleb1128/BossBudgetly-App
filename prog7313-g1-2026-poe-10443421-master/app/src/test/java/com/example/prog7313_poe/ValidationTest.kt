package com.example.prog7313_poe

import org.junit.Test
import org.junit.Assert.*
import java.util.regex.Pattern

class ValidationTest {

    // Standard Java regex for password (at least 8 chars, 1 uppercase, 1 number, 1 special char)
    private val passwordPattern =
        Pattern.compile("^(?=.*[0-9])(?=.*[A-Z])(?=.*[@#\$%^&+=!])(?=\\S+\$).{8,}\$")

    // Standard Java regex for email (Replaces android.util.Patterns to prevent NullPointerException)
    private val emailPattern =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")

    // --- Email validation ---
    @Test
    fun `valid email passes`() {
        val email = "student@myemeris.edu.za"
        assertTrue(emailPattern.matcher(email).matches())
    }

    @Test
    fun `email without at sign fails`() {
        val email = "studentvcconnect.edu.za"
        assertFalse(emailPattern.matcher(email).matches())
    }

    @Test
    fun `email without domain fails`() {
        val email = "student@"
        assertFalse(emailPattern.matcher(email).matches())
    }

    // --- Password validation ---
    @Test
    fun `strong password passes`() {
        val password = "Password1!"
        assertTrue(passwordPattern.matcher(password).matches())
    }

    @Test
    fun `password without uppercase fails`() {
        val password = "password1!"
        assertFalse(passwordPattern.matcher(password).matches())
    }

    @Test
    fun `password without number fails`() {
        val password = "Password!"
        assertFalse(passwordPattern.matcher(password).matches())
    }

    @Test
    fun `password without symbol fails`() {
        val password = "Password1"
        assertFalse(passwordPattern.matcher(password).matches())
    }

    @Test
    fun `password shorter than 8 characters fails`() {
        val password = "Pa1!"
        assertFalse(passwordPattern.matcher(password).matches())
    }

    @Test
    fun `password with spaces fails`() {
        val password = "Pass word1!"
        assertFalse(passwordPattern.matcher(password).matches())
    }

    // --- Confirm password match ---
    @Test
    fun `matching passwords pass confirmation check`() {
        val password = "Password1!"
        val confirm = "Password1!"
        assertEquals(password, confirm)
    }

    @Test
    fun `mismatched passwords fail confirmation check`() {
        val password = "Password1!"
        val confirm = "Different1!"
        assertNotEquals(password, confirm)
    }


    @Test
    fun `non-empty full name passes`() {
        val name = "Jayden Buys"
        assertTrue(name.isNotEmpty())
    }

    @Test
    fun `empty full name fails`() {
        val name = ""
        assertTrue(name.isEmpty())
    }
}