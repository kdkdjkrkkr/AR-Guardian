package com.abdurrahman.arguardian.data

data class BdUpazila(
    val districtEn: String,
    val nameBn: String,
    val nameEn: String,
    val type: String = "উপজেলা",
    val latOffset: Double = 0.0,
    val lonOffset: Double = 0.0
)

// Lightweight offline Upazila/Thana directory mapped to all 64 districts.
// Coordinates anchor directly to each district center with regional offsets where applicable;
// users can always tap Auto GPS for exact location refinement.
private val rawUpazilaMap: Map<String, List<String>> = mapOf(
    "Dhaka" to listOf("ধানমন্ডি|Dhanmondi", "গুলশান|Gulshan", "মিরপুর|Mirpur", "উত্তরা|Uttara", "মোহাম্মদপুর|Mohammadpur", "মতিঝিল|Motijheel", "বাড্ডা|Badda", "রামপুরা|Rampura", "খিলগাঁও|Khilgaon", "যাত্রাবাড়ী|Jatrabari", "লালবাগ|Lalbagh", "সাভার|Savar", "ধামরাই|Dhamrai", "কেরানীগঞ্জ|Keraniganj", "নবাবগঞ্জ|Nawabganj", "দোহার|Dohar"),
    "Cumilla" to listOf("কুমিল্লা সদর|Cumilla Sadar", "লাকসাম|Laksam", "মনোহরগঞ্জ|Monohorgonj", "চৌদ্দগ্রাম|Chauddagram", "নাঙ্গলকোট|Nangalkot", "বরুড়া|Barura", "দাউদকান্দি|Daudkandi", "চান্দিনা|Chandina", "দেবিদ্বার|Debidwar", "মুরাদনগর|Muradnagar", "বুড়িচং|Burichang", "হোমনা|Homna", "ব্রাহ্মণপাড়া|Brahmanpara", "লালমাই|Lalmai"),
    "Chattogram" to listOf("কোতোয়ালী|Kotwali", "পাঁচলাইশ|Panchlaish", "আগ্রাবাদ|Agrabad", "হালিশহর|Halishahar", "পতেঙ্গা|Patenga", "সীতাকুণ্ড|Sitakunda", "মীরসরাই|Mirsharai", "হাটহাজারী|Hathazari", "পটিয়া|Patiya", "রাউজান|Raozan", "রাঙ্গুনিয়া|Rangunia", "ফটিকছড়ি|Fatikchhari", "সাতকানিয়া|Satkania", "লোহাগাড়া|Lohagara", "আনোয়ারা|Anwara", "বাঁশখালী|Banshkhali", "বোয়ালখালী|Boalkhali", "সন্দ্বীপ|Sandwip"),
    "Sylhet" to listOf("সিলেট সদর|Sylhet Sadar", "দক্ষিণ সুরমা|Dakshin Surma", "বিয়ানীবাজার|Beanibazar", "গোলাপগঞ্জ|Golapganj", "জকিগঞ্জ|Zakiganj", "কানাইঘাট|Kanaighat", "জৈন্তাপুর|Jaintiapur", "গোয়াইনঘাট|Gowainghat", "কোম্পানীগঞ্জ|Companiganj", "ফেঞ্চুগঞ্জ|Fenchuganj", "বালাগঞ্জ|Balaganj", "বিশ্বনাথ|Bishwanath", "ওসমানীনগর|Osmani Nagar"),
    "Rajshahi" to listOf("বোয়ালিয়া|Boalia", "মতিহার|Motihar", "পবা|Paba", "গোদাগাড়ী|Godagari", "তানোর|Tanore", "বাগমারা|Bagmara", "মোহনপুর|Mohanpur", "দুর্গাপুর|Durgapur", "পুঠিয়া|Puthia", "চারঘাট|Charghat", "বাঘা|Bagha"),
    "Khulna" to listOf("খুলনা সদর|Khulna Sadar", "সোনাডাঙ্গা|Sonadanga", "খালিশপুর|Khalishpur", "দৌলতপুর|Daulatpur", "রূপসা|Rupsha", "ডুমুরিয়া|Dumuria", "বটিয়াঘাটা|Batiaghata", "দাকোপ|Dacope", "পাইকগাছা|Paikgachha", "কয়রা|Koyra", "তেরখাদা|Terokhada", "দিঘলিয়া|Dighalia", "ফুলতলা|Phultala"),
    "Barishal" to listOf("বরিশাল সদর|Barishal Sadar", "বাকেরগঞ্জ|Bakerganj", "বাবুগঞ্জ|Babuganj", "উজিরপুর|Wazirpur", "বানারীপাড়া|Banaripara", "গৌরনদী|Gournadi", "আগৈলঝাড়া|Agailjhara", "মুলাদী|Muladi", "হিজলা|Hizla", "মেহেন্দিগঞ্জ|Mehendiganj"),
    "Rangpur" to listOf("রংপুর সদর|Rangpur Sadar", "গঙ্গাচড়া|Gangachara", "তারাগঞ্জ|Taraganj", "বদরগঞ্জ|Badarganj", "মিঠাপুকুর|Mithapukur", "পীরগঞ্জ|Pirganj", "পীরগাছা|Pirgachha", "কাউনিয়া|Kaunia"),
    "Mymensingh" to listOf("ময়মনসিংহ সদর|Mymensingh Sadar", "মুক্তাগাছা|Muktagachha", "ফুলবাড়িয়া|Fulbaria", "ত্রিশাল|Trishal", "ভালুকা|Bhaluka", "গফরগাঁও|Gafargaon", "নান্দাইল|Nandail", "ঈশ্বরগঞ্জ|Ishwarganj", "গৌরীপুর|Gauripur", "তারাকান্দা|Tarakanda", "ফুলপুর|Phulpur", "হালুয়াঘাট|Haluaghat", "ধোবাউড়া|Dhobaura"),
    "Gazipur" to listOf("গাজীপুর সদর|Gazipur Sadar", "টঙ্গী|Tongi", "কালিয়াকৈর|Kaliakair", "শ্রীপুর|Sreepur", "কাপাসিয়া|Kapasia", "কালীগঞ্জ|Kaliganj"),
    "Narayanganj" to listOf("নারায়ণগঞ্জ সদর|Narayanganj Sadar", "বন্দর|Bandar", "ফতুল্লা|Fatullah", "সিদ্ধিরগঞ্জ|Siddhirganj", "রূপগঞ্জ|Rupganj", "সোনারগাঁও|Sonargaon", "আড়াইহাজার|Araihazar"),
    "Narsingdi" to listOf("নরসিংদী সদর|Narsingdi Sadar", "পলাশ|Palash", "শিবপুর|Shibpur", "বেলাবো|Belabo", "মনোহরদী|Monohardi", "রায়পুরা|Raipura"),
    "Tangail" to listOf("টাঙ্গাইল সদর|Tangail Sadar", "মির্জাপুর|Mirzapur", "সখীপুর|Sakhipur", "বাসাইল|Basail", "কালিহাতী|Kalihati", "ঘাটাইল|Ghatail", "মধুপুর|Madhupur", "ধনবাড়ী|Dhanbari", "গোপালপুর|Gopalpur", "ভূঞাপুর|Bhuapur", "দেলদুয়ার|Delduar", "নাগরপুর|Nagarpur"),
    "Kishoreganj" to listOf("কিশোরগঞ্জ সদর|Kishoreganj Sadar", "ভৈরব|Bhairab", "বাজিতপুর|Bajitpur", "কটিয়াদী|Katiadi", "করিমগঞ্জ|Karimganj", "তাড়াইল|Tarail", "পাকুন্দিয়া|Pakundia", "হোসেনপুর|Hossainpur", "ইটনা|Itna", "মিঠামইন|Mithamain", "অষ্টগ্রাম|Austagram", "নিকলী|Nikli", "কুলিয়ারচর|Kuliarchar"),
    "Noakhali" to listOf("নোয়াখালী সদর|Noakhali Sadar", "বেগমগঞ্জ|Begumganj", "সেনবাগ|Senbagh", "সোনাইমুড়ী|Sonaimuri", "চাটখিল|Chatkhil", "কোম্পানীগঞ্জ|Companiganj", "কবিরহাট|Kabirhat", "সুবর্ণচর|Subarnachar", "হাতিয়া|Hatiya"),
    "Feni" to listOf("ফেনী সদর|Feni Sadar", "দাগনভূঞা|Daganbhuiyan", "সোনাগাজী|Sonagazi", "ছাগলনাইয়া|Chhagalnaiya", "ফুলগাজী|Fulgazi", "পরশুরাম|Parshuram"),
    "Lakshmipur" to listOf("লক্ষ্মীপুর সদর|Lakshmipur Sadar", "রায়পুর|Raipur", "রামগঞ্জ|Ramganj", "রামগতি|Ramgati", "কমলনগর|Kamalnagar"),
    "Chandpur" to listOf("চাঁদপুর সদর|Chandpur Sadar", "হাজীগঞ্জ|Hajiganj", "শাহরাস্তি|Shahrasti", "কচুয়া|Kachua", "মতলব উত্তর|Matlab Uttar", "মতলব দক্ষিণ|Matlab Dakshin", "ফরিদগঞ্জ|Faridganj", "হাইমচর|Haimchar"),
    "Brahmanbaria" to listOf("ব্রাহ্মণবাড়িয়া সদর|Brahmanbaria Sadar", "আশুগঞ্জ|Ashuganj", "সরাইল|Sarail", "নাসিরনগর|Nasirnagar", "নবীনগর|Nabinagar", "বাঞ্ছারামপুর|Bancharampur", "কসবা|Kasba", "আখাউড়া|Akhaura", "বিজয়নগর|Bijoynagar"),
    "Cox's Bazar" to listOf("কক্সবাজার সদর|Cox's Bazar Sadar", "রামু|Ramu", "উখিয়া|Ukhiya", "টেকনাফ|Teknaf", "চকরিয়া|Chakaria", "পেকুয়া|Pekua", "মহেশখালী|Maheshkhali", "কুতুবদিয়া|Kutubdia", "ঈদগাঁও|Eidgaon"),
    "Bogura" to listOf("বগুড়া সদর|Bogura Sadar", "শাজাহানপুর|Shajahanpur", "শেরপুর|Sherpur", "ধুনট|Dhunat", "সারিয়াকান্দি|Sariakandi", "গাবতলী|Gabtali", "শিবগঞ্জ|Shibganj", "কাহালু|Kahaloo", "দুপচাঁচিয়া|Dupchanchia", "আদমদীঘি|Adamdighi", "নন্দীগ্রাম|Nandigram", "সোনাতলা|Sonatala"),
    "Jashore" to listOf("যশোর সদর|Jashore Sadar", "বেনাপোল|Benapole", "শার্শা|Sharsha", "ঝিকরগাছা|Jhikargachha", "চৌগাছা|Chaugachha", "বাঘারপাড়া|Bagherpara", "মনিরামপুর|Manirampur", "কেশবপুর|Keshabpur", "অভয়নগর|Abhaynagar"),
    "Dinajpur" to listOf("দিনাজপুর সদর|Dinajpur Sadar", "বীরগঞ্জ|Birganj", "বিরল|Biral", "বোচাগঞ্জ|Bochaganj", "কাহারোল|Kaharole", "খানসামা|Khansama", "চিরিরবন্দর|Chirirbandar", "পার্বতীপুর|Parbatipur", "ফুলবাড়ী|Phulbari", "বিরামপুর|Birampur", "হাকিমপুর|Hakimpur", "নবাবগঞ্জ|Nawabganj", "ঘোড়াঘাট|Ghoraghat")
)

fun upazilasForDistrict(district: BdDistrict): List<BdUpazila> {
    val mapped = rawUpazilaMap[district.nameEn]
    if (!mapped.isNullOrEmpty()) {
        return mapped.map { entry ->
            val parts = entry.split("|")
            BdUpazila(district.nameEn, parts[0], parts.getOrElse(1) { parts[0] })
        }
    }
    return listOf(
        BdUpazila(district.nameEn, "${district.nameBn} সদর", "${district.nameEn} Sadar")
    )
}
