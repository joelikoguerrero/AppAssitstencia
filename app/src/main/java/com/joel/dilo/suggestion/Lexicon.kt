package com.joel.dilo.suggestion

object Lexicon {
    private val fillers = setOf(
        "el", "la", "los", "las", "lo", "un", "una", "unos", "unas", "de", "del", "al", "a", "en",
        "con", "sin", "para", "por", "y", "e", "o", "ni", "que", "se", "me", "te", "le", "nos", "les",
        "mi", "mis", "tu", "tus", "su", "sus", "este", "esta", "esto", "eso", "hasta", "desde", "pero",
    )
    private val links = setOf(
        "el", "la", "los", "las", "lo", "un", "una", "unos", "unas", "de", "del", "al", "a", "en",
        "con", "sin", "para", "por", "y", "e", "o", "ni", "que", "qué", "se", "me", "te", "le", "nos",
        "mi", "mis", "tu", "tus", "su", "sus", "muy", "más", "menos", "mucho", "mucha", "poco", "algo",
        "nada", "todo", "toda", "este", "esta", "eso", "esto", "aquí", "allí", "ahí", "ya", "no", "sí",
        "también", "como", "cómo", "dónde", "cuándo", "contigo", "conmigo", "hoy", "ayer", "ahora",
        "después", "antes", "pronto", "luego", "otra", "otro", "vez", "hasta", "desde",
    )
    private val verbs = setOf(
        "quiero", "quieres", "quiere", "necesito", "necesitas", "tengo", "tienes", "tiene", "estoy",
        "estás", "está", "estamos", "soy", "eres", "es", "voy", "vas", "va", "vamos", "puedo", "puedes",
        "gusta", "duele", "encuentro", "siento", "sé", "entiendo", "hace", "hay", "dame", "ayúdame",
        "llama", "espera", "ven", "mira", "viene", "fui", "estuve", "volvemos",
    )
    private val adjectives = setOf(
        "feliz", "contento", "contenta", "triste", "enfadado", "enfadada", "cansado", "cansada",
        "asustado", "asustada", "nervioso", "nerviosa", "tranquilo", "tranquila", "enfermo", "enferma",
        "solo", "sola", "bien", "mal", "rico", "rica", "frío", "fría", "caliente", "aburrido", "aburrida",
    )
    private val nouns = setOf("ayer", "mujer", "mar", "lugar", "hogar", "azúcar", "bar", "helado", "pescado", "lado", "médico")
    private val adjectiveEndings = listOf("ado", "ada", "ido", "ida", "oso", "osa")
    private val infinitiveEndings = listOf("ar", "er", "ir")

    fun isFiller(word: String): Boolean = word in fillers

    fun kindOf(word: String): WordKind = when {
        word in fillers -> WordKind.LINK
        word in links -> WordKind.LINK
        word in nouns -> WordKind.NOUN
        word in verbs -> WordKind.VERB
        word in adjectives -> WordKind.ADJECTIVE
        word.endsWith("mente") -> WordKind.LINK
        infinitiveEndings.any(word::endsWith) -> WordKind.VERB
        adjectiveEndings.any(word::endsWith) -> WordKind.ADJECTIVE
        word.length <= 2 -> WordKind.LINK
        else -> WordKind.NOUN
    }

    fun expectedAfter(token: String): Set<WordKind> {
        if (token == NGramModel.START || token == ",") return WordKind.entries.toSet()
        return when (kindOf(token)) {
            WordKind.LINK -> setOf(WordKind.NOUN, WordKind.VERB)
            WordKind.NOUN -> setOf(WordKind.ADJECTIVE, WordKind.LINK)
            WordKind.ADJECTIVE -> setOf(WordKind.LINK, WordKind.NOUN)
            WordKind.VERB -> WordKind.entries.toSet()
        }
    }
}
