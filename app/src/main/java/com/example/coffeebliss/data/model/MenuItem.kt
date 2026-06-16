package com.example.coffeebliss.data.model

enum class MenuCategory(val displayName: String) {
    TEA("Teas"),
    DRINK("Other Drinks"),
    SNACK("Snacks")
}

data class MenuItem(
    val id: String,
    val name: String,
    val category: MenuCategory,
    val price: Double
)

/** Static sample menu. Edit these items/prices freely. */
object MenuCatalog {
    val items: List<MenuItem> = listOf(
        // Teas
        MenuItem("tea_green", "Green Tea", MenuCategory.TEA, 18_000.0),
        MenuItem("tea_chamomile", "Chamomile", MenuCategory.TEA, 20_000.0),
        MenuItem("tea_jasmine", "Jasmine Tea", MenuCategory.TEA, 20_000.0),
        MenuItem("tea_earlgrey", "Earl Grey", MenuCategory.TEA, 22_000.0),
        MenuItem("tea_matcha", "Matcha Latte", MenuCategory.TEA, 28_000.0),
        // Other drinks
        MenuItem("drink_lemonade", "Fresh Lemonade", MenuCategory.DRINK, 22_000.0),
        MenuItem("drink_berry", "Berry Smoothie", MenuCategory.DRINK, 30_000.0),
        MenuItem("drink_hibiscus", "Iced Hibiscus", MenuCategory.DRINK, 24_000.0),
        MenuItem("drink_ginger", "Ginger Honey", MenuCategory.DRINK, 25_000.0),
        // Snacks
        MenuItem("snack_banana", "Banana Bread", MenuCategory.SNACK, 20_000.0),
        MenuItem("snack_granola", "Granola Bar", MenuCategory.SNACK, 15_000.0),
        MenuItem("snack_wrap", "Veggie Wrap", MenuCategory.SNACK, 32_000.0),
        MenuItem("snack_trailmix", "Trail Mix", MenuCategory.SNACK, 18_000.0),
        MenuItem("snack_scone", "Almond Scone", MenuCategory.SNACK, 22_000.0)
    )

    fun byId(id: String): MenuItem? = items.firstOrNull { it.id == id }
}
