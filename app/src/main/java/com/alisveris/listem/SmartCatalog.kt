package com.alisveris.listem

import java.util.Locale

object SmartCatalog {
    val trLocale: Locale = Locale.forLanguageTag("tr-TR")

    val defaultCategories = listOf(
        ShoppingCategory("manav", "Manav & Sebze", "🥬"),
        ShoppingCategory("firin", "Fırın & Ekmek", "🥖"),
        ShoppingCategory("sut", "Süt & Kahvaltı", "🥛"),
        ShoppingCategory("et", "Et, Tavuk & Balık", "🍗"),
        ShoppingCategory("temel", "Temel Gıda", "🍚"),
        ShoppingCategory("atistirmalik", "Atıştırmalık", "🍪"),
        ShoppingCategory("icecek", "İçecekler", "🥤"),
        ShoppingCategory("kisisel", "Kişisel Bakım", "🧴"),
        ShoppingCategory("temizlik", "Ev & Temizlik", "🧼"),
        ShoppingCategory("diger", "Diğer", "📦")
    )

    val listEmojis = listOf("🛒", "🏠", "🥬", "🍗", "🎉", "🏕️", "🧼", "👶", "💊", "⚡")

    val commonUnits = listOf("adet", "kg", "g", "L", "mL", "paket", "kutu", "demet", "koli", "şişe")

    private val byId = defaultCategories.associateBy { it.id }

    fun find(id: String): ShoppingCategory = byId[id] ?: defaultCategories.last()

    fun orderedCategories(customOrder: List<String>): List<ShoppingCategory> {
        if (customOrder.isEmpty()) return defaultCategories
        val ordered = customOrder.mapNotNull { byId[it] }
        val remaining = defaultCategories.filter { cat -> ordered.none { it.id == cat.id } }
        return ordered + remaining
    }

