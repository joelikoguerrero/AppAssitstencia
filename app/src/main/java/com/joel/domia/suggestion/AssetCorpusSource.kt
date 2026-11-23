package com.joel.domia.suggestion

import android.content.Context

class AssetCorpusSource(
    private val context: Context,
    private val fileName: String = "corpus_inmobiliario.txt",
) : CorpusSource {
    override fun lines(): List<String> =
        context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readLines() }
}
