package com.articleone.app.data.model

/**
 * Display names for the fixed English keys used in articles.json (category,
 * part, part title) plus the "Article N" label, in all three app languages.
 * The JSON keeps English keys so filtering and ids never change; only what
 * the reader sees is translated. Tamil uses பிரிவு (as the Tamil screens
 * already do) and முகவுரை for the Preamble.
 */
object Labels {

    private const val PREAMBLE = "Preamble"

    fun articleLabel(number: String, lang: AppLanguage): String =
        if (number == PREAMBLE) preamble(lang) else when (lang) {
            AppLanguage.ENGLISH -> "Article $number"
            AppLanguage.HINDI -> "अनुच्छेद $number"
            AppLanguage.TAMIL -> "பிரிவு $number"
        }

    fun articleShortLabel(number: String, lang: AppLanguage): String =
        if (number == PREAMBLE) preamble(lang) else when (lang) {
            AppLanguage.ENGLISH -> "Art. $number"
            AppLanguage.HINDI -> "अनु. $number"
            AppLanguage.TAMIL -> "பிரிவு $number"
        }

    private fun preamble(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "Preamble"
        AppLanguage.HINDI -> "उद्देशिका"
        AppLanguage.TAMIL -> "முகவுரை"
    }

    /** "Part III" -> "भाग III" / "பகுதி III"; "Preamble" stays the Preamble. */
    fun part(part: String, lang: AppLanguage): String {
        if (part == PREAMBLE) return preamble(lang)
        val suffix = part.removePrefix("Part ").trim()
        return when (lang) {
            AppLanguage.ENGLISH -> part
            AppLanguage.HINDI -> "भाग $suffix"
            AppLanguage.TAMIL -> "பகுதி $suffix"
        }
    }

    fun partTitle(title: String, lang: AppLanguage): String =
        partTitles[title]?.let { pick(title, it, lang) } ?: title

    fun category(category: String, lang: AppLanguage): String =
        categories[category]?.let { pick(category, it, lang) } ?: category

    private fun pick(en: String, hiTa: Pair<String, String>, lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> en
        AppLanguage.HINDI -> hiTa.first
        AppLanguage.TAMIL -> hiTa.second
    }

    /** Every translated form of a category, used so search matches "मूल अधिकार" too. */
    fun categoryAllForms(category: String): List<String> =
        listOf(category) + (categories[category]?.toList() ?: emptyList())

    private val categories: Map<String, Pair<String, String>> = mapOf(
        "All" to ("सभी" to "அனைத்தும்"),
        "Preamble" to ("उद्देशिका" to "முகவுரை"),
        "Fundamental Rights" to ("मूल अधिकार" to "அடிப்படை உரிமைகள்"),
        "Directive Principles" to ("नीति निदेशक तत्व" to "வழிகாட்டு நெறிமுறைகள்"),
        "Fundamental Duties" to ("मूल कर्तव्य" to "அடிப்படைக் கடமைகள்"),
        "Union Executive" to ("संघ की कार्यपालिका" to "ஒன்றிய நிர்வாகம்"),
        "Parliament" to ("संसद" to "நாடாளுமன்றம்"),
        "Judiciary" to ("न्यायपालिका" to "நீதித்துறை"),
        "States" to ("राज्य" to "மாநிலங்கள்"),
        "Panchayats and Municipalities" to ("पंचायत और नगरपालिकाएँ" to "பஞ்சாயத்துகள், நகராட்சிகள்"),
        "Finance" to ("वित्त" to "நிதி"),
        "Elections" to ("निर्वाचन" to "தேர்தல்கள்"),
        "Reservations and Commissions" to ("आरक्षण और आयोग" to "இட ஒதுக்கீடு, ஆணையங்கள்"),
        "Official Language" to ("राजभाषा" to "அலுவல் மொழி"),
        "Emergency Provisions" to ("आपात उपबंध" to "அவசரநிலை விதிகள்"),
        "Amendment" to ("संशोधन" to "திருத்தம்"),
        "Special Provisions" to ("विशेष उपबंध" to "சிறப்பு விதிகள்"),
        "Other" to ("अन्य" to "மற்றவை")
    )

    private val partTitles: Map<String, Pair<String, String>> = mapOf(
        "The Union and its Territory" to ("संघ और उसका राज्यक्षेत्र" to "ஒன்றியமும் அதன் ஆட்சிப்பரப்பும்"),
        "Citizenship" to ("नागरिकता" to "குடியுரிமை"),
        "Fundamental Rights" to ("मूल अधिकार" to "அடிப்படை உரிமைகள்"),
        "Directive Principles of State Policy" to ("राज्य की नीति के निदेशक तत्व" to "அரசின் கொள்கைக்கான வழிகாட்டு நெறிமுறைகள்"),
        "Fundamental Duties" to ("मूल कर्तव्य" to "அடிப்படைக் கடமைகள்"),
        "The Panchayats" to ("पंचायतें" to "பஞ்சாயத்துகள்"),
        "The Municipalities" to ("नगरपालिकाएँ" to "நகராட்சிகள்"),
        "The Union" to ("संघ" to "ஒன்றியம்"),
        "The States" to ("राज्य" to "மாநிலங்கள்"),
        "The Union Territories" to ("संघ राज्यक्षेत्र" to "ஒன்றியப் பிரதேசங்கள்"),
        "Relations between the Union and the States" to ("संघ और राज्यों के बीच संबंध" to "ஒன்றிய-மாநில உறவுகள்"),
        "Finance, Property, Contracts and Suits" to ("वित्त, संपत्ति, संविदाएँ और वाद" to "நிதி, சொத்து, ஒப்பந்தங்கள், வழக்குகள்"),
        "Services under the Union and the States" to ("संघ और राज्यों के अधीन सेवाएँ" to "ஒன்றிய, மாநில அரசுப் பணிகள்"),
        "Elections" to ("निर्वाचन" to "தேர்தல்கள்"),
        "Special Provisions Relating to Certain Classes" to ("कुछ वर्गों के संबंध में विशेष उपबंध" to "சில வகுப்பினர் தொடர்பான சிறப்பு விதிகள்"),
        "Official Language" to ("राजभाषा" to "அலுவல் மொழி"),
        "Emergency Provisions" to ("आपात उपबंध" to "அவசரநிலை விதிகள்"),
        "Amendment of the Constitution" to ("संविधान का संशोधन" to "அரசியலமைப்புத் திருத்தம்"),
        "Temporary, Transitional and Special Provisions" to ("अस्थायी, संक्रमणकालीन और विशेष उपबंध" to "தற்காலிக, இடைக்கால, சிறப்பு விதிகள்"),
        "Short title, commencement, authoritative text in Hindi and Repeals" to
            ("संक्षिप्त नाम, प्रारंभ, हिंदी में प्राधिकृत पाठ और निरसन" to "சுருக்கத் தலைப்பு, தொடக்கம், இந்தியில் அதிகாரப்பூர்வ உரை, நீக்கங்கள்")
    )
}
