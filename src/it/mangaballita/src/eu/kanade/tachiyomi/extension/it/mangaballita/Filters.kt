package eu.kanade.tachiyomi.extension.it.mangaballita

import eu.kanade.tachiyomi.source.model.Filter

abstract class SelectFilter<T>(
    name: String,
    private val options: List<Pair<String, T>>,
) : Filter.Select<String>(
    name,
    options.map { it.first }.toTypedArray(),
) {
    val selected get() = options[state].second
}

class TriStateFilter<T>(name: String, val value: T) : Filter.TriState(name)

abstract class TriStateGroupFilter<T>(
    name: String,
    options: List<Pair<String, T>>,
) : Filter.Group<TriStateFilter<T>>(
    name,
    options.map { TriStateFilter(it.first, it.second) },
) {
    val included get() = state.filter { it.isIncluded() }.map { it.value }
    val excluded get() = state.filter { it.isExcluded() }.map { it.value }
}

class SortFilter :
    Filter.Sort(
        "Ordina per",
        arrayOf("Pertinenza", "Ultimi aggiornati", "Più visti", "Più votati", "Aggiunti di recente", "Titolo"),
        Selection(0, false),
    ) {
    val sortBy: String? get() = SORT_BY[state?.index ?: 0]
    val sortOrder get() = if (state?.ascending == true) "asc" else "desc"

    companion object {
        private val SORT_BY = arrayOf(null, "lastupdate", "views", "rating", "created_at", "name")
    }
}

class TypeFilter :
    SelectFilter<String>(
        "Tipo",
        options = listOf(
            "Tutti" to "",
            "Manga" to "manga",
            "Manhwa" to "manhwa",
            "Manhua" to "manhua",
            "Fumetti" to "comics",
        ),
    )

// The API matches a single code as the site stores it, e.g. "cn" rather than "zh" for most Chinese titles.
class OriginalLanguageFilter :
    SelectFilter<String>(
        "Lingua originale",
        options = listOf(
            "Tutti" to "",
            "Giapponese" to "ja",
            "Coreano" to "ko",
            "Cinese" to "cn",
            "Inglese" to "en",
            "Filippino" to "tl",
            "Francese" to "fr",
            "Tedesco" to "de",
            "Indonesiano" to "id",
            "Italiano" to "it",
            "Malese" to "ms",
            "Polacco" to "pl",
            "Portoghese (BR)" to "pt-br",
            "Russo" to "ru",
            "Spagnolo" to "es",
            "Svedese" to "sv",
            "Tailandese" to "th",
            "Vietnamita" to "vi",
        ),
    )

class TranslatedLanguageFilter : Filter.CheckBox("Solo titoli con capitoli in italiano", true)

class DemographicFilter :
    SelectFilter<String>(
        "Demografia",
        options = listOf(
            "Tutti" to "",
            "Shounen" to "shounen",
            "Shoujo" to "shoujo",
            "Seinen" to "seinen",
            "Josei" to "josei",
        ),
    )

class StatusFilter :
    SelectFilter<String>(
        "Stato di pubblicazione",
        options = listOf(
            "Tutti" to "",
            "In corso" to "ongoing",
            "Completato" to "completed",
            "In pausa" to "hiatus",
            "Cancellato" to "cancelled",
        ),
    )

class TagModeFilter :
    SelectFilter<String>(
        "Modalità tag",
        options = listOf(
            "Tutti i tag (E)" to "AND",
            "Almeno un tag (O)" to "OR",
        ),
    )

class ContentFilter :
    TriStateGroupFilter<String>(
        "Contenuti",
        options = listOf(
            "Gore" to "685148d115e8b86aae68e4f3",
            "Violenza sessuale" to "685146c5f3ed681c80f257e7",
        ),
    )

class FormatFilter :
    TriStateGroupFilter<String>(
        "Formato",
        options = listOf(
            "4-koma" to "685148d115e8b86aae68e4ec",
            "Adattamento" to "685148cf15e8b86aae68e4de",
            "Antologia" to "685148e915e8b86aae68e558",
            "Premiato" to "685148fe15e8b86aae68e5a7",
            "Doujinshi" to "6851490e15e8b86aae68e5da",
            "Colorato dai fan" to "6851498215e8b86aae68e704",
            "A colori" to "685148d615e8b86aae68e502",
            "Scorrimento verticale" to "685148d915e8b86aae68e517",
            "Colorato ufficialmente" to "6851493515e8b86aae68e64a",
            "One-shot" to "685148eb15e8b86aae68e56c",
            "Autoprodotto" to "6851492e15e8b86aae68e633",
            "Webcomic" to "685148d715e8b86aae68e50d",
        ),
    )