    val builtInProducts: List<SuggestionItem> = listOf(
        // Manav & Sebze
        SuggestionItem("Domates", "manav", "kg"),
        SuggestionItem("Salatalık", "manav", "kg"),
        SuggestionItem("Patates", "manav", "kg"),
        SuggestionItem("Soğan", "manav", "kg"),
        SuggestionItem("Sarımsak", "manav", "adet"),
        SuggestionItem("Yeşil Biber", "manav", "kg"),
        SuggestionItem("Kapya Biber", "manav", "kg"),
        SuggestionItem("Patlıcan", "manav", "kg"),
        SuggestionItem("Kabak", "manav", "kg"),
        SuggestionItem("Havuç", "manav", "kg"),
        SuggestionItem("Limon", "manav", "kg"),
        SuggestionItem("Marul", "manav", "adet"),
        SuggestionItem("Maydanoz", "manav", "demet"),
        SuggestionItem("Dereotu", "manav", "demet"),
        SuggestionItem("Roka", "manav", "demet"),
        SuggestionItem("Taze Soğan", "manav", "demet"),
        SuggestionItem("Ispanak", "manav", "kg"),
        SuggestionItem("Brokoli", "manav", "adet"),
        SuggestionItem("Mantar", "manav", "paket"),
        SuggestionItem("Elma", "manav", "kg"),
        SuggestionItem("Muz", "manav", "kg"),
        SuggestionItem("Portakal", "manav", "kg"),
        SuggestionItem("Mandalina", "manav", "kg"),
        SuggestionItem("Çilek", "manav", "paket"),
        SuggestionItem("Üzüm", "manav", "kg"),
        SuggestionItem("Avokado", "manav", "adet"),
        SuggestionItem("Armut", "manav", "kg"),
        SuggestionItem("Nar", "manav", "kg"),

        // Fırın & Ekmek
        SuggestionItem("Ekmek", "firin", "adet"),
        SuggestionItem("Tam Buğday Ekmeği", "firin", "adet"),
        SuggestionItem("Tost Ekmeği", "firin", "paket"),
        SuggestionItem("Lavaş", "firin", "paket"),
        SuggestionItem("Simit", "firin", "adet"),
        SuggestionItem("Poğaça", "firin", "adet"),
        SuggestionItem("Yufka", "firin", "paket"),
        SuggestionItem("Galeta Unu", "firin", "paket"),

        // Süt & Kahvaltı
        SuggestionItem("Süt", "sut", "L"),
        SuggestionItem("Yoğurt", "sut", "kg"),
        SuggestionItem("Süzme Yoğurt", "sut", "kutu"),
        SuggestionItem("Yumurta", "sut", "koli"),
        SuggestionItem("Beyaz Peynir", "sut", "paket"),
        SuggestionItem("Kaşar Peyniri", "sut", "paket"),
        SuggestionItem("Labne", "sut", "kutu"),
        SuggestionItem("Lor Peyniri", "sut", "paket"),
        SuggestionItem("Tereyağı", "sut", "paket"),
        SuggestionItem("Kaymak", "sut", "kutu"),
        SuggestionItem("Siyah Zeytin", "sut", "paket"),
        SuggestionItem("Yeşil Zeytin", "sut", "paket"),
        SuggestionItem("Bal", "sut", "kavanoz"),
        SuggestionItem("Tahin", "sut", "kavanoz"),
        SuggestionItem("Pekmez", "sut", "kavanoz"),
        SuggestionItem("Reçel", "sut", "kavanoz"),
        SuggestionItem("Fıstık Ezmesi", "sut", "kavanoz"),
        SuggestionItem("Krema", "sut", "paket"),

        // Et, Tavuk & Balık
        SuggestionItem("Tavuk Göğsü", "et", "kg"),
        SuggestionItem("Tavuk But", "et", "kg"),
        SuggestionItem("Dana Kıyma", "et", "g"),
        SuggestionItem("Kuşbaşı Et", "et", "g"),
        SuggestionItem("Köfte", "et", "paket"),
        SuggestionItem("Sucuk", "et", "paket"),
        SuggestionItem("Salam", "et", "paket"),
        SuggestionItem("Sosis", "et", "paket"),
        SuggestionItem("Pastırma", "et", "paket"),
        SuggestionItem("Hindi Füme", "et", "paket"),
        SuggestionItem("Ton Balığı", "et", "kutu"),
        SuggestionItem("Somon", "et", "g"),

        // Temel Gıda
        SuggestionItem("Makarna", "temel", "paket"),
        SuggestionItem("Pirinç", "temel", "kg"),
        SuggestionItem("Bulgur", "temel", "kg"),
        SuggestionItem("Kırmızı Mercimek", "temel", "kg"),
        SuggestionItem("Nohut", "temel", "kg"),
        SuggestionItem("Kuru Fasulye", "temel", "kg"),
        SuggestionItem("Un", "temel", "kg"),
        SuggestionItem("Toz Şeker", "temel", "kg"),
        SuggestionItem("Tuz", "temel", "paket"),
        SuggestionItem("Zeytinyağı", "temel", "L"),
        SuggestionItem("Ayçiçek Yağı", "temel", "L"),
        SuggestionItem("Domates Salçası", "temel", "kavanoz"),
        SuggestionItem("Biber Salçası", "temel", "kavanoz"),
        SuggestionItem("Yulaf Ezmesi", "temel", "paket"),
        SuggestionItem("Ketçap", "temel", "şişe"),
        SuggestionItem("Mayonez", "temel", "şişe"),
        SuggestionItem("Sirke", "temel", "şişe"),
        SuggestionItem("Nar Ekşisi", "temel", "şişe"),
        SuggestionItem("Karabiber", "temel", "paket"),
        SuggestionItem("Pul Biber", "temel", "paket"),
        SuggestionItem("Kekik", "temel", "paket"),
        SuggestionItem("Kabartma Tozu", "temel", "paket"),
        SuggestionItem("Vanilya", "temel", "paket"),
        SuggestionItem("Hazır Çorba", "temel", "paket"),

        // Atıştırmalık
        SuggestionItem("Çikolata", "atistirmalik", "adet"),
        SuggestionItem("Bisküvi", "atistirmalik", "paket"),
        SuggestionItem("Cips", "atistirmalik", "paket"),
        SuggestionItem("Kraker", "atistirmalik", "paket"),
        SuggestionItem("Kuruyemiş", "atistirmalik", "paket"),
        SuggestionItem("Ceviz", "atistirmalik", "g"),
        SuggestionItem("Badem", "atistirmalik", "g"),
        SuggestionItem("Fındık", "atistirmalik", "g"),
        SuggestionItem("Gofret", "atistirmalik", "adet"),
        SuggestionItem("Dondurma", "atistirmalik", "kutu"),

        // İçecekler
        SuggestionItem("Su", "icecek", "şişe"),
        SuggestionItem("Damacana Su", "icecek", "adet"),
        SuggestionItem("Maden Suyu", "icecek", "paket"),
        SuggestionItem("Çay", "icecek", "kg"),
        SuggestionItem("Türk Kahvesi", "icecek", "paket"),
        SuggestionItem("Filtre Kahve", "icecek", "paket"),
        SuggestionItem("Granül Kahve", "icecek", "kavanoz"),
        SuggestionItem("Ayran", "icecek", "L"),
        SuggestionItem("Kefir", "icecek", "L"),
        SuggestionItem("Kola", "icecek", "L"),
        SuggestionItem("Meyve Suyu", "icecek", "L"),
        SuggestionItem("Soğuk Çay", "icecek", "L"),

        // Kişisel Bakım
        SuggestionItem("Şampuan", "kisisel", "adet"),
        SuggestionItem("Duş Jeli", "kisisel", "adet"),
        SuggestionItem("Diş Macunu", "kisisel", "adet"),
        SuggestionItem("Diş Fırçası", "kisisel", "adet"),
        SuggestionItem("El Sabunu", "kisisel", "adet"),
        SuggestionItem("Deodorant", "kisisel", "adet"),
        SuggestionItem("Islak Mendil", "kisisel", "paket"),
        SuggestionItem("Pamuk", "kisisel", "paket"),
        SuggestionItem("Tıraş Bıçağı", "kisisel", "paket"),
        SuggestionItem("Nemlendirici Krem", "kisisel", "adet"),

        // Ev & Temizlik
        SuggestionItem("Tuvalet Kağıdı", "temizlik", "paket"),
        SuggestionItem("Kağıt Havlu", "temizlik", "paket"),
        SuggestionItem("Peçete", "temizlik", "paket"),
        SuggestionItem("Çamaşır Deterjanı", "temizlik", "adet"),
        SuggestionItem("Yumuşatıcı", "temizlik", "adet"),
        SuggestionItem("Bulaşık Deterjanı", "temizlik", "adet"),
        SuggestionItem("Bulaşık Tableti", "temizlik", "paket"),
        SuggestionItem("Yüzey Temizleyici", "temizlik", "adet"),
        SuggestionItem("Çamaşır Suyu", "temizlik", "adet"),
        SuggestionItem("Çöp Poşeti", "temizlik", "paket"),
        SuggestionItem("Buzdolabı Poşeti", "temizlik", "paket"),
        SuggestionItem("Bulaşık Süngeri", "temizlik", "paket"),
        SuggestionItem("Alüminyum Folyo", "temizlik", "adet"),
        SuggestionItem("Streç Film", "temizlik", "adet"),
        SuggestionItem("Yağlı Kağıt", "temizlik", "adet")
    )

