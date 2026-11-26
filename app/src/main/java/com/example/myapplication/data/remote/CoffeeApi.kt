package com.example.myapplication.data.remote

import com.example.myapplication.data.model.CoffeeDto
import com.example.myapplication.data.model.CocktailResponse
import io.ktor.client.call.body
import io.ktor.client.request.get

/**
 * API TheCocktailDB : recherche de boissons contenant "coffee".
 * Clé 1 : clé de test destinée aux projets éducatifs.
 */
object CoffeeApi {

    private const val BASE_URL =
        "https://www.thecocktaildb.com/api/json/v1/1"

    suspend fun getCoffeeDrinks(): List<CoffeeDto> {
        return KtorClient.client
            .get("$BASE_URL/search.php?s=coffee")
            .body<CocktailResponse>()
            .drinks
            .orEmpty()
    }

    suspend fun getCoffeeDrink(id: String): CoffeeDto? {
        return KtorClient.client
            .get("$BASE_URL/lookup.php?i=$id")
            .body<CocktailResponse>()
            .drinks
            ?.firstOrNull()
    }
}
