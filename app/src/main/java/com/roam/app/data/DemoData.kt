package com.roam.app.data

import java.time.LocalDate

private fun photo(id: String) = "https://images.unsplash.com/photo-$id?w=1080&q=80"

object DemoData {

    val destinations = listOf(
        Destination(
            id = "lisbon",
            city = "Lisbon",
            country = "Portugal",
            category = "City",
            mood = "Sunny & hilly",
            shortText = "Yellow trams, tiled facades and long evenings at the miradouros.",
            description = "Lisbon is built on seven hills, so every walk ends with a view. " +
                "The old districts of Alfama and Mouraria are a maze of narrow streets, laundry lines " +
                "and tiny taverns, while Baixa and Chiado feel elegant and busy. In the evening locals " +
                "gather at viewpoints with a glass of wine and wait for the sunset over the Tagus.",
            imageUrl = photo("1585208798174-6cedd86e019a"),
            bestTime = "Mar – Jun",
            language = "Portuguese",
            currency = "EUR",
            places = listOf(
                "Alfama — the oldest district, best explored without a map",
                "Miradouro da Senhora do Monte — the highest viewpoint in town",
                "Belém — the monastery, the tower and the famous custard tarts",
                "LX Factory — old textile factory turned into shops and cafés",
                "Tram 28 — ride it early in the morning before the crowds"
            ),
            notes = "Wear shoes with good grip — the stone pavements are slippery. Buy a Viva Viagem card for trams and metro."
        ),
        Destination(
            id = "barcelona",
            city = "Barcelona",
            country = "Spain",
            category = "Beach",
            mood = "Lively",
            shortText = "Gaudí, late dinners and a city beach right next to the old town.",
            description = "Barcelona mixes a big-city rhythm with a relaxed Mediterranean mood. " +
                "You can spend the morning among Gaudí's buildings, the afternoon on Barceloneta beach " +
                "and the evening in the Gothic Quarter eating tapas. Dinner rarely starts before nine.",
            imageUrl = photo("1583422409516-2895a77efded"),
            bestTime = "May – Jun, Sep",
            language = "Catalan, Spanish",
            currency = "EUR",
            places = listOf(
                "Sagrada Família — book tickets online in advance",
                "Gothic Quarter — medieval streets behind the cathedral",
                "Park Güell — mosaics and a view over the whole city",
                "Bunkers del Carmel — free sunset spot loved by locals",
                "Barceloneta — the city beach, best in the morning"
            ),
            notes = "Keep an eye on your phone in the metro and on La Rambla. Many museums are free on Sunday afternoons."
        ),
        Destination(
            id = "rome",
            city = "Rome",
            country = "Italy",
            category = "Culture",
            mood = "Timeless",
            shortText = "Two thousand years of history between espresso stops.",
            description = "In Rome ancient ruins sit next to apartment blocks and nobody seems surprised. " +
                "The Colosseum and the Forum are a must, but the real charm is in Trastevere's ivy-covered " +
                "streets, small piazzas and trattorias that serve cacio e pepe the way it should be.",
            imageUrl = photo("1552832230-c0197dd311b5"),
            bestTime = "Apr – May, Oct",
            language = "Italian",
            currency = "EUR",
            places = listOf(
                "Colosseum & Roman Forum — one combined ticket",
                "Pantheon — look up at the open dome",
                "Trastevere — dinner and evening walks",
                "Villa Borghese — park and gallery (reservation needed)",
                "Testaccio market — local food without tourist prices"
            ),
            notes = "Drink from the free nasoni fountains. Shoulders and knees should be covered in churches."
        ),
        Destination(
            id = "prague",
            city = "Prague",
            country = "Czech Republic",
            category = "Weekend",
            mood = "Fairytale",
            shortText = "Bridges, towers and cosy pubs — perfect for a long weekend.",
            description = "Prague's old town looks like a film set: gothic towers, baroque churches and " +
                "the stone Charles Bridge over the Vltava. It is compact enough to see in three days, and " +
                "the evenings belong to beer halls and jazz clubs hidden in cellars.",
            imageUrl = photo("1519677100203-a0e668c92439"),
            bestTime = "Apr – Jun, Sep – Dec",
            language = "Czech",
            currency = "CZK",
            places = listOf(
                "Charles Bridge — come at sunrise to have it almost empty",
                "Prague Castle & St. Vitus Cathedral",
                "Letná Park — beer garden with a view of the bridges",
                "Vyšehrad — quiet fortress above the river",
                "Old Town Square & the Astronomical Clock"
            ),
            notes = "Pay in CZK, not euro — the exchange in shops is bad. Avoid exchange offices with '0% commission' signs."
        ),
        Destination(
            id = "budapest",
            city = "Budapest",
            country = "Hungary",
            category = "City",
            mood = "Grand & relaxing",
            shortText = "Thermal baths, ruin bars and the Danube at night.",
            description = "Budapest is really two cities: hilly Buda with the castle and the Fisherman's " +
                "Bastion, and flat Pest with wide boulevards, the Parliament and the famous ruin bars. " +
                "After a day of walking there is nothing better than a few hours in a thermal bath.",
            imageUrl = photo("1549877452-9c387954fbc2"),
            bestTime = "Apr – Jun, Sep – Oct",
            language = "Hungarian",
            currency = "HUF",
            places = listOf(
                "Széchenyi Baths — outdoor pools, even in winter",
                "Fisherman's Bastion — best view of the Parliament",
                "Szimpla Kert — the original ruin bar",
                "Great Market Hall — lángos and paprika",
                "Evening walk along the Danube promenade"
            ),
            notes = "Bring flip-flops and a towel for the baths. Public transport tickets must be validated."
        ),
        Destination(
            id = "amsterdam",
            city = "Amsterdam",
            country = "Netherlands",
            category = "Weekend",
            mood = "Easy-going",
            shortText = "Canals, bikes and narrow houses leaning on each other.",
            description = "Amsterdam is best seen from a bike or a boat. The canal belt is a UNESCO site, " +
                "but it is also simply where people live — houseboats, flower boxes and cafés with tables " +
                "right on the water. Museums here are world-class, so plan at least one rainy-day visit.",
            imageUrl = photo("1534351590666-13e3e96b5017"),
            bestTime = "Apr – May, Sep",
            language = "Dutch",
            currency = "EUR",
            places = listOf(
                "Rijksmuseum — Rembrandt and Vermeer",
                "Jordaan — the prettiest canals and small shops",
                "Vondelpark — picnic or bike ride",
                "Free ferry to NDSM — street art and harbour views",
                "Albert Cuyp Market — try a fresh stroopwafel"
            ),
            notes = "Watch out for bike lanes — they are not sidewalks. Anne Frank House tickets sell out weeks ahead."
        ),
        Destination(
            id = "vienna",
            city = "Vienna",
            country = "Austria",
            category = "Culture",
            mood = "Elegant",
            shortText = "Coffee houses, palaces and music on every corner.",
            description = "Vienna takes its time. You can sit in a coffee house for hours with one melange " +
                "and nobody will hurry you. The city is full of imperial palaces, museums and concert halls, " +
                "but also green parks and wine taverns at the edge of town.",
            imageUrl = photo("1516550893923-42d28e5677af"),
            bestTime = "Apr – Jun, Dec",
            language = "German",
            currency = "EUR",
            places = listOf(
                "Schönbrunn Palace & gardens",
                "Café Central — classic Viennese coffee house",
                "Naschmarkt — food market for lunch",
                "Belvedere — Klimt's 'The Kiss'",
                "Heuriger in Grinzing — local wine taverns"
            ),
            notes = "Standing tickets at the State Opera cost only a few euro. Christmas markets start in mid-November."
        ),
        Destination(
            id = "paris",
            city = "Paris",
            country = "France",
            category = "Culture",
            mood = "Romantic",
            shortText = "Boulangeries in the morning, the Seine in the evening.",
            description = "Paris is worth visiting even if you skip every famous sight. Walk along the Seine, " +
                "get lost in Le Marais, eat a croissant on a bench and watch people in the Jardin du " +
                "Luxembourg. Then, of course, go up to Montmartre for the view.",
            imageUrl = photo("1502602898657-3e91760cbb34"),
            bestTime = "Apr – Jun, Sep – Oct",
            language = "French",
            currency = "EUR",
            places = listOf(
                "Musée d'Orsay — impressionists in an old train station",
                "Le Marais — boutiques, falafel and small museums",
                "Montmartre & Sacré-Cœur",
                "Canal Saint-Martin — a local evening spot",
                "Eiffel Tower — view it from Trocadéro"
            ),
            notes = "Many museums are free for EU residents under 26 — bring your ID."
        ),
        Destination(
            id = "krakow",
            city = "Kraków",
            country = "Poland",
            category = "Weekend",
            mood = "Cosy & historic",
            shortText = "A royal old town, Kazimierz cafés and obwarzanki on every corner.",
            description = "Kraków's Main Square is one of the largest medieval squares in Europe, and the " +
                "old town around it survived the war almost untouched. Kazimierz, the former Jewish " +
                "district, is full of atmospheric cafés, galleries and the best zapiekanki in the city.",
            imageUrl = photo("1565008576549-57569a49371d"),
            bestTime = "May – Sep, December",
            language = "Polish",
            currency = "PLN",
            places = listOf(
                "Main Market Square & Cloth Hall",
                "Wawel Castle and the Dragon's Den",
                "Kazimierz — Plac Nowy and its zapiekanki",
                "Kopiec Kraka — sunset over the city",
                "Wieliczka Salt Mine — half a day trip"
            ),
            notes = "Listen for the hejnał played from St. Mary's tower every hour. Most of the old town is walkable."
        ),
        Destination(
            id = "copenhagen",
            city = "Copenhagen",
            country = "Denmark",
            category = "Nature",
            mood = "Calm & green",
            shortText = "Bikes, harbour swims and colourful Nyhavn.",
            description = "Copenhagen is clean, calm and very green. You can swim in the harbour in summer, " +
                "cycle everywhere safely and spend the evening in Nyhavn's colourful houses. Close to the " +
                "city there are beaches, forests and the cliffs of Møns Klint for a day trip.",
            imageUrl = photo("1513622470522-26c3c8a854bc"),
            bestTime = "May – Aug",
            language = "Danish",
            currency = "DKK",
            places = listOf(
                "Nyhavn — the postcard harbour",
                "Islands Brygge harbour bath",
                "Christianshavn & the Church of Our Saviour tower",
                "Dyrehavsbakken forest — deer park north of the city",
                "Reffen — street food on the waterfront"
            ),
            notes = "The city is expensive — supermarkets and bakeries save a lot. Rent a bike for the whole stay."
        )
    )

