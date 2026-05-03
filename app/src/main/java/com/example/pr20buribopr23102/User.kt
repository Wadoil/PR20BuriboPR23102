package com.example.pr20greshnaykovpr_23102

data class User(
    var name: String = "",
    var sname: String = "",
    var email: String = "",
    var age: Int = 0,
    var phone: String = "",
    var city: String = ""
) {
    // Пустой конструктор обязателен для Firebase Realtime Database
    constructor() : this("", "", "", 0, "", "")
}