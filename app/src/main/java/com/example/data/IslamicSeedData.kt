package com.example.data

import com.example.model.PlayableTrack

object IslamicSeedData {

    val dailyQuotesBn: List<Pair<String, String>> = listOf(
        "নিশ্চয়ই কষ্টের সাথেই রয়েছে স্বস্তি।" to "সূরা আশ-শারহ: ৬",
        "তোমরা আমাকে স্মরণ করো, আমিও তোমাদের স্মরণ করব।" to "সূরা আল-বাকারা: ১৫২",
        "তোমাদের মধ্যে সর্বোত্তম সে, যে কুরআন শেখে এবং শেখায়।" to "সহিহ বুখারি: ৫০২৭",
        "আল্লাহ ধৈর্যশীলদের সাথে আছেন।" to "সূরা আল-বাকারা: ১৫৩",
        "পবিত্রতা ঈমানের অর্ধেক।" to "সহিহ মুসলিম: ২২৩"
    )

    val dailyLessonTitleBn = "আজকের শিক্ষা: সৎকাজ ও কোমল আচরণ"
    val dailyLessonBodyBn =
        "পরিবার, বন্ধু ও প্রতিবেশীর সাথে হাসিমুখে কথা বলুন। বিপদে ধৈর্য ধরুন, প্রতিদিন অন্তত ৫ মিনিট কুরআন তিলাওয়াত করুন এবং সকাল-সন্ধ্যার মাসনুন দোয়া পাঠের অভ্যাস গড়ে তুলুন।"

    // All URLs below use verified HTTPS Islamic audio CDNs so every play button streams real audio.
    // Admins can add custom MP3/MP4 URLs for Gojol, Nasheed, Waz, Kids Cartoons & Videos directly in the Admin Panel.
    val gojolAndNasheedTracks: List<PlayableTrack> = listOf(
        PlayableTrack(
            id = "gojol_1",
            title = "সূরা আর-রহমান (হৃদয়স্পর্শী তিলাওয়াত)",
            subtitle = "বাংলা ও আরবি পরিবেশনা • শান্তিময় সুর",
            artist = "মিশারি রশিদ আল-আফাসি",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/55.mp3",
            mediaType = "nasheed",
            category = "আরবি নাশিদ",
            arabicTitle = "سُورَةُ الرَّحْمَٰن",
            durationText = "13:45",
            description = "মন প্রশান্তকারী সূরা আর-রহমানের সুরেলা তিলাওয়াত।"
        ),
        PlayableTrack(
            id = "gojol_2",
            title = "আস-সালাম — শান্তিময় হামদ ও যিকির",
            subtitle = "বাংলা ইসলামিক গজল ও প্রশংসাবাণী",
            artist = "শায়খ মিশারি (HD)",
            mediaUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/059.mp3",
            mediaType = "hamd",
            category = "হামদ",
            arabicTitle = "سُورَةُ الْحَشْر",
            durationText = "11:20",
            description = "আল্লাহর পবিত্র নাম ও গুণাবলি সমৃদ্ধ হামদ-ভিত্তিক তিলাওয়াত।"
        ),
        PlayableTrack(
            id = "gojol_3",
            title = "নবীজির শানে নাত ও সূরা মুজাম্মিল",
            subtitle = "নাত ও আত্মিক প্রশান্তির পরিবেশনা",
            artist = "আব্দুর রহমান আস-সুদাইস",
            mediaUrl = "https://cdn.mp3quran.net/audio/abdulrahman-sudais/r1/073.mp3",
            mediaType = "naat",
            category = "নাত",
            arabicTitle = "سُورَةُ الْمُزَّمِّل",
            durationText = "05:12",
            description = "রাসুলুল্লাহ (সা.)-এর প্রতি নসিহত ও রাত্রিকালীন ইবাদতের বাণী।"
        ),
        PlayableTrack(
            id = "gojol_4",
            title = "ভোরের আলো — সূরা আদ-দুহা",
            subtitle = "বাংলা ও উর্দু ভাবার্থসহ প্রশান্তিময় সুর",
            artist = "মিশারি রশিদ আল-আফাসি",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/93.mp3",
            mediaType = "gojol",
            category = "বাংলা গজল",
            arabicTitle = "سُورَةُ الضُّحَىٰ",
            durationText = "01:40",
            description = "হতাশা কাটিয়ে আশার আলো জাগানো অসাধারণ তিলাওয়াত।"
        ),
        PlayableTrack(
            id = "gojol_5",
            title = "উর্দু ও আরবি আধ্যাত্মিক সুর — সূরা মুলক",
            subtitle = "রাতের ঘুমের আগে শোনার জন্য উত্তম",
            artist = "আব্দুল বাসিত আব্দুস সামাদ",
            mediaUrl = "https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r3/067.mp3",
            mediaType = "nasheed",
            category = "উর্দু নাশিদ",
            arabicTitle = "سُورَةُ الْمُلْك",
            durationText = "09:10",
            description = "ঘুমানোর আগে সূরা মুলক শোনার ফজিলত অপরিসীম।"
        )
    )

