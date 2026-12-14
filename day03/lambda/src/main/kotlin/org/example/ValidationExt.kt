package org.example

typealias Validator = (String) -> String?
private val flexiblePhoneRegex = Regex("^(?:\\+?20)?0?1[0125][0-9]{8}$")
private val whitespaceOrDashRegex = Regex("[\\s-]")
private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
fun String.isValidEgyptPhone(): Boolean  =
     flexiblePhoneRegex.matches(this.toWesternDigits().replace(whitespaceOrDashRegex, ""))

fun String.isValidEmail(): Boolean =  emailRegex.matches(this.trim())

fun required(message: String = "Required"): Validator = { if (it.isBlank()) message else null }
fun minLength(n: Int, message: String = "Min $n chars"): Validator =  { input ->
    if (input.trim().length >= n) null else message
}

/** runs validators in order, returns the first error or null */
fun String.validate(vararg validators: Validator): String? = validators.firstNotNullOfOrNull { validator ->
    validator(this)
} 