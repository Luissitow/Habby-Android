package com.example.habby_app.Domain

/**
 *  This is the data class for Home in the domain layer
 */
data class HomeDomain (
    val idUser: Int,
    val name: String,
    val email: String,
    val coins: Int,
    var treeLevel: Int,

)



