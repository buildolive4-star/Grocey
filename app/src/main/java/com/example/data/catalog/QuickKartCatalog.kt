package com.example.data.catalog

import com.example.data.model.GroceryProduct
import com.example.data.model.HomeService
import com.example.data.model.ProductCategory
import com.example.data.model.ProductVariant
import com.example.data.model.PromoCoupon
import com.example.data.model.ServicePackage
import com.example.ui.components.ProductArtKey

object QuickKartCatalog {

    val products: List<GroceryProduct> = listOf(
        // Vegetables (including exact hero items from screenshots!)
        GroceryProduct(
            id = "veg_onion",
            name = "Red Onion (Pyaz)",
            subtitle = "Nashik farm fresh · Crisp & pungent",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.ONION,
            variants = listOf(
                ProductVariant("500 g", mrp = 33, price = 28),
                ProductVariant("1 kg", mrp = 64, price = 52),
                ProductVariant("2 kg", mrp = 125, price = 99)
            ),
            rating = 4.7f,
            ratingCount = 640,
            isPopular = true,
            isFlashDeal = true,
            isOrganic = true,
            originNote = "Direct from Nashik Mandis · Hand-sorted",
            shelfLife = "Stays fresh 10–14 days in cool dry storage"
        ),
        GroceryProduct(
            id = "veg_curry_leaves",
            name = "Fresh Curry Leaves",
            subtitle = "Aromatic organic kadi patta bunch",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.CURRY_LEAVES,
            variants = listOf(
                ProductVariant("100 g", mrp = 28, price = 22),
                ProductVariant("200 g", mrp = 52, price = 39)
            ),
            rating = 4.8f,
            ratingCount = 318,
            isPopular = true,
            isOrganic = true,
            originNote = "Harvested at dawn from local organic farms",
            shelfLife = "3–5 days refrigerated"
        ),
        GroceryProduct(
            id = "veg_tomato",
            name = "Deshi Red Tomatoes",
            subtitle = "Juicy vine-ripened tangy tomatoes",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.TOMATO,
            variants = listOf(
                ProductVariant("500 g", mrp = 36, price = 26),
                ProductVariant("1 kg", mrp = 70, price = 49)
            ),
            rating = 4.6f,
            ratingCount = 520,
            isPopular = true,
            isFlashDeal = true,
            isOrganic = true,
            originNote = "Pesticide-screened farm harvest",
            shelfLife = "4–6 days refrigerated"
        ),
        GroceryProduct(
            id = "veg_potato",
            name = "New Crop Potatoes",
            subtitle = "Thin-skin Agra potatoes for daily cooking",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.POTATO,
            variants = listOf(
                ProductVariant("1 kg", mrp = 42, price = 34),
                ProductVariant("2 kg", mrp = 82, price = 64)
            ),
            rating = 4.5f,
            ratingCount = 412,
            isPopular = true
        ),
        GroceryProduct(
            id = "veg_broccoli",
            name = "Organic Green Broccoli",
            subtitle = "Hydro-cooled dense emerald florets",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.BROCCOLI,
            variants = listOf(
                ProductVariant("1 pc (350 g)", mrp = 95, price = 69),
                ProductVariant("2 pcs (700 g)", mrp = 185, price = 129)
            ),
            rating = 4.8f,
            ratingCount = 215,
            isFlashDeal = true,
            isOrganic = true
        ),
        GroceryProduct(
            id = "veg_chili",
            name = "Spicy Green Chilies",
            subtitle = "Crisp farm-picked G4 hari mirch",
            category = ProductCategory.VEGETABLES,
            artKey = ProductArtKey.GREEN_CHILI,
            variants = listOf(
                ProductVariant("100 g", mrp = 20, price = 15),
                ProductVariant("250 g", mrp = 45, price = 34)
            ),
            rating = 4.6f,
            ratingCount = 190,
            isOrganic = true
        ),

        // Fruits
        GroceryProduct(
            id = "fruit_apple",
            name = "Royal Shimla Apples",
            subtitle = "Sweet crunchy Himachal orchard apples",
            category = ProductCategory.FRUITS,
            artKey = ProductArtKey.APPLE,
            variants = listOf(
                ProductVariant("500 g (3-4 pcs)", mrp = 135, price = 99),
                ProductVariant("1 kg (6-7 pcs)", mrp = 260, price = 189)
            ),
            rating = 4.9f,
            ratingCount = 490,
            isPopular = true,
            isFlashDeal = true,
            isOrganic = true,
            originNote = "Cold-chain delivered from Shimla orchards",
            shelfLife = "7–10 days refrigerated"
        ),
        GroceryProduct(
            id = "fruit_mango",
            name = "Ratnagiri Alphonso Mango",
            subtitle = "Carbide-free naturally ripened mangoes",
            category = ProductCategory.FRUITS,
            artKey = ProductArtKey.MANGO,
            variants = listOf(
                ProductVariant("2 pcs (500 g)", mrp = 240, price = 189),
                ProductVariant("6 pcs Box", mrp = 699, price = 549)
            ),
            rating = 4.9f,
            ratingCount = 345,
            isPopular = true,
            isOrganic = true
        ),
        GroceryProduct(
            id = "fruit_banana",
            name = "Yelakki Fresh Bananas",
            subtitle = "Naturally sweet petite energy bananas",
            category = ProductCategory.FRUITS,
            artKey = ProductArtKey.BANANA,
            variants = listOf(
                ProductVariant("500 g", mrp = 55, price = 42),
                ProductVariant("1 kg", mrp = 105, price = 79)
            ),
            rating = 4.7f,
            ratingCount = 280,
            isOrganic = true
        ),
        GroceryProduct(
            id = "fruit_pomegranate",
            name = "Ruby Bhagwa Pomegranate",
            subtitle = "Deep red soft-seed antioxidant pearls",
            category = ProductCategory.FRUITS,
            artKey = ProductArtKey.POMEGRANATE,
            variants = listOf(
                ProductVariant("500 g (2 pcs)", mrp = 145, price = 112),
                ProductVariant("1 kg (4 pcs)", mrp = 280, price = 215)
            ),
            rating = 4.8f,
            ratingCount = 228,
            isOrganic = true
        ),

        // Dairy & Eggs
        GroceryProduct(
            id = "dairy_dahi",
            name = "Ananda Fresh Dahi",
            subtitle = "Thick creamy homestyle probiotic curd",
            category = ProductCategory.DAIRY,
            artKey = ProductArtKey.DAHI,
            variants = listOf(
                ProductVariant("400 g Pouch", mrp = 40, price = 35),
                ProductVariant("1 kg Tub", mrp = 95, price = 84)
            ),
            rating = 4.8f,
            ratingCount = 710,
            isPopular = true,
            isFlashDeal = true,
            originNote = "Chilled 4°C cold-chain dispatch",
            shelfLife = "5 days refrigerated"
        ),
        GroceryProduct(
            id = "dairy_milk",
            name = "Aahana A2 Farm Milk",
            subtitle = "Pure unadulterated full cream cow milk",
            category = ProductCategory.DAIRY,
            artKey = ProductArtKey.MILK,
            variants = listOf(
                ProductVariant("500 ml", mrp = 38, price = 34),
                ProductVariant("1 Litre", mrp = 74, price = 66)
            ),
            rating = 4.9f,
            ratingCount = 580,
            isPopular = true,
            isOrganic = true
        ),
        GroceryProduct(
            id = "dairy_paneer",
            name = "Malai Soft Paneer",
            subtitle = "Melt-in-mouth fresh cottage cheese blocks",
            category = ProductCategory.DAIRY,
            artKey = ProductArtKey.PANEER,
            variants = listOf(
                ProductVariant("200 g", mrp = 95, price = 78),
                ProductVariant("500 g", mrp = 225, price = 185)
            ),
            rating = 4.7f,
            ratingCount = 430,
            isPopular = true
        ),
        GroceryProduct(
            id = "dairy_eggs",
            name = "Free-Range Farm Eggs",
            subtitle = "Protein-rich golden yolk brown eggs",
            category = ProductCategory.DAIRY,
            artKey = ProductArtKey.EGGS,
            variants = listOf(
                ProductVariant("6 pcs Pack", mrp = 68, price = 56),
                ProductVariant("12 pcs Tray", mrp = 132, price = 109)
            ),
            rating = 4.6f,
            ratingCount = 310
        ),

        // Grocery Staples
        GroceryProduct(
            id = "groc_basmati",
            name = "Royal Aged Basmati Rice",
            subtitle = "Extra-long aromatic biryani grain · 2-yr aged",
            category = ProductCategory.GROCERY,
            artKey = ProductArtKey.BASMATI_RICE,
            variants = listOf(
                ProductVariant("1 kg", mrp = 165, price = 134),
                ProductVariant("5 kg Bag", mrp = 790, price = 629)
            ),
            rating = 4.8f,
            ratingCount = 485,
            isPopular = true,
            isFlashDeal = true
        ),
        GroceryProduct(
            id = "groc_toor_dal",
            name = "Unpolished Toor Dal",
            subtitle = "Zero artificial polish · Farm-cleaned arhar",
            category = ProductCategory.GROCERY,
            artKey = ProductArtKey.TOOR_DAL,
            variants = listOf(
                ProductVariant("500 g", mrp = 105, price = 86),
                ProductVariant("1 kg", mrp = 205, price = 168)
            ),
            rating = 4.7f,
            ratingCount = 360,
            isOrganic = true
        ),
        GroceryProduct(
            id = "groc_atta",
            name = "MP Sharbati Chakki Atta",
            subtitle = "100% whole wheat for soft fluffy rotis",
            category = ProductCategory.GROCERY,
            artKey = ProductArtKey.ATTA,
            variants = listOf(
                ProductVariant("5 kg", mrp = 285, price = 239),
                ProductVariant("10 kg", mrp = 550, price = 459)
            ),
            rating = 4.8f,
            ratingCount = 615,
            isPopular = true
        ),
        GroceryProduct(
            id = "groc_mustard_oil",
            name = "Kachi Ghani Mustard Oil",
            subtitle = "Cold-pressed pure aromatic sarson tel",
            category = ProductCategory.GROCERY,
            artKey = ProductArtKey.MUSTARD_OIL,
            variants = listOf(
                ProductVariant("1 Litre", mrp = 195, price = 158),
                ProductVariant("2 Litre", mrp = 380, price = 309)
            ),
            rating = 4.7f,
            ratingCount = 295,
            isOrganic = true
        ),

        // Food Zone (Special Food Partner: Biryani, Pizza Zone, Street Food!)
        GroceryProduct(
            id = "food_biryani",
            name = "Hyderabadi Chicken Biryani",
            subtitle = "Slow dum-cooked · Served hot with burani raita",
            category = ProductCategory.FOOD_ZONE,
            artKey = ProductArtKey.BIRYANI,
            variants = listOf(
                ProductVariant("Regular Handi", mrp = 249, price = 199),
                ProductVariant("Jumbo Family Pack", mrp = 449, price = 359)
            ),
            rating = 4.9f,
            ratingCount = 820,
            isPopular = true,
            isFlashDeal = true,
            originNote = "Special Food Partner · Freshly prepared hot",
            shelfLife = "Delivered piping hot in thermal sealed box"
        ),
        GroceryProduct(
            id = "food_pizza",
            name = "Farmhouse Cheese Pizza",
            subtitle = "Wood-fired crust · Mozzarella, peppers & basil",
            category = ProductCategory.FOOD_ZONE,
            artKey = ProductArtKey.PIZZA,
            variants = listOf(
                ProductVariant("Regular 8\"", mrp = 229, price = 179),
                ProductVariant("Medium 10\"", mrp = 349, price = 279)
            ),
            rating = 4.8f,
            ratingCount = 540,
            isPopular = true
        ),
        GroceryProduct(
            id = "food_chaat",
            name = "Old Delhi Street Chaat",
            subtitle = "Crispy papdi, spiced chickpeas, curd & chutneys",
            category = ProductCategory.FOOD_ZONE,
            artKey = ProductArtKey.CHAAT,
            variants = listOf(
                ProductVariant("Single Platter", mrp = 119, price = 89),
                ProductVariant("Party Combo (2x)", mrp = 229, price = 169)
            ),
            rating = 4.7f,
            ratingCount = 390
        ),

        // Bakery & Cakes
        GroceryProduct(
            id = "bakery_cake",
            name = "Belgian Truffle Cake",
            subtitle = "Eggless rich dark chocolate ganache & berries",
            category = ProductCategory.BAKERY,
            artKey = ProductArtKey.CAKE,
            variants = listOf(
                ProductVariant("500 g Cake", mrp = 549, price = 449),
                ProductVariant("1 kg Celebration", mrp = 999, price = 829)
            ),
            rating = 4.9f,
            ratingCount = 275,
            isPopular = true,
            originNote = "Baked fresh daily · Complimentary message card"
        ),

        // Beverages
        GroceryProduct(
            id = "bev_coffee",
            name = "Artisan Hazelnut Cold Coffee",
            subtitle = "Double-shot Arabica blended chilled",
            category = ProductCategory.BEVERAGES,
            artKey = ProductArtKey.COLD_COFFEE,
            variants = listOf(
                ProductVariant("250 ml Bottle", mrp = 85, price = 65),
                ProductVariant("Pack of 3", mrp = 240, price = 179)
            ),
            rating = 4.7f,
            ratingCount = 240
        ),
        GroceryProduct(
            id = "bev_coconut",
            name = "Tender Green Coconut",
            subtitle = "Naturally sweet hydrating nariyal pani",
            category = ProductCategory.BEVERAGES,
            artKey = ProductArtKey.COCONUT_WATER,
            variants = listOf(
                ProductVariant("1 pc", mrp = 65, price = 49),
                ProductVariant("3 pcs Bundle", mrp = 185, price = 135)
            ),
            rating = 4.8f,
            ratingCount = 312,
            isOrganic = true
        ),

        // Medicines & Wellness
        GroceryProduct(
            id = "med_wellness",
            name = "Home First-Aid Care Kit",
            subtitle = "Antiseptic wipes, bandages, gauze & thermometer",
            category = ProductCategory.MEDICINES,
            artKey = ProductArtKey.WELLNESS_KIT,
            variants = listOf(
                ProductVariant("Essential 18-pc", mrp = 299, price = 229),
                ProductVariant("Family 32-pc", mrp = 499, price = 389)
            ),
            rating = 4.8f,
            ratingCount = 185,
            originNote = "Pharmacy-verified sealed medical pack"
        ),
        GroceryProduct(
            id = "med_balm",
            name = "Ayurvedic Rapid Relief Balm",
            subtitle = "Eucalyptus & menthol headache & muscle relief",
            category = ProductCategory.MEDICINES,
            artKey = ProductArtKey.PAIN_BALM,
            variants = listOf(
                ProductVariant("25 ml Jar", mrp = 95, price = 78),
                ProductVariant("50 ml Family Jar", mrp = 175, price = 142)
            ),
            rating = 4.7f,
            ratingCount = 264,
            isOrganic = true
        )
    )

