package com.agency.app

import com.agency.app.core.util.ArabicTafqeet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicTafqeetTest {
    @Test fun zeroHasExplicitCurrencyText() {
        assertEquals("صفر دينار عراقي فقط لا غير", ArabicTafqeet.formatIqd(0L))
    }

    @Test fun convertsHundredsAndThousands() {
        assertEquals("مائة و واحد وعشرون دينار عراقي فقط لا غير", ArabicTafqeet.formatIqd(121L))
        assertEquals("ألف و واحد دينار عراقي فقط لا غير", ArabicTafqeet.formatIqd(1001L))
    }

    @Test fun supportsLongMinimumWithoutOverflow() {
        val words = ArabicTafqeet.formatIqd(Long.MIN_VALUE)
        assertTrue(words.startsWith("سالب "))
        assertTrue(words.endsWith(" دينار عراقي فقط لا غير"))
    }
}
