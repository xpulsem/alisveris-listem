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
    val recipeEmojis = listOf("🍳", "🍝", "🍲", "🥗", "🥪", "🔥", "🥐", "🍽️", "🥙", "🍰")
    val commonUnits = listOf("adet", "kg", "g", "L", "mL", "paket", "kutu", "demet", "koli", "şişe")

    private val byId = defaultCategories.associateBy { it.id }

    fun find(id: String): ShoppingCategory = byId[id] ?: defaultCategories.last()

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
        SuggestionItem("Kivi", "manav", "kg"),

        // Fırın & Ekmek
        SuggestionItem("Ekmek", "firin", "adet"),
        SuggestionItem("Tam Buğday Ekmeği", "firin", "adet"),
        SuggestionItem("Tost Ekmeği", "firin", "paket"),
        SuggestionItem("Lavaş", "firin", "paket"),
        SuggestionItem("Simit", "firin", "adet"),
        SuggestionItem("Poğaça", "firin", "adet"),
        SuggestionItem("Yufka", "firin", "paket"),
        SuggestionItem("Galeta Unu", "firin", "paket"),
        SuggestionItem("Hamburger Ekmeği", "firin", "paket"),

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
        SuggestionItem("Çikolata Kreması", "sut", "kavanoz"),

        // Et, Tavuk & Balık
        SuggestionItem("Tavuk Göğsü", "et", "kg"),
        SuggestionItem("Tavuk But", "et", "kg"),
        SuggestionItem("Tavuk Kanat", "et", "kg"),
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
        SuggestionItem("Konserve Mısır", "temel", "kutu"),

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

    val builtInRecipes: List<MealRecipe> = listOf(
        MealRecipe(
            id = "rec_kahvalti",
            name = "Pazar Kahvaltısı",
            emoji = "🍳",
            servings = 4,
            ingredients = listOf(
                RecipeIngredient("Yumurta", 1, "koli", "sut"),
                RecipeIngredient("Beyaz Peynir", 1, "paket", "sut"),
                RecipeIngredient("Kaşar Peyniri", 1, "paket", "sut"),
                RecipeIngredient("Siyah Zeytin", 1, "paket", "sut"),
                RecipeIngredient("Domates", 1, "kg", "manav"),
                RecipeIngredient("Salatalık", 1, "kg", "manav"),
                RecipeIngredient("Simit", 4, "adet", "firin"),
                RecipeIngredient("Sucuk", 1, "paket", "et"),
                RecipeIngredient("Tereyağı", 1, "paket", "sut")
            )
        ),
        MealRecipe(
            id = "rec_menemen",
            name = "Menemen",
            emoji = "🍅",
            servings = 2,
            ingredients = listOf(
                RecipeIngredient("Domates", 4, "adet", "manav", "Olgun"),
                RecipeIngredient("Yeşil Biber", 4, "adet", "manav"),
                RecipeIngredient("Yumurta", 4, "adet", "sut"),
                RecipeIngredient("Tereyağı", 1, "paket", "sut"),
                RecipeIngredient("Kaşar Peyniri", 1, "paket", "sut", "İsteğe bağlı"),
                RecipeIngredient("Ekmek", 1, "adet", "firin")
            )
        ),
        MealRecipe(
            id = "rec_makarna",
            name = "Kremalı Mantarlı Tavuklu Makarna",
            emoji = "🍝",
            servings = 2,
            ingredients = listOf(
                RecipeIngredient("Makarna", 1, "paket", "temel"),
                RecipeIngredient("Tavuk Göğsü", 500, "g", "et"),
                RecipeIngredient("Mantar", 1, "paket", "manav"),
                RecipeIngredient("Krema", 1, "paket", "sut"),
                RecipeIngredient("Sarımsak", 1, "adet", "manav"),
                RecipeIngredient("Kaşar Peyniri", 1, "paket", "sut")
            )
        ),
        MealRecipe(
            id = "rec_tavuk_sote",
            name = "Tavuk Sote & Pilav",
            emoji = "🍗",
            servings = 3,
            ingredients = listOf(
                RecipeIngredient("Tavuk Göğsü", 1, "kg", "et"),
                RecipeIngredient("Yeşil Biber", 4, "adet", "manav"),
                RecipeIngredient("Kapya Biber", 2, "adet", "manav"),
                RecipeIngredient("Domates", 3, "adet", "manav"),
                RecipeIngredient("Soğan", 2, "adet", "manav"),
                RecipeIngredient("Pirinç", 1, "kg", "temel"),
                RecipeIngredient("Domates Salçası", 1, "kavanoz", "temel")
            )
        ),
        MealRecipe(
            id = "rec_karniyarik",
            name = "Karnıyarık",
            emoji = "🍆",
            servings = 4,
            ingredients = listOf(
                RecipeIngredient("Patlıcan", 1, "kg", "manav", "Kemer patlıcan"),
                RecipeIngredient("Dana Kıyma", 500, "g", "et"),
                RecipeIngredient("Soğan", 2, "adet", "manav"),
                RecipeIngredient("Domates", 3, "adet", "manav"),
                RecipeIngredient("Yeşil Biber", 6, "adet", "manav"),
                RecipeIngredient("Sarımsak", 1, "adet", "manav"),
                RecipeIngredient("Maydanoz", 1, "demet", "manav"),
                RecipeIngredient("Domates Salçası", 1, "kavanoz", "temel")
            )
        ),
        MealRecipe(
            id = "rec_mercimek",
            name = "Mercimek Çorbası",
            emoji = "🍲",
            servings = 4,
            ingredients = listOf(
                RecipeIngredient("Kırmızı Mercimek", 1, "kg", "temel"),
                RecipeIngredient("Soğan", 1, "adet", "manav"),
                RecipeIngredient("Patates", 1, "adet", "manav"),
                RecipeIngredient("Havuç", 1, "adet", "manav"),
                RecipeIngredient("Limon", 2, "adet", "manav"),
                RecipeIngredient("Tereyağı", 1, "paket", "sut")
            )
        ),
        MealRecipe(
            id = "rec_tost",
            name = "Karışık Tost & Ayran",
            emoji = "🥪",
            servings = 2,
            ingredients = listOf(
                RecipeIngredient("Tost Ekmeği", 1, "paket", "firin"),
                RecipeIngredient("Kaşar Peyniri", 1, "paket", "sut"),
                RecipeIngredient("Sucuk", 1, "paket", "et"),
                RecipeIngredient("Domates", 2, "adet", "manav"),
                RecipeIngredient("Ayran", 1, "L", "icecek")
            )
        ),
        MealRecipe(
            id = "rec_mangal",
            name = "Mangal & Piknik",
            emoji = "🔥",
            servings = 4,
            ingredients = listOf(
                RecipeIngredient("Tavuk Kanat", 1, "kg", "et"),
                RecipeIngredient("Köfte", 2, "paket", "et"),
                RecipeIngredient("Lavaş", 2, "paket", "firin"),
                RecipeIngredient("Domates", 1, "kg", "manav"),
                RecipeIngredient("Yeşil Biber", 1, "kg", "manav"),
                RecipeIngredient("Soğan", 1, "kg", "manav"),
                RecipeIngredient("Ayran", 2, "L", "icecek"),
                RecipeIngredient("Peçete", 1, "paket", "temizlik"),
                RecipeIngredient("Çöp Poşeti", 1, "paket", "temizlik")
            )
        )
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
        "kavanoz" to "kavanoz", "dilim" to "dilim", "poşet" to "poşet",
        "diş" to "diş", "bardak" to "bardak", "kaşık" to "kaşık"
    )

    private val turkishNumberWords = mapOf(
        "bir" to "1", "iki" to "2", "üç" to "3", "dört" to "4",
        "beş" to "5", "altı" to "6", "yedi" to "7", "sekiz" to "8",
        "dokuz" to "9", "on" to "10", "on iki" to "12", "on beş" to "15", "yirmi" to "20"
    )

    fun guessCategory(
        name: String,
        history: List<HistoryEntry> = emptyList(),
        fallback: String = "diger"
    ): String {
        val lower = name.trim().lowercase(trLocale)
        if (lower.isEmpty()) return fallback

        history.firstOrNull { it.name.lowercase(trLocale) == lower }?.let { return it.categoryId }

        builtInProducts.firstOrNull { it.name.lowercase(trLocale) == lower }?.let { return it.categoryId }
        builtInProducts.firstOrNull {
            val prod = it.name.lowercase(trLocale)
            lower.contains(prod) || prod.contains(lower)
        }?.let { return it.categoryId }

        return when {
            Regex("(domates|salatalık|biber|soğan|patates|elma|muz|portakal|limon|marul|maydanoz|meyve|sebze|havuç|çilek|avokado|üzüm|sarımsak|patlıcan|kabak|ıspanak|mantar|roka|dereotu|mandalina|armut|nar|kiraz|karpuz|kavun|kivi)").containsMatchIn(lower) -> "manav"
            Regex("(ekmek|simit|poğaça|börek|lavaş|yufka|pide|baget|kruvasan|galeta)").containsMatchIn(lower) -> "firin"
            Regex("(süt|yoğurt|peynir|yumurta|tereyağ|kaymak|zeytin|bal|reçel|tahin|pekmez|labne|lor|kaşar|krema|fıstık ezmesi)").containsMatchIn(lower) -> "sut"
            Regex("(tavuk|et|kıyma|balık|sucuk|salam|sosis|köfte|biftek|hindi|bonfile|pastırma|somon|hamsi|ton balığı|ciğer|pirzola|kanat)").containsMatchIn(lower) -> "et"
            Regex("(makarna|pirinç|bulgur|un|şeker|tuz|yağ|salça|mercimek|nohut|fasulye|yulaf|baharat|ketçap|mayonez|sirke|sos|çorba|şehriye|irmik|nişasta|maya|mısır)").containsMatchIn(lower) -> "temel"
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
     * Normalizes spoken Turkish numbers and half-kilo phrases before parsing.
     * Example: "yarım kilo kıyma ve iki ekmek" -> "500 g kıyma, 2 ekmek"
     */
    private fun normalizeSpokenTurkish(input: String): String {
        var s = input.trim()
        s = s.replace(Regex("\\byarım\\s+(kilo|kg|kilogram)\\b", RegexOption.IGNORE_CASE), "500 g")
        s = s.replace(Regex("\\bçeyrek\\s+(kilo|kg|kilogram)\\b", RegexOption.IGNORE_CASE), "250 g")
        s = s.replace(Regex("\\byarım\\s+(litre|lt|l)\\b", RegexOption.IGNORE_CASE), "500 mL")
        // Replace spoken number words when followed by a space and a word
        turkishNumberWords.entries.sortedByDescending { it.key.length }.forEach { (word, digit) ->
            s = s.replace(Regex("\\b$word\\b(?=\\s+[a-zA-ZçğıöşüÇĞİÖŞÜ])", RegexOption.IGNORE_CASE), digit)
        }
        return s
    }

    /**
     * Parses natural-language Turkish grocery input (typed or spoken):
     * - "2 kg domates, 3 ekmek (tam buğday)"
     * - "iki kilo elma ve yarım kilo kıyma"
     * - Multi-line recipe ingredients pasted directly
     */
    fun parseSmartInput(
        rawInput: String,
        manualUnit: String,
        manualCatId: String,
        activeFilter: String,
        history: List<HistoryEntry>
    ): List<ParsedEntry> {
        val normalized = normalizeSpokenTurkish(rawInput)
        if (normalized.isEmpty()) return emptyList()

        val chunks = normalized
            .split(Regex("[,;\\n]+|\\s+ve\\s+", RegexOption.IGNORE_CASE))
            .map { it.replace(Regex("^[\\s•\\-*✓✔★]+|^\\d+[.)]\\s+"), "").trim() }
            .filter { it.isNotEmpty() }

        val unitPattern = unitLookup.keys.sortedByDescending { it.length }.joinToString("|")
        val leadRegex = Regex("^(\\d+)\\s*(?:x\\s*)?($unitPattern)?\\s+(.+)$", RegexOption.IGNORE_CASE)
        val trailRegex = Regex("^(.+?)\\s+(\\d+)\\s*(?:x)?\\s*($unitPattern)?$", RegexOption.IGNORE_CASE)
        val measureLeadRegex = Regex("^(\\d+(?:[.,/]\\d+)?)\\s*(su bardağı|çay bardağı|yemek kaşığı|tatlı kaşığı|çay kaşığı|tutam|avuç)\\s+(.+)$", RegexOption.IGNORE_CASE)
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

            val measureMatch = measureLeadRegex.matchEntire(chunk)
            val leadMatch = if (measureMatch == null) leadRegex.matchEntire(chunk) else null
            val trailMatch = if (measureMatch == null && leadMatch == null) trailRegex.matchEntire(chunk) else null

            when {
                measureMatch != null -> {
                    val mAmount = measureMatch.groupValues[1]
                    val mUnit = measureMatch.groupValues[2]
                    itemName = measureMatch.groupValues[3].trim()
                    extractedNote = listOf("$mAmount $mUnit", extractedNote).filter { it.isNotBlank() }.joinToString(" • ")
                }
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

    /**
     * Suggests items user frequently buys (count >= 2) that are NOT currently in the pending list.
     */
    fun suggestRestockItems(
        history: List<HistoryEntry>,
        existingPendingNames: Set<String>,
        limit: Int = 6
    ): List<HistoryEntry> {
        return history
            .filter { it.count >= 2 && it.name.lowercase(trLocale) !in existingPendingNames }
            .sortedWith(compareByDescending<HistoryEntry> { it.count }.thenBy { it.lastUsedAt })
            .take(limit)
    }

    fun suggestItems(
        query: String,
        history: List<HistoryEntry>,
        existingPendingNames: Set<String>,
        limit: Int = 8
    ): List<SuggestionItem> {
        val q = normalizeSpokenTurkish(query).lowercase(trLocale)
        if (q.isEmpty()) return emptyList()

        val cleanQ = q.replace(Regex("^\\d+\\s*(kg|kilo|g|gr|l|lt|adet|paket|kutu|demet|şişe)?\\s*"), "").trim()
        if (cleanQ.isEmpty()) return emptyList()

        val seen = HashSet<String>()
        val results = ArrayList<SuggestionItem>()

        history
            .sortedByDescending { it.count }
            .filter { it.name.lowercase(trLocale).contains(cleanQ) }
            .forEach { h ->
                val key = h.name.lowercase(trLocale)
                if (key !in existingPendingNames && seen.add(key)) {
                    results.add(SuggestionItem(h.name, h.categoryId, h.unit, fromHistory = true))
                }
            }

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