    val homeServices: List<HomeService> = listOf(
        HomeService(
            id = "svc_barber",
            title = "Online Barber",
            subtitle = "Haircut & Grooming at Home",
            badge = "45 min arrival",
            rating = 4.9f,
            startingPrice = 199,
            description = "Sanitized single-use capes, sterilized clippers, and top-rated stylists right at your doorstep.",
            packages = listOf(
                ServicePackage("barber_cut", "Classic Haircut + Styling", "35 mins", 199, 299),
                ServicePackage("barber_combo", "Haircut + Beard Trim & Head Massage", "55 mins", 349, 499),
                ServicePackage("barber_kids", "Kids Gentle Haircut", "25 mins", 149, 220)
            )
        ),
        HomeService(
            id = "svc_beautician",
            title = "Online Beautician",
            subtitle = "Beauty & Salon at Home",
            badge = "Verified Pro",
            rating = 4.8f,
            startingPrice = 449,
            description = "Premium salon-grade skincare, facial glow rituals, threading, waxing, and party makeup at home.",
            packages = listOf(
                ServicePackage("beauty_glow", "Fruit Glow Cleanup + Threading", "45 mins", 449, 649),
                ServicePackage("beauty_luxe", "O3+ Radiant Facial & De-Tan", "75 mins", 899, 1299),
                ServicePackage("beauty_mani", "Spa Manicure & Pedicure", "60 mins", 599, 849)
            )
        ),
        HomeService(
            id = "svc_mobile",
            title = "Mobile Repair",
            subtitle = "Screen & Battery Doorstep Fix",
            badge = "90-day Warranty",
            rating = 4.8f,
            startingPrice = 349,
            description = "Certified technician repairs cracked screens, charging ports, and weak batteries in front of you.",
            packages = listOf(
                ServicePackage("mob_diag", "Doorstep Diagnosis & Cleaning", "30 mins", 149, 249),
                ServicePackage("mob_bat", "Genuine Battery Replacement", "40 mins", 799, 1099),
                ServicePackage("mob_screen", "OEM Display Glass Replacement", "60 mins", 1499, 2199)
            )
        ),
        HomeService(
            id = "svc_appliance",
            title = "Appliance Repair",
            subtitle = "Fridge & Washing Machine",
            badge = "Same-Day Fix",
            rating = 4.7f,
            startingPrice = 249,
            description = "Expert multi-brand diagnosis and repair for refrigerators, front/top-load washers, and microwaves.",
            packages = listOf(
                ServicePackage("app_fridge", "Refrigerator Inspection & Cooling Check", "45 mins", 249, 399),
                ServicePackage("app_washer", "Washing Machine Service & Drum Clean", "60 mins", 399, 599),
                ServicePackage("app_gas", "Fridge Gas Refill + Full Tune-Up", "75 mins", 1199, 1599)
            )
        )
    )

    val coupons: List<PromoCoupon> = listOf(
        PromoCoupon(
            code = "FIRST50",
            title = "Grand Opening · Flat ₹50 OFF",
            description = "Valid on orders of ₹499 or more",
            minOrder = 499,
            flatDiscount = 50
        ),
        PromoCoupon(
            code = "FRESH20",
            title = "20% OFF Fresh Harvest",
            description = "Save up to ₹80 on orders above ₹199",
            minOrder = 199,
            percentDiscount = 20,
            maxDiscount = 80
        ),
        PromoCoupon(
            code = "FREEDEL",
            title = "Zero Delivery Fee",
            description = "Unlock ₹0 delivery on any order above ₹99",
            minOrder = 99,
            freeDeliveryOnly = true
        )
    )

    fun findProduct(productId: String): GroceryProduct? = products.firstOrNull { it.id == productId }
}
