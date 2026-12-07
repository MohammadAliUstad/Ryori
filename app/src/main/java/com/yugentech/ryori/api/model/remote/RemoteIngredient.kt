package com.yugentech.ryori.api.model.remote

import kotlinx.serialization.Serializable

@Serializable
data class RemoteIngredients(
    val meals: List<RemoteIngredient?>? = null
)

@Serializable
data class RemoteIngredient(
    val strIngredient: String? = null
)
