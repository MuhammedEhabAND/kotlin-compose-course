package org.example

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
fun main() {
    var orderNumber = "Order 123"
    println("Checking result : "+ normalizeSaudiPhone("966588888888"))
    println("Checking result : "+normalizeSaudiPhone("0588888888"))
    println("Checking result : "+normalizeSaudiPhone("588888888"))
    println("Checking result : "+normalizeSaudiPhone("999588888888"))
    println("formating 18.5 should be in arabic : ${formatPrice(18.5, arabic = true)}")
    println("formating 18.5 should be in english : ${formatPrice(18.5, arabic = false)}")
    println("converting the order numbers from english to arabic result would be : ${orderNumber.toArabicDigits()}")
    println("getting the ETA from 850 : ${getEtaDistance(850.0)}")
    println("getting the ETA from 1200 : ${getEtaDistance(1200.0)}")
    println("shift start 540 and check in 530 : ${attendanceLabel(540 , 530)}")
    println("shift start 540 and check in 540 : ${attendanceLabel(540 , 540)}")
    println("shift start 540 and check in 552 : ${attendanceLabel(540 , 552)}")
    println("shift start 540 and check in null : ${attendanceLabel(540 , null)}")



}
fun normalizeSaudiPhone(raw: String?): String? {
    val digits = raw?.filter { it.isDigit() } ?: return null

    val nationalMobile = when (digits.length) {
        12 if digits.startsWith("9665") -> digits.takeLast(9)
        10 if digits.startsWith("05") -> digits.drop(1)
        9 if digits.startsWith("5") -> digits
        else -> return null
    }
    return nationalMobile
}
fun formatPrice(amount: Double, arabic: Boolean): String {
    val formattedPrice = String.format("%.2f", amount)
    var result = ""
    result = if(!arabic) {
        "$formattedPrice SAR"
    } else {
        "$formattedPrice ر.س "
    }
    return result
}
fun String.toArabicDigits(): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.map { char ->
        if (char in '0'..'9') arabicDigits[char - '0'] else char
    }.joinToString("")
}
fun getEtaDistance(meters : Double): String? {
    return when {
        meters <= 1000 -> "$meters m"
        meters < 0 -> null
        else -> "${meters/1000} km"
    }
}
fun attendanceLabel(shiftStartMinutes: Int, checkInMinutes: Int?): String {
    if (checkInMinutes == null) return "Absent"
    var minutesLate = checkInMinutes - shiftStartMinutes

    return when {
        minutesLate <= 0 -> "On time"
        else -> "Late $minutesLate min"   // string template
    }
}