    fun destination(id: String): Destination? = destinations.find { it.id == id }

    fun fill(data: RoamData) {
        val today = LocalDate.now()
        data.userName = "Alex"
        data.userBio = "Slow travel, cheap flights and far too many photos of old doors."
        data.showCountdown = true
        data.showInspiration = true

        // ---- upcoming: Lisbon ----
        val lisbonStart = today.plusDays(18)
        val lisbon = Trip(
            id = data.newId(),
            name = "Winter light in Lisbon",
            city = "Lisbon",
            country = "Portugal",
            startDate = lisbonStart.toString(),
            endDate = lisbonStart.plusDays(4).toString(),
            budget = 1500.0,
            description = "Five days of trams, viewpoints and pastéis de nata. Escaping the grey Polish December.",
            imageUrl = photo("1585208798174-6cedd86e019a"),
            notes = "Check if the Gulbenkian museum is open on Monday.\nAsk the host about luggage storage."
        )
        data.saveTrip(lisbon)
        val lisbonActivities = listOf(
            Triple(1, "14:30", "Land at Humberto Delgado airport") to "Metro red line to the centre",
            Triple(1, "17:00", "Check-in at the apartment in Alfama") to "",
            Triple(1, "19:30", "Dinner at a small tasca") to "Try bacalhau à brás",
            Triple(2, "09:00", "Breakfast at a local café") to "Pastel de nata + galão",
            Triple(2, "11:00", "Visit the old town") to "Alfama & São Jorge Castle",
            Triple(2, "14:00", "Lunch at Time Out Market") to "",
            Triple(2, "17:00", "Sunset viewpoint") to "Miradouro da Senhora do Monte",
            Triple(3, "10:00", "Belém monastery and tower") to "Tram 15 from Praça da Figueira",
            Triple(3, "13:00", "Pastéis de Belém") to "The original bakery — expect a queue",
            Triple(3, "21:00", "Fado evening in Alfama") to "Tickets already bought",
            Triple(4, "08:30", "Day trip to Sintra") to "Train from Rossio station",
            Triple(5, "11:00", "LX Factory and souvenirs") to "",
            Triple(5, "18:00", "Flight home") to "Be at the airport at 16:00"
        )
        val lisbonPlaces = mapOf(
            "Land at Humberto Delgado airport" to "Lisbon Airport",
            "Check-in at the apartment in Alfama" to "Rua de São Miguel",
            "Dinner at a small tasca" to "Alfama",
            "Breakfast at a local café" to "Baixa",
            "Visit the old town" to "Alfama",
            "Lunch at Time Out Market" to "Cais do Sodré",
            "Sunset viewpoint" to "Graça",
            "Belém monastery and tower" to "Belém",
            "Pastéis de Belém" to "Rua de Belém 84",
            "Fado evening in Alfama" to "Alfama",
            "Day trip to Sintra" to "Sintra",
            "LX Factory and souvenirs" to "Alcântara",
            "Flight home" to "Lisbon Airport"
        )
        for ((info, note) in lisbonActivities) {
            val (day, time, title) = info
            data.saveActivity(
                TripActivity(data.newId(), lisbon.id, day, time, title, lisbonPlaces[title] ?: "", note)
            )
        }
        // mark a few things as already packed
        for (i in data.packing.indices) {
            val item = data.packing[i]
            if (item.tripId == lisbon.id && item.name in listOf("Passport", "ID card", "Wallet", "Headphones")) {
                data.packing[i] = item.copy(packed = true)
            }
        }
        data.addPackingItem(lisbon.id, "Rain jacket", "Clothes")
        data.addPackingItem(lisbon.id, "Power adapter", "Electronics")

        data.saveExpense(Expense(data.newId(), lisbon.id, 420.0, "Transport", "Flights KRK – LIS (return)", today.minusDays(20).toString()))
        data.saveExpense(Expense(data.newId(), lisbon.id, 610.0, "Accommodation", "Apartment in Alfama, 4 nights", today.minusDays(18).toString()))
        data.saveExpense(Expense(data.newId(), lisbon.id, 95.0, "Activities", "Fado show tickets", today.minusDays(3).toString()))

        // ---- upcoming: Copenhagen ----
        val cphStart = today.plusDays(96)
        val copenhagen = Trip(
            id = data.newId(),
            name = "Spring in Copenhagen",
            city = "Copenhagen",
            country = "Denmark",
            startDate = cphStart.toString(),
            endDate = cphStart.plusDays(3).toString(),
            budget = 2400.0,
            description = "Bikes, harbour and cinnamon buns. Maybe a day trip to Malmö.",
            imageUrl = photo("1513622470522-26c3c8a854bc")
        )
        data.saveTrip(copenhagen)

        // ---- past: Kraków ----
        val krkStart = today.minusDays(52)
        val krakow = Trip(
            id = data.newId(),
            name = "Autumn weekend in Kraków",
            city = "Kraków",
            country = "Poland",
            startDate = krkStart.toString(),
            endDate = krkStart.plusDays(3).toString(),
            budget = 900.0,
            description = "A slow weekend with friends — Kazimierz, Wawel and too much coffee.",
            imageUrl = photo("1565008576549-57569a49371d")
        )
        data.saveTrip(krakow)
        data.saveActivity(TripActivity(data.newId(), krakow.id, 1, "12:00", "Train to Kraków Główny", "Kraków Główny", ""))
        data.saveActivity(TripActivity(data.newId(), krakow.id, 2, "10:00", "Wawel Castle", "Wawel", "Dragon's Den too"))
        data.saveActivity(TripActivity(data.newId(), krakow.id, 2, "19:00", "Zapiekanka at Plac Nowy", "Kazimierz", ""))
        data.saveExpense(Expense(data.newId(), krakow.id, 180.0, "Transport", "Train tickets", krkStart.toString()))
        data.saveExpense(Expense(data.newId(), krakow.id, 340.0, "Accommodation", "Hostel in Kazimierz", krkStart.toString()))
        data.saveExpense(Expense(data.newId(), krakow.id, 210.0, "Food", "Restaurants and cafés", krkStart.plusDays(1).toString()))
        data.saveExpense(Expense(data.newId(), krakow.id, 65.0, "Activities", "Wawel tickets", krkStart.plusDays(1).toString()))

        // ---- past: Prague ----
        val prgStart = today.minusDays(140)
        val prague = Trip(
            id = data.newId(),
            name = "Prague by train",
            city = "Prague",
            country = "Czech Republic",
            startDate = prgStart.toString(),
            endDate = prgStart.plusDays(4).toString(),
            budget = 1400.0,
            description = "First trip of the summer. Night train there, bridges and beer gardens.",
            imageUrl = photo("1600623471616-8c1966c91ff6")
        )
        data.saveTrip(prague)
        data.saveActivity(TripActivity(data.newId(), prague.id, 1, "07:00", "Charles Bridge at sunrise", "Charles Bridge", "Worth waking up for"))
        data.saveActivity(TripActivity(data.newId(), prague.id, 2, "18:00", "Letná beer garden", "Letná Park", ""))
        data.saveExpense(Expense(data.newId(), prague.id, 290.0, "Transport", "Night train", prgStart.toString()))
        data.saveExpense(Expense(data.newId(), prague.id, 520.0, "Accommodation", "Guesthouse in Malá Strana", prgStart.toString()))
        data.saveExpense(Expense(data.newId(), prague.id, 330.0, "Food", "Food & drinks", prgStart.plusDays(2).toString()))
        data.saveExpense(Expense(data.newId(), prague.id, 120.0, "Shopping", "Bohemian glass for mum", prgStart.plusDays(3).toString()))

        // packing for past trips counts as done
        for (i in data.packing.indices) {
            val item = data.packing[i]
            if (item.tripId == krakow.id || item.tripId == prague.id) data.packing[i] = item.copy(packed = true)
        }

        // ---- journal ----
        data.saveEntry(
            JournalEntry(
                data.newId(), prague.id, "The bridge before everyone woke up",
                "Alarm at 5:40, which felt like a terrible idea until we got to the bridge. Fog over the river, " +
                    "one photographer, two swans and us. By 8 o'clock it was full of tour groups.",
                prgStart.toString(), photo("1519677100203-a0e668c92439")
            )
        )
        data.saveEntry(
            JournalEntry(
                data.newId(), prague.id, "Things I want to remember",
                "The waiter at the pub who wrote our beers on a paper slip. The tram 22 ride up to the castle. " +
                    "Trdelník is for tourists, but I ate two anyway.",
                prgStart.plusDays(3).toString(), ""
            )
        )
        data.saveEntry(
            JournalEntry(
                data.newId(), krakow.id, "Rainy Sunday in Kazimierz",
                "It rained all day so we moved from café to café. Found a tiny bookshop with old maps of Galicia. " +
                    "Evening at Plac Nowy — the zapiekanka was huge.",
                krkStart.plusDays(2).toString(), photo("1565008576549-57569a49371d")
            )
        )
        data.saveEntry(
            JournalEntry(
                data.newId(), lisbon.id, "Lisbon, almost there",
                "Tickets booked, apartment booked. Made a list of viewpoints and a list of bakeries. " +
                    "The bakery list is longer.",
                today.minusDays(3).toString(), ""
            )
        )

        data.favorites.addAll(listOf("lisbon", "copenhagen", "rome", "vienna"))
    }
}