class GenreFilter :
    TriStateGroupFilter<String>(
        "Genere",
        options = listOf(
            "Azione" to "685146c5f3ed681c80f257e3",
            "Per adulti" to "689371f0a943baf927094f03",
            "Avventura" to "685146c5f3ed681c80f257e6",
            "Boys' Love" to "685148ef15e8b86aae68e573",
            "Fumetto" to "68ecab8507ec62d87e62780f",
            "Commedia" to "685146c5f3ed681c80f257e5",
            "Crimine" to "685148da15e8b86aae68e51f",
            "Drammatico" to "685148cf15e8b86aae68e4dd",
            "Ecchi" to "6892a73ba943baf927094e37",
            "Fantasy" to "685146c5f3ed681c80f257ea",
            "Girls' Love" to "685148da15e8b86aae68e524",
            "Storico" to "685148db15e8b86aae68e527",
            "Horror" to "685148da15e8b86aae68e520",
            "Isekai" to "685146c5f3ed681c80f257e9",
            "Josei" to "694cc2d9f8014f5e0a63ac73",
            "Mahou shoujo" to "6851490d15e8b86aae68e5d4",
            "Manga" to "68ecab1e07ec62d87e627806",
            "Manhua" to "68ecab4807ec62d87e62780b",
            "Manhwa" to "68ecab3b07ec62d87e627809",
            "Maturo" to "68932d11a943baf927094e7b",
            "Mecha" to "6851490c15e8b86aae68e5d2",
            "Medico" to "6851494e15e8b86aae68e66e",
            "Mistero" to "685148d215e8b86aae68e4f4",
            "Filosofico" to "685148e215e8b86aae68e544",
            "Psicologico" to "685148d715e8b86aae68e507",
            "Vendetta" to "694cc2d9f8014f5e0a63ac75",
            "Romantico" to "685148cf15e8b86aae68e4db",
            "Fantascienza" to "685148cf15e8b86aae68e4da",
            "Shoujo" to "694cc2d9f8014f5e0a63ac74",
            "Shounen ai" to "689f0ab1f2e66744c6091524",
            "Slice of Life" to "685148d015e8b86aae68e4e3",
            "Smut" to "689371f2a943baf927094f04",
            "Sport" to "685148f515e8b86aae68e588",
            "Supereroi" to "6851492915e8b86aae68e61c",
            "Thriller" to "685148d915e8b86aae68e51e",
            "Tragedia" to "685148db15e8b86aae68e529",
            "Creato dagli utenti" to "68932c3ea943baf927094e77",
            "Wuxia" to "6851490715e8b86aae68e5c3",
            "Yaoi" to "68932f68a943baf927094eaa",
            "Yuri" to "6896a885a943baf927094f66",
        ),
    )

class ThemeFilter :
    TriStateGroupFilter<String>(
        "Tema",
        options = listOf(
            "3D" to "6a0026ba63a8d384c0a4be13",
            "Alieni" to "6851490d15e8b86aae68e5d5",
            "Animali" to "685148e715e8b86aae68e54b",
            "Fumetti" to "68bf09ff8fdeab0b6a9bc2b7",
            "Cucina" to "685148d215e8b86aae68e4f8",
            "Travestitismo" to "685148df15e8b86aae68e534",
            "Delinquenti" to "685148d915e8b86aae68e519",
            "Demoni" to "685146c5f3ed681c80f257e4",
            "Scambio di genere" to "685148d715e8b86aae68e505",
            "Fantasmi" to "685148d615e8b86aae68e501",
            "Gyaru" to "685148d015e8b86aae68e4e8",
            "Harem" to "685146c5f3ed681c80f257e8",
            "Hentai" to "68bfceaf4dbc442a26519889",
            "Incesto" to "685148f215e8b86aae68e584",
            "Loli" to "685148d715e8b86aae68e506",
            "Mafia" to "685148d915e8b86aae68e518",
            "Magia" to "685148d715e8b86aae68e509",
            "Manhwa 18+" to "68f5f5ce5f29d3c1863dec3a",
            "Arti marziali" to "6851490615e8b86aae68e5c2",
            "Militare" to "685148e215e8b86aae68e541",
            "Ragazze mostro" to "685148db15e8b86aae68e52c",
            "Mostri" to "685146c5f3ed681c80f257e2",
            "Musica" to "685148d015e8b86aae68e4e4",
            "Ninja" to "685148d715e8b86aae68e508",
            "Impiegati" to "685148d315e8b86aae68e4fd",
            "Poliziesco" to "6851498815e8b86aae68e714",
            "Post-apocalittico" to "685148e215e8b86aae68e540",
            "Reincarnazione" to "685146c5f3ed681c80f257e1",
            "Harem inverso" to "685148df15e8b86aae68e533",
            "Samurai" to "6851490415e8b86aae68e5b9",
            "Vita scolastica" to "685148d015e8b86aae68e4e7",
            "Seinen" to "6a0025c263a8d384c0a4be07",
            "Shota" to "685148d115e8b86aae68e4ed",
            "Soprannaturale" to "685148db15e8b86aae68e528",
            "Sopravvivenza" to "685148cf15e8b86aae68e4dc",
            "Viaggi nel tempo" to "6851490c15e8b86aae68e5d1",
            "Giochi tradizionali" to "6851493515e8b86aae68e645",
            "Vampiri" to "685148f915e8b86aae68e597",
            "Videogiochi" to "685148e115e8b86aae68e53c",
            "Villainess" to "6851492115e8b86aae68e602",
            "Realtà virtuale" to "68514a1115e8b86aae68e83e",
            "Zombie" to "6851490c15e8b86aae68e5d3",
        ),
    )
