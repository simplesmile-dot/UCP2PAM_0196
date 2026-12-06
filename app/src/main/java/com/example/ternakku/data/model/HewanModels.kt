package com.example.ternakku.data.model

data class HewanDto(
    val id: String = "",
    val nama: String = "",
    val jenis: String = "",
    val jumlah: Int = 0,
    val harga: Double = 0.0,
    val status: String = "",
    val deskripsi: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    val jumlah: Int,
    val harga: Double,
    val status: String,
    val deskripsi: String? = null
)

data class HewanListResponse(
    val message: String? = null,
    val data: List<HewanDto> = emptyList()
)

data class HewanSingleResponse(
    val message: String? = null,
    val data: HewanDto? = null
)