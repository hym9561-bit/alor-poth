package com.example.data

import com.example.model.DuaCatalogItem
import com.example.model.HadithCatalogItem
import com.example.model.IslamicBookChapter
import com.example.model.LearningStep
import com.example.model.QuizQuestion

object IslamicLearningSeed {

    val prayerSteps: List<LearningStep> = listOf(
        LearningStep(
            id = "p_1", stepNumber = 1,
            titleBn = "নিয়ত (অন্তরের সংকল্প)", titleEn = "Niyyah (Intention)",
            detailBn = "কিবলামুখী হয়ে দাঁড়ান। মনে মনে কোন ওয়াক্তের কয় রাকাত নামাজ (ফরজ/সুন্নত/ওয়াজিব) আদায় করছেন তা স্থির করুন। মুখে উচ্চারণ করা জরুরি নয়, অন্তরের সংকল্পই মূল।",
            detailEn = "Face the Qibla and silently intend which prayer (Fard/Sunnah/Wajib) and how many Rakats you are about to perform.",
            badge = "ফরজ"
        ),
        LearningStep(
            id = "p_2", stepNumber = 2,
            titleBn = "তাকবিরে তাহরিমা", titleEn = "Takbir-e-Tahrima",
            arabicText = "اللَّهُ أَكْبَرُ",
            pronunciationBn = "আল্লাহু আকবার",
            detailBn = "দুই হাত কানের লতি (পুরুষ) বা কাঁধ (নারী) পর্যন্ত উঠিয়ে 'আল্লাহু আকবার' বলে হাত বাঁধুন। এর মাধ্যমে নামাজের ভেতরের নিয়ম শুরু হয়।",
            detailEn = "Raise both hands and say Allahu Akbar, then place the right hand over the left.",
            badge = "ফরজ"
        ),
        LearningStep(
            id = "p_3", stepNumber = 3,
            titleBn = "সানা পাঠ", titleEn = "Sana (Opening Supplication)",
            arabicText = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ",
            pronunciationBn = "সুবহানাকা আল্লাহুম্মা ওয়া বিহামদিকা ওয়া তাবারাকাসমুকা ওয়া তাআলা জাদ্দুকা ওয়া লা ইলাহা গাইরুক।",
            detailBn = "প্রথম রাকাতে তাকবিরে তাহরিমার পর চুপে চুপে সানা পাঠ করা সুন্নত।",
            detailEn = "Quietly recite Sana after the opening Takbir in the first Rakat.",
            badge = "সুন্নত"
        ),
        LearningStep(
            id = "p_4", stepNumber = 4,
            titleBn = "সূরা ফাতিহা ও অন্য সূরা", titleEn = "Surah Fatiha & Additional Surah",
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            pronunciationBn = "আউজুবিল্লাহ ও বিসমিল্লাহ পড়ে পূর্ণ সূরা ফাতিহা পাঠ করুন। শেষে আমিন বলুন এবং প্রথম দুই রাকাতে অন্য একটি সূরা মিলান।",
            detailBn = "প্রতি রাকাতে সূরা ফাতিহা পাঠ করা ওয়াজিব। কুরআন অংশ থেকে পূর্ণ সূরা ফাতিহা, ইখলাস, ফালাক, নাস ও অন্যান্য সূরা অডিওসহ শিখুন।",
            detailEn = "Recite Surah Al-Fatiha in every Rakat and follow with another Surah in the first two Rakats.",
            badge = "ওয়াজিব"
        ),
        LearningStep(
            id = "p_5", stepNumber = 5,
            titleBn = "রুকু ও রুকুর তাসবিহ", titleEn = "Ruku (Bowing)",
            arabicText = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
            pronunciationBn = "সুবহানা রাব্বিয়াল আজিম (কমপক্ষে ৩ বার)",
            detailBn = "'আল্লাহু আকবার' বলে মাথা ও পিঠ সমান্তরাল রেখে রুকুতে যান এবং হাঁটু শক্ত করে ধরুন। উঠার সময় বলুন: 'সামিআল্লাহু লিমান হামিদাহ', সোজা হয়ে বলুন: 'রাব্বানা লাকাল হামদ'।",
            detailEn = "Bow with back flat saying Allahu Akbar. Say Subhana Rabbiyal Azim 3 times. Rise saying Sami Allahu liman hamidah, Rabbana lakal hamd.",
            badge = "ফরজ"
        ),
        LearningStep(
            id = "p_6", stepNumber = 6,
            titleBn = "সিজদা ও সিজদার দোয়া", titleEn = "Sujood (Prostration)",
            arabicText = "سُبْحَانَ رَبِّيَ الْأَعْلَى",
            pronunciationBn = "সুবহানা রাব্বিয়াল আ'লা (কমপক্ষে ৩ বার)",
            detailBn = "প্রতি রাকাতে দুইটি সিজদা ফরজ। কপাল, নাক, দুই হাতের তালু, দুই হাঁটু ও পায়ের আঙ্গুল মাটিতে স্থির রাখুন। দুই সিজদার মাঝে শান্ত হয়ে বসে বলুন: 'রাব্বিগফিরলি'।",
            detailEn = "Prostrate with forehead, nose, palms, knees, and toes touching the floor. Recite Subhana Rabbiyal A'la 3 times.",
            badge = "ফরজ"
        ),
        LearningStep(
            id = "p_7", stepNumber = 7,
            titleBn = "তাশাহহুদ (আত্তাহিয়্যাতু)", titleEn = "Tashahhud",
            arabicText = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            pronunciationBn = "আত্তাহিয়্যাতু লিল্লাহি ওয়াস সালাওয়াতু ওয়াত তায়্যিবাতু... আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসুলুহ।",
            detailBn = "দুই রাকাত শেষে বৈঠকে বসে তাশাহহুদ পড়া ওয়াজিব। 'লা ইলাহা' বলার সময় ডান হাতের শাহাদাত আঙ্গুল উঠানো সুন্নত।",
            detailEn = "Recite Tashahhud while seated after every two Rakats and in the final sitting.",
            badge = "ওয়াজিব"
        ),
        LearningStep(
            id = "p_8", stepNumber = 8,
            titleBn = "দরুদ শরিফ (দরুদে ইবরাহিম)", titleEn = "Durood Ibrahim",
            arabicText = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            pronunciationBn = "আল্লাহুম্মা সাল্লি আলা মুহাম্মাদিউ ওয়া আলা আলি মুহাম্মাদ কামা সাল্লাইতা আলা ইবরাহিমা ওয়া আলা আলি ইবরাহিমা ইন্নাকা হামিদুম মাজিদ... (একইভাবে 'বারিক' অংশ)",
            detailBn = "শেষ বৈঠকে তাশাহহুদের পর দরুদে ইবরাহিম পাঠ করা সুন্নত।",
            detailEn = "Recite Durood Ibrahim in the final sitting after Tashahhud.",
            badge = "সুন্নত"
        ),
        LearningStep(
            id = "p_9", stepNumber = 9,
            titleBn = "দোয়া মাসুরা", titleEn = "Dua Masura",
            arabicText = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ وَارْحَمْنِي إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
            pronunciationBn = "আল্লাহুম্মা ইন্নি জলামতু নাফসি জুলমান কাসিরা... ইন্নাকা আন্তাল গাফুরুর রাহিম।",
            detailBn = "শেষ বৈঠকে দরুদ শরিফের পর সালামের আগে দোয়া মাসুরা পাঠ করুন।",
            detailEn = "Recite Dua Masura after Durood before turning for Salam.",
            badge = "সুন্নত"
        ),
        LearningStep(
            id = "p_10", stepNumber = 10,
            titleBn = "সালাম ফেরানো", titleEn = "Tasleem (Ending Salam)",
            arabicText = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            pronunciationBn = "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ",
            detailBn = "প্রথমে ডান দিকে, এরপর বাম দিকে মুখ ঘুরিয়ে সালাম ফিরিয়ে নামাজ শেষ করুন।",
            detailEn = "Turn head to the right and then left saying Assalamu Alaikum wa Rahmatullah.",
            badge = "ওয়াজিব"
        )
    )

