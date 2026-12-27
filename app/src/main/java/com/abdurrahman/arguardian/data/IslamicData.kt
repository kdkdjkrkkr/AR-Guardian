package com.abdurrahman.arguardian.data

data class SurahInfo(val number: Int, val nameAr: String, val nameEn: String, val ayahs: Int, val type: String)

data class LibraryEntry(
    val sourceType: String,
    val category: String,
    val titleBn: String,
    val titleEn: String,
    val arabic: String,
    val pronunciationBn: String,
    val translationBn: String,
    val translationEn: String,
    val reference: String,
    val repeat: Int = 1
)

data class MasailItem(
    val categoryBn: String,
    val titleBn: String,
    val titleEn: String,
    val summaryBn: String,
    val detailsBn: String,
    val detailsEn: String
)

data class FreeBookSource(
    val titleBn: String,
    val titleEn: String,
    val descriptionBn: String,
    val url: String,
    val tagBn: String
)

val duaCategories = listOf(
    "All" to "সব",
    "After Salah" to "ফরজ নামাজের পর",
    "Morning/Evening" to "সকাল-সন্ধ্যা",
    "Wudu & Masjid" to "অজু ও মসজিদ",
    "Sleep & Wake" to "ঘুম ও জাগ্রত",
    "Food & Home" to "খাবার ও ঘর",
    "Travel & Safety" to "সফর ও নিরাপত্তা",
    "Parents & Family" to "পরিবার ও শিক্ষা"
)

