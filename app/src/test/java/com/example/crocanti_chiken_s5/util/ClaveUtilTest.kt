package com.example.crocanti_chiken_s5.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClaveUtilTest {

    @Test
    fun `el hash no expone la clave y se verifica correctamente`() {
        val hash = ClaveUtil.hashear("123456")

        assertNotEquals("123456", hash)
        assertTrue(hash.startsWith("pbkdf2$"))
        assertTrue(ClaveUtil.verificar("123456", hash))
        assertFalse(ClaveUtil.verificar("123457", hash))
    }

    @Test
    fun `dos hashes de la misma clave usan sales distintas`() {
        val primero = ClaveUtil.hashear("crocanti")
        val segundo = ClaveUtil.hashear("crocanti")

        assertNotEquals(primero, segundo)
        assertTrue(ClaveUtil.verificar("crocanti", primero))
        assertTrue(ClaveUtil.verificar("crocanti", segundo))
    }

    @Test
    fun `acepta texto plano legado para migrarlo en el siguiente login`() {
        assertTrue(ClaveUtil.verificar("123456", "123456"))
        assertFalse(ClaveUtil.verificar("otra", "123456"))
    }
}