    val fiveWaqtSummary: List<LearningStep> = listOf(
        LearningStep("w_1", 1, "ফজর (২ সুন্নত + ২ ফরজ)", "Fajr (2 Sunnah + 2 Fard)", detailBn = "ভোরবেলা সুবহে সাদিক থেকে সূর্যোদয়ের আগ পর্যন্ত আদায় করতে হয়।", detailEn = "Performed from dawn until before sunrise.", badge = "৪ রাকাত"),
        LearningStep("w_2", 2, "যোহর (৪ সুন্নত + ৪ ফরজ + ২ সুন্নত)", "Dhuhr (4S + 4F + 2S)", detailBn = "সূর্য মাথার ওপর থেকে পশ্চিম দিকে হেলে পড়ার পর থেকে আসরের আগ পর্যন্ত।", detailEn = "After solar noon until Asr time begins.", badge = "১০ রাকাত"),
        LearningStep("w_3", 3, "আসর (৪ সুন্নত গাইরে মুয়াক্কাদা + ৪ ফরজ)", "Asr (4 Sunnah + 4 Fard)", detailBn = "বিকেলে ছায়া দ্বিগুণ হওয়া থেকে সূর্যাস্তের আগ পর্যন্ত।", detailEn = "Mid-afternoon until sunset.", badge = "৮ রাকাত"),
        LearningStep("w_4", 4, "মাগরিব (৩ ফরজ + ২ সুন্নত)", "Maghrib (3 Fard + 2 Sunnah)", detailBn = "সূর্য অস্ত যাওয়ার পরপরই আদায় করতে হয়।", detailEn = "Immediately after sunset.", badge = "৫ রাকাত"),
        LearningStep("w_5", 5, "এশা (৪ সুন্নত + ৪ ফরজ + ২ সুন্নত + ৩ বিতর)", "Isha (4S + 4F + 2S + 3 Witr)", detailBn = "পশ্চিম আকাশের লাল আভা দূর হওয়ার পর থেকে ফজরের আগ পর্যন্ত।", detailEn = "From twilight disappearance until dawn.", badge = "১৩ রাকাত")
    )

