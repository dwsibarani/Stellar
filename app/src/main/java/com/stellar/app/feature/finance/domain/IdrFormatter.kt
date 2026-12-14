package com.stellar.app.feature.finance.domain

object IdrFormatter {

    private const val CURRENCY_PREFIX = "Rp"
    private const val THOUSANDS_SEPARATOR = '.'
    private const val ONE_THOUSAND = 1_000UL
    private const val ONE_MILLION = 1_000_000UL
    private const val ONE_BILLION = 1_000_000_000UL
    private const val ONE_TRILLION = 1_000_000_000_000UL

    fun format(amountIdr: Long, includeSign: Boolean = false): String {
        val signPrefix = signPrefixFor(amountIdr, includeSign)
        val rawDigits = amountIdr.toString().removePrefix("-")
        val grouped = groupThousands(rawDigits)
        return "$signPrefix$CURRENCY_PREFIX$grouped"
    }

    fun formatCompact(amountIdr: Long, includeSign: Boolean = false): String {
        val signPrefix = signPrefixFor(amountIdr, includeSign)
        val magnitude = unsignedMagnitude(amountIdr)

        val (unit, suffix) = when {
            magnitude >= ONE_TRILLION -> ONE_TRILLION to "T"
            magnitude >= ONE_BILLION -> ONE_BILLION to "B"
            magnitude >= ONE_MILLION -> ONE_MILLION to "M"
            magnitude >= ONE_THOUSAND -> ONE_THOUSAND to "K"
            else -> return "$signPrefix$CURRENCY_PREFIX$magnitude"
        }

        val whole = magnitude / unit
        val tenths = (magnitude % unit) / (unit / 10UL)
        return if (tenths == 0UL) {
            "$signPrefix$CURRENCY_PREFIX$whole$suffix"
        } else {
            "$signPrefix$CURRENCY_PREFIX$whole.$tenths$suffix"
        }
    }

    fun parseInput(raw: String): Long? {
        val digitsOnly = raw
            .trim()
            .removePrefix("Rp")
            .removePrefix("rp")
            .removePrefix("RP")
            .replace(".", "")
            .replace(",", "")
            .replace("_", "")
            .replace(" ", "")
        if (digitsOnly.isEmpty() || !digitsOnly.all { it.isDigit() }) {
            return null
        }
        return digitsOnly.toLongOrNull()
    }

    private fun signPrefixFor(amountIdr: Long, includeSign: Boolean): String = when {
        amountIdr < 0L -> "-"
        amountIdr > 0L && includeSign -> "+"
        else -> ""
    }

    private fun unsignedMagnitude(amountIdr: Long): ULong = if (amountIdr < 0L) {
        (-(amountIdr + 1L)).toULong() + 1UL
    } else {
        amountIdr.toULong()
    }

    private fun groupThousands(digits: String): String {
        val length = digits.length
        if (length <= 3) return digits
        val builder = StringBuilder(length + (length - 1) / 3)
        for (index in 0 until length) {
            if (index > 0 && (length - index) % 3 == 0) {
                builder.append(THOUSANDS_SEPARATOR)
            }
            builder.append(digits[index])
        }
        return builder.toString()
    }
}
