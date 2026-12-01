package com.wasimaster.wmkeyboard.core.input.composer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VietnameseOrthographyTest {

    @Test
    fun `rule 1 - gh before i, e, ê is valid syllable`() {
        // Đi với âm i: cái ghim, ghìm xuống, ghi nhớ
        assertTrue(VietnameseOrthography.isSyllable("ghim"))
        assertTrue(VietnameseOrthography.isSyllable("ghìm"))
        assertTrue(VietnameseOrthography.isSyllable("ghi"))

        // Đi với âm e: cái ghe, con ghẹ, ghẻ lở, ghen ghét
        assertTrue(VietnameseOrthography.isSyllable("ghe"))
        assertTrue(VietnameseOrthography.isSyllable("ghẹ"))
        assertTrue(VietnameseOrthography.isSyllable("ghẻ"))
        assertTrue(VietnameseOrthography.isSyllable("ghen"))
        assertTrue(VietnameseOrthography.isSyllable("ghét"))

        // Đi với âm ê: cái ghế, ghê gớm, trêu ghẹo
        assertTrue(VietnameseOrthography.isSyllable("ghế"))
        assertTrue(VietnameseOrthography.isSyllable("ghê"))
        assertTrue(VietnameseOrthography.isSyllable("ghẹo"))
    }

    @Test
    fun `rule 1 - g before e, ê or invalid i is corrected to gh`() {
        // Đi với âm i: gim -> ghim, gìm -> ghìm
        assertEquals("ghim", VietnameseOrthography.respelled("gim"))
        assertEquals("ghìm", VietnameseOrthography.respelled("gìm"))

        // Đi với âm e: cái ghe (ge), con ghẹ (gẹ), ghẻ lở (gẻ), ghen ghét (gen, gét)
        assertEquals("ghe", VietnameseOrthography.respelled("ge"))
        assertEquals("ghẹ", VietnameseOrthography.respelled("gẹ"))
        assertEquals("ghẻ", VietnameseOrthography.respelled("gẻ"))
        assertEquals("ghen", VietnameseOrthography.respelled("gen"))
        assertEquals("ghét", VietnameseOrthography.respelled("gét"))

        // Đi với âm ê: cái ghế (gế), ghê gớm (gê), trêu ghẹo (gẹo)
        assertEquals("ghế", VietnameseOrthography.respelled("gế"))
        assertEquals("ghê", VietnameseOrthography.respelled("gê"))
        assertEquals("ghẹo", VietnameseOrthography.respelled("gẹo"))

        // Invalid syllables
        assertFalse(VietnameseOrthography.isSyllable("ge"))
        assertFalse(VietnameseOrthography.isSyllable("gẹ"))
        assertFalse(VietnameseOrthography.isSyllable("gê"))
        assertFalse(VietnameseOrthography.isSyllable("gế"))
        assertFalse(VietnameseOrthography.isSyllable("gim"))
    }

    @Test
    fun `rule 2 - g is used before all remaining vowels a, ă, â, o, ô, ơ, u, ư`() {
        // Đi với âm a: con gà, hạt gạo, gang thép
        assertTrue(VietnameseOrthography.isSyllable("gà"))
        assertTrue(VietnameseOrthography.isSyllable("gạo"))
        assertTrue(VietnameseOrthography.isSyllable("gang"))

        // Đi với âm o: gõ cửa, gom góp
        assertTrue(VietnameseOrthography.isSyllable("gõ"))
        assertTrue(VietnameseOrthography.isSyllable("gom"))
        assertTrue(VietnameseOrthography.isSyllable("góp"))

        // Đi với âm ô: cái gối, gỗ lụa, gốm sứ
        assertTrue(VietnameseOrthography.isSyllable("gối"))
        assertTrue(VietnameseOrthography.isSyllable("gỗ"))
        assertTrue(VietnameseOrthography.isSyllable("gốm"))

        // Đi với âm ơ: gỡ rối
        assertTrue(VietnameseOrthography.isSyllable("gỡ"))

        // Đi với âm u, ư: gù lưng, gửi, gữi, gừng
        assertTrue(VietnameseOrthography.isSyllable("gù"))
        assertTrue(VietnameseOrthography.isSyllable("gửi"))
        assertTrue(VietnameseOrthography.isSyllable("gữi"))
        assertTrue(VietnameseOrthography.isSyllable("gừng"))
    }

    @Test
    fun `rule 2 - gh before remaining vowels is corrected to g`() {
        // Đi với âm a: ghà -> gà, ghạo -> gạo, ghang -> gang
        assertEquals("gà", VietnameseOrthography.respelled("ghà"))
        assertEquals("gạo", VietnameseOrthography.respelled("ghạo"))
        assertEquals("gang", VietnameseOrthography.respelled("ghang"))

        // Đi với âm o: ghõ -> gõ, ghom -> gom, ghóp -> góp
        assertEquals("gõ", VietnameseOrthography.respelled("ghõ"))
        assertEquals("gom", VietnameseOrthography.respelled("ghom"))
        assertEquals("góp", VietnameseOrthography.respelled("ghóp"))

        // Đi với âm ô: ghối -> gối, ghỗ -> gỗ, ghốm -> gốm
        assertEquals("gối", VietnameseOrthography.respelled("ghối"))
        assertEquals("gỗ", VietnameseOrthography.respelled("ghỗ"))
        assertEquals("gốm", VietnameseOrthography.respelled("ghốm"))

        // Đi với âm ơ: ghỡ -> gỡ
        assertEquals("gỡ", VietnameseOrthography.respelled("ghỡ"))

        // Đi với âm u, ư: ghù -> gù, ghửi -> gửi, ghữi -> gữi, ghừng -> gừng
        assertEquals("gù", VietnameseOrthography.respelled("ghù"))
        assertEquals("gửi", VietnameseOrthography.respelled("ghửi"))
        assertEquals("gữi", VietnameseOrthography.respelled("ghữi"))
        assertEquals("gừng", VietnameseOrthography.respelled("ghừng"))

        // gh before remaining vowels are not valid syllables
        assertFalse(VietnameseOrthography.isSyllable("gha"))
        assertFalse(VietnameseOrthography.isSyllable("ghà"))
        assertFalse(VietnameseOrthography.isSyllable("gho"))
        assertFalse(VietnameseOrthography.isSyllable("ghõ"))
        assertFalse(VietnameseOrthography.isSyllable("ghu"))
        assertFalse(VietnameseOrthography.isSyllable("ghù"))
        assertFalse(VietnameseOrthography.isSyllable("ghừng"))
    }

    @Test
    fun `gi words like gì, gìn, gỉ are preserved and not changed to gh`() {
        assertNull(VietnameseOrthography.respelled("gì"))
        assertNull(VietnameseOrthography.respelled("gìn"))
        assertNull(VietnameseOrthography.respelled("gỉ"))
        assertNull(VietnameseOrthography.respelled("gi"))

        assertTrue(VietnameseOrthography.isSyllable("gì"))
        assertTrue(VietnameseOrthography.isSyllable("gìn"))
        assertTrue(VietnameseOrthography.isSyllable("gỉ"))
        assertTrue(VietnameseOrthography.isSyllable("gi"))
    }

    @Test
    fun `ng and ngh follow the same orthography rules`() {
        assertEquals("nghiêng", VietnameseOrthography.respelled("ngiêng"))
        assertEquals("nghe", VietnameseOrthography.respelled("nge"))
        assertEquals("ngà", VietnameseOrthography.respelled("nghà"))
        assertEquals("ngủ", VietnameseOrthography.respelled("nghủ"))
        assertEquals("người", VietnameseOrthography.respelled("nghười"))

        assertTrue(VietnameseOrthography.isSyllable("nghiêng"))
        assertTrue(VietnameseOrthography.isSyllable("nghe"))
        assertTrue(VietnameseOrthography.isSyllable("người"))
        assertFalse(VietnameseOrthography.isSyllable("ngiêng"))
        assertFalse(VietnameseOrthography.isSyllable("nghười"))
    }
}