    val prayerRulesAndMistakes: List<LearningStep> = listOf(
        LearningStep("m_1", 1, "নামাজের ফরজ (১৩টি — ৭টি বাইরে, ৬টি ভেতরে)", "Fard Acts of Salah", detailBn = "বাইরে: শরীর পবিত্র, কাপড় পবিত্র, স্থান পবিত্র, সতর ঢাকা, কিবলামুখী হওয়া, ওয়াক্ত হওয়া, নিয়ত। ভেতরে: তাকবিরে তাহরিমা, কিয়াম, কিরাত, রুকু, সিজদা, শেষ বৈঠক।", detailEn = "7 outer conditions + 6 inner pillars.", badge = "ফরজ"),
        LearningStep("m_2", 2, "সাধারণ ভুল-ত্রুটি এড়িয়ে চলুন", "Common Mistakes", detailBn = "১) তাড়াহুড়ো করে রুকু-সিজদা করা। ২) সিজদায় নাক না লাগানো বা কনুই মাটিতে বিছিয়ে দেওয়া। ৩) ইমামের আগে রুকু বা সিজদায় চলে যাওয়া। ৪) এদিক-সেদিক তাকানো।", detailEn = "Avoid rushing Ruku/Sujood, preceding the Imam, lifting feet during Sujood, or looking around.", badge = "সতর্কতা")
    )

