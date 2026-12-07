package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class HewanDto(
    val id: String? = null,
    val nama: String? = null,
    val jenis: String? = null,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Double? = null,
    val status: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Double,
    val status: String
)

data class HewanListResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: List<HewanDto>? = null
)

data class HewanSingleResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: HewanDto? = null
)

data class HewanDetailResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: HewanDto? = null
)