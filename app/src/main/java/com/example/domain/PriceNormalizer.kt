package com.example.domain

import java.util.Locale

object PriceNormalizer {

    /**
     * Cleans, filters, normalizes, and sorts product results.
     * Enforces that each listing contains the search query token or synonyms to exclude unrelated parts or accessories.
     */
    fun normalizeAndSort(
        rawResults: List<Product>,
        query: String,
        includeShipping: Boolean
    ): List<Product> {
        val tokens = query.lowercase(Locale.ROOT)
            .split("\\s+".toRegex())
            .filter { it.isNotBlank() }

        if (tokens.isEmpty()) return emptyList()

        return rawResults
            .filter { product ->
                // Apply Title Filtering Guardrail to drop peripheral items (e.g. "cap", "case")
                isValidForQuery(product.title, tokens)
            }
            .map { product ->
                // Normalization core logic: Total = Base + Shipping - Discount
                val calculatedShipping = if (includeShipping) product.shippingCost else 0.0
                val totalNormalized = (product.basePrice + calculatedShipping - product.discount)
                    .coerceAtLeast(0.0) // Avoid negative pricing

                // Round to 2 decimal places for consistent presentation
                val roundedTotal = Math.round(totalNormalized * 100.0) / 100.0

                product.copy(
                    totalNormalizedPrice = roundedTotal
                )
            }
            // Sort ascending by total normalized price
            .sortedBy { it.totalNormalizedPrice }
    }

    /**
     * Checks if the product title contains the search keywords or their synonyms.
     */
    private fun isValidForQuery(title: String, queryTokens: List<String>): Boolean {
        val titleLower = title.lowercase(Locale.ROOT)

        // For simple substring match, check if any token from search matches or matches its synonym in the title
        return queryTokens.any { token ->
            titleLower.contains(token) || getSynonyms(token).any { synonym ->
                titleLower.contains(synonym)
            }
        }
    }

    /**
     * Common retail synonyms to keep searches accessible and error-tolerant.
     */
    private fun getSynonyms(token: String): List<String> {
        return when (token) {
            "water" -> listOf("purified", "spring water", "beverage", "hydration", "h2o", "drink")
            "phone" -> listOf("smartphone", "iphone", "android", "mobile", "cell")
            "charger" -> listOf("charging", "cable", "adapter", "usb")
            "shoe" -> listOf("footwear", "sneaker", "sandal", "trainer", "boot", "cleat")
            "cable" -> listOf("cord", "wire", "adapter", "usb")
            "bottle" -> listOf("flask", "canteen", "container", "jug", "tumbler")
            "laptop" -> listOf("computer", "notebook", "macbook", "chromebook")
            "shirt" -> listOf("tee", "tshirt", "clothing", "apparel", "polo")
            "pen" -> listOf("ballpoint", "pencil", "marker", "stationery", "ink")
            "book" -> listOf("novel", "paperback", "hardcover", "textbook", "reading")
            "bag" -> listOf("backpack", "sack", "pouch", "duffel", "tote")
            else -> emptyList()
        }
    }
}
