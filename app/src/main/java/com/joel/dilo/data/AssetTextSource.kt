package com.joel.dilo.data

import android.content.Context

fun interface TextSource {
    fun lines(): List<String>
}

class AssetTextSource(private val context: Context, private val fileName: String) : TextSource {
    override fun lines(): List<String> =
        context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readLines() }
}