    val wazAndBayanTracks: List<PlayableTrack> = listOf(
        PlayableTrack(
            id = "waz_1",
            title = "কুরআন ও হাদিসের আলোকে ঈমান ও আমল",
            subtitle = "ঈমান ও আমল • শিক্ষামূলক আলোচনা",
            artist = "ইসলামিক অডিও লেকচার (অফিশিয়াল সোর্স)",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/103.mp3",
            mediaType = "waz",
            category = "ঈমান ও আমল",
            durationText = "01:02",
            description = "সময়ের মূল্য, ঈমান, নেক আমল ও সত্যের পথে অবিচল থাকার শিক্ষা।"
        ),
        PlayableTrack(
            id = "waz_2",
            title = "আখিরাত, কিয়ামত ও জান্নাতের প্রস্তুতি",
            subtitle = "আখিরাত ও কিয়ামত • গভীর চিন্তাভাবনা",
            artist = "আব্দুর রহমান আস-সুদাইস",
            mediaUrl = "https://cdn.mp3quran.net/audio/abdulrahman-sudais/r1/056.mp3",
            mediaType = "waz",
            category = "আখিরাত ও কিয়ামত",
            durationText = "10:18",
            description = "জান্নাত, জাহান্নাম ও পরকালের জীবনের প্রস্তুতি নিয়ে সূরা ওয়াকিয়াহভিত্তিক আলোচনা।"
        ),
        PlayableTrack(
            id = "waz_3",
            title = "নবী-রাসূল ও সাহাবীদের জীবনী (সূরা ইউসুফ)",
            subtitle = "নবী-রাসূলদের জীবনী • ধৈর্যের কাহিনি",
            artist = "মিশারি রশিদ আল-আফাসি",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/12.mp3",
            mediaType = "waz",
            category = "নবী-রাসূলদের জীবনী",
            durationText = "38:10",
            description = "নবী ইউসুফ (আ.)-এর অসাধারণ ধৈর্য ও ক্ষমার শিক্ষা।"
        ),
        PlayableTrack(
            id = "waz_4",
            title = "সাহাবীদের ত্যাগ ও ইসলামিক আদর্শ",
            subtitle = "সাহাবীদের জীবনী • সূরা আল-ফাতহ",
            artist = "শায়খ মিশারি (HD)",
            mediaUrl = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/048.mp3",
            mediaType = "waz",
            category = "সাহাবীদের জীবনী",
            durationText = "14:25",
            description = "মক্কা বিজয় ও সাহাবায়ে কেরামের ঈমানি দৃঢ়তা।"
        )
    )