    private val unitLookup = mapOf(
        "kg" to "kg", "kilo" to "kg", "kilogram" to "kg",
        "g" to "g", "gr" to "g", "gram" to "g",
        "l" to "L", "lt" to "L", "litre" to "L",
        "ml" to "mL", "mililitre" to "mL",
        "adet" to "adet", "tane" to "adet", "ad" to "adet",
        "paket" to "paket", "pk" to "paket", "pkt" to "paket",
        "kutu" to "kutu", "demet" to "demet", "bağ" to "demet",
        "koli" to "koli", "şişe" to "şişe", "sise" to "şişe",
        "kavanoz" to "kavanoz", "dilim" to "dilim", "poşet" to "poşet"
    )

    fun guessCategory(
        name: String,
        history: List<HistoryEntry> = emptyList(),
        fallback: String = "diger"
    ): String {
        val lower = name.trim().lowercase(trLocale)
        if (lower.isEmpty()) return fallback

        // 1. User history exact or partial match
        history.firstOrNull { it.name.lowercase(trLocale) == lower }?.let { return it.categoryId }

        // 2. Built-in catalog exact or substring match
        builtInProducts.firstOrNull { it.name.lowercase(trLocale) == lower }?.let { return it.categoryId }
        builtInProducts.firstOrNull {
            val prod = it.name.lowercase(trLocale)
            lower.contains(prod) || prod.contains(lower)
        }?.let { return it.categoryId }

        // 3. Turkish keyword rules
        return when {
            Regex("(domates|salatalık|biber|soğan|patates|elma|muz|portakal|limon|marul|maydanoz|meyve|sebze|havuç|çilek|avokado|üzüm|sarımsak|patlıcan|kabak|ıspanak|mantar|roka|dereotu|mandalina|armut|nar|kiraz|karpuz|kavun)").containsMatchIn(lower) -> "manav"
            Regex("(ekmek|simit|poğaça|börek|lavaş|yufka|pide|baget|kruvasan|galeta)").containsMatchIn(lower) -> "firin"
            Regex("(süt|yoğurt|peynir|yumurta|tereyağ|kaymak|zeytin|bal|reçel|tahin|pekmez|labne|lor|kaşar|krema|fıstık ezmesi)").containsMatchIn(lower) -> "sut"
            Regex("(tavuk|et|kıyma|balık|sucuk|salam|sosis|köfte|biftek|hindi|bonfile|pastırma|somon|hamsi|ton balığı|ciğer|pirzola)").containsMatchIn(lower) -> "et"
            Regex("(makarna|pirinç|bulgur|un|şeker|tuz|yağ|salça|mercimek|nohut|fasulye|yulaf|baharat|ketçap|mayonez|sirke|sos|çorba|şehriye|irmik|nişasta|maya)").containsMatchIn(lower) -> "temel"
            Regex("(cips|çikolata|bisküvi|gofret|kraker|kuruyemiş|fındık|fıstık|badem|ceviz|kek|dondurma|şekerleme|sakız|bar|çiğ köfte)").containsMatchIn(lower) -> "atistirmalik"
            Regex("(su|kola|gazoz|kahve|çay|meyve suyu|soda|maden suyu|şurup|enerji|ayran|kefir|limonata|ice tea)").containsMatchIn(lower) -> "icecek"
            Regex("(şampuan|duş jeli|diş macunu|diş fırça|sabun|deodorant|parfüm|ıslak mendil|pamuk|tıraş|krem|saç|ped|losyon)").containsMatchIn(lower) -> "kisisel"
            Regex("(deterjan|peçete|kağıt|havlu|tuvalet|çamaşır|bulaşık|poşet|sünger|temizleyici|yumuşatıcı|folyo|streç|çöp|kireç|yağ çözücü)").containsMatchIn(lower) -> "temizlik"
            else -> fallback
        }
    }

