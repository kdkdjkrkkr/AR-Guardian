package com.abdurrahman.arguardian.data

data class SurahInfo(val number: Int, val nameAr: String, val nameEn: String, val ayahs: Int, val type: String)
data class LibraryEntry(val sourceType: String, val category: String, val titleBn: String, val titleEn: String, val arabic: String, val translationBn: String, val translationEn: String, val reference: String, val repeat: Int = 1)

val curatedLibraryEntries = listOf(
    LibraryEntry("ADHKAR","Morning/Evening","সকাল-সন্ধ্যার শ্রেষ্ঠ প্রশংসা","Morning & Evening Praise","سُبْحَانَ اللَّهِ وَبِحَمْدِهِ","আমি আল্লাহর পবিত্রতা ও প্রশংসা ঘোষণা করছি।","Glory be to Allah and praise Him.","Sahih Muslim",100),
    LibraryEntry("ADHKAR","Morning/Evening","ক্ষতি থেকে আশ্রয়ের দোয়া","Protection from Harm","بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ","আল্লাহর নামে, যাঁর নামের সাথে আসমান ও জমিনের কোনো কিছুই ক্ষতি করতে পারে না; তিনি সর্বশ্রোতা, সর্বজ্ঞ।","In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.","Sunan Abu Dawud / Jami at-Tirmidhi",3),
    LibraryEntry("DUA","After Salah","নামাজ-পরবর্তী ইস্তিগফার","Seeking Forgiveness After Salah","أَسْتَغْفِرُ اللَّهَ (٣) اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ","আমি আল্লাহর কাছে ক্ষমা চাই (৩ বার)। হে আল্লাহ! আপনি শান্তি, আপনার থেকেই শান্তি আসে।","I seek Allah's forgiveness (3x). O Allah, You are Peace and from You comes peace.","Sahih Muslim",1),
    LibraryEntry("DUA","Daily Duas","ঘুমানোর আগের দোয়া","Before Sleeping","بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا","হে আল্লাহ! আপনার নামেই আমি ঘুমাই এবং জাগ্রত হই।","In Your name, O Allah, I die and I live.","Sahih al-Bukhari",1),
    LibraryEntry("QURAN_DUA","Study & Work","জ্ঞান বৃদ্ধির দোয়া","Dua for Knowledge","رَبِّ زِدْنِي عِلْمًا","হে আমার রব, আমার জ্ঞান বৃদ্ধি করে দিন।","My Lord, increase me in knowledge.","Surah Taha 20:114",1),
    LibraryEntry("DUA","Study & Work","কাজ সহজ হওয়ার দোয়া","Dua for Ease","اللَّهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا","হে আল্লাহ! আপনি যা সহজ করেন তা ছাড়া কোনো কিছুই সহজ নয়।","O Allah, there is no ease except in what You make easy.","Sahih Ibn Hibban",1),
    LibraryEntry("QURAN_DUA","Daily Duas","পিতা-মাতার জন্য দোয়া","Dua for Parents","رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا","হে আমার রব, তাঁদের প্রতি দয়া করুন যেভাবে তাঁরা আমাকে ছোটবেলায় লালন-পালন করেছেন।","My Lord, have mercy upon them as they raised me when small.","Surah Al-Isra 17:24",1)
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