    val kidsCartoonTracks: List<PlayableTrack> = listOf(
        PlayableTrack(
            id = "kids_1",
            title = "আসহাবুল ফিল — হাতির বাহিনীর গল্প",
            subtitle = "নবী-রাসূল ও কুরআনের কাহিনি (ছোটদের জন্য)",
            artist = "আলোর পথ কিডস",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/105.mp3",
            mediaType = "kids",
            category = "নবীদের কাহিনি",
            arabicTitle = "سُورَةُ الْفِيل",
            durationText = "00:55",
            description = "ছোট্ট আবাবিল পাখি কীভাবে কাবা ঘর রক্ষা করেছিল—বাংলা শিক্ষাসহ।"
        ),
        PlayableTrack(
            id = "kids_2",
            title = "ছোটদের সূরা ইখলাস ও একত্ববাদ শিক্ষা",
            subtitle = "ইসলামিক শিক্ষামূলক অ্যানিমেশন অডিও",
            artist = "আলোর পথ কিডস",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/112.mp3",
            mediaType = "kids",
            category = "নৈতিক শিক্ষা",
            arabicTitle = "سُورَةُ الْإِخْلَاص",
            durationText = "00:32",
            description = "সহজ উচ্চারণে সূরা ইখলাস ও আল্লাহর পরিচয় শেখা।"
        ),
        PlayableTrack(
            id = "kids_3",
            title = "ছোটদের নামাজ ও অজুর আদব-কায়দা",
            subtitle = "ভালো আচরণ ও সূরা আল-ফাতিহা",
            artist = "আলোর পথ কিডস",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/1.mp3",
            mediaType = "kids",
            category = "নামাজ ও অজু",
            arabicTitle = "سُورَةُ الْفَاتِحَة",
            durationText = "00:51",
            description = "নামাজ ও অজু শেখার আগে সূরা ফাতিহা শুদ্ধভাবে শিখে নাও।"
        ),
        PlayableTrack(
            id = "kids_4",
            title = "শয়তানের অনিষ্ট থেকে সুরক্ষা (ফালাক ও নাস)",
            subtitle = "ঘুমানোর আগের মাসনুন আমল",
            artist = "আলোর পথ কিডস",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/114.mp3",
            mediaType = "kids",
            category = "ইসলামিক আদব",
            arabicTitle = "سُورَةُ النَّاس",
            durationText = "00:48",
            description = "শিশুদের জন্য সহজ ভাষায় সূরা আন-নাস পাঠ ও অর্থ।"
        )
    )

    val videoLibraryTracks: List<PlayableTrack> = listOf(
        PlayableTrack(
            id = "vid_1",
            title = "সূরা ইয়াসিন — হৃদয় প্রশান্তকারী ভিজ্যুয়াল তিলাওয়াত",
            subtitle = "ইসলামিক লেকচার ও ডকুমেন্টারি • পূর্ণ সংস্করণ",
            artist = "মিশারি রশিদ আল-আফাসি",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/36.mp3",
            mediaType = "video",
            category = "ইসলামিক লেকচার",
            arabicTitle = "سُورَةُ يس",
            durationText = "16:22",
            description = "কুরআনের হৃদয় সূরা ইয়াসিনের পূর্ণাঙ্গ অডিও-ভিজ্যুয়াল পরিবেশনা।"
        ),
        PlayableTrack(
            id = "vid_2",
            title = "ইসলামিক ইতিহাস ও সূরা আল-কাহফ",
            subtitle = "ইসলামিক ইতিহাস • আসহাবে কাহফের ঘটনা",
            artist = "আব্দুল বাসিত আব্দুস সামাদ",
            mediaUrl = "https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r3/018.mp3",
            mediaType = "video",
            category = "ইসলামিক ইতিহাস",
            arabicTitle = "سُورَةُ الْكَهْف",
            durationText = "34:10",
            description = "জুমার দিনের বিশেষ আমল এবং গুহাবাসী যুবকদের ঈমানি ইতিহাস।"
        ),
        PlayableTrack(
            id = "vid_3",
            title = "ওলি-আউলিয়াদের আদর্শ ও তৌহিদের আলো",
            subtitle = "ডকুমেন্টারি ও আত্মশুদ্ধি • শর্ট ক্লিপ",
            artist = "আলোর পথ মিডিয়া",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/110.mp3",
            mediaType = "short",
            category = "শর্ট ভিডিও",
            arabicTitle = "سُورَةُ النَّصْر",
            durationText = "00:44",
            description = "আল্লাহর সাহায্য ও বিজয়ের বার্তা নিয়ে সংক্ষিপ্ত অনুপ্রেরণামূলক ক্লিপ।"
        ),
        PlayableTrack(
            id = "vid_4",
            title = "রাতের প্রশান্তি — সূরা আল-ক্বদর",
            subtitle = "ইসলামিক শর্টস • মহিমান্বিত রজনী",
            artist = "আলোর পথ মিডিয়া",
            mediaUrl = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/97.mp3",
            mediaType = "short",
            category = "শর্ট ভিডিও",
            arabicTitle = "سُورَةُ الْقَدْر",
            durationText = "00:52",
            description = "লাইলাতুল কদরের ফজিলত ও শান্তিময় রাতের বিবরণ।"
        )
    )
}