val curatedLibraryEntries = listOf(
    // ===== AFTER FARD SALAH (প্রত্যেক ফরজ নামাজের পরের দোয়া) =====
    LibraryEntry(
        "DUA", "After Salah",
        "১. ইস্তিগফার (সালাম ফিরানোর পর)", "1. Istighfar (Right After Salam)",
        "أَسْتَغْفِرُ اللَّهَ",
        "আস্তাগফিরুল্লাহ।",
        "আমি আল্লাহর কাছে ক্ষমা প্রার্থনা করছি। (সালাম ফিরানোর পর ৩ বার পড়তে হয়।)",
        "I seek forgiveness from Allah. (Recite 3 times immediately after Salam.)",
        "Sahih Muslim", 3
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "২. শান্তির দোয়া (আল্লাহুম্মা আনতাস সালাম)", "2. Dua for Peace (Allahumma Antas-Salam)",
        "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        "আল্লাহুম্মা আনতাস সালামু ওয়া মিনকাস সালাম, তাবারাকতা ইয়া যাল জালালি ওয়াল ইকরাম।",
        "হে আল্লাহ! আপনিই শান্তি, আপনার থেকেই শান্তি আসে। হে মহিমাময় ও সম্মানিত, আপনি বরকতময়।",
        "O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of majesty and honor.",
        "Sahih Muslim", 1
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "৩. তাওহীদ ও প্রশংসার জিকির", "3. Tahlil After Fard Salah",
        "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
        "লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, লাহুল মুলকু ওয়া লাহুল হামদু ওয়া হুয়া আলা কুল্লি শাইয়িন ক্বাদীর।",
        "আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তিনি একক, তাঁর কোনো শরীক নেই। রাজত্ব ও প্রশংসা তাঁরই, এবং তিনি সবকিছুর ওপর সর্বশক্তিমান।",
        "There is no deity worthy of worship except Allah alone, without partner. To Him belongs sovereignty and praise, and He is over all things competent.",
        "Sahih al-Bukhari & Muslim", 1
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "৪. আল্লাহুম্মা লা মানিআ", "4. Allahumma La Mani'a",
        "اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
        "আল্লাহুম্মা লা মানিআ লিমা আ'তাইতা, ওয়া লা মু'তিয়া লিমা মানা'তা, ওয়া লা ইয়ানফাউ যাল জাদ্দি মিনকাল জাদ্দু।",
        "হে আল্লাহ! আপনি যা দান করেন তা কেউ আটকাতে পারে না, আর আপনি যা আটকান তা কেউ দিতে পারে না। আপনার কাছে কোনো ধনবান বা প্রভাবশালীর সম্পদ কোনো কাজে আসে না।",
        "O Allah, none can withhold what You give, and none can give what You withhold, and the wealth of the wealthy cannot benefit them against You.",
        "Sahih al-Bukhari & Muslim", 1
    ),
    LibraryEntry(
        "ADHKAR", "After Salah",
        "৫. তাসবিহে ফাতিমি — সুবহানাল্লাহ", "5. Tasbih — Subhanallah",
        "سُبْحَانَ اللَّهِ",
        "সুবহানাল্লাহ।",
        "আল্লাহ পবিত্র। (প্রত্যেক ফরজ নামাজের পর ৩৩ বার।)",
        "Glory be to Allah. (33 times after each fard prayer.)",
        "Sahih Muslim", 33
    ),
    LibraryEntry(
        "ADHKAR", "After Salah",
        "৬. তাসবিহে ফাতিমি — আলহামদুলিল্লাহ", "6. Tasbih — Alhamdulillah",
        "الْحَمْدُ لِلَّهِ",
        "আলহামদুলিল্লাহ।",
        "সমস্ত প্রশংসা আল্লাহর জন্য। (প্রত্যেক ফরজ নামাজের পর ৩৩ বার।)",
        "All praise is due to Allah. (33 times after each fard prayer.)",
        "Sahih Muslim", 33
    ),
    LibraryEntry(
        "ADHKAR", "After Salah",
        "৭. তাসবিহে ফাতিমি — আল্লাহু আকবার", "7. Tasbih — Allahu Akbar",
        "اللَّهُ أَكْبَرُ",
        "আল্লাহু আকবার।",
        "আল্লাহ সর্বশ্রেষ্ঠ। (৩৩ বার; অথবা ১০০ পূর্ণ করতে লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু... ১ বার।)",
        "Allah is the Greatest. (33 times; complete 100 with Tahlil.)",
        "Sahih Muslim", 34
    ),
    LibraryEntry(
        "QURAN_DUA", "After Salah",
        "৮. আয়াতুল কুরসি", "8. Ayat al-Kursi",
        "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
        "আল্লাহু লা ইলাহা ইল্লা হুয়াল হাইয়্যুল ক্বাইয়্যুম। লা তা'খুজুহু সিনাতুওঁ ওয়া লা নাউম। লাহু মা ফিস সামাওয়াতি ওয়া মা ফিল আরদ... ওয়া হুয়াল আলিয়্যুল আজিম।",
        "আল্লাহ, তিনি ছাড়া কোনো সত্য উপাস্য নেই। তিনি চিরঞ্জীব, সবকিছুর ধারক। তন্দ্রা বা নিদ্রা তাঁকে স্পর্শ করে না... তিনি সর্বোচ্চ, মহান। (যে প্রত্যেক ফরজ নামাজের পর পড়ে, তার ও জান্নাতের মাঝে শুধু মৃত্যু বাধা থাকে।)",
        "Allah - there is no deity except Him, the Ever-Living, the Sustainer of all existence...",
        "Surah Al-Baqarah 2:255 / Sunan an-Nasa'i al-Kubra", 1
    ),
    LibraryEntry(
        "QURAN_DUA", "After Salah",
        "৯. সূরা ইখলাস, ফালাক ও নাস", "9. Three Quls After Salah",
        "قُلْ هُوَ اللَّهُ أَحَدٌ • قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ • قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
        "ক্বুল হুয়াল্লাহু আহাদ... • ক্বুল আউজু বিরাব্বিল ফালাক্ব... • ক্বুল আউজু বিরাব্বিন নাস...।",
        "যোহর, আসর ও ইশার পর ১ বার করে এবং ফজর ও মাগরিবের পর ৩ বার করে পাঠ করা সুন্নত।",
        "Recite once after Dhuhr, Asr, Isha; 3 times after Fajr and Maghrib.",
        "Sunan Abu Dawud", 1
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "১০. জিকির ও ইবাদতে সাহায্যের দোয়া", "10. Dua for Help in Remembrance",
        "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ",
        "আল্লাহুম্মা আ'ইন্নি আলা যিকরিকা, ওয়া শুকরিকা, ওয়া হুসনি ইবাদাতিকা।",
        "হে আল্লাহ! আমাকে আপনার জিকির, আপনার শোকর এবং উত্তমরূপে আপনার ইবাদত করার তাওফিক দিন।",
        "O Allah, help me to remember You, thank You, and worship You in the best manner.",
        "Sunan Abu Dawud", 1
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "১১. ফজরের পর উপকারী জ্ঞান ও রিজিকের দোয়া", "11. Dua After Fajr for Knowledge & Provision",
        "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
        "আল্লাহুম্মা ইন্নি আসআলুকা ইলমান নাফিআ, ওয়া রিজক্বান তাইয়্যিবা, ওয়া আমালান মুতাক্বাব্বালা।",
        "হে আল্লাহ! আমি আপনার কাছে উপকারী জ্ঞান, পবিত্র রিজিক এবং কবুলযোগ্য আমল প্রার্থনা করছি।",
        "O Allah, I ask You for beneficial knowledge, goodly provision, and acceptable deeds.",
        "Sunan Ibn Majah", 1
    ),
    LibraryEntry(
        "DUA", "After Salah",
        "১২. ফজর ও মাগরিবের পর জাহান্নাম থেকে মুক্তি", "12. Protection from Hellfire (7x)",
        "اللَّهُمَّ أَجِرْنِي مِنَ النَّارِ",
        "আল্লাহুম্মা আজিরনি মিনান নার।",
        "হে আল্লাহ! আমাকে জাহান্নামের আগুন থেকে রক্ষা করুন। (ফজর ও মাগরিবের পর ৭ বার।)",
        "O Allah, protect me from the Hellfire. (Recite 7 times after Fajr and Maghrib.)",
        "Sunan Abu Dawud", 7
    ),

    // ===== MORNING / EVENING (সকাল-সন্ধ্যা আজকার) =====
    LibraryEntry(
        "ADHKAR", "Morning/Evening",
        "সকাল-সন্ধ্যার শ্রেষ্ঠ প্রশংসা", "Morning & Evening Praise",
        "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
        "সুবহানাল্লাহি ওয়া বিহামদিহি।",
        "আমি আল্লাহর পবিত্রতা ও প্রশংসা ঘোষণা করছি।",
        "Glory be to Allah and praise Him.",
        "Sahih Muslim", 100
    ),
    LibraryEntry(
        "ADHKAR", "Morning/Evening",
        "ক্ষতি থেকে আশ্রয়ের দোয়া", "Protection from All Harm",
        "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
        "বিসমিল্লাহিল্লাজি লা ইয়াদুররু মা'আসমিহি শাইউন ফিল আরদি ওয়া লা ফিস সামায়ি, ওয়া হুয়াস সামীউল আলীম।",
        "আল্লাহর নামে, যাঁর নামের সাথে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না; তিনি সর্বশ্রোতা, সর্বজ্ঞ।",
        "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 3
    ),
    LibraryEntry(
        "DUA", "Morning/Evening",
        "সাইয়্যিদুল ইস্তিগফার", "Sayyidul Istighfar (Master Forgiveness Dua)",
        "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
        "আল্লাহুম্মা আনতা রাব্বি লা ইলাহা ইল্লা আনতা, খালাক্বতানি ওয়া আনা আবদুকা, ওয়া আনা আলা আহদিকা ওয়া ওয়া'দিকা মাসতাত্বা'তু...",
        "হে আল্লাহ! আপনি আমার রব, আপনি ছাড়া কোনো সত্য উপাস্য নেই। আপনি আমাকে সৃষ্টি করেছেন, আমি আপনার বান্দা... আমাকে ক্ষমা করুন, আপনি ছাড়া গুনাহ ক্ষমা করার কেউ নেই।",
        "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant... forgive me, for none forgives sins except You.",
        "Sahih al-Bukhari", 1
    ),
    LibraryEntry(
        "ADHKAR", "Morning/Evening",
        "রাদিতু বিল্লাহি রাব্বা", "Pleased with Allah, Islam & Muhammad ﷺ",
        "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
        "রাদীতু বিল্লাহি রাব্বা, ওয়া বিল ইসলামি দীনা, ওয়া বিমুহাম্মাদিন সাল্লাল্লাহু আলাইহি ওয়া সাল্লামা নাবিয়্যা।",
        "আমি আল্লাহকে রব হিসেবে, ইসলামকে দ্বীন হিসেবে এবং মুহাম্মাদ ﷺ-কে নবী হিসেবে সন্তুষ্টচিত্তে মেনে নিয়েছি।",
        "I am pleased with Allah as Lord, Islam as religion, and Muhammad (peace be upon him) as Prophet.",
        "Sunan Abu Dawud", 3
    ),
    LibraryEntry(
        "DUA", "Morning/Evening",
        "দয়া ও সাহায্যের দোয়া", "Dua of Ya Hayyu Ya Qayyum",
        "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ أَصْلِحْ لِي شَأْنِي كُلَّهُ وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ",
        "ইয়া হাইয়্যু ইয়া ক্বাইয়্যুমু বিরাহমাতিকা আস্তাগীসু, আসলিহ লি শা'নি কুল্লাহু, ওয়া লা তাকিলনি ইলা নাফসি ত্বারফাতা আইন।",
        "হে চিরঞ্জীব, হে ধারক! আপনার রহমতের উসিলায় সাহায্য চাই। আমার সব অবস্থা ঠিক করে দিন এবং এক পলকের জন্যও আমাকে আমার নিজের ওপর ছেড়ে দেবেন না।",
        "O Ever-Living, O Sustainer, in Your mercy I seek relief; rectify all my affairs and do not leave me to myself even for the blink of an eye.",
        "Sunan al-Kubra an-Nasa'i", 1
    ),
    LibraryEntry(
        "ADHKAR", "Morning/Evening",
        "দরূদ শরীফ (সংক্ষিপ্ত)", "Salawat / Durood on the Prophet ﷺ",
        "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
        "আল্লাহুম্মা সাল্লি ওয়া সাল্লিম আলা নাবিয়্যিনা মুহাম্মাদ।",
        "হে আল্লাহ! আমাদের নবী মুহাম্মাদ ﷺ-এর ওপর দরূদ ও শান্তি বর্ষণ করুন। (সকাল-সন্ধ্যায় ১০ বার।)",
        "O Allah, send peace and blessings upon our Prophet Muhammad. (10x morning and evening.)",
        "At-Tabarani / Sahih al-Jami", 10
    ),
    LibraryEntry(
        "ADHKAR", "Morning/Evening",
        "সকল দুশ্চিন্তা থেকে মুক্তি (হাসবিয়াল্লাহ)", "Hasbiyallahu — Sufficiency in Allah",
        "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
        "হাসবিয়াল্লাহু লা ইলাহা ইল্লা হুয়া আলাইহি তাওয়াক্কালতু ওয়া হুয়া রাব্বুল আরশিল আজিম।",
        "আমার জন্য আল্লাহই যথেষ্ট; তিনি ছাড়া কোনো সত্য ইলাহ নেই। তাঁর ওপরই আমি ভরসা করি, এবং তিনি মহান আরশের রব।",
        "Sufficient for me is Allah; there is no deity except Him. On Him I have relied, and He is the Lord of the Great Throne.",
        "Surah At-Tawbah 9:129", 7
    ),

    // ===== WUDU & MASJID (অজু ও মসজিদ) =====
    LibraryEntry(
        "DUA", "Wudu & Masjid",
        "অজু শুরুর দোয়া", "Before Starting Wudu",
        "بِسْمِ اللَّهِ",
        "বিসমিল্লাহ।",
        "আল্লাহর নামে শুরু করছি।",
        "In the name of Allah.",
        "Sunan Abu Dawud", 1
    ),
    LibraryEntry(
        "DUA", "Wudu & Masjid",
        "অজু শেষের দোয়া", "After Finishing Wudu",
        "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        "আশহাদু আল লা ইলাহা ইল্লাল্লাহু ওয়াহদাহু লা শারীকা লাহু, ওয়া আশহাদু আন্না মুহাম্মাদান আবদুহু ওয়া রাসূলুহু।",
        "আমি সাক্ষ্য দিচ্ছি আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই, তিনি একক। আর আমি সাক্ষ্য দিচ্ছি মুহাম্মাদ ﷺ তাঁর বান্দা ও রাসূল।",
        "I bear witness that none has the right to be worshipped except Allah alone, and that Muhammad is His slave and Messenger.",
        "Sahih Muslim", 1
    ),
    LibraryEntry(
        "DUA", "Wudu & Masjid",
        "মসজিদে প্রবেশের দোয়া", "Entering the Masjid",
        "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
        "আল্লাহুম্মাফতাহ লি আবওয়াবা রাহমাতিকা।",
        "হে আল্লাহ! আমার জন্য আপনার রহমতের দরজাগুলো খুলে দিন।",
        "O Allah, open for me the doors of Your mercy.",
        "Sahih Muslim", 1
    ),
    LibraryEntry(
        "DUA", "Wudu & Masjid",
        "মসজিদ থেকে বের হওয়ার দোয়া", "Leaving the Masjid",
        "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
        "আল্লাহুম্মা ইন্নি আসআলুকা মিন ফাদলিকা।",
        "হে আল্লাহ! আমি আপনার অনুগ্রহ প্রার্থনা করছি।",
        "O Allah, I ask You from Your favor.",
        "Sahih Muslim", 1
    ),
    LibraryEntry(
        "DUA", "Wudu & Masjid",
        "আজান শেষের দোয়া", "After Hearing the Adhan",
        "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ",
        "আল্লাহুম্মা রাব্বা হাজিহিদ দা'ওয়াতিত তাম্মাহ, ওয়াস সালাতিল ক্বায়িমাহ, আতি মুহাম্মাদানিল ওয়াসীলাতা ওয়াল ফাদীলাহ, ওয়াব'আসহু মাক্বামাম মাহমুদানিল্লাজি ওয়া'আদতাহু।",
        "হে আল্লাহ! এই পরিপূর্ণ আহ্বান ও প্রতিষ্ঠিত নামাজের রব, মুহাম্মাদ ﷺ-কে ওয়াসীলা ও মর্যাদা দান করুন এবং তাঁকে প্রতিশ্রুত প্রশংসিত স্থানে অধিষ্ঠিত করুন।",
        "O Allah, Lord of this perfect call and established prayer, grant Muhammad the Wasilah and virtue and raise him to the praised station You promised him.",
        "Sahih al-Bukhari", 1
    ),

    // ===== SLEEP & WAKE (ঘুম ও জাগ্রত) =====
    LibraryEntry(
        "DUA", "Sleep & Wake",
        "ঘুমানোর আগের দোয়া", "Before Sleeping",
        "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
        "বিসমিকাল্লাহুম্মা আমূতু ওয়া আহইয়া।",
        "হে আল্লাহ! আপনার নামেই আমি ঘুমাই (মৃত্যুবরণ করি) এবং জাগ্রত হই।",
        "In Your name, O Allah, I die and I live.",
        "Sahih al-Bukhari", 1
    ),
    LibraryEntry(
        "DUA", "Sleep & Wake",
        "ঘুম থেকে ওঠার দোয়া", "Upon Waking Up",
        "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
        "আলহামদুলিল্লাহিল্লাজি আহইয়ানা বা'দা মা আমাতানা ওয়া ইলাইহিন নুশূর।",
        "সমস্ত প্রশংসা সেই আল্লাহর জন্য, যিনি আমাদের মৃত্যুর (ঘুমের) পর পুনরায় জীবিত করেছেন এবং তাঁরই দিকে আমাদের প্রত্যাবর্তন।",
        "All praise is for Allah who gave us life after having taken it from us and unto Him is the resurrection.",
        "Sahih al-Bukhari", 1
    ),

    // ===== FOOD & HOME (খাবার ও ঘর) =====
    LibraryEntry(
        "DUA", "Food & Home",
        "খাবার শুরুর দোয়া", "Before Eating",
        "بِسْمِ اللَّهِ",
        "বিসমিল্লাহ।",
        "আল্লাহর নামে শুরু করছি। (ভুলে গেলে: বিসমিল্লাহি আওয়ালাহু ওয়া আখিরাহু।)",
        "In the name of Allah. (If forgotten: Bismillahi awwalahu wa akhirahu.)",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 1
    ),
    LibraryEntry(
        "DUA", "Food & Home",
        "খাবার শেষের দোয়া", "After Eating",
        "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
        "আলহামদুলিল্লাহিল্লাজি আত'আমানি হাযা ওয়া রাযাক্বানীহি মিন গাইরি হাওলিম মিন্নি ওয়া লা ক্বুওয়াহ।",
        "সমস্ত প্রশংসা আল্লাহর, যিনি আমাকে আমার কোনো ক্ষমতা ও শক্তি ছাড়াই এটি খাইয়েছেন ও রিজিক দিয়েছেন।",
        "All praise is due to Allah who has given me this food and provided it for me without any might or power from myself.",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 1
    ),
    LibraryEntry(
        "DUA", "Food & Home",
        "ঘর থেকে বের হওয়ার দোয়া", "Leaving the Home",
        "بِسْمِ اللَّهِ تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
        "বিসমিল্লাহি তাওয়াক্কালতু আলাল্লাহ, ওয়া লা হাওলা ওয়া লা ক্বুওয়াতা ইল্লা বিল্লাহ।",
        "আল্লাহর নামে, আমি আল্লাহর ওপর ভরসা করলাম। আল্লাহ ছাড়া কোনো ক্ষমতা ও শক্তি নেই।",
        "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 1
    ),
    LibraryEntry(
        "DUA", "Food & Home",
        "টয়লেটে প্রবেশের দোয়া", "Entering the Washroom",
        "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
        "আল্লাহুম্মা ইন্নি আউজু বিকা মিনাল খুবুসি ওয়াল খাবায়িস।",
        "হে আল্লাহ! আমি আপনার কাছে দুষ্ট পুরুষ ও নারী জিনদের অনিষ্ট থেকে আশ্রয় চাই।",
        "O Allah, I seek refuge with You from all evil and evil-doers.",
        "Sahih al-Bukhari & Muslim", 1
    ),
    LibraryEntry(
        "DUA", "Food & Home",
        "টয়লেট থেকে বের হওয়ার দোয়া", "Leaving the Washroom",
        "غُفْرَانَكَ",
        "গুফরানাকা।",
        "হে আল্লাহ! আমি আপনার কাছে ক্ষমা প্রার্থনা করছি।",
        "I seek Your forgiveness.",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 1
    ),

    // ===== TRAVEL & SAFETY (সফর ও নিরাপত্তা) =====
    LibraryEntry(
        "DUA", "Travel & Safety",
        "সফর ও যানবাহনের দোয়া", "Dua for Traveling",
        "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
        "সুবহানাল্লাজি সাখখারা লানা হাযা ওয়া মা কুন্না লাহু মুক্বরিনীন, ওয়া ইন্না ইলা রাব্বিনা লামুনক্বালিবূন।",
        "পবিত্র সেই সত্তা যিনি এটাকে আমাদের বশীভূত করে দিয়েছেন, অথচ আমরা তা করতে সক্ষম ছিলাম না। নিশ্চয়ই আমাদের রবের দিকেই আমরা ফিরে যাব।",
        "Glory be to Him who has subjected this to us, and we could never have done it by ourselves. And surely to our Lord we are returning.",
        "Surah Az-Zukhruf 43:13-14", 1
    ),
    LibraryEntry(
        "QURAN_DUA", "Travel & Safety",
        "বিপদ ও দুশ্চিন্তা থেকে মুক্তির দোয়া", "Dua of Prophet Yunus (AS) in Distress",
        "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
        "লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নি কুনতু মিনায যালিমীন।",
        "আপনি ছাড়া কোনো সত্য উপাস্য নেই, আপনি পবিত্র। নিশ্চয়ই আমি জালিমদের অন্তর্ভুক্ত হয়ে গেছি।",
        "There is no deity except You; exalted are You. Indeed, I have been of the wrongdoers.",
        "Surah Al-Anbiya 21:87", 1
    ),
    LibraryEntry(
        "DUA", "Travel & Safety",
        "অসুস্থ ব্যক্তির জন্য দোয়া", "Visiting the Sick / Healing Dua",
        "أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ",
        "আসআলুল্লাহাল আজীমা রাব্বাল আরশিল আজীম আই ইয়াশফিয়াকা।",
        "আমি মহান আরশের অধিপতি মহান আল্লাহর কাছে প্রার্থনা করছি, তিনি যেন আপনাকে আরোগ্য দান করেন। (৭ বার।)",
        "I ask Allah the Almighty, Lord of the Mighty Throne, to cure you. (7 times.)",
        "Sunan Abu Dawud / Jami at-Tirmidhi", 7
    ),

    // ===== PARENTS, FAMILY & STUDY (পরিবার ও শিক্ষা) =====
    LibraryEntry(
        "QURAN_DUA", "Parents & Family",
        "পিতা-মাতার জন্য দোয়া", "Dua for Parents",
        "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا",
        "রাব্বির হামহুমা কামা রাব্বায়ানি সাগীরা।",
        "হে আমার রব, তাঁদের প্রতি দয়া করুন যেভাবে তাঁরা আমাকে ছোটবেলায় লালন-পালন করেছেন।",
        "My Lord, have mercy upon them as they raised me when small.",
        "Surah Al-Isra 17:24", 1
    ),
    LibraryEntry(
        "QURAN_DUA", "Parents & Family",
        "পরিবার ও নেক সন্তানের জন্য দোয়া", "Dua for Righteous Spouse & Children",
        "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
        "রাব্বানা হাব লানা মিন আজওয়াজিনা ওয়া জুররিয়্যাতিনা ক্বুররাতা আ'ইউন, ওয়াজ'আলনা লিল মুত্তাক্বীনা ইমামা।",
        "হে আমাদের রব, আমাদের স্ত্রী ও সন্তানদের থেকে আমাদের চোখ শীতলকারী দান করুন এবং আমাদের মুত্তাকীদের ইমাম বানিয়ে দিন।",
        "Our Lord, grant us from among our wives and offspring comfort to our eyes and make us a leader for the righteous.",
        "Surah Al-Furqan 25:74", 1
    ),
    LibraryEntry(
        "QURAN_DUA", "Parents & Family",
        "জ্ঞান বৃদ্ধির দোয়া", "Dua for Knowledge",
        "رَبِّ زِدْنِي عِلْمًا",
        "রাব্বি জিদনি ইলমা।",
        "হে আমার রব, আমার জ্ঞান বৃদ্ধি করে দিন।",
        "My Lord, increase me in knowledge.",
        "Surah Taha 20:114", 1
    ),
    LibraryEntry(
        "DUA", "Parents & Family",
        "কাজ সহজ হওয়ার দোয়া", "Dua for Ease in Tasks",
        "اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
        "আল্লাহুম্মা লা সাহলা ইল্লা মা জা'আলতাহু সাহলা, ওয়া আনতা তাজ'আলুল হাজনা ইজা শি'তা সাহলা।",
        "হে আল্লাহ! আপনি যা সহজ করেন তা ছাড়া কোনো কিছুই সহজ নয়; আর আপনি চাইলে কঠিন কাজকেও সহজ করে দেন।",
        "O Allah, there is no ease except in what You make easy, and You make the difficult easy if You will.",
        "Sahih Ibn Hibban", 1
    ),
    LibraryEntry(
        "QURAN_DUA", "Parents & Family",
        "দুনিয়া ও আখিরাতের কল্যাণের দোয়া", "Comprehensive Dua (Rabbana Atina)",
        "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        "রাব্বানা আতিনা ফিদ্দুনইয়া হাসানাতাও ওয়া ফিল আখিরাতি হাসানাতাও ওয়া ক্বিনা আজাবান নার।",
        "হে আমাদের রব, আমাদের দুনিয়াতে কল্যাণ দান করুন এবং আখিরাতেও কল্যাণ দান করুন, এবং আমাদের জাহান্নামের শাস্তি থেকে রক্ষা করুন।",
        "Our Lord, give us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.",
        "Surah Al-Baqarah 2:201", 1
    )
)

