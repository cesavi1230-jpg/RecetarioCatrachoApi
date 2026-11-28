package com.ucenm.recetariocatrachoapp.network

import com.ucenm.recetariocatrachoapp.BuildConfig

fun String?.toAbsoluteUrl(): String? {
    if (this.isNullOrBlank()) return null
    return if (this.startsWith("http://") || this.startsWith("https://")) {
        this
    } else {
        val baseUrl = BuildConfig.API_BASE_URL.removeSuffix("/")
        val path = if (this.startsWith("/")) this else "/$this"
        "$baseUrl$path"
    }
}
