package com.example.myapplication.data.repository

import com.example.myapplication.data.model.Coffee
import com.example.myapplication.data.model.CoffeeType
import com.example.myapplication.data.model.toCoffee
import com.example.myapplication.data.remote.CoffeeApi

class CoffeeRepository {

    /**
     * Récupère toutes les boissons trouvées avec le mot "coffee".
     */
    suspend fun getAllCoffees(): List<Coffee> {
        return CoffeeApi.getCoffeeDrinks()
            .mapNotNull { it.toCoffee(CoffeeType.HOT) }
            .distinctBy { it.key }
    }

    /**
     * Récupère une boisson par son identifiant TheCocktailDB.
     * Le paramètre type est conservé pour ne pas casser la navigation existante.
     */
    suspend fun getCoffee(
        type: CoffeeType,
        id: String
    ): Coffee? {
        return try {
            CoffeeApi.getCoffeeDrink(id)?.toCoffee(type)
        } catch (e: Exception) {
            null
        }
    }
}
