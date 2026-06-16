package com.example.data

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = "application/json",
    val temperature: Double? = 0.2
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

@JsonClass(generateAdapter = true)
data class ProductResultWrapper(
    val search_query: String,
    val normalized_results: List<RawProduct>
)

@JsonClass(generateAdapter = true)
data class RawProduct(
    val unique_id: String,
    val title: String,
    val source_merchant: String,
    val base_price: Double,
    val shipping_cost: Double,
    val discount: Double? = 0.0,
    val target_purchase_url: String,
    val thumbnail_url: String,
    val stock_status: String? = "IN_STOCK" // Help programmatically filter out out-of-stock items
)
