package com.example.grzeniec.domain

import android.util.Log

class BankNotificationParser{
    private val amountRegex = Regex("""(-\d+[,.]\d{2})""", RegexOption.IGNORE_CASE)

    fun parseAmount(text:String): Double?
    {
        val match = amountRegex.find(text)?: return null
        Log.d("Regex", match.value)
        val rawAmount = match.groupValues.getOrNull(1)?: return null

        return rawAmount.replace(",",".").toDoubleOrNull()
    }
}