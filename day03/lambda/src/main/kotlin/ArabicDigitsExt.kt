package org.example

fun String.toArabicDigits(): String =map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")
fun String.toWesternDigits(): String = map { if (it in "٠١٢٣٤٥٦٧٨٩") '0' + (it - '٠') else it }.joinToString("")
