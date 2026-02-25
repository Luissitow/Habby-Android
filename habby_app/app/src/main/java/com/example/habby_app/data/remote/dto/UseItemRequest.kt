/**
 *
 * This function allow the user to use an item by sending a request with user ID and item ID
 *
 * This function in the code works with the JSON body of the request reading the user ID and item ID from the request object
 *
 */

package com.example.habby_app.data.remote.dto

data class UseItemRequest(
    val IDUser: Int,
    val IDItem: Int
)