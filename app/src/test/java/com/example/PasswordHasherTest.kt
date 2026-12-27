package com.example

import com.example.data.PasswordHasher
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun hashAndVerify_matchingPasswordSucceeds() {
        val (salt, hash) = PasswordHasher.hashPassword("4829")
        assertTrue(PasswordHasher.verifyPassword("4829", salt, hash))
    }

    @Test
    fun verify_wrongPasswordFails() {
        val (salt, hash) = PasswordHasher.hashPassword("4829")
        assertFalse(PasswordHasher.verifyPassword("4828", salt, hash))
        assertFalse(PasswordHasher.verifyPassword("", salt, hash))
    }

    @Test
    fun hashPassword_generatesUniqueSalts() {
        val (salt1, hash1) = PasswordHasher.hashPassword("secret123")
        val (salt2, hash2) = PasswordHasher.hashPassword("secret123")
        assertFalse(salt1.contentEquals(salt2))
        assertFalse(hash1.contentEquals(hash2))
    }
}
