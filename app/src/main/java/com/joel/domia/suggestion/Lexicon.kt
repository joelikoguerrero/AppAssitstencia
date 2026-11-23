package com.joel.domia.suggestion

object Lexicon {
    private val links = setOf(
        "el", "la", "los", "las", "lo", "un", "una", "unos", "unas", "de", "del", "al", "a", "en",
        "con", "sin", "para", "por", "y", "e", "o", "ni", "que", "se", "su", "sus", "muy", "más",
        "mucho", "mucha", "muchos", "todo", "toda", "todos", "todas", "este", "esta", "cerca",
        "bien", "también", "como", "desde", "hasta", "entre", "sobre", "tras", "durante", "cada",
        "otro", "otra", "mismo", "misma", "gran", "ya", "no", "le", "nos", "nuestra", "nuestro",
        "pocos", "pocas", "dos", "tres", "cuatro", "cinco", "seis", "mil", "cuarenta", "cincuenta",
        "quinientos", "segunda", "andando", "pie",
    )
    private val verbs = setOf(
        "dispone", "consta", "cuenta", "tiene", "tienen", "ofrece", "incluye", "está", "están",
        "es", "son", "encuentra", "distribuye", "vende", "alquila", "buscan", "contacte", "dude",
        "llámenos", "visítela", "encantará",
    )
    private val adjectives = setOf(
        "luminoso", "luminosa", "exterior", "exteriores", "interior", "amplio", "amplia", "amplios",
        "moderno", "moderna", "modernos", "céntrico", "céntrica", "tranquilo", "tranquila",
        "independiente", "comunitaria", "comunitario", "precioso", "preciosa", "magnífico",
        "magnífica", "bonito", "bonita", "espectacular", "ideal", "perfecto", "perfecta",
        "unifamiliar", "nueva", "nuevo", "rústico", "inmejorable", "interesante", "única",
        "mejores", "grandes", "primera", "principal", "lista", "listo", "empotrados",
        "americana", "abierta", "público", "verdes", "propio", "alta", "buena", "buenas",
        "próximo", "inmediata", "pequeñas", "privilegiada", "larga", "doble", "fácil",
        "excelente", "despejadas", "completos", "completo",
    )
    private val nouns = setOf("mar", "lugar", "local", "hogar", "solar", "portal", "mes")
    private val adjectiveEndings = listOf("ado", "ada", "ados", "adas", "ido", "ida", "idos", "idas", "oso", "osa", "ble", "bles", "al", "ales")
    private val infinitiveEndings = listOf("ar", "er", "ir")

    fun kindOf(word: String): WordKind = when {
        word in nouns -> WordKind.NOUN
        word in links -> WordKind.LINK
        word in verbs -> WordKind.VERB
        word in adjectives -> WordKind.ADJECTIVE
        word.endsWith("mente") -> WordKind.LINK
        adjectiveEndings.any(word::endsWith) -> WordKind.ADJECTIVE
        infinitiveEndings.any(word::endsWith) -> WordKind.VERB
        word.length <= 2 -> WordKind.LINK
        else -> WordKind.NOUN
    }

    fun expectedAfter(token: String): Set<WordKind> {
        if (token == NGramModel.START || token == ",") return WordKind.entries.toSet()
        return when (kindOf(token)) {
            WordKind.LINK -> setOf(WordKind.NOUN, WordKind.ADJECTIVE)
            WordKind.NOUN -> setOf(WordKind.ADJECTIVE, WordKind.LINK)
            WordKind.ADJECTIVE -> setOf(WordKind.LINK, WordKind.NOUN)
            WordKind.VERB -> setOf(WordKind.LINK, WordKind.NOUN)
        }
    }
}
