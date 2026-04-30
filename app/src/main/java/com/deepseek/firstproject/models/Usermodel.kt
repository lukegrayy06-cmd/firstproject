package com.deepseek.firstproject.models

data class User(
    var fullname: String = "",
    var email: String = "",
    var password: String = "",
    var userId: String = "",
    var role: String = "user",
    var phone: String? = null,
    var location: String? = null,
    var membership: String? = null,
    var profilePicUrl: String? = null
)




