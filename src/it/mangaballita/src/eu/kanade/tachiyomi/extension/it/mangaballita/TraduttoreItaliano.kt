package eu.kanade.tachiyomi.extension.it.mangaballita
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
/**
 * Traduzione automatica in italiano della trama mostrata nella scheda del manga.
 *
 * Manga Ball scrive la descrizione così (MarkdownDescription):
 *   valutazione
 *   ---
 *   sinossi (uno o più paragrafi)
 *   **Alternative Names:**
 *   - nomi alternativi
 * Si traduce solo la sinossi; valutazione e nomi alternativi restano com'erano, e l'etichetta
 * dei nomi alternativi diventa "Nomi alternativi".
 *
 * Servizi: prima l'endpoint gratuito di Google Translate (translate.googleapis.com, client=gtx);
 * se risponde con un errore (per esempio 429 "automated queries") si usa l'altro endpoint
 * gratuito di Google (clients5.google.com, client=dict-chrome-ex). Se falliscono tutti e due,
 * o se la richiesta va in timeout, resta la trama originale: non viene mai lanciata un'eccezione.
 */
internal class TraduttoreItaliano(client: OkHttpClient) {
    private val http = client.newBuilder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(15, TimeUnit.SECONDS)
        .build()
    private val cache = ConcurrentHashMap<String, String>()
    fun translateDescription(description: String?): String? {
        if (description.isNullOrBlank()) return description
        return try {
            translateDescriptionOrThrow(description)
        } catch (e: Throwable) {
            description
        }
    }
    private fun translateDescriptionOrThrow(description: String): String {
        val altIndex = ALT_LABELS.map { description.indexOf(it) }.filter { it >= 0 }.minOrNull()
        val head = if (altIndex != null) description.substring(0, altIndex) else description
        var tail = if (altIndex != null) description.substring(altIndex) else ""
        tail = tail.replaceFirst("**Alternative Names:**", "**Nomi alternativi:**")
        // La parte prima della sinossi (valutazione e separatore) non si traduce.
        val sepIndex = head.lastIndexOf(SEPARATOR)
        val prefix = if (sepIndex >= 0) head.substring(0, sepIndex + SEPARATOR.length) else ""
        val synopsis = if (sepIndex >= 0) head.substring(sepIndex + SEPARATOR.length) else head
        if (synopsis.isBlank()) return prefix + synopsis + tail
        val leading = synopsis.takeWhile { it.isWhitespace() }
        val trailing = synopsis.takeLastWhile { it.isWhitespace() }
        val translated = translate(synopsis.trim())
        return prefix + leading + translated + trailing + tail
    }

    /** Traduce [text] in italiano; in caso di errore restituisce [text]. */
    fun translate(text: String): String {
        if (text.isBlank() || looksItalian(text)) return text
        cache[text]?.let { return it }
        val translated = (tryTranslate { translateWithGtx(text) } ?: tryTranslate { translateWithClients5(text) })
            ?.trim()?.takeIf { it.isNotEmpty() } ?: return text
        if (cache.size > MAX_CACHE) cache.clear()
        cache[text] = translated
        return translated
    }
    private fun translateWithGtx(text: String): String? {
        val url = "https://translate.googleapis.com/translate_a/single".toHttpUrl().newBuilder()
            .addQueryParameter("client", "gtx")
            .addQueryParameter("sl", "auto")
            .addQueryParameter("tl", "it")
            .addQueryParameter("dt", "t")
            .addQueryParameter("q", text)
            .build()
        val body = execute(Request.Builder().url(url).build()) ?: return null
        // [[["pezzo tradotto","pezzo originale",...], ...], ..., "en"]
        val root = Json.parseToJsonElement(body) as? JsonArray ?: return null
        val segments = root.getOrNull(0) as? JsonArray ?: return null
        return segments.mapNotNull { ((it as? JsonArray)?.getOrNull(0) as? JsonPrimitive)?.contentOrNull }
            .joinToString("")
            .takeIf { it.isNotBlank() }
    }
    private fun translateWithClients5(text: String): String? {
        val url = "https://clients5.google.com/translate_a/t".toHttpUrl().newBuilder()
            .addQueryParameter("client", "dict-chrome-ex")
            .addQueryParameter("sl", "auto")
            .addQueryParameter("tl", "it")
            .build()
        // POST: la trama può essere lunga e non sempre entra in un URL.
        val request = Request.Builder().url(url)
            .post(FormBody.Builder().add("q", text).build())
            .build()
        val body = execute(request) ?: return null
        // [["testo tradotto","en"]] (testo singolo) oppure ["testo tradotto"]
        val root = Json.parseToJsonElement(body) as? JsonArray ?: return null
        val first = root.getOrNull(0) ?: return null
        return when (first) {
            is JsonArray -> (first.getOrNull(0) as? JsonPrimitive)?.contentOrNull
            is JsonPrimitive -> first.contentOrNull
            else -> null
        }?.takeIf { it.isNotBlank() }
    }
    private inline fun tryTranslate(block: () -> String?): String? = try {
        block()
    } catch (e: Throwable) {
        null
    }

    private fun execute(request: Request): String? = http.newCall(request).execute().use { response ->
        if (!response.isSuccessful) null else response.body.string()
    }

    /** Euristica: una sinossi già in italiano non si manda a tradurre. */
    private fun looksItalian(text: String): Boolean {
        val words = WORD_REGEX.findAll(text.lowercase()).map { it.value }.toList()
        if (words.size < 8) return false
        val it = words.count { it in ITALIAN_WORDS }
        val en = words.count { it in ENGLISH_WORDS }
        return it >= 3 && it > en * 2
    }
    private companion object {
        const val SEPARATOR = "\n\n---\n\n"
        const val MAX_CACHE = 500
        val WORD_REGEX = Regex("[a-zà-ù]+")
        val ALT_LABELS = listOf("**Alternative Names:**", "**Nomi alternativi:**")
        val ITALIAN_WORDS = setOf(
            "il", "lo", "la", "gli", "le", "di", "che", "è", "del", "della", "dei", "nel", "nella", "per", "con",
            "una", "un", "non", "sono", "suo", "sua", "anche", "come", "più", "ma", "dal", "dalla", "questo",
            "questa", "essere", "dopo", "quando", "loro", "viene", "alla", "agli", "lui", "lei",
        )
        val ENGLISH_WORDS = setOf(
            "the", "and", "of", "to", "is", "in", "his", "her", "he", "she", "with", "that", "was", "for", "on",
            "as", "by", "from", "this", "be", "are", "has", "have", "but", "who", "an", "at", "their",
        )
    }
}
