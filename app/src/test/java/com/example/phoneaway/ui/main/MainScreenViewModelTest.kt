package com.example.phoneaway

import com.example.phoneaway.data.model.SessionCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionCategoryTest {
    @Test
    fun testSessionCategoryFromName() {
        val category = SessionCategory.fromName("STUDY")
        assertEquals(SessionCategory.STUDY, category)
    }

    @Test
    fun testSessionCategoryFromInvalidNameDefaultsToGeneral() {
        val category = SessionCategory.fromName("INVALID")
        assertEquals(SessionCategory.GENERAL, category)
    }
}
