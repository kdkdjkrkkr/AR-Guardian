package com.abdurrahman.arguardian.data

data class WorldCity(
    val cityBn: String,
    val cityEn: String,
    val countryBn: String,
    val countryEn: String,
    val lat: Double,
    val lon: Double
) {
    val labelBn: String get() = "$cityBn • $countryBn"
    val labelEn: String get() = "$cityEn • $countryEn"
}

val worldCities: List<WorldCity> = listOf(
    WorldCity("মক্কা", "Makkah", "সৌদি আরব", "Saudi Arabia", 21.4225, 39.8262),
    WorldCity("মদিনা", "Madinah", "সৌদি আরব", "Saudi Arabia", 24.4672, 39.6112),
    WorldCity("রিয়াদ", "Riyadh", "সৌদি আরব", "Saudi Arabia", 24.7136, 46.6753),
    WorldCity("জেদ্দা", "Jeddah", "সৌদি আরব", "Saudi Arabia", 21.4858, 39.1925),
    WorldCity("দাম্মাম", "Dammam", "সৌদি আরব", "Saudi Arabia", 26.4207, 50.0888),
    WorldCity("দুবাই", "Dubai", "সংযুক্ত আরব আমিরাত", "UAE", 25.2048, 55.2708),
    WorldCity("আবুধাবি", "Abu Dhabi", "সংযুক্ত আরব আমিরাত", "UAE", 24.4539, 54.3773),
    WorldCity("শারজাহ", "Sharjah", "সংযুক্ত আরব আমিরাত", "UAE", 25.3463, 55.4209),
    WorldCity("দোহা", "Doha", "কাতার", "Qatar", 25.2854, 51.5310),
    WorldCity("কুয়েত সিটি", "Kuwait City", "কুয়েত", "Kuwait", 29.3759, 47.9774),
    WorldCity("মাস্কাট", "Muscat", "ওমান", "Oman", 23.5880, 58.3829),
    WorldCity("মানামা", "Manama", "বাহরাইন", "Bahrain", 26.2285, 50.5860),
    WorldCity("কুয়ালালামপুর", "Kuala Lumpur", "মালয়েশিয়া", "Malaysia", 3.1390, 101.6869),
    WorldCity("সিঙ্গাপুর", "Singapore", "সিঙ্গাপুর", "Singapore", 1.3521, 103.8198),
    WorldCity("জাকার্তা", "Jakarta", "ইন্দোনেশিয়া", "Indonesia", -6.2088, 106.8456),
    WorldCity("মালে", "Male", "মালদ্বীপ", "Maldives", 4.1755, 73.5093),
    WorldCity("কলকাতা", "Kolkata", "ভারত", "India", 22.5726, 88.3639),
    WorldCity("দিল্লি", "New Delhi", "ভারত", "India", 28.6139, 77.2090),
    WorldCity("মুম্বাই", "Mumbai", "ভারত", "India", 19.0760, 72.8777),
    WorldCity("হায়দরাবাদ", "Hyderabad", "ভারত", "India", 17.3850, 78.4867),
    WorldCity("করাচি", "Karachi", "পাকিস্তান", "Pakistan", 24.8607, 67.0011),
    WorldCity("লাহোর", "Lahore", "পাকিস্তান", "Pakistan", 31.5204, 74.3587),
    WorldCity("ইস্তাম্বুল", "Istanbul", "তুরস্ক", "Turkey", 41.0082, 28.9784),
    WorldCity("কায়রো", "Cairo", "মিশর", "Egypt", 30.0444, 31.2357),
    WorldCity("লন্ডন", "London", "যুক্তরাজ্য", "UK", 51.5072, -0.1276),
    WorldCity("বার্মিংহাম", "Birmingham", "যুক্তরাজ্য", "UK", 52.4862, -1.8904),
    WorldCity("ম্যানচেস্টার", "Manchester", "যুক্তরাজ্য", "UK", 53.4808, -2.2426),
    WorldCity("প্যারিস", "Paris", "ফ্রান্স", "France", 48.8566, 2.3522),
    WorldCity("রোম", "Rome", "ইতালি", "Italy", 41.9028, 12.4964),
    WorldCity("বার্লিন", "Berlin", "জার্মানি", "Germany", 52.5200, 13.4050),
    WorldCity("মাদ্রিদ", "Madrid", "স্পেন", "Spain", 40.4168, -3.7038),
    WorldCity("নিউইয়র্ক", "New York", "যুক্তরাষ্ট্র", "USA", 40.7128, -74.0060),
    WorldCity("হিউস্টন", "Houston", "যুক্তরাষ্ট্র", "USA", 29.7604, -95.3698),
    WorldCity("শিকাগো", "Chicago", "যুক্তরাষ্ট্র", "USA", 41.8781, -87.6298),
    WorldCity("লস অ্যাঞ্জেলেস", "Los Angeles", "যুক্তরাষ্ট্র", "USA", 34.0522, -118.2437),
    WorldCity("টরন্টো", "Toronto", "কানাডা", "Canada", 43.6532, -79.3832),
    WorldCity("সিডনি", "Sydney", "অস্ট্রেলিয়া", "Australia", -33.8688, 151.2093),
    WorldCity("মেলবোর্ন", "Melbourne", "অস্ট্রেলিয়া", "Australia", -37.8136, 144.9631),
    WorldCity("টোকিও", "Tokyo", "জাপান", "Japan", 35.6762, 139.6503),
    WorldCity("সিউল", "Seoul", "দক্ষিণ কোরিয়া", "South Korea", 37.5665, 126.9780)
)