val namazMasailList = listOf(
    MasailItem(
        "পবিত্রতা", "অজুর ফরজ ৪টি ও গোসলের ফরজ ৩টি", "Fard Acts of Wudu & Ghusl",
        "অজু ও গোসলের ফরজগুলোর একটি বাদ পড়লে পবিত্রতা অর্জন হয় না।",
        "অজুর ফরজ ৪টি:\n১. একবার সমস্ত মুখমণ্ডল ধোয়া।\n২. দুই হাত কনুইসহ একবার ধোয়া।\n৩. মাথার চার ভাগের এক ভাগ মাসেহ করা।\n৪. দুই পা টাখনুসহ একবার ধোয়া।\n\nগোসলের ফরজ ৩টি:\n১. গড়গড়াসহ কুলি করা।\n২. নাকের নরম অংশ পর্যন্ত পানি পৌঁছানো।\n৩. সারা শরীরে ভালোভাবে পানি পৌঁছানো (চুল ও নখের গোড়াসহ)।",
        "Wudu (4 Fard): Wash face, wash arms to elbows, wipe a quarter of the head, wash feet to ankles.\nGhusl (3 Fard): Rinse mouth, sniff water into nose, wash the entire body thoroughly."
    ),
    MasailItem(
        "পবিত্রতা", "অজু ভঙ্গের প্রধান কারণসমূহ", "Main Breakers of Wudu",
        "কোনো একটি কারণ ঘটলে পুনরায় অজু করে নামাজ পড়তে হবে।",
        "১. পেশাব-পায়খানার রাস্তা দিয়ে কোনো কিছু বের হওয়া (বায়ুসহ)।\n২. শরীরের কোনো স্থান থেকে রক্ত, পুঁজ ইত্যাদি বের হয়ে গড়িয়ে পড়া।\n৩. মুখ ভরে বমি হওয়া।\n৪. হেলান দিয়ে বা চিৎ/কাত হয়ে ঘুমিয়ে পড়া।\n৫. জ্ঞান হারানো বা বেহুঁশ হওয়া।\n৬. নামাজের মধ্যে উচ্চস্বরে (অন্যে শোনে এমনভাবে) হেসে ফেলা (হানাফি ফিকহ অনুযায়ী)।",
        "Any discharge from private parts, flowing blood/pus, mouthful vomit, deep sleep leaning/lying down, loss of consciousness, or laughing audibly during salah (Hanafi)."
    ),
    MasailItem(
        "নামাজ", "পাঁচ ওয়াক্ত ও জুমুআর রাকাত তালিকা", "Daily Prayer Rakat Chart",
        "ফজর থেকে ইশা ও জুমুআর নামাজের সুন্নত, ফরজ ও ওয়াজিব রাকাত সংখ্যা।",
        "• ফজর: ২ রাকাত সুন্নতে মুয়াক্কাদা + ২ রাকাত ফরজ (মোট ৪)\n• যোহর: ৪ সুন্নত + ৪ ফরজ + ২ সুন্নত + ২ নফল (মোট ১২)\n• আসর: ৪ গাইরে মুয়াক্কাদা সুন্নত + ৪ ফরজ (মোট ৮)\n• মাগরিব: ৩ ফরজ + ২ সুন্নত + ২ নফল (মোট ৭)\n• ইশা: ৪ গাইরে মুয়াক্কাদা + ৪ ফরজ + ২ সুন্নত + ২ নফল + ৩ বিতর (মোট ১৫)\n• জুমুআ: ৪ কাবলাল জুমুআ + ২ ফরজ + ৪ বা'দাল জুমুআ + ২ সুন্নত।",
        "Fajr: 2S+2F • Dhuhr: 4S+4F+2S (+2N) • Asr: 4S(opt)+4F • Maghrib: 3F+2S (+2N) • Isha: 4S(opt)+4F+2S (+2N) + 3 Witr • Jummah: 4S+2F+4S+2S."
    ),
    MasailItem(
        "নামাজ", "নামাজের শর্ত ও ফরজ (বাইরে ৭ ও ভিতরে ৬)", "Conditions & Fard Inside Salah",
        "এগুলোর কোনো একটি বাদ পড়লে নামাজ হয় না, পুনরায় পড়তে হয়।",
        "বাহিরের ৭ শর্ত:\n১. শরীর পাক হওয়া ২. কাপড় পাক হওয়া ৩. নামাজের জায়গা পাক হওয়া ৪. সতর ঢাকা ৫. কিবলামুখী হওয়া ৬. ওয়াক্ত হওয়া ৭. নিয়ত করা।\n\nভিতরের ৬ ফরজ:\n১. তাকবিরে তাহরীমা বলা ২. দাঁড়িয়ে নামাজ পড়া (সক্ষম হলে) ৩. কিরাত পড়া ৪. রুকু করা ৫. দুই সিজদা করা ৬. শেষ বৈঠকে তাশাহহুদ পরিমাণ বসা।",
        "7 outside conditions (purity of body/clothes/place, covering awrah, qibla, time, intention) and 6 inside fard (opening takbir, standing, recitation, ruku, two sujood, final sitting)."
    ),
    MasailItem(
        "নামাজ", "সাহু সিজদার নিয়ম (ভুল সংশোধন)", "How to Perform Sajda Sahw",
        "নামাজে কোনো ওয়াজিব ভুলবশত ছুটে গেলে সাহু সিজদা দিতে হয়।",
        "যখন দিতে হয়:\n• সূরা ফাতিহা বা কিরাত পড়তে ভুলে গেলে\n• প্রথম বৈঠক ভুলে দাঁড়িয়ে গেলে\n• কোনো রুকন আগে-পরে করে ফেললে\n\nযেভাবে দেবেন:\nশেষ বৈঠকে তাশাহহুদ (আত্তাহিয়্যাতু) পড়ে ডান দিকে ১টি সালাম ফিরান। এরপর 'আল্লাহু আকবার' বলে ২টি সিজদা করুন। তারপর আবার বসে তাশাহহুদ, দরূদ ও দোয়া মাসূরা পড়ে উভয় দিকে সালাম ফিরিয়ে নামাজ শেষ করুন।",
        "If a wajib act is missed unintentionally: in the final sitting recite Tashahhud, turn salam to the right only, perform 2 sujood, sit again and recite Tashahhud, Durood, and Dua, then end with both salams."
    ),
    MasailItem(
        "নামাজ", "জামাতে নামাজ ও মাসবুকের নিয়ম", "Joining Late (Masbuq) in Jama'at",
        "ইমামের সাথে এক বা একাধিক রাকাত না পেলে করণীয়।",
        "• ইমামকে রুকুতে পেলে সেই রাকাত পাওয়া গেছে বলে ধরা হবে।\n• ইমাম দুই দিকে সালাম ফিরানোর পর দেরিতে আসা ব্যক্তি (মাসবুক) সালাম ফিরাবে না; বরং 'আল্লাহু আকবার' বলে দাঁড়িয়ে যাবে।\n• ছুটে যাওয়া রাকাতগুলো স্বাভাবিক নিয়মে কিরাত (সূরা ফাতিহা ও অন্য সূরা) পড়ে সম্পন্ন করবে এবং বৈঠক ও সালামের মাধ্যমে শেষ করবে।",
        "If you catch the imam in ruku, that rakat counts. Do not give salam with the imam; stand up after both salams and complete your missed rakats with recitation."
    ),
    MasailItem(
        "নামাজ", "মুসাফিরের নামাজ (কসর করার নিয়ম)", "Traveler's Prayer (Qasr)",
        "কখন ৪ রাকাত ফরজ নামাজ ২ রাকাত পড়তে হয়।",
        "• বাড়ি থেকে প্রায় ৭৮ কিলোমিটার (৪৮ মাইল) বা তার বেশি দূরে সফরের নিয়তে বের হলে মুসাফির হিসেবে গণ্য হবেন।\n• গন্তব্যে ১৫ দিনের কম থাকার নিয়ত থাকলে ৪ রাকাত ফরজ (যোহর, আসর, ইশা) কসর করে ২ রাকাত পড়বেন।\n• ফজর (২), মাগরিব (৩) ও বিতর (৩) পূর্ণই পড়তে হবে।\n• স্থানীয় ইমামের পেছনে জামাতে পড়লে পূর্ণ ৪ রাকাতই পড়তে হবে।",
        "When traveling ~78 km (48 miles) or more intending to stay less than 15 days, shorten Dhuhr, Asr, and Isha fard from 4 to 2 rakats. Fajr, Maghrib, and Witr remain unchanged."
    ),
    MasailItem(
        "নামাজ", "নামাজের নিষিদ্ধ সময় ৩টি", "3 Forbidden Times for Prayer",
        "এই তিন সময়ে যেকোনো নামাজ পড়া নিষিদ্ধ।",
        "১. ঠিক সূর্যোদয়ের সময় (সূর্য সম্পূর্ণ ওঠা পর্যন্ত, প্রায় ১৫–২০ মিনিট)।\n২. ঠিক দ্বিপ্রহরে (সূর্য মাথার ঠিক ওপরে থাকা অবস্থায়, প্রায় ৫–১০ মিনিট)।\n৩. সূর্যাস্তের সময় (সূর্য লালচে হয়ে ডুবে যাওয়ার আগ পর্যন্ত; তবে সেদিনের আসর না পড়া থাকলে পড়া যাবে)।",
        "1. During sunrise (~15–20 min). 2. At exact solar zenith (midday). 3. During sunset (except that day's own late Asr)."
    ),
    MasailItem(
        "সতর্কতা", "কাজা নামাজ ও আলেমের পরামর্শ", "Missed Prayers (Qaza) & Scholar Note",
        "ফরজ ও বিতর নামাজ কাজা হলে অবশ্যই আদায় করতে হবে।",
        "কোনো কারণে ফরজ নামাজ বা ইশার বিতর ছুটে গেলে সুযোগমতো দ্রুত কাজা আদায় করে নিতে হবে। সুন্নত বা নফলের কাজা হয় না (কেবল ফজরের সুন্নত ফরজের সাথে ছুটে গেলে সেদিন দুপুরের আগে পড়া যায়)।\n\nদ্রষ্টব্য: এই সংক্ষিপ্ত মাসায়েলগুলো সাধারণ দৈনন্দিন শিক্ষার জন্য। জটিল, পারিবারিক বা বিশেষ কোনো ব্যক্তিগত মাসআলার ক্ষেত্রে অবশ্যই একজন অভিজ্ঞ স্থানীয় আলেম বা মুফতির পরামর্শ নিন।",
        "Qaza is required for missed Fard and Witr prayers. Note: These summaries are for general daily guidance; consult a qualified local scholar for complex or personal rulings."
    )
)