    fun defaultUnitFor(name: String, history: List<HistoryEntry> = emptyList()): String {
        val lower = name.trim().lowercase(trLocale)
        history.firstOrNull { it.name.lowercase(trLocale) == lower && it.unit.isNotBlank() }?.let { return it.unit }
        builtInProducts.firstOrNull { it.name.lowercase(trLocale) == lower }?.let { return it.defaultUnit }
        return ""
    }

    /**
     * Parses natural-language Turkish grocery input such as:
     * - "2 kg domates"
     * - "3 ekmek, 500 g kıyma, süt"
     * - "domates 2 kg (olgun olsun)"
     * - "2 kilo elma ve 1 paket makarna"
     */
    fun parseSmartInput(
        rawInput: String,
        manualUnit: String,
        manualCatId: String,
        activeFilter: String,
        history: List<HistoryEntry>
    ): List<ParsedEntry> {
        val normalized = rawInput.trim()
        if (normalized.isEmpty()) return emptyList()

        // Split by comma, semicolon, newline, or " ve " (only when used as list separator)
        val chunks = normalized
            .split(Regex("[,;\\n]+|\\s+ve\\s+", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val unitPattern = unitLookup.keys.sortedByDescending { it.length }.joinToString("|")
        val leadRegex = Regex("^(\\d+)\\s*(?:x\\s*)?($unitPattern)?\\s+(.+)$", RegexOption.IGNORE_CASE)
        val trailRegex = Regex("^(.+?)\\s+(\\d+)\\s*(?:x)?\\s*($unitPattern)?$", RegexOption.IGNORE_CASE)
        val noteRegex = Regex("\\(([^)]+)\\)")

        return chunks.mapNotNull { rawChunk ->
            var chunk = rawChunk
            var extractedNote = ""
            noteRegex.find(chunk)?.let { match ->
                extractedNote = match.groupValues[1].trim()
                chunk = chunk.replace(match.value, " ").replace(Regex("\\s+"), " ").trim()
            }
            if (chunk.isEmpty()) return@mapNotNull null

            var qty = 1
            var unit = manualUnit.trim()
            var itemName = chunk

            val leadMatch = leadRegex.matchEntire(chunk)
            val trailMatch = if (leadMatch == null) trailRegex.matchEntire(chunk) else null

            when {
                leadMatch != null -> {
                    qty = leadMatch.groupValues[1].toIntOrNull()?.coerceIn(1, 999) ?: 1
                    val matchedUnit = leadMatch.groupValues[2].lowercase(trLocale)
                    if (matchedUnit.isNotEmpty()) {
                        unit = unitLookup[matchedUnit] ?: matchedUnit
                    }
                    itemName = leadMatch.groupValues[3].trim()
                }
                trailMatch != null -> {
                    itemName = trailMatch.groupValues[1].trim()
                    qty = trailMatch.groupValues[2].toIntOrNull()?.coerceIn(1, 999) ?: 1
                    val matchedUnit = trailMatch.groupValues[3].lowercase(trLocale)
                    if (matchedUnit.isNotEmpty()) {
                        unit = unitLookup[matchedUnit] ?: matchedUnit
                    }
                }
            }

            if (itemName.isEmpty()) return@mapNotNull null

            // Capitalize first letter nicely in Turkish
            val formattedName = itemName.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(trLocale) else it.toString()
            }

            val resolvedCat = when {
                activeFilter != "all" -> activeFilter
                manualCatId != "diger" -> manualCatId
                else -> guessCategory(formattedName, history, "diger")
            }

            val resolvedUnit = if (unit.isNotBlank()) unit else defaultUnitFor(formattedName, history)

            ParsedEntry(
                name = formattedName,
                qty = qty,
                unit = resolvedUnit,
                categoryId = resolvedCat,
                note = extractedNote
            )
        }
    }

    fun suggestItems(
        query: String,
        history: List<HistoryEntry>,
        existingPendingNames: Set<String>,
        limit: Int = 8
    ): List<SuggestionItem> {
        val q = query.trim().lowercase(trLocale)
        if (q.isEmpty()) return emptyList()

        // Strip leading number/unit so typing "2 kg dom" still suggests "Domates"
        val cleanQ = q.replace(Regex("^\\d+\\s*(kg|kilo|g|gr|l|lt|adet|paket|kutu|demet|şişe)?\\s*"), "").trim()
        if (cleanQ.isEmpty()) return emptyList()

        val seen = HashSet<String>()
        val results = ArrayList<SuggestionItem>()

        // 1. User history first (sorted by frequency)
        history
            .sortedByDescending { it.count }
            .filter { it.name.lowercase(trLocale).contains(cleanQ) }
            .forEach { h ->
                val key = h.name.lowercase(trLocale)
                if (key !in existingPendingNames && seen.add(key)) {
                    results.add(SuggestionItem(h.name, h.categoryId, h.unit, fromHistory = true))
                }
            }

        // 2. Built-in products (startsWith first, then contains)
        val starts = builtInProducts.filter { it.name.lowercase(trLocale).startsWith(cleanQ) }
        val contains = builtInProducts.filter {
            val l = it.name.lowercase(trLocale)
            !l.startsWith(cleanQ) && l.contains(cleanQ)
        }

        (starts + contains).forEach { prod ->
            val key = prod.name.lowercase(trLocale)
            if (key !in existingPendingNames && seen.add(key)) {
                results.add(prod)
            }
        }

        return results.take(limit)
    }
}