    val wuduSteps: List<LearningStep> = listOf(
        LearningStep("wu_1", 1, "বিসমিল্লাহ ও হাত ধোয়া", "Bismillah & Wash Hands", arabicText = "بِسْمِ اللَّهِ", pronunciationBn = "বিসমিল্লাহ", detailBn = "নিয়ত করে বিসমিল্লাহ বলুন এবং দুই হাতের কবজি পর্যন্ত ৩ বার ভালোভাবে ধৌত করুন।", detailEn = "Say Bismillah and wash both hands up to wrists 3 times.", badge = "সুন্নত"),
        LearningStep("wu_2", 2, "কুলি করা ও নাকে পানি দেওয়া", "Rinse Mouth & Nose", detailBn = "ডান হাতে পানি নিয়ে ৩ বার কুলি করুন (সম্ভব হলে মিসওয়াক করুন) এবং ৩ বার নাকে পানি দিয়ে বাম হাতে পরিষ্কার করুন।", detailEn = "Rinse mouth 3 times and clean nose gently 3 times.", badge = "সুন্নত"),
        LearningStep("wu_3", 3, "মুখমণ্ডল ধৌত করা", "Wash Face", detailBn = "কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কানের লতি থেকে অপর কানের লতি পর্যন্ত পুরো মুখ ৩ বার ধৌত করুন।", detailEn = "Wash entire face from hairline to chin, ear to ear, 3 times.", badge = "ফরজ"),
        LearningStep("wu_4", 4, "কনুইসহ দুই হাত ধোয়া", "Wash Arms to Elbows", detailBn = "প্রথমে ডান হাত, এরপর বাম হাত আঙ্গুলের মাথা থেকে কনুইসহ ভালোভাবে ৩ বার ধৌত করুন।", detailEn = "Wash right arm then left arm including elbows 3 times.", badge = "ফরজ"),
        LearningStep("wu_5", 5, "মাথা ও কান মাসাহ করা", "Wipe Head & Ears", detailBn = "ভেজা হাত দিয়ে মাথার এক-চতুর্থাংশ (সুন্নত: পূর্ণ মাথা), কান ও ঘাড় ১ বার মাসাহ করুন।", detailEn = "Wipe head (at least one-fourth is Fard) and ears once with wet hands.", badge = "ফরজ"),
        LearningStep("wu_6", 6, "টাখনুসহ দুই পা ধোয়া", "Wash Feet to Ankles", detailBn = "আঙ্গুলের ফাঁকে খিলাল করে প্রথমে ডান পা, পরে বাম পা টাখনুসহ ৩ বার ধৌত করুন।", detailEn = "Wash right foot then left foot including ankles 3 times.", badge = "ফরজ"),
        LearningStep("wu_7", 7, "অজুর পরের দোয়া", "Dua After Wudu", arabicText = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ", pronunciationBn = "আশহাদু আল-লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারিকা লাহু ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসুলুহ।", detailBn = "অজু ভঙ্গের কারণ: পায়খানা-প্রস্রাব, বায়ু নিঃসরণ, রক্ত/পুঁজ গড়িয়ে পড়া, মুখ ভরে বমি, হেলান দিয়ে ঘুম, অজ্ঞান হওয়া।", detailEn = "Recite Shahadah after Wudu. Know the nullifiers of Wudu.", badge = "দোয়া"),
        LearningStep("wu_8", 8, "ফরজ গোসলের নিয়ম (৩টি ফরজ)", "Fard Ghusl Rules", detailBn = "১) গড়গড়াসহ ভালোভাবে কুলি করা। ২) নাকের নরম স্থান পর্যন্ত পানি পৌঁছানো। ৩) সারা শরীর এমনভাবে ধৌত করা যেন একটি লোমও শুকনো না থাকে।", detailEn = "1) Rinse mouth thoroughly. 2) Rinse nose. 3) Wash entire body completely.", badge = "গোসল"),
        LearningStep("wu_9", 9, "তায়াম্মুম করার নিয়ম", "Tayammum Rules", detailBn = "পানি না পাওয়া গেলে বা ব্যবহারে ক্ষতির আশঙ্কা থাকলে: ১) নিয়ত করুন। ২) পবিত্র মাটিতে হাত মেরে মুখমণ্ডল একবার মাসাহ করুন। ৩) পুনরায় হাত মেরে কনুইসহ দুই হাত একবার মাসাহ করুন।", detailEn = "When water is unavailable: intend, strike pure earth and wipe face, strike again and wipe both arms to elbows.", badge = "তায়াম্মুম")
    )

    val seedDuas: List<DuaCatalogItem> = listOf(
        DuaCatalogItem(
            id = "dua_morning", title = "সকাল-সন্ধ্যার দোয়া (রিজিক ও কল্যাণ)", category = "সকাল-সন্ধ্যা",
            arabicText = "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُورُ",
            pronunciationBn = "আল্লাহুম্মা বিকা আসবাহনা ওয়া বিকা আমসাইনা ওয়া বিকা নাহইয়া ওয়া বিকা নামুতু ওয়া ইলাইকান নুশুর।",
            meaningBn = "হে আল্লাহ! আপনারই অনুগ্রহে আমরা সকালে উপনীত হয়েছি, আপনারই অনুগ্রহে সন্ধ্যায় উপনীত হই, আপনারই ইচ্ছায় বেঁচে থাকি ও মৃত্যুবরণ করি এবং আপনারই দিকে আমাদের পুনরুত্থান।",
            reference = "তিরমিজি: ৩৩৯১"
        ),
        DuaCatalogItem(
            id = "dua_sleep", title = "ঘুমানোর আগে দোয়া", category = "ঘুম ও জাগরণ",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            pronunciationBn = "বিসমিকাল্লাহুম্মা আমুতু ওয়া আহইয়া।",
            meaningBn = "হে আল্লাহ! আপনারই নামে আমি মৃত্যুবরণ করি (ঘুমাই) এবং আপনারই নামে জীবিত হই (জেগে উঠি)।",
            reference = "সহিহ বুখারি: ৬৩১২"
        ),
        DuaCatalogItem(
            id = "dua_wake", title = "ঘুম থেকে ওঠার দোয়া", category = "ঘুম ও জাগরণ",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            pronunciationBn = "আলহামদুলিল্লাহিল্লাজি আহইয়ানা বা'দা মা আমাতানা ওয়া ইলাইহিন নুশুর।",
            meaningBn = "সমস্ত প্রশংসা সেই আল্লাহর, যিনি আমাদের মৃত্যু (ঘুম) দেওয়ার পর পুনরায় জীবিত করেছেন এবং তাঁরই দিকে পুনরুত্থান।",
            reference = "সহিহ বুখারি: ৬৩২৪"
        ),
        DuaCatalogItem(
            id = "dua_eat_before", title = "খাবার শুরুর দোয়া", category = "খাবার",
            arabicText = "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ",
            pronunciationBn = "বিসমিল্লাহি ওয়া আলা বারাকাতিল্লাহ। (ভুলে গেলে: বিসমিল্লাহি আওয়ালাহু ওয়া আখিরাহু)",
            meaningBn = "আল্লাহর নামে এবং তাঁর বরকতের ওপর শুরু করছি।",
            reference = "আবু দাউদ: ৩৭৬৭"
        ),
        DuaCatalogItem(
            id = "dua_eat_after", title = "খাবার শেষের দোয়া", category = "খাবার",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مِنَ الْمُسْلِمِينَ",
            pronunciationBn = "আলহামদুলিল্লাহিল্লাজি আত'আমানা ওয়া সাকানা ওয়া জাআলানা মিনাল মুসলিমিন।",
            meaningBn = "সমস্ত প্রশংসা আল্লাহর, যিনি আমাদের খাইয়েছেন, পান করিয়েছেন এবং মুসলিমদের অন্তর্ভুক্ত করেছেন।",
            reference = "তিরমিজি: ৩৪৫৭"
        ),
        DuaCatalogItem(
            id = "dua_mosque_enter", title = "মসজিদে প্রবেশের দোয়া", category = "মসজিদ",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            pronunciationBn = "আল্লাহুম্মাফ তাহলি আবওয়াবা রাহমাতিক।",
            meaningBn = "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাসমূহ খুলে দিন।",
            reference = "সহিহ মুসলিম: ৭১৩"
        ),
        DuaCatalogItem(
            id = "dua_mosque_exit", title = "মসজিদ থেকে বের হওয়ার দোয়া", category = "মসজিদ",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            pronunciationBn = "আল্লাহুম্মা ইন্নি আসআলুকা মিন ফাদলিক।",
            meaningBn = "হে আল্লাহ! আমি আপনার নিকট আপনার অনুগ্রহ প্রার্থনা করছি।",
            reference = "সহিহ মুসলিম: ৭১৩"
        ),
        DuaCatalogItem(
            id = "dua_travel", title = "সফরের দোয়া", category = "সফর",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            pronunciationBn = "সুবহানাল্লাজি সাখখারা লানা হাজা ওয়া মা কুন্না লাহু মুকরিনিন, ওয়া ইন্না ইলা রাব্বিনা লামুনকালিবুন।",
            meaningBn = "পবিত্র সেই সত্তা, যিনি একে আমাদের বশীভূত করে দিয়েছেন; আমরা একে বশ করতে সক্ষম ছিলাম না। নিশ্চয় আমরা আমাদের রবের কাছে ফিরে যাব।",
            reference = "সূরা যুখরুফ: ১৩-১৪"
        ),
        DuaCatalogItem(
            id = "dua_distress", title = "বিপদ ও দুঃশ্চিন্তা মুক্তির দোয়া", category = "বিপদের দোয়া",
            arabicText = "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            pronunciationBn = "লা ইলাহা ইল্লা আন্তা সুবহানাকা ইন্নি কুনতু মিনাজ জলিমিন।",
            meaningBn = "আপনি ব্যতীত কোনো উপাস্য নেই, আপনি পবিত্র; নিশ্চয়ই আমি জালিমদের অন্তর্ভুক্ত ছিলাম।",
            reference = "সূরা আম্বিয়া: ৮৭"
        )
    )

    val seedHadiths: List<HadithCatalogItem> = listOf(
        HadithCatalogItem(
            id = "had_1", title = "নিয়তের গুরুত্ব", bookName = "সহিহ বুখারি",
            narrator = "হযরত উমর ইবনুল খাত্তাব (রা.)",
            arabicText = "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ",
            translationBn = "সমস্ত আমলই নিয়তের ওপর নির্ভরশীল, এবং প্রত্যেক ব্যক্তির জন্য তাই রয়েছে যা সে নিয়ত করে।",
            reference = "সহিহ বুখারি: ১"
        ),
        HadithCatalogItem(
            id = "had_2", title = "সর্বোত্তম ব্যক্তি", bookName = "সহিহ বুখারি",
            narrator = "হযরত উসমান (রা.)",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            translationBn = "তোমাদের মধ্যে সর্বোত্তম সেই ব্যক্তি, যে নিজে কুরআন শেখে এবং অন্যকে তা শেখায়।",
            reference = "সহিহ বুখারি: ৫০২৭"
        ),
        HadithCatalogItem(
            id = "had_3", title = "উত্তম চরিত্র ও পবিত্রতা", bookName = "সহিহ মুসলিম",
            narrator = "হযরত আবু মালিক আশআরী (রা.)",
            arabicText = "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            translationBn = "পবিত্রতা ঈমানের অর্ধেক। আলহামদুলিল্লাহ মিজানের পাল্লা পূর্ণ করে দেয়।",
            reference = "সহিহ মুসলিম: ২২৩"
        ),
        HadithCatalogItem(
            id = "had_4", title = "সহনশীলতা ও কোমলতা", bookName = "সহিহ মুসলিম",
            narrator = "হযরত আয়েশা (রা.)",
            translationBn = "আল্লাহ তাআলা কোমল, তিনি প্রতিটি কাজে কোমলতা ও নম্রতা ভালোবাসেন।",
            reference = "সহিহ মুসলিম: ২৫৯৩"
        ),
        HadithCatalogItem(
            id = "had_5", title = "হাসিমুখে কথা বলা সদকা", bookName = "তিরমিজি",
            narrator = "হযরত আবু যার (রা.)",
            arabicText = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            translationBn = "তোমার ভাইয়ের দিকে মুচকি হেসে তাকানোও তোমার জন্য একটি সদকা।",
            reference = "তিরমিজি: ১৯৫৬"
        ),
        HadithCatalogItem(
            id = "had_6", title = "জ্ঞান অর্জনের ফজিলত", bookName = "আবু দাউদ",
            narrator = "হযরত আবু দারদা (রা.)",
            translationBn = "যে ব্যক্তি ইলম (দ্বীনি জ্ঞান) অর্জনের উদ্দেশ্যে কোনো পথে চলে, আল্লাহ তার জন্য জান্নাতের পথ সহজ করে দেন।",
            reference = "আবু দাউদ: ৩৬৪১"
        )
    )

    val islamicBooks: List<IslamicBookChapter> = listOf(
        IslamicBookChapter(
            id = "bk_1", bookTitleBn = "রাহীকুল মাখতুম (সংক্ষিপ্ত সীরাত)", authorBn = "সফিউর রহমান মুবারকপুরী",
            chapterTitleBn = "অধ্যায় ১: আল-আমিন ও নবুওয়াতের সূচনা", categoryBn = "সীরাত",
            contentBn = "মক্কার মানুষ নবী মুহাম্মদ (সা.)-কে তাঁর সততা ও আমানতদারিতার জন্য 'আল-আমিন' উপাধিতে ডাকতেন। চল্লিশ বছর বয়সে হেরা গুহায় ধ্যানমগ্ন অবস্থায় জিব্রাইল (আ.)-এর মাধ্যমে প্রথম ওহী 'ইকরা বিসমি রাব্বিকাল্লাজি খালাক' নাজিল হয়। এভাবেই মানবজাতির জন্য হিদায়াতের চিরন্তন আলো উদ্ভাসিত হয়।"
        ),
        IslamicBookChapter(
            id = "bk_2", bookTitleBn = "রিয়াদুস সালেহীন (নির্বাচিত পাঠ)", authorBn = "ইমাম নববী (রহ.)",
            chapterTitleBn = "অধ্যায়: ইখলাস ও সবর", categoryBn = "আখলাক",
            contentBn = "ইখলাস অর্থ প্রতিটি নেক আমল একমাত্র আল্লাহ তাআলার সন্তুষ্টির জন্য করা। যেকোনো বিপদ বা পরীক্ষায় ধৈর্য ধারণ করলে ঈমান আরও দৃঢ় হয়। কুরআনে আল্লাহ বলেন: 'নিশ্চয়ই আল্লাহ ধৈর্যশীলদের সাথে আছেন।'"
        ),
        IslamicBookChapter(
            id = "bk_3", bookTitleBn = "তালিমুল ইসলাম (শিশু ও বড়দের)", authorBn = "মুফতি কিফায়াতুল্লাহ (রহ.)",
            chapterTitleBn = "ইসলামের পাঁচটি স্তম্ভ", categoryBn = "শিক্ষা",
            contentBn = "ইসলামের ভিত্তি পাঁচটি বিষয়ের ওপর প্রতিষ্ঠিত: ১) কালিমা (তাওহিদ ও রিসালাতের সাক্ষ্য), ২) পাঁচ ওয়াক্ত নামাজ কায়েম করা, ৩) জাকাত প্রদান করা, ৪) রমজান মাসের রোজা রাখা, ৫) সামর্থ্য থাকলে বাইতুল্লাহর হজ্ব পালন করা।"
        )
    )

    val quizQuestions: List<QuizQuestion> = listOf(
        // শিশুদের কুইজ
        QuizQuestion("q_k1", "শিশুদের কুইজ", "আমাদের প্রিয় নবী হযরত মুহাম্মদ (সা.) কোন শহরে জন্মগ্রহণ করেন?", listOf("মদিনা", "মক্কা", "জেরুজালেম", "বাগদাদ"), 1, "রাসুলুল্লাহ (সা.) মক্কা নগরীতে জন্মগ্রহণ করেন।"),
        QuizQuestion("q_k2", "শিশুদের কুইজ", "ইসলামের প্রথম স্তম্ভ কোনটি?", listOf("নামাজ", "কালিমা", "রোজা", "হজ্ব"), 1, "কালিমা বা তাওহিদের সাক্ষ্য হলো ইসলামের প্রথম স্তম্ভ।"),
        QuizQuestion("q_k3", "শিশুদের কুইজ", "কুরআন মাজিদে মোট কয়টি সূরা আছে?", listOf("১১০টি", "১১৪টি", "১২০টি", "১০৪টি"), 1, "পবিত্র কুরআনে মোট ১১৪টি সূরা রয়েছে।"),
        // সাধারণ জ্ঞান
        QuizQuestion("q_g1", "সাধারণ জ্ঞান", "দিনে-রাতে মোট কয় ওয়াক্ত নামাজ ফরজ?", listOf("৩ ওয়াক্ত", "৪ ওয়াক্ত", "৫ ওয়াক্ত", "৬ ওয়াক্ত"), 2, "প্রতিদিন ফজর, যোহর, আসর, মাগরিব ও এশা—মোট ৫ ওয়াক্ত নামাজ ফরজ।"),
        QuizQuestion("q_g2", "সাধারণ জ্ঞান", "হিজরি সনের প্রথম মাসের নাম কী?", listOf("রমজান", "মুহাররম", "শাওয়াল", "সফর"), 1, "মুহাররম হিজরি ক্যালেন্ডারের প্রথম মাস।"),
        QuizQuestion("q_g3", "সাধারণ জ্ঞান", "মুসলমানদের কিবলা কোনটি?", listOf("মসজিদে নববী", "কাবা শরিফ", "মসজিদুল আকসা", "হেরা গুহা"), 1, "মক্কায় অবস্থিত পবিত্র কাবা শরিফ আমাদের কিবলা।"),
        // নবী-রাসূল
        QuizQuestion("q_p1", "নবী-রাসূল", "মানবজাতির আদি পিতা কোন নবী?", listOf("হযরত নূহ (আ.)", "হযরত আদম (আ.)", "হযরত ইবরাহিম (আ.)", "হযরত মুসা (আ.)"), 1, "হযরত আদম (আ.) হলেন প্রথম মানব ও প্রথম নবী।"),
        QuizQuestion("q_p2", "নবী-রাসূল", "কোন নবী কাবা ঘর পুনর্নির্মাণ করেন?", listOf("হযরত ইবরাহিম ও ইসমাইল (আ.)", "হযরত ইউসুফ (আ.)", "হযরত ঈসা (আ.)", "হযরত দাউদ (আ.)"), 0, "হযরত ইবরাহিম (আ.) এবং তাঁর পুত্র হযরত ইসমাইল (আ.) কাবা ঘর পুনর্নির্মাণ করেন।"),
        QuizQuestion("q_p3", "নবী-রাসূল", "মাছের পেটে অবস্থান করে কোন নবী দোয়া করেছিলেন?", listOf("হযরত আইয়ুব (আ.)", "হযরত ইউনুস (আ.)", "হযরত লুত (আ.)", "হযরত হুদ (আ.)"), 1, "হযরত ইউনুস (আ.) মাছের পেটে দোয়ায়ে ইউনুস পড়েছিলেন।"),
        // কুরআন ও হাদিস
        QuizQuestion("q_q1", "কুরআন ও হাদিস", "কোন সূরাকে 'উম্মুল কুরআন' বা কুরআনের মা বলা হয়?", listOf("সূরা ইয়াসিন", "সূরা আল-ফাতিহা", "সূরা বাকারা", "সূরা ইখলাস"), 1, "সূরা আল-ফাতিহাকে উম্মুল কুরআন বলা হয়।"),
        QuizQuestion("q_q2", "কুরআন ও হাদিস", "কুরআনের সবচেয়ে দীর্ঘ সূরা কোনটি?", listOf("সূরা আলে ইমরান", "সূরা আল-বাকারা", "সূরা আন-নিসা", "সূরা আর-রহমান"), 1, "সূরা আল-বাকারাতে ২৮৬টি আয়াত রয়েছে।"),
        QuizQuestion("q_q3", "কুরআন ও হাদিস", "সর্বাধিক বিশুদ্ধ হাদিস গ্রন্থ কোনটি?", listOf("সহিহ বুখারি", "মুসনাদে আহমাদ", "সুনানে ইবনে মাজাহ", "মুয়াত্তা মালিক"), 0, "কুরআনের পর সবচেয়ে বিশুদ্ধ গ্রন্থ সহিহ বুখারি।"),
        // নামাজ ও রোজা
        QuizQuestion("q_s1", "নামাজ ও রোজা", "রুকু ও সিজদায় কমপক্ষে কতবার তাসবিহ বলা সুন্নত?", listOf("১ বার", "৩ বার", "৭ বার", "১০ বার"), 1, "রুকু ও সিজদায় কমপক্ষে ৩ বার তাসবিহ পড়া সুন্নত।"),
        QuizQuestion("q_s2", "নামাজ ও রোজা", "রমজান মাসে কোন রাত হাজার মাসের চেয়ে উত্তম?", listOf("শবে বরাত", "লাইলাতুল কদর", "শবে মিরাজ", "ঈদের রাত"), 1, "লাইলাতুল কদর হাজার মাসের চেয়েও উত্তম।"),
        QuizQuestion("q_s3", "নামাজ ও রোজা", "অজুর ফরজ কয়টি?", listOf("৩টি", "৪টি", "৫টি", "৬টি"), 1, "অজুর ফরজ ৪টি: মুখ ধোয়া, কনুইসহ হাত ধোয়া, মাথা মাসাহ করা ও টাখনুসহ পা ধোয়া।")
    )

    val quizCategories: List<String> = listOf(
        "সব বিষয়", "শিশুদের কুইজ", "সাধারণ জ্ঞান", "নবী-রাসূল", "কুরআন ও হাদিস", "নামাজ ও রোজা"
    )
}
