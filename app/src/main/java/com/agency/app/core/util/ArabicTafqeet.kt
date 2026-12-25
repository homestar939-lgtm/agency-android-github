package com.agency.app.core.util

import java.math.BigInteger

/** Converts signed whole IQD amounts without floating-point rounding or overflow. */
object ArabicTafqeet {
    private val ones = arrayOf(
        "", "واحد", "اثنان", "ثلاثة", "أربعة", "خمسة", "ستة", "سبعة", "ثمانية", "تسعة",
        "عشرة", "أحد عشر", "اثنا عشر", "ثلاثة عشر", "أربعة عشر", "خمسة عشر",
        "ستة عشر", "سبعة عشر", "ثمانية عشر", "تسعة عشر",
    )
    private val tens = arrayOf("", "", "عشرون", "ثلاثون", "أربعون", "خمسون", "ستون", "سبعون", "ثمانون", "تسعون")
    private val hundreds = arrayOf(
        "", "مائة", "مائتان", "ثلاثمائة", "أربعمائة", "خمسمائة", "ستمائة", "سبعمائة", "ثمانمائة", "تسعمائة",
    )
    private data class Scale(val one: String, val two: String, val plural: String, val singularAcc: String)
    private val scales = listOf(
        Scale("", "", "", ""),
        Scale("ألف", "ألفان", "آلاف", "ألفاً"),
        Scale("مليون", "مليونان", "ملايين", "مليوناً"),
        Scale("مليار", "ملياران", "مليارات", "ملياراً"),
        Scale("تريليون", "تريليونان", "تريليونات", "تريليوناً"),
        Scale("كوادريليون", "كوادريليونان", "كوادريليونات", "كوادريليوناً"),
        Scale("كوينتيليون", "كوينتيليونان", "كوينتيليونات", "كوينتيليوناً"),
    )
    private val thousand = BigInteger.valueOf(1000)

    fun formatIqd(amount: Long): String {
        if (amount == 0L) return "صفر دينار عراقي فقط لا غير"
        val value = BigInteger.valueOf(amount).abs()
        val groups = mutableListOf<Int>()
        var remaining = value
        while (remaining.signum() > 0) {
            val division = remaining.divideAndRemainder(thousand)
            groups += division[1].toInt()
            remaining = division[0]
        }
        require(groups.size <= scales.size) { "Amount exceeds supported Arabic scale names" }
        val parts = groups.indices.reversed().mapNotNull { index ->
            val group = groups[index]
            if (group == 0) null else if (index == 0) underThousand(group) else scaleWord(group, scales[index])
        }
        val sign = if (amount < 0L) "سالب " else ""
        return "$sign${parts.joinToString(" و ")} دينار عراقي فقط لا غير"
    }

    private fun scaleWord(n: Int, scale: Scale): String = when (n) {
        1 -> scale.one
        2 -> scale.two
        in 3..10 -> "${underThousand(n)} ${scale.plural}"
        else -> "${underThousand(n)} ${scale.singularAcc}"
    }

    private fun underThousand(n: Int): String {
        val h = n / 100
        val rem = n % 100
        val parts = mutableListOf<String>()
        if (h > 0) parts += hundreds[h]
        when {
            rem in 1..19 -> parts += ones[rem]
            rem >= 20 -> {
                val o = rem % 10
                parts += if (o > 0) "${ones[o]} و${tens[rem / 10]}" else tens[rem / 10]
            }
        }
        return parts.joinToString(" و ")
    }
}