val freeIslamicBooks = listOf(
    FreeBookSource(
        "হাদিসবিডি গ্রন্থাবলী (১৯৫+ ফ্রি বাংলা বই)",
        "HadithBD Free Books Library (195+ Books)",
        "আকীদা, নামাজ, যাকাত, রোজা, দোয়া ও জিকির, আর-রাহীকুল মাখতূম, হিসনুল মুসলিম, রাহে বেলায়াতসহ ১৯৫টি নির্ভরযোগ্য বাংলা ইসলামিক বই ফ্রিতে পড়ুন।",
        "https://www.hadithbd.com/books/",
        "বাংলা বই"
    ),
    FreeBookSource(
        "হাদিসবিডি — আল-কুরআন ও ৩৪টি হাদিস গ্রন্থ",
        "HadithBD — Quran & 34 Hadith Collections",
        "১০৪,৮৩৫+ বাংলা হাদিস, অনুবাদ ও তাফসীর এবং শব্দে শব্দে কুরআন পড়ার বিশাল ফ্রি অনলাইন লাইব্রেরি।",
        "https://www.hadithbd.com/",
        "কুরআন ও হাদিস"
    ),
    FreeBookSource(
        "কুরআন কারীম বিশ্বকোষ (QuranEnc বাংলা)",
        "QuranEnc Bengali Tafsir",
        "বাংলা ভাষায় আল-মুখতাসার তাফসীর ও নির্ভরযোগ্য কুরআন অনুবাদ (ফ্রি ও বিজ্ঞাপনমুক্ত)।",
        "https://quranenc.com/bn",
        "তাফসীর"
    ),
    FreeBookSource(
        "তানজিল কুরআন প্রজেক্ট (Tanzil v1.1)",
        "Tanzil Official Arabic Quran",
        "অপরিবর্তিত মূল আরবি কুরআন টেক্সট ও অফিসিয়াল ডকুমেন্টেশন (CC BY 3.0)।",
        "https://tanzil.net/",
        "মূল আরবি"
    ),
    FreeBookSource(
        "ইসলামিক ই-বই — বাংলা হাদিস PDF",
        "Islamic eBoi — Bangla Hadith PDF Library",
        "আবু দাউদ শরীফসহ বিভিন্ন বাংলা হাদিস গ্রন্থ ও ইসলামিক PDF বই।",
        "https://islamiceboi.com/category/%E0%A6%B9%E0%A6%BE%E0%A6%A6%E0%A6%BF%E0%A6%B8/",
        "PDF লাইব্রেরি"
    )
)

