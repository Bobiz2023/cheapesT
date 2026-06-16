package com.example.domain

data class Product(
    val uniqueId: String,
    val title: String,
    val sourceMerchant: String,
    val basePrice: Double,
    val shippingCost: Double,
    val discount: Double = 0.0,
    val totalNormalizedPrice: Double,
    val targetPurchaseUrl: String,
    val thumbnailUrl: String
)
