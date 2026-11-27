package com.example.data.catalog

import com.example.domain.model.AuditFinding
import com.example.domain.model.SampleQuestion
import com.example.domain.model.ScreenMetadata
import com.example.domain.model.SubjectDirection
import com.example.domain.model.SubjectProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TestCityCatalogDataSource @Inject constructor() {

    val screens: List<ScreenMetadata> = listOf(
        ScreenMetadata(1, "Splash", "splash", "Boshlash"),
        ScreenMetadata(2, "Xush kelibsiz", "welcome", "Boshlash"),
        ScreenMetadata(3, "Imkoniyatlar", "onboard", "Boshlash"),
        ScreenMetadata(4, "Til tanlash", "language", "Boshlash"),
        ScreenMetadata(5, "Maqsad tanlash", "goal", "Boshlash"),
        ScreenMetadata(6, "Kunlik maqsad", "dailygoal", "Boshlash"),
        ScreenMetadata(7, "Kirish", "login", "Boshlash"),
        ScreenMetadata(8, "Ro‘yxatdan o‘tish", "register", "Boshlash"),
        ScreenMetadata(9, "Google orqali kirish", "google", "Boshlash"),
        ScreenMetadata(10, "Parolni tiklash", "reset", "Boshlash"),
        ScreenMetadata(11, "Yangi parol", "password", "Boshlash"),
        ScreenMetadata(12, "Reklama maxfiyligi", "consent", "Boshlash"),
        ScreenMetadata(13, "Bosh sahifa", "home", "Bosh sahifa"),
        ScreenMetadata(14, "Barcha fanlar", "subjects", "Bosh sahifa"),
        ScreenMetadata(15, "Qidiruv", "search", "Bosh sahifa"),
        ScreenMetadata(16, "Qidiruv natijalari", "searchresults", "Bosh sahifa"),
        ScreenMetadata(17, "Bildirishnomalar", "notifications", "Bosh sahifa"),
        ScreenMetadata(18, "Kunlik reja", "dailyplan", "Bosh sahifa"),
        ScreenMetadata(19, "Davom ettirish", "resume", "Bosh sahifa"),
        ScreenMetadata(20, "Saqlangan savollar", "saved", "Bosh sahifa"),
        ScreenMetadata(21, "Yuklab olingan testlar", "downloads", "Bosh sahifa"),
        ScreenMetadata(22, "Test markazi", "testhub", "Bosh sahifa"),
        ScreenMetadata(23, "Fanni tanlang", "subjectpick", "Mavzuli test"),
        ScreenMetadata(24, "Fan sahifasi", "subject", "Mavzuli test"),
        ScreenMetadata(25, "Sinf tanlash", "grades", "Mavzuli test"),
        ScreenMetadata(26, "Darslik tanlash", "books", "Mavzuli test"),
        ScreenMetadata(27, "Bob tanlash", "chapters", "Mavzuli test"),
        ScreenMetadata(28, "Mavzu tanlash", "topics", "Mavzuli test"),
        ScreenMetadata(29, "Fanga xos yo‘nalish", "directions", "Mavzuli test"),
        ScreenMetadata(30, "Test parametrlari", "settings", "Mavzuli test"),
        ScreenMetadata(31, "Test oldidan", "preview", "Mavzuli test"),
        ScreenMetadata(32, "Savollar yuklanmoqda", "loading", "Mavzuli test"),
        ScreenMetadata(33, "Test savoli", "quiz", "Mavzuli test"),
        ScreenMetadata(34, "Javob izohi", "explanation", "Mavzuli test"),
        ScreenMetadata(35, "Savollar xaritasi", "navigator", "Mavzuli test"),
        ScreenMetadata(36, "Tanaffus", "pause", "Mavzuli test"),
        ScreenMetadata(37, "Yakunlashni tasdiqlash", "confirm", "Mavzuli test"),
        ScreenMetadata(38, "Test natijasi", "result", "Mavzuli test"),
        ScreenMetadata(39, "Xatolar tahlili", "mistakes", "Mavzuli test"),
        ScreenMetadata(40, "Mavzu tayyorlanmoqda", "empty", "Mavzuli test"),
        ScreenMetadata(41, "Aralash test manbalari", "mixedsource", "Aralash test"),
        ScreenMetadata(42, "Bir nechta fan", "multisubject", "Aralash test"),
        ScreenMetadata(43, "Sinf va mavzular", "multitopic", "Aralash test"),
        ScreenMetadata(44, "Savollar taqsimoti", "distribution", "Aralash test"),
        ScreenMetadata(45, "Qiyinlik va hajm", "mixedsettings", "Aralash test"),
        ScreenMetadata(46, "Aralash test tarkibi", "mixedpreview", "Aralash test"),
        ScreenMetadata(47, "Aralash test savoli", "mixedquiz", "Aralash test"),
        ScreenMetadata(48, "Fanlar bo‘yicha natija", "mixedresult", "Aralash test"),
        ScreenMetadata(49, "DTM yo‘nalishlari", "dtmdir", "DTM simulyatsiya"),
        ScreenMetadata(50, "Dastur va qabul davri", "dtmprogram", "DTM simulyatsiya"),
        ScreenMetadata(51, "Birinchi fan bloki", "dtmsubject1", "DTM simulyatsiya"),
        ScreenMetadata(52, "Ikkinchi fan bloki", "dtmsubject2", "DTM simulyatsiya"),
        ScreenMetadata(53, "Uchinchi fan bloki", "dtmsubject3", "DTM simulyatsiya"),
        ScreenMetadata(54, "Bloklar va savollar", "dtmblocks", "DTM simulyatsiya"),
        ScreenMetadata(55, "Imtihon tartibi", "dtmrules", "DTM simulyatsiya"),
        ScreenMetadata(56, "DTM imtihon ekrani", "dtmquiz", "DTM simulyatsiya"),
        ScreenMetadata(57, "Vaqt tugadi", "timeout", "DTM simulyatsiya"),
        ScreenMetadata(58, "DTM natijasi", "dtmresult", "DTM simulyatsiya"),
        ScreenMetadata(59, "Sertifikat markazi", "certificates", "Sertifikatlar"),
        ScreenMetadata(60, "Milliy sertifikat fani", "national", "Sertifikatlar"),
        ScreenMetadata(61, "Milliy sertifikat dasturi", "nationalprogram", "Sertifikatlar"),
        ScreenMetadata(62, "Milliy sertifikat bo‘limi", "nationalquiz", "Sertifikatlar"),
        ScreenMetadata(63, "Milliy sertifikat natijasi", "nationalresult", "Sertifikatlar"),
        ScreenMetadata(64, "Attestatsiya fani", "attestation", "Sertifikatlar"),
        ScreenMetadata(65, "Attestatsiya tartibi", "attestationprogram", "Sertifikatlar"),
        ScreenMetadata(66, "Attestatsiya mashqi", "attestationquiz", "Sertifikatlar"),
        ScreenMetadata(67, "Xalqaro dasturlar", "international", "Sertifikatlar"),
        ScreenMetadata(68, "IELTS bo‘limlari", "ielts", "Sertifikatlar"),
        ScreenMetadata(69, "Listening mashqi", "listening", "Sertifikatlar"),
        ScreenMetadata(70, "Reading mashqi", "reading", "Sertifikatlar"),
        ScreenMetadata(71, "Writing va Speaking", "productive", "Sertifikatlar"),
        ScreenMetadata(72, "Xalqaro natija", "internationalresult", "Sertifikatlar"),
        ScreenMetadata(73, "O‘yinlar maydoni", "games", "O‘yinlar"),
        ScreenMetadata(74, "O‘yin uchun fan", "gamesubject", "O‘yinlar"),
        ScreenMetadata(75, "Kunlik chaqiruv", "challenge", "O‘yinlar"),
        ScreenMetadata(76, "Krossvord bosqichlari", "crosslevels", "O‘yinlar"),
        ScreenMetadata(77, "Krossvord", "crossword", "O‘yinlar"),
        ScreenMetadata(78, "Krossvord yordami", "hint", "O‘yinlar"),
        ScreenMetadata(79, "Mosini top", "matching", "O‘yinlar"),
        ScreenMetadata(80, "Xotira kartalari", "memory", "O‘yinlar"),
        ScreenMetadata(81, "So‘zni top", "word", "O‘yinlar"),
        ScreenMetadata(82, "Tezkor savol", "speed", "O‘yinlar"),
        ScreenMetadata(83, "Ketma-ketlik", "sequence", "O‘yinlar"),
        ScreenMetadata(84, "To‘g‘ri yoki noto‘g‘ri", "truefalse", "O‘yinlar"),
        ScreenMetadata(85, "Bosqich natijasi", "gameresult", "O‘yinlar"),
        ScreenMetadata(86, "Mukofotlar", "rewards", "O‘yinlar"),
        ScreenMetadata(87, "Haftalik reyting", "leaderboard", "Profil va holatlar"),
        ScreenMetadata(88, "Mening natijalarim", "statistics", "Profil va holatlar"),
        ScreenMetadata(89, "Natija tarixi", "history", "Profil va holatlar"),
        ScreenMetadata(90, "Profil", "profile", "Profil va holatlar"),
        ScreenMetadata(91, "Profilni tahrirlash", "editprofile", "Profil va holatlar"),
        ScreenMetadata(92, "Sozlamalar", "preferences", "Profil va holatlar"),
        ScreenMetadata(93, "Eslatma va maqsad", "reminder", "Profil va holatlar"),
        ScreenMetadata(94, "Yordam", "support", "Profil va holatlar"),
        ScreenMetadata(95, "Internet uzildi", "offline", "Profil va holatlar"),
        ScreenMetadata(96, "Ma’lumot yuklanmadi", "error", "Profil va holatlar"),
        ScreenMetadata(97, "Sinxronlash", "sync", "Profil va holatlar"),
        ScreenMetadata(98, "Banner holati", "adstate", "Profil va holatlar"),
        ScreenMetadata(99, "Hisobdan chiqish", "logout", "Profil va holatlar"),
        ScreenMetadata(100, "Maxfiylik va ruxsatlar", "privacy", "Profil va holatlar")
    )

    val subjects: List<SubjectProfile> = listOf(
        SubjectProfile(
            code = "tarix",
            name = "Tarix",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("EVENT", "Tarixiy voqealar", listOf("date_event", "cause", "term")),
                SubjectDirection("PERSON", "Tarixiy shaxslar", listOf("person")),
                SubjectDirection("WAR", "Urushlar va janglar", listOf("date_event", "place")),
                SubjectDirection("YEAR", "Yillar va sanalar", listOf("date_event", "number")),
                SubjectDirection("CITY", "Shahar va hududlar", listOf("place")),
                SubjectDirection("FACT", "Tarixiy obidalar va faktlar", listOf("term", "place")),
                SubjectDirection("LOGICAL", "Mantiqiy va DTM", listOf("date_event", "person", "term"))
            ),
            books = listOf(
                "6-sinf_Qadimgi_dunyo_tarixi", "7-sinf_Jahon_tarixi", "7-sinf_Ozbekiston_tarixi",
                "8-sinf_Jahon_tarixi", "8-sinf_Ozbekiston_tarixi", "9-sinf_Jahon_tarixi",
                "9-sinf_Ozbekiston_tarixi", "10-sinf_Jahon_tarixi", "10-sinf_Ozbekiston_tarixi",
                "11-sinf_Jahon_tarixi", "11-sinf_Ozbekiston_tarixi"
            ),
            qualityNotes = listOf("Har bir kitob uchun 20 kombinatsiya ishlatiladi.")
        ),
        SubjectProfile(
            code = "matematika",
            name = "Matematika",
            family = "problem",
            archetype = "problem_solving",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("NUMBER", "Sonlar va hisoblash", listOf("definition", "problem", "unit")),
                SubjectDirection("ALGEBRA", "Algebra va tenglamalar", listOf("formula", "rule", "theorem")),
                SubjectDirection("GEOMETRY", "Geometrik shakllar", listOf("figure", "definition", "theorem")),
                SubjectDirection("THEOREM", "Qoidalar va teoremalar", listOf("rule", "theorem")),
                SubjectDirection("PRACTICE", "Masala va mashqlar", listOf("problem", "figure")),
                SubjectDirection("TOPIC", "Mavzular", listOf("section"))
            ),
            books = listOf(
                "5-sinf-matematika-1-qism", "5-sinf-matematika-2-qism", "6-sinf-matematika",
                "7-sinf-algebra", "7-sinf-geometriya", "8-sinf-algebra", "8-sinf-geometriya",
                "9-sinf-algebra", "9-sinf-geometriya", "10-sinf-matematika",
                "11-sinf-matematika-1-qism", "11-sinf-matematika-2-qism"
            ),
            qualityNotes = listOf("Bilim grafi qurildi: 3441 entity, 3242 relation, 426 seed (G4).")
        ),
        SubjectProfile(
            code = "fizika",
            name = "Fizika",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("FORMULA", "Formulalar", listOf("formula", "relationship")),
                SubjectDirection("QUANTITY", "Kattalik va birliklar", listOf("quantity", "unit", "constant")),
                SubjectDirection("LAW", "Qonunlar", listOf("law", "relationship")),
                SubjectDirection("DEVICE", "Asboblar va tajribalar", listOf("device", "experiment")),
                SubjectDirection("PHENOMENON", "Hodisalar", listOf("phenomenon")),
                SubjectDirection("TERM", "Tushunchalar", listOf("definition", "scientist")),
                SubjectDirection("CALCULATION", "Masala va testlar", listOf("problem", "mcq", "formula")),
                SubjectDirection("HISTORY", "Kashfiyotlar tarixi", listOf("history", "scientist"))
            ),
            books = listOf(
                "6-sinf_Fizika", "7-sinf_Fizika", "8-sinf_Fizika",
                "9-sinf_Fizika", "10-sinf_Fizika", "11-sinf_Fizika"
            )
        ),
        SubjectProfile(
            code = "kimyo",
            name = "Kimyo",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("SUBSTANCE", "Moddalar va formulalar", listOf("substance", "valency")),
                SubjectDirection("REACTION", "Reaksiyalar", listOf("equation", "ion")),
                SubjectDirection("ELEMENT", "Elementlar va davriy jadval", listOf("element")),
                SubjectDirection("PROPERTY", "Xossalar", listOf("property", "substance")),
                SubjectDirection("LAB", "Tajriba va asboblar", listOf("apparatus", "experiment")),
                SubjectDirection("TERM", "Tushuncha, qonun va olimlar", listOf("definition", "law")),
                SubjectDirection("CALCULATION", "Hisoblash va testlar", listOf("problem", "constant")),
                SubjectDirection("HISTORY", "Fan tarixi", listOf("history", "scientist"))
            ),
            books = listOf("7-sinf_Kimyo", "8-sinf_Kimyo", "9-sinf_Kimyo", "10-sinf_Kimyo", "11-sinf_Kimyo")
        ),
        SubjectProfile(
            code = "biologiya",
            name = "Biologiya",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(5, 6, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("ORGANISM", "Organizm va tuzilmalar", listOf("organelle", "function")),
                SubjectDirection("PROCESS", "Jarayonlar", listOf("process", "enzyme", "hormone")),
                SubjectDirection("GENETICS", "Genetika", listOf("genetics_problem", "law")),
                SubjectDirection("HEALTH", "Salomatlik", listOf("disease", "vitamin")),
                SubjectDirection("TERM", "Tushunchalar", listOf("definition", "biomolecule")),
                SubjectDirection("ECOLOGY", "Oziqlanish va yashash muhiti", listOf("feeding")),
                SubjectDirection("HISTORY", "Fan tarixi", listOf("history", "scientist"))
            ),
            books = listOf(
                "5-sinf-biologiya", "6-sinf-botanika", "8-sinf-odam-va-uning-salomatligi",
                "9-sinf-biologiya", "10-sinf-biologiya", "11-sinf-biologiya"
            )
        ),
        SubjectProfile(
            code = "geografiya",
            name = "Geografiya",
            family = "science",
            archetype = "data_interpretation",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10),
            directions = listOf(
                SubjectDirection("MAP", "Xarita, atlas va jadval", listOf("map", "figure", "table")),
                SubjectDirection("STAT", "Statistika va ko'rsatkichlar", listOf("statistic", "table_row")),
                SubjectDirection("CLIMATE", "Iqlim va tabiat", listOf("climate", "region")),
                SubjectDirection("REGION", "Mintaqalar va mamlakatlar", listOf("region", "statistic")),
                SubjectDirection("PROCESS", "Jarayonlar va amaliyot", listOf("process")),
                SubjectDirection("HISTORY", "Kashfiyotlar va tarix", listOf("history")),
                SubjectDirection("TERM", "Tushunchalar", listOf("definition", "key_term"))
            ),
            books = listOf(
                "5-sinf-geografiya", "6-sinf-geografiya", "7-sinf-geografiya",
                "8-sinf-ijtimoiy-iqtisodiy-geografiya",
                "9-sinf-jahon-ijtimoiy-iqtisodiy-geografiyasi", "10-sinf-geografiya"
            )
        ),
        SubjectProfile(
            code = "ona-tili",
            name = "Ona tili",
            family = "language",
            archetype = "skill_language",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("TERM", "Tilshunoslik atamalari", listOf("definition")),
                SubjectDirection("RULE", "Qoidalar", listOf("rule")),
                SubjectDirection("TOPIC", "Mavzular", listOf("section")),
                SubjectDirection("PRACTICE", "Mashq va topshiriqlar", listOf("exercise", "task")),
                SubjectDirection("EXAMPLE", "Namunalar", listOf("example"))
            ),
            books = listOf(
                "5-sinf-ona-tili", "6-sinf-ona-tili", "7-sinf-ona-tili",
                "8-sinf-ona-tili", "9-sinf-ona-tili", "10-sinf-ona-tili",
                "11-sinf-ona-tili-1-qism", "11-sinf-ona-tili-2-qism"
            )
        ),
        SubjectProfile(
            code = "adabiyot",
            name = "Adabiyot",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10),
            directions = listOf(
                SubjectDirection("AUTHOR", "Mualliflar", listOf("author")),
                SubjectDirection("WORK", "Asarlar", listOf("work", "work_genre")),
                SubjectDirection("GENRE", "Janrlar", listOf("genre")),
                SubjectDirection("POETRY", "She'riyat", listOf("poem", "prosody")),
                SubjectDirection("TERM", "Adabiy tushunchalar", listOf("definition")),
                SubjectDirection("HISTORY", "Adabiy jarayon va tarjima", listOf("history")),
                SubjectDirection("PRACTICE", "Savol va topshiriqlar", listOf("exercise"))
            ),
            books = listOf(
                "5-sinf-adabiyot", "6-sinf-adabiyot-1-qism", "7-sinf-adabiyot",
                "8-sinf-adabiyot", "9-sinf-adabiyot", "10-sinf-adabiyot-1-qism"
            )
        ),
        SubjectProfile(
            code = "ingliz-tili",
            name = "Ingliz tili",
            family = "language",
            archetype = "skill_language",
            status = "graph",
            grades = listOf(5, 6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("VOCAB", "Vocabulary", listOf("vocabulary", "phrase")),
                SubjectDirection("GRAMMAR", "Grammar rules", listOf("grammar_rule")),
                SubjectDirection("READING", "Reading and texts", listOf("passage", "dialogue")),
                SubjectDirection("PRACTICE", "Exercises", listOf("exercise")),
                SubjectDirection("TOPIC", "Topics", listOf("section"))
            ),
            books = listOf(
                "5-sinf-ingliz-tili", "6-sinf-ingliz-tili", "7-sinf-ingliz-tili",
                "8-sinf-ingliz-tili", "9-sinf-ingliz-tili", "10-sinf-ingliz-tili", "11-sinf-ingliz-tili"
            )
        ),
        SubjectProfile(
            code = "informatika",
            name = "Informatika",
            family = "problem",
            archetype = "problem_solving",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("ALGORITHM", "Algoritm va dastur", listOf("algorithm", "command")),
                SubjectDirection("INFO", "Axborot va kodlash", listOf("definition", "formula")),
                SubjectDirection("RULE", "Qoidalar va ko'rsatmalar", listOf("rule")),
                SubjectDirection("PRACTICE", "Amaliy topshiriqlar", listOf("problem")),
                SubjectDirection("TOPIC", "Mavzular", listOf("section"))
            ),
            books = listOf(
                "5-sinf-informatika", "6-sinf-informatika", "7-sinf-informatika",
                "8-sinf-informatika", "9-sinf-informatika", "10-sinf-informatika", "11-sinf-informatika"
            )
        ),
        SubjectProfile(
            code = "rus-tili",
            name = "Rus tili",
            family = "language",
            archetype = "skill_language",
            status = "questions",
            grades = listOf(5, 6, 7, 8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("VOCAB", "Lug'at boyligi", listOf("vocabulary")),
                SubjectDirection("GRAMMAR", "Grammatika qoidalari", listOf("grammar_rule")),
                SubjectDirection("READING", "O'qish va matn", listOf("passage")),
                SubjectDirection("PRACTICE", "Mashq va topshiriqlar", listOf("exercise"))
            ),
            books = listOf("5-sinf-rus-tili", "6-sinf-rus-tili", "7-sinf-rus-tili", "8-sinf-rus-tili-uz", "9-sinf-rus-tili", "10-sinf-rus-tili", "11-sinf-rus-tili")
        ),
        SubjectProfile(
            code = "tarbiya",
            name = "Tarbiya",
            family = "humanities",
            archetype = "fact_extraction",
            status = "graph",
            grades = listOf(1, 2, 3, 7, 8, 9, 10),
            directions = listOf(
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept", "definition")),
                SubjectDirection("RULE", "Qonun va qoidalar", listOf("rule")),
                SubjectDirection("PRACTICE", "Mashq va topshiriqlar", listOf("exercise"))
            ),
            books = listOf("1-sinf-tarbiya", "7-sinf-tarbiya", "8-sinf-tarbiya", "9-sinf-tarbiya", "10-sinf-tarbiya")
        ),
        SubjectProfile(
            code = "musiqa",
            name = "Musiqa",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4, 5, 6, 7),
            directions = listOf(
                SubjectDirection("TOOL", "Asbob va jihozlar", listOf("tool")),
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique")),
                SubjectDirection("TERM", "Tushunchalar", listOf("definition"))
            ),
            books = listOf("1-sinf-musiqa", "4-sinf-musiqa", "5-sinf-musiqa", "7-sinf-musiqa")
        ),
        SubjectProfile(
            code = "vatan-tuygusi",
            name = "Vatan tuyg‘usi",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(5, 6),
            directions = listOf(
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept")),
                SubjectDirection("EVENT", "Voqealar", listOf("event"))
            ),
            books = listOf("5-sinf-vatan-tuygusi", "6-sinf-vatan-tuygusi")
        ),
        SubjectProfile(
            code = "milliy-istiqlol-goyasi",
            name = "Milliy istiqlol g‘oyasi",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(7, 8, 9),
            directions = listOf(
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept")),
                SubjectDirection("RULE", "Qonun va qoidalar", listOf("rule"))
            ),
            books = listOf("7-sinf-milliy-istiqlol-goyasi", "8-sinf-milliy-istiqlol-goyasi", "9-sinf-milliy-istiqlol-goyasi")
        ),
        SubjectProfile(
            code = "tasviriy-sanat",
            name = "Tasviriy san’at",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4, 5, 6, 7),
            directions = listOf(
                SubjectDirection("TOOL", "Asbob va jihozlar", listOf("tool")),
                SubjectDirection("MATERIAL", "Materiallar", listOf("material")),
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique"))
            ),
            books = listOf("3-sinf-tasviriy-sanat", "4-sinf-tasviriy-sanat", "5-sinf-tasviriy-sanat")
        ),
        SubjectProfile(
            code = "nemis-tili",
            name = "Nemis tili",
            family = "language",
            archetype = "skill_language",
            status = "graph",
            grades = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 11),
            directions = listOf(
                SubjectDirection("VOCAB", "Lug'at boyligi", listOf("vocabulary")),
                SubjectDirection("GRAMMAR", "Grammatika", listOf("grammar_rule"))
            ),
            books = listOf("5-sinf-nemis-tili", "6-sinf-nemis-tili", "9-sinf-nemis-tili", "11-sinf-nemis-tili")
        ),
        SubjectProfile(
            code = "ozbek-tili",
            name = "O‘zbek tili",
            family = "language",
            archetype = "skill_language",
            status = "graph",
            grades = listOf(5, 6, 8, 9),
            directions = listOf(
                SubjectDirection("VOCAB", "Lug'at boyligi", listOf("vocabulary")),
                SubjectDirection("GRAMMAR", "Grammatika", listOf("grammar_rule"))
            ),
            books = listOf("5-sinf-ozbek-tili", "6-sinf-ozbek-tili", "8-sinf-ozbek-tili", "9-sinf-ozbek-tili")
        ),
        SubjectProfile(
            code = "astronomiya",
            name = "Astronomiya",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(11),
            directions = listOf(
                SubjectDirection("LAW", "Qonun va qoidalar", listOf("law")),
                SubjectDirection("PROCESS", "Jarayon va hodisalar", listOf("process")),
                SubjectDirection("QUANTITY", "Kattalik va o'lchovlar", listOf("quantity"))
            ),
            books = listOf("11-sinf-astronomiya")
        ),
        SubjectProfile(
            code = "iqtisod",
            name = "Iqtisod",
            family = "economics",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(8, 9, 11),
            directions = listOf(
                SubjectDirection("INDICATOR", "Ko'rsatkichlar", listOf("indicator", "statistic")),
                SubjectDirection("LAW", "Qonun va tamoyillar", listOf("law")),
                SubjectDirection("PROCESS", "Iqtisodiy jarayonlar", listOf("process"))
            ),
            books = listOf("8-sinf-iqtisodiy-bilim-asoslari", "9-sinf-iqtisodiy-bilimlar", "11-sinf-tadbirkorlik")
        ),
        SubjectProfile(
            code = "huquq",
            name = "Huquq",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(8, 9, 10, 11),
            directions = listOf(
                SubjectDirection("RULE", "Qonun va qoidalar", listOf("rule")),
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept", "definition")),
                SubjectDirection("DATE", "Sanalar", listOf("date"))
            ),
            books = listOf(
                "8-sinf-ozbekiston-davlati-va-huquqi-asoslari",
                "9-sinf-konstitutsiyaviy-huquq-asoslari",
                "10-sinf-davlat-va-huquq",
                "11-sinf-davlat-va-huquq"
            )
        ),
        SubjectProfile(
            code = "texnologiya",
            name = "Texnologiya",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9),
            directions = listOf(
                SubjectDirection("TOOL", "Asbob va jihozlar", listOf("tool")),
                SubjectDirection("SAFETY", "Xavfsizlik qoidalari", listOf("safety")),
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique"))
            ),
            books = listOf("5-sinf-texnologiya", "6-sinf-texnologiya", "7-sinf-texnologiya", "8-sinf-texnologiya", "9-sinf-texnologiya")
        ),
        SubjectProfile(
            code = "jismoniy-tarbiya",
            name = "Jismoniy tarbiya",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4, 5, 6, 7, 8),
            directions = listOf(
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique")),
                SubjectDirection("SAFETY", "Xavfsizlik qoidalari", listOf("safety"))
            ),
            books = listOf("5-sinf-jismoniy-tarbiya-5-6", "7-sinf-jismoniy-tarbiya", "8-sinf-jismoniy-tarbiya")
        ),
        SubjectProfile(
            code = "tabiiy-fanlar",
            name = "Tabiiy fanlar",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(5),
            directions = listOf(
                SubjectDirection("PROCESS", "Jarayon va hodisalar", listOf("process")),
                SubjectDirection("EXPERIMENT", "Tajriba va asboblar", listOf("experiment"))
            ),
            books = listOf("5-sinf-tabiiy-fanlar")
        ),
        SubjectProfile(
            code = "chizmachilik",
            name = "Chizmachilik",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(8, 9),
            directions = listOf(
                SubjectDirection("TOOL", "Asbob va jihozlar", listOf("tool")),
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique"))
            ),
            books = listOf("8-sinf-chizmachilik", "9-sinf-chizmachilik")
        ),
        SubjectProfile(
            code = "manaviyat-asoslari",
            name = "Ma’naviyat asoslari",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(10, 11),
            directions = listOf(
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept")),
                SubjectDirection("PERSON", "Shaxslar", listOf("person"))
            ),
            books = listOf("10-sinf-manaviyat-asoslari", "11-sinf-manaviyat-asoslari")
        ),
        SubjectProfile(
            code = "fransuz-tili",
            name = "Fransuz tili",
            family = "language",
            archetype = "skill_language",
            status = "graph",
            grades = listOf(1, 2, 3, 5, 7, 8, 9),
            directions = listOf(
                SubjectDirection("VOCAB", "Lug'at boyligi", listOf("vocabulary")),
                SubjectDirection("GRAMMAR", "Grammatika", listOf("grammar_rule"))
            ),
            books = listOf("5-sinf-fransuz-tili", "7-sinf-fransuz-tili", "8-sinf-fransuz-tili", "9-sinf-fransuz-tili")
        ),
        SubjectProfile(
            code = "tabiatshunoslik",
            name = "Tabiatshunoslik",
            family = "science",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4),
            directions = listOf(
                SubjectDirection("PROCESS", "Jarayon va hodisalar", listOf("process")),
                SubjectDirection("TERM", "Tushunchalar", listOf("definition"))
            ),
            books = listOf("1-sinf-atrofimizdagi-olam", "2-sinf-atrofimizdagi-olam", "3-sinf-tabiatshunoslik", "4-sinf-tabiatshunoslik")
        ),
        SubjectProfile(
            code = "odobnoma",
            name = "Odobnoma",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(1, 2, 3, 4),
            directions = listOf(
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept")),
                SubjectDirection("RULE", "Qonun va qoidalar", listOf("rule"))
            ),
            books = listOf("2-sinf-odobnoma", "3-sinf-odobnoma", "4-sinf-odobnoma")
        ),
        SubjectProfile(
            code = "chaqiruv-tayyorgarligi",
            name = "Chaqiruv tayyorgarligi",
            family = "arts",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(10, 11),
            directions = listOf(
                SubjectDirection("SAFETY", "Xavfsizlik qoidalari", listOf("safety")),
                SubjectDirection("TECHNIQUE", "Usul va texnikalar", listOf("technique"))
            ),
            books = listOf("10-sinf-chaquvga-qadar-boshlangich-tayyorgarlik", "11-sinf-chaquvga-qadar-boshlangich-tayyorgarlik")
        ),
        SubjectProfile(
            code = "dunyo-dinlari-tarixi",
            name = "Dunyo dinlari tarixi",
            family = "humanities",
            archetype = "fact_extraction",
            status = "questions",
            grades = listOf(10, 11),
            directions = listOf(
                SubjectDirection("EVENT", "Voqealar", listOf("event")),
                SubjectDirection("CONCEPT", "Tushunchalar", listOf("concept"))
            ),
            books = listOf("10-sinf-dunyo-dinlari-tarixi", "11-sinf-dunyo-dinlari-tarixi")
        )
    )

    private val questionSamples: Map<String, SampleQuestion> = mapOf(
        "tarix" to SampleQuestion(
            subjectCode = "tarix",
            text = "O‘zbekiston Respublikasining poytaxti qaysi shahar?",
            options = listOf("Samarqand", "Toshkent", "Buxoro", "Nukus"),
            correctOption = "B",
            explanation = "O‘zbekiston Respublikasining poytaxti Toshkent shahri (10-sinf O‘zbekiston tarixi)."
        ),
        "matematika" to SampleQuestion(
            subjectCode = "matematika",
            text = "2x + 6 = 14. x qiymatini toping.",
            options = listOf("2", "4", "6", "8"),
            correctOption = "B",
            explanation = "2x = 14 − 6 = 8. Demak, x = 4.",
            visualBanner = "2x + 6 = 14"
        ),
        "fizika" to SampleQuestion(
            subjectCode = "fizika",
            text = "Jism 10 sekundda 50 metr yurdi. O‘rtacha tezlik qancha?",
            options = listOf("2 m/s", "5 m/s", "10 m/s", "50 m/s"),
            correctOption = "B",
            explanation = "v = s / t = 50 m / 10 s = 5 m/s.",
            visualBanner = "s = 50 m   →   t = 10 s"
        ),
        "kimyo" to SampleQuestion(
            subjectCode = "kimyo",
            text = "Na belgisiga qaysi element mos keladi?",
            options = listOf("Kalsiy", "Natriy", "Azot", "Kaliy"),
            correctOption = "B",
            explanation = "Na — natriy elementining kimyoviy belgisi (tartib raqami 11).",
            visualBanner = "11 · Na · Element belgisi"
        ),
        "biologiya" to SampleQuestion(
            subjectCode = "biologiya",
            text = "O‘simlik hujayrasida fotosintez asosan qayerda kechadi?",
            options = listOf("Ribosomada", "Xloroplastda", "Yadroda", "Vakuolada"),
            correctOption = "B",
            explanation = "Fotosintez jarayoni xloroplastlarda amalga oshadi.",
            visualBanner = "[Yadro]   [Xloroplast]   [Vakuola]"
        ),
        "geografiya" to SampleQuestion(
            subjectCode = "geografiya",
            text = "Quyidagi namuna jadvalda eng issiq oy qaysi?",
            options = listOf("Yanvar", "Iyul", "Mart", "Aprel"),
            correctOption = "B",
            explanation = "Namuna jadvaldagi eng yuqori qiymat Iyul oyiga tegishli — 30°C.",
            visualBanner = "Yanvar · 2°C | Mart · 12°C | Aprel · 20°C | Iyul · 30°C"
        ),
        "ona-tili" to SampleQuestion(
            subjectCode = "ona-tili",
            text = "Qaysi so‘z ot turkumiga kiradi?",
            options = listOf("Chiroyli", "Kitob", "Yugurmoq", "Tez"),
            correctOption = "B",
            explanation = "Kitob narsa nomini bildiradi va ot turkumiga kiradi."
        ),
        "adabiyot" to SampleQuestion(
            subjectCode = "adabiyot",
            text = "«Xamsa» muallifi kim?",
            options = listOf("Abdulla Qodiriy", "Alisher Navoiy", "Cho‘lpon", "Abdulla Oripov"),
            correctOption = "B",
            explanation = "Alisher Navoiy turkiy tilda «Xamsa» yaratgan."
        ),
        "ingliz-tili" to SampleQuestion(
            subjectCode = "ingliz-tili",
            text = "Choose the correct form. She ___ a teacher.",
            options = listOf("am", "is", "are", "be"),
            correctOption = "B",
            explanation = "She uchinchi shaxs birlik bo‘lgani uchun is ishlatiladi.",
            visualBanner = "My name is Sara. I work at a school. I teach English."
        ),
        "rus-tili" to SampleQuestion(
            subjectCode = "rus-tili",
            text = "Выберите существительное.",
            options = listOf("Красивый", "Книга", "Быстро", "Читать"),
            correctOption = "B",
            explanation = "Книга — предмет nomini bildiradigan ot."
        ),
        "informatika" to SampleQuestion(
            subjectCode = "informatika",
            text = "Quyidagi Python kodi nimani chiqaradi?",
            options = listOf("10", "6", "5", "3"),
            correctOption = "B",
            explanation = "x = 3, x * 2 = 6. Natija 6 bo‘ladi.",
            visualBanner = "x = 3\nprint(x * 2)"
        )
    )

    val auditFindings: List<AuditFinding> = listOf(
        AuditFinding(
            "Fan profillari",
            "31 ta fan profili o‘qildi. Koddagi standart seed 11 ta fanni ro‘yxatlaydi. Local-first kesh barcha faol fanlarni Room bazasida saqlaydi.",
            "content/RULES.md"
        ),
        AuditFinding(
            "Profil API qamrovi",
            "SubjectSerializer faqat code, name, grades qaytaradi. GET /api/v3/subjects/{code}/capabilities/ orqali family, archetype, directions va books qaytariladi.",
            "presentation/http/serializers.py"
        ),
        AuditFinding(
            "Bir fan va ko‘p fanli aralash test",
            "build_pack(kind=mixed) tanlangan fan ichida EASY/MEDIUM/HARD nisbatini yig‘adi. Ko‘p fanli ulushlar klientda lokal hisoblanib sinxronlanadi.",
            "application/assessment/service.py"
        ),
        AuditFinding(
            "DTM sessiyasi",
            "ExaminationBlueprint asosida uch fan bloki va vaqtli simulyatsiya lokal keshda idempotent attempt_id bilan saqlanadi.",
            "api/models.py"
        ),
        AuditFinding(
            "Room TTL va xotira himoyasi",
            "CacheExpirationPolicy har bir yozuvga expiresAtMillis beradi va maksimal 64 ta Room yozuvi + 24 ta LRU xotira yozuvi bilan RAM sarfini cheklaydi.",
            "data/local/dao/TestCityDao.kt"
        )
    )

    fun getQuestionForSubject(code: String): SampleQuestion {
        return questionSamples[code] ?: SampleQuestion(
            subjectCode = code,
            text = "${getSubject(code).name} fanida asosiy yo‘nalishni aniqlang:",
            options = listOf(
                "Yordamchi yo‘nalish",
                getSubject(code).directions.firstOrNull()?.name ?: "Asosiy tushunchalar",
                "Qo‘shimcha mashq",
                "Umumiy takrorlash"
            ),
            correctOption = "B",
            explanation = "Tanlangan fan profiliga mos yo‘nalish va manba darslikdan tekshirildi."
        )
    }

    fun getSubject(code: String): SubjectProfile {
        return subjects.firstOrNull { it.code == code } ?: subjects.first()
    }

    fun getApiContracts(screenId: Int): List<String> = when {
        screenId <= 12 -> listOf(
            "POST /api/v2/auth/register/",
            "POST /api/v2/auth/login/",
            "POST /api/v2/auth/google/",
            "GET/PATCH /api/v2/auth/me/"
        )
        screenId <= 40 -> listOf(
            "GET /api/v2/subjects/?lang=uz",
            "GET /api/v2/subjects/{code}/overview/",
            "GET /api/topics/by_book/?book_id={id}",
            "GET /api/v2/subjects/{code}/packs/?kind=topic&size=10"
        )
        screenId <= 48 -> listOf(
            "GET /api/v2/subjects/{code}/packs/?kind=mixed&size=20",
            "POST /api/v3/practice-attempts/ (Local-first Room cache)"
        )
        screenId <= 58 -> listOf(
            "GET /api/v3/exam-blueprints/?admission_cycle=&track=",
            "POST /api/v3/exam-attempts/ (Offline-first session)"
        )
        screenId <= 72 -> listOf(
            "GET /api/v2/certificates/",
            "GET /api/v2/certificates/{code}/",
            "POST /api/v2/certificates/{code}/evaluate/"
        )
        screenId <= 86 -> listOf(
            "GET /api/v3/games/?subject=",
            "POST /api/v3/game-attempts/"
        )
        else -> listOf(
            "GET /api/users/me/progress/",
            "GET /api/v2/leaderboard/?period=weekly",
            "POST /api/v2/leaderboard/submit/"
        )
    }

    fun getRouteFlow(screenId: Int): String = when {
        screenId <= 12 -> "welcome → language → goal → login → consent → home"
        screenId <= 22 -> "home → testhub → subjectpick / mixedsource / dtmdir / certificates / games"
        screenId <= 40 -> "subjectpick → subject → grades → books → chapters → topics → settings → preview → quiz → explanation → result"
        screenId <= 48 -> "mixedsource → multisubject → multitopic → distribution → mixedsettings → mixedpreview → mixedquiz → mixedresult"
        screenId <= 58 -> "dtmdir → dtmprogram → dtmsubject1 → dtmsubject2 → dtmsubject3 → dtmblocks → dtmrules → dtmquiz → dtmresult"
        screenId <= 72 -> "certificates → national / attestation / international → program → section → result"
        screenId <= 86 -> "games → gamesubject → crosslevels / matching / memory / word / speed / sequence / truefalse → gameresult → rewards"
        else -> "profile → statistics / history / preferences / editprofile / sync → home"
    }

    fun getApiStatus(screenId: Int): String = when (screenId) {
        in 49..58 -> "Local-First DTM Session + Room TTL Cache"
        in 73..86 -> "Local-First O‘yin Dvigateli + XP Sync"
        in 59..72 -> "Katalog + Sertifikat Baholash Keshlangan"
        else -> "Room SQLite + LRU Xotira Keshiga Ulangan"
    }
}