val all114Surahs = listOf(
    SurahInfo(1,"الفاتحة","Al-Fatihah",7,"Makki"),SurahInfo(2,"البقرة","Al-Baqarah",286,"Madani"),SurahInfo(3,"آل عمران","Ali 'Imran",200,"Madani"),
    SurahInfo(4,"النساء","An-Nisa",176,"Madani"),SurahInfo(5,"المائدة","Al-Ma'idah",120,"Madani"),SurahInfo(6,"الأنعام","Al-An'am",165,"Makki"),
    SurahInfo(7,"الأعراف","Al-A'raf",206,"Makki"),SurahInfo(8,"الأنفال","Al-Anfal",75,"Madani"),SurahInfo(9,"التوبة","At-Tawbah",129,"Madani"),
    SurahInfo(10,"يونس","Yunus",109,"Makki"),SurahInfo(11,"هود","Hud",123,"Makki"),SurahInfo(12,"يوسف","Yusuf",111,"Makki"),
    SurahInfo(13,"الرعد","Ar-Ra'd",43,"Madani"),SurahInfo(14,"إبراهيم","Ibrahim",52,"Makki"),SurahInfo(15,"الحجر","Al-Hijr",99,"Makki"),
    SurahInfo(16,"النحل","An-Nahl",128,"Makki"),SurahInfo(17,"الإسراء","Al-Isra",111,"Makki"),SurahInfo(18,"الكهف","Al-Kahf",110,"Makki"),
    SurahInfo(19,"مريم","Maryam",98,"Makki"),SurahInfo(20,"طه","Taha",135,"Makki"),SurahInfo(21,"الأنبياء","Al-Anbya",112,"Makki"),
    SurahInfo(22,"الحج","Al-Hajj",78,"Madani"),SurahInfo(23,"المؤمنون","Al-Mu'minun",118,"Makki"),SurahInfo(24,"النور","An-Nur",64,"Madani"),
    SurahInfo(25,"الفرقان","Al-Furqan",77,"Makki"),SurahInfo(26,"الشعراء","Ash-Shu'ara",227,"Makki"),SurahInfo(27,"النمل","An-Naml",93,"Makki"),
    SurahInfo(28,"القصص","Al-Qasas",88,"Makki"),SurahInfo(29,"العنكبوت","Al-'Ankabut",69,"Makki"),SurahInfo(30,"الروم","Ar-Rum",60,"Makki"),
    SurahInfo(31,"لقمان","Luqman",34,"Makki"),SurahInfo(32,"السجدة","As-Sajdah",30,"Makki"),SurahInfo(33,"الأحزاب","Al-Ahzab",73,"Madani"),
    SurahInfo(34,"سبأ","Saba",54,"Makki"),SurahInfo(35,"فاطر","Fatir",45,"Makki"),SurahInfo(36,"يس","Ya-Sin",83,"Makki"),
    SurahInfo(37,"الصافات","As-Saffat",182,"Makki"),SurahInfo(38,"ص","Sad",88,"Makki"),SurahInfo(39,"الزمر","Az-Zumar",75,"Makki"),
    SurahInfo(40,"غافر","Ghafir",85,"Makki"),SurahInfo(41,"فصلت","Fussilat",54,"Makki"),SurahInfo(42,"الشورى","Ash-Shuraa",53,"Makki"),
    SurahInfo(43,"الزخرف","Az-Zukhruf",89,"Makki"),SurahInfo(44,"الدخان","Ad-Dukhan",59,"Makki"),SurahInfo(45,"الجاثية","Al-Jathiyah",37,"Makki"),
    SurahInfo(46,"الأحقاف","Al-Ahqaf",35,"Makki"),SurahInfo(47,"محمد","Muhammad",38,"Madani"),SurahInfo(48,"الفتح","Al-Fath",29,"Madani"),
    SurahInfo(49,"الحجرات","Al-Hujurat",18,"Madani"),SurahInfo(50,"ق","Qaf",45,"Makki"),SurahInfo(51,"الذاريات","Adh-Dhariyat",60,"Makki"),
    SurahInfo(52,"الطور","At-Tur",49,"Makki"),SurahInfo(53,"النجم","An-Najm",62,"Makki"),SurahInfo(54,"القمر","Al-Qamar",55,"Makki"),
    SurahInfo(55,"الرحمن","Ar-Rahman",78,"Madani"),SurahInfo(56,"الواقعة","Al-Waqi'ah",96,"Makki"),SurahInfo(57,"الحديد","Al-Hadid",29,"Madani"),
    SurahInfo(58,"المجادلة","Al-Mujadila",22,"Madani"),SurahInfo(59,"الحشر","Al-Hashr",24,"Madani"),SurahInfo(60,"الممتحنة","Al-Mumtahanah",13,"Madani"),
    SurahInfo(61,"الصف","As-Saf",14,"Madani"),SurahInfo(62,"الجمعة","Al-Jumu'ah",11,"Madani"),SurahInfo(63,"المنافقون","Al-Munafiqun",11,"Madani"),
    SurahInfo(64,"التغابن","At-Taghabun",18,"Madani"),SurahInfo(65,"الطلاق","At-Talaq",12,"Madani"),SurahInfo(66,"التحريم","At-Tahrim",12,"Madani"),
    SurahInfo(67,"الملك","Al-Mulk",30,"Makki"),SurahInfo(68,"القلم","Al-Qalam",52,"Makki"),SurahInfo(69,"الحاقة","Al-Haqqah",52,"Makki"),
    SurahInfo(70,"المعارج","Al-Ma'arij",44,"Makki"),SurahInfo(71,"نوح","Nuh",28,"Makki"),SurahInfo(72,"الجن","Al-Jinn",28,"Makki"),
    SurahInfo(73,"المزمل","Al-Muzzammil",20,"Makki"),SurahInfo(74,"المدثر","Al-Muddaththir",56,"Makki"),SurahInfo(75,"القيامة","Al-Qiyamah",40,"Makki"),
    SurahInfo(76,"الإنسان","Al-Insan",31,"Madani"),SurahInfo(77,"المرسلات","Al-Mursalat",50,"Makki"),SurahInfo(78,"النبأ","An-Naba",40,"Makki"),
    SurahInfo(79,"النازعات","An-Nazi'at",46,"Makki"),SurahInfo(80,"عبس","'Abasa",42,"Makki"),SurahInfo(81,"التكوير","At-Takwir",29,"Makki"),
    SurahInfo(82,"الانفطار","Al-Infitar",19,"Makki"),SurahInfo(83,"المطففين","Al-Mutaffifin",36,"Makki"),SurahInfo(84,"الانشقاق","Al-Inshiqaq",25,"Makki"),
    SurahInfo(85,"البروج","Al-Buruj",22,"Makki"),SurahInfo(86,"الطارق","At-Tariq",17,"Makki"),SurahInfo(87,"الأعلى","Al-A'la",19,"Makki"),
    SurahInfo(88,"الغاشية","Al-Ghashiyah",26,"Makki"),SurahInfo(89,"الفجر","Al-Fajr",30,"Makki"),SurahInfo(90,"البلد","Al-Balad",20,"Makki"),
    SurahInfo(91,"الشمس","Ash-Shams",15,"Makki"),SurahInfo(92,"الليل","Al-Layl",21,"Makki"),SurahInfo(93,"الضحى","Ad-Duhaa",11,"Makki"),
    SurahInfo(94,"الشرح","Ash-Sharh",8,"Makki"),SurahInfo(95,"التين","At-Tin",8,"Makki"),SurahInfo(96,"العلق","Al-'Alaq",19,"Makki"),
    SurahInfo(97,"القدر","Al-Qadr",5,"Makki"),SurahInfo(98,"البينة","Al-Bayyinah",8,"Madani"),SurahInfo(99,"الزلزلة","Az-Zalzalah",8,"Madani"),
    SurahInfo(100,"العاديات","Al-'Adiyat",11,"Makki"),SurahInfo(101,"القارعة","Al-Qari'ah",11,"Makki"),SurahInfo(102,"التكاثر","At-Takathur",8,"Makki"),
    SurahInfo(103,"العصر","Al-'Asr",3,"Makki"),SurahInfo(104,"الهمزة","Al-Humazah",9,"Makki"),SurahInfo(105,"الفيل","Al-Fil",5,"Makki"),
    SurahInfo(106,"قريش","Quraysh",4,"Makki"),SurahInfo(107,"الماعون","Al-Ma'un",7,"Makki"),SurahInfo(108,"الكوثر","Al-Kawthar",3,"Makki"),
    SurahInfo(109,"الكافرون","Al-Kafirun",6,"Makki"),SurahInfo(110,"النصر","An-Nasr",3,"Madani"),SurahInfo(111,"المسد","Al-Masad",5,"Makki"),
    SurahInfo(112,"الإخلاص","Al-Ikhlas",4,"Makki"),SurahInfo(113,"الفلق","Al-Falaq",5,"Makki"),SurahInfo(114,"الناس","An-Nas",6,"Makki")
)
