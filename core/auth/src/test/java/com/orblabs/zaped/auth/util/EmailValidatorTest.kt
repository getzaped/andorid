package com.orblabs.zaped.auth.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailValidatorTest {

    @Test
    fun validEmails_returnsTrue() {
        assertTrue(EmailValidator.isValid("user@example.com"))
        assertTrue(EmailValidator.isValid("john.doe@domain.co.uk"))
        assertTrue(EmailValidator.isValid("test+label@zaped.ai"))
    }

    @Test
    fun invalidEmails_returnsFalse() {
        assertFalse(EmailValidator.isValid(""))
        assertFalse(EmailValidator.isValid("   "))
        assertFalse(EmailValidator.isValid("plainaddress"))
        assertFalse(EmailValidator.isValid("@domain.com"))
        assertFalse(EmailValidator.isValid("user@.com"))
        assertFalse(EmailValidator.isValid("user@domain"))
    }
}
