package com.example.myapplication.data.model

import kotlinx.serialization.Serializable

/**
 * Type conservé pour la compatibilité avec la navigation et les données locales.
 * TheCocktailDB ne distingue pas les boissons en catégories chaud/froid ici.
 */
enum class CoffeeType(val path: String, val label: String) {
    HOT("hot", "Boisson"),
    ICED("iced", "Boisson");

    companion object {
        fun fromPath(path: String): CoffeeType =
            entries.firstOrNull { it.path == path } ?: HOT
    }
}

/**
 * DTO de TheCocktailDB.
 * Les champs de l'API sont associés aux noms Kotlin avec @SerialName.
 * Les ingrédients sont fournis dans des champs strIngredient1...15.
 */
@Serializable
data class CoffeeDto(
    @kotlinx.serialization.SerialName("idDrink")
    val id: String? = null,
    @kotlinx.serialization.SerialName("strDrink")
    val title: String? = null,
    @kotlinx.serialization.SerialName("strInstructions")
    val description: String? = null,
    @kotlinx.serialization.SerialName("strDrinkThumb")
    val image: String? = null,
    @kotlinx.serialization.SerialName("strIngredient1")
    val ingredient1: String? = null,
    @kotlinx.serialization.SerialName("strIngredient2")
    val ingredient2: String? = null,
    @kotlinx.serialization.SerialName("strIngredient3")
    val ingredient3: String? = null,
    @kotlinx.serialization.SerialName("strIngredient4")
    val ingredient4: String? = null,
    @kotlinx.serialization.SerialName("strIngredient5")
    val ingredient5: String? = null,
    @kotlinx.serialization.SerialName("strIngredient6")
    val ingredient6: String? = null,
    @kotlinx.serialization.SerialName("strIngredient7")
    val ingredient7: String? = null,
    @kotlinx.serialization.SerialName("strIngredient8")
    val ingredient8: String? = null,
    @kotlinx.serialization.SerialName("strIngredient9")
    val ingredient9: String? = null,
    @kotlinx.serialization.SerialName("strIngredient10")
    val ingredient10: String? = null,
    @kotlinx.serialization.SerialName("strIngredient11")
    val ingredient11: String? = null,
    @kotlinx.serialization.SerialName("strIngredient12")
    val ingredient12: String? = null,
    @kotlinx.serialization.SerialName("strIngredient13")
    val ingredient13: String? = null,
    @kotlinx.serialization.SerialName("strIngredient14")
    val ingredient14: String? = null,
    @kotlinx.serialization.SerialName("strIngredient15")
    val ingredient15: String? = null
) {
    fun ingredients(): List<String> = listOf(
        ingredient1, ingredient2, ingredient3, ingredient4, ingredient5,
        ingredient6, ingredient7, ingredient8, ingredient9, ingredient10,
        ingredient11, ingredient12, ingredient13, ingredient14, ingredient15
    ).mapNotNull { value -> value?.trim()?.takeIf { it.isNotBlank() } }
}

@Serializable
data class CocktailResponse(
    val drinks: List<CoffeeDto>? = null
)

/**
 * Modèle propre utilisé par l'application.
 * (@Serializable : on le sauvegarde tel quel dans les favoris et le panier.)
 */
@Serializable
data class Coffee(
    val id: String,
    val type: CoffeeType,
    val title: String,
    val description: String,
    val image: String?,
    val ingredients: List<String>
) {
    /** Clé unique : les ids ne sont uniques que dans un même type. */
    val key: String
        get() = "${type.path}-$id"
}

/**
 * Une ligne du panier.
 */
@Serializable
data class CartItem(
    val coffee: Coffee,
    val quantity: Int
)

/**
 * Convertit le DTO en Coffee, ou null si l'entrée est inutilisable.
 */
fun CoffeeDto.toCoffee(type: CoffeeType): Coffee? {
    val drinkId = id?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val name = title?.trim().orEmpty()
    if (name.isBlank()) return null

    return Coffee(
        id = drinkId,
        type = type,
        title = name,
        description = description?.trim().orEmpty(),
        image = image?.takeIf { it.startsWith("http") },
        ingredients = ingredients()
    )
}

/**
 * Coordonnées saisies sur la page de commande.
 */
@Serializable
data class ContactInfo(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = ""
)
