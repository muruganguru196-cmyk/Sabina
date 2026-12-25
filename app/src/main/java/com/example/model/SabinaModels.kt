package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class ProductVisualStyle {
    SAREE_DRAPE,
    KURTI_SET,
    BRIDAL_JEWELLERY,
    FESTIVE_HERO,
    MOTIF_CARD
}

data class CategoryInfo(
    val id: String,
    val name: String,
    val subtitle: String,
    val startingPrice: Int,
    val itemCount: Int,
    val accentColor: Color,
    val surfaceTint: Color,
    @DrawableRes val imageRes: Int? = null,
    val isDarkCard: Boolean = false
)

data class Product(
    val id: String,
    val title: String,
    val categoryId: String,
    val categoryName: String,
    val price: Int,
    val mrp: Int,
    val rating: Float,
    val reviewCount: Int,
    val supplierName: String,
    val supplierCity: String,
    val isTrusted: Boolean = true,
    val freeDelivery: Boolean = true,
    val codAvailable: Boolean = true,
    val sizes: List<String>,
    val suggestedMargin: Int,
    val fabricOrMaterial: String,
    val patternOrFinish: String,
    val dispatchTime: String,
    val description: String,
    @DrawableRes val imageRes: Int,
    val tintHex: Long? = null,
    val tag: String? = null,
    val visualStyle: ProductVisualStyle = ProductVisualStyle.SAREE_DRAPE
) {
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) (((mrp - price) * 100f) / mrp).toInt() else 0
}

data class Coupon(
    val code: String,
    val title: String,
    val description: String,
    val minOrderAmount: Int,
    val flatDiscount: Int = 0,
    val percentDiscount: Int = 0,
    val maxDiscount: Int = Int.MAX_VALUE,
    val badge: String
) {
    fun computeDiscount(subtotal: Int): Int {
        if (subtotal < minOrderAmount) return 0
        return if (flatDiscount > 0) {
            flatDiscount.coerceAtMost(subtotal)
        } else {
            ((subtotal * percentDiscount) / 100).coerceAtMost(maxDiscount).coerceAtMost(subtotal)
        }
    }
}

data class CartItemDetail(
    val productId: String,
    val product: Product,
    val selectedSize: String,
    val quantity: Int,
    val resellerMarginPerUnit: Int
) {
    val lineCost: Int get() = product.price * quantity
    val lineMrp: Int get() = product.mrp * quantity
    val lineMargin: Int get() = resellerMarginPerUnit * quantity
    val lineCustomerPrice: Int get() = lineCost + lineMargin
}

data class CheckoutFormState(
    val fullName: String = "",
    val phone: String = "",
    val addressLine: String = "",
    val city: String = "",
    val state: String = "Maharashtra",
    val pincode: String = "",
    val paymentMethod: String = "UPI",
    val isResellerOrder: Boolean = false
)

enum class OrderMilestone(val stepIndex: Int, val label: String, val subtitle: String) {
    PLACED(0, "Order Placed", "Order confirmed & sent to Sabina supplier"),
    PACKED(1, "Quality Checked & Packed", "Fabric & finish verified at dispatch studio"),
    SHIPPED(2, "Shipped from Hub", "In transit via Sabina Express Logistics"),
    OUT_FOR_DELIVERY(3, "Out for Delivery", "Delivery partner is in your locality"),
    DELIVERED(4, "Delivered", "Handed over safely — 7-day easy returns")
}

data class ResellerQuote(
    val id: Long = 0,
    val title: String,
    val wholesalePrice: Int,
    val marginAmount: Int,
    val quantity: Int,
    val shippingFee: Int,
    val codFee: Int,
    val gstPercent: Int,
    val couponDiscount: Int,
    val customerUnitTotal: Int,
    val netProfitTotal: Int,
    val createdAt: Long = System.currentTimeMillis()
)

fun formatInr(amount: Int): String {
    val isNegative = amount < 0
    val absStr = kotlin.math.abs(amount).toString()
    val formatted = if (absStr.length <= 3) {
        absStr
    } else {
        val lastThree = absStr.takeLast(3)
        val remaining = absStr.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        "$grouped,$lastThree"
    }
    return if (isNegative) "-₹$formatted" else "₹$formatted"
}

val IndianStates = listOf(
    "Maharashtra", "Karnataka", "Tamil Nadu", "Delhi NCR", "Gujarat",
    "Telangana", "West Bengal", "Uttar Pradesh", "Rajasthan", "Kerala",
    "Punjab", "Madhya Pradesh", "Haryana", "Bihar", "Odisha"
)

val PaymentMethods = listOf(
    "UPI" to "GPay, PhonePe, Paytm or BHIM",
    "Cash on Delivery" to "Pay cash or scan QR at doorstep",
    "Card" to "Credit / Debit Card (Visa, RuPay, Mastercard)",
    "Net Banking" to "All major Indian banks supported"
)

object SabinaCatalog {
    val categories = listOf(
        CategoryInfo(
            id = "sarees",
            name = "Sarees",
            subtitle = "Kanjivaram, Banarasi & Organza",
            startingPrice = 449,
            itemCount = 4,
            accentColor = Color(0xFF7B6082),
            surfaceTint = Color(0xFFF1EBF3),
            imageRes = R.drawable.img_prod_saree_1798189007329
        ),
        CategoryInfo(
            id = "kurtis",
            name = "Kurtis & Sets",
            subtitle = "Anarkali, Straight & Festive",
            startingPrice = 349,
            itemCount = 4,
            accentColor = Color(0xFF5D4463),
            surfaceTint = Color(0xFFEDE5F0),
            imageRes = R.drawable.img_prod_kurti_1798189008081
        ),
        CategoryInfo(
            id = "jewellery",
            name = "Jewellery",
            subtitle = "Kundan, Pearl & Temple Sets",
            startingPrice = 249,
            itemCount = 3,
            accentColor = Color(0xFFC8A24D),
            surfaceTint = Color(0xFF232126),
            imageRes = R.drawable.img_prod_jewellery_1798189008047,
            isDarkCard = true
        ),
        CategoryInfo(
            id = "lehengas",
            name = "Lehengas",
            subtitle = "Bridal & Sangeet Edit",
            startingPrice = 1199,
            itemCount = 2,
            accentColor = Color(0xFF916E99),
            surfaceTint = Color(0xFFF6F0F7),
            imageRes = R.drawable.img_hero_festive_1798189007354
        ),
        CategoryInfo(
            id = "handbags",
            name = "Clutches & Potlis",
            subtitle = "Zari, Velvet & Party Bags",
            startingPrice = 299,
            itemCount = 1,
            accentColor = Color(0xFF9C7A2F),
            surfaceTint = Color(0xFFF8F1DF),
            imageRes = R.drawable.img_hero_festive_1798189007354
        ),
        CategoryInfo(
            id = "footwear",
            name = "Juttis & Heels",
            subtitle = "Embroidered Festive Flats",
            startingPrice = 399,
            itemCount = 1,
            accentColor = Color(0xFF4F4A56),
            surfaceTint = Color(0xFFF2F0F4),
            imageRes = R.drawable.img_prod_saree_1798189007329
        ),
        CategoryInfo(
            id = "mens",
            name = "Men's Ethnic",
            subtitle = "Silk Kurtas & Nehru Jackets",
            startingPrice = 599,
            itemCount = 1,
            accentColor = Color(0xFF2F2C33),
            surfaceTint = Color(0xFFECEAEF),
            imageRes = R.drawable.img_prod_kurti_1798189008081
        ),
        CategoryInfo(
            id = "home",
            name = "Home & Brass",
            subtitle = "Diyas, Runners & Decor",
            startingPrice = 279,
            itemCount = 1,
            accentColor = Color(0xFFC8A24D),
            surfaceTint = Color(0xFFF8F2E4),
            imageRes = R.drawable.img_prod_jewellery_1798189008047
        )
    )

    val products = listOf(
        Product(
            id = "sb-101",
            title = "Mauve Kanjivaram Silk Saree with Zari Border",
            categoryId = "sarees",
            categoryName = "Sarees",
            price = 1299,
            mrp = 2499,
            rating = 4.7f,
            reviewCount = 1842,
            supplierName = "Kanchipuram Weave House",
            supplierCity = "Surat",
            sizes = listOf("Free Size"),
            suggestedMargin = 350,
            fabricOrMaterial = "Art Kanjivaram Silk Blend",
            patternOrFinish = "Woven Antique Gold Zari Pallu",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Signature dusty purple drape woven with antique gold peacock zari motifs and a matching unstitched blouse piece (0.8 m). Lightweight fall suited for weddings and festive evenings.",
            imageRes = R.drawable.img_prod_saree_1798189007329,
            tag = "Bestseller",
            visualStyle = ProductVisualStyle.SAREE_DRAPE
        ),
        Product(
            id = "sb-102",
            title = "Plum Embroidered Anarkali Kurti & Dupatta Set",
            categoryId = "kurtis",
            categoryName = "Kurtis & Sets",
            price = 899,
            mrp = 1799,
            rating = 4.6f,
            reviewCount = 1215,
            supplierName = "Jaipur Looms Studio",
            supplierCity = "Jaipur",
            sizes = listOf("XS", "S", "M", "L", "XL", "XXL"),
            suggestedMargin = 280,
            fabricOrMaterial = "Chanderi Silk Cotton with Lining",
            patternOrFinish = "Gold Zardozi & Thread Embroidery",
            dispatchTime = "Dispatches in 24 hrs",
            description = "3-piece flared Anarkali set crafted in rich dusty mauve with intricate yoke embroidery, straight trousers, and a scalloped sheer organza dupatta.",
            imageRes = R.drawable.img_prod_kurti_1798189008081,
            tag = "Trending",
            visualStyle = ProductVisualStyle.KURTI_SET
        ),
        Product(
            id = "sb-103",
            title = "Royal Antique Gold Kundan Choker & Jhumka Set",
            categoryId = "jewellery",
            categoryName = "Jewellery",
            price = 549,
            mrp = 1499,
            rating = 4.8f,
            reviewCount = 2490,
            supplierName = "Zaveri Craft Guild",
            supplierCity = "Jaipur",
            sizes = listOf("Adjustable Dori"),
            suggestedMargin = 220,
            fabricOrMaterial = "24K Matte Gold-Plated Alloy & Pearls",
            patternOrFinish = "Hand-set Kundan Stones",
            dispatchTime = "Same-day dispatch",
            description = "Bridal heirloom choker finished with freshwater-style pearl drops and matching bell jhumkas. Skin-friendly anti-tarnish polish with adjustable silk dori.",
            imageRes = R.drawable.img_prod_jewellery_1798189008047,
            tag = "Top Margin",
            visualStyle = ProductVisualStyle.BRIDAL_JEWELLERY
        ),
        Product(
            id = "sb-104",
            title = "Banarasi Brocade Tissue Saree — Velvet Plum",
            categoryId = "sarees",
            categoryName = "Sarees",
            price = 1599,
            mrp = 3299,
            rating = 4.8f,
            reviewCount = 918,
            supplierName = "Varanasi Heritage Mills",
            supplierCity = "Varanasi",
            sizes = listOf("Free Size"),
            suggestedMargin = 450,
            fabricOrMaterial = "Pure Banarasi Soft Silk Blend",
            patternOrFinish = "All-Over Floral Gold Brocade",
            dispatchTime = "Dispatches in 2 days",
            description = "Opulent handloom-inspired Banarasi weave uniting charcoal-plum undertones with luminous antique gold floral brocade.",
            imageRes = R.drawable.img_hero_festive_1798189007354,
            tag = "Festive Edit",
            visualStyle = ProductVisualStyle.FESTIVE_HERO
        ),
        Product(
            id = "sb-105",
            title = "Dusty Lavender Organza Foil Saree",
            categoryId = "sarees",
            categoryName = "Sarees",
            price = 649,
            mrp = 1399,
            rating = 4.4f,
            reviewCount = 732,
            supplierName = "Sabina Value Looms",
            supplierCity = "Surat",
            sizes = listOf("Free Size"),
            suggestedMargin = 190,
            fabricOrMaterial = "Soft Sheer Organza",
            patternOrFinish = "Delicate Gold Temple Border",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Breezy organza saree designed for daytime pujas and sangeet lunches. Includes contrast charcoal satin blouse fabric.",
            imageRes = R.drawable.img_prod_saree_1798189007329,
            tintHex = 0x227B6082,
            visualStyle = ProductVisualStyle.SAREE_DRAPE
        ),
        Product(
            id = "sb-106",
            title = "Charcoal & Gold Zari Straight Kurti",
            categoryId = "kurtis",
            categoryName = "Kurtis & Sets",
            price = 429,
            mrp = 899,
            rating = 4.3f,
            reviewCount = 1580,
            supplierName = "Aarav Cotton Exports",
            supplierCity = "Ahmedabad",
            sizes = listOf("XS", "S", "M", "L", "XL"),
            suggestedMargin = 140,
            fabricOrMaterial = "Breathable Rayon Slub",
            patternOrFinish = "Minimalist Gold Placket",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Under ₹499 everyday boutique staple with fine gold piping along the neckline and cuffs. Easy machine wash and colorfast finish.",
            imageRes = R.drawable.img_prod_kurti_1798189008081,
            tintHex = 0x26232126,
            tag = "Under ₹499",
            visualStyle = ProductVisualStyle.KURTI_SET
        ),
        Product(
            id = "sb-107",
            title = "Pearl Drop Kundan Jhumka Earrings",
            categoryId = "jewellery",
            categoryName = "Jewellery",
            price = 249,
            mrp = 599,
            rating = 4.5f,
            reviewCount = 3110,
            supplierName = "Zaveri Craft Guild",
            supplierCity = "Jaipur",
            sizes = listOf("Standard Pair"),
            suggestedMargin = 110,
            fabricOrMaterial = "Antique Gold Finish Brass",
            patternOrFinish = "Dome Jhumki with Pearl Fringe",
            dispatchTime = "Same-day dispatch",
            description = "Featherlight statement jhumkas crafted to pair effortlessly with silk sarees, festive kurtas, and Indo-western gowns.",
            imageRes = R.drawable.img_prod_jewellery_1798189008047,
            tintHex = 0x1A5D4463,
            tag = "Under ₹499",
            visualStyle = ProductVisualStyle.BRIDAL_JEWELLERY
        ),
        Product(
            id = "sb-108",
            title = "Festive Mauve A-Line Festive Kurta Set",
            categoryId = "kurtis",
            categoryName = "Kurtis & Sets",
            price = 1149,
            mrp = 2199,
            rating = 4.7f,
            reviewCount = 654,
            supplierName = "Meenakari House",
            supplierCity = "Lucknow",
            sizes = listOf("S", "M", "L", "XL", "XXL"),
            suggestedMargin = 320,
            fabricOrMaterial = "Pure Viscose Silk Blend",
            patternOrFinish = "Hand-guided Gota Patti",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Graceful longline kurta paired with pleated palazzo pants and an airy gold-dotted dupatta.",
            imageRes = R.drawable.img_prod_kurti_1798189008081,
            tintHex = 0x18C8A24D,
            visualStyle = ProductVisualStyle.KURTI_SET
        ),
        Product(
            id = "sb-109",
            title = "Royal Velvet Bridal Lehenga Choli",
            categoryId = "lehengas",
            categoryName = "Lehengas",
            price = 2399,
            mrp = 4999,
            rating = 4.8f,
            reviewCount = 428,
            supplierName = "Udaipur Couture Works",
            supplierCity = "Surat",
            sizes = listOf("Semi-Stitched (Up to 44\")"),
            suggestedMargin = 650,
            fabricOrMaterial = "Micro Velvet & Organza Dupatta",
            patternOrFinish = "Heavy Sequins & Antique Zari",
            dispatchTime = "Dispatches in 2 days",
            description = "Full 3.5-meter flare lehenga with matching blouse and scalloped gold-embroidered dupatta. Ideal for high-margin festive reselling.",
            imageRes = R.drawable.img_hero_festive_1798189007354,
            tintHex = 0x205D4463,
            tag = "Top Margin",
            visualStyle = ProductVisualStyle.FESTIVE_HERO
        ),
        Product(
            id = "sb-110",
            title = "Dusty Rose Daily Georgette Saree",
            categoryId = "sarees",
            categoryName = "Sarees",
            price = 479,
            mrp = 999,
            rating = 4.3f,
            reviewCount = 1980,
            supplierName = "Sabina Value Looms",
            supplierCity = "Surat",
            sizes = listOf("Free Size"),
            suggestedMargin = 150,
            fabricOrMaterial = "Lightweight Moss Georgette",
            patternOrFinish = "Woven Satin Gold Edge",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Wrinkle-resistant everyday drape in muted plum rose with subtle sheen and easy-pleat comfort.",
            imageRes = R.drawable.img_prod_saree_1798189007329,
            tintHex = 0x18C8A24D,
            tag = "Under ₹499",
            visualStyle = ProductVisualStyle.SAREE_DRAPE
        ),
        Product(
            id = "sb-111",
            title = "Embroidered Potli Evening Clutch",
            categoryId = "handbags",
            categoryName = "Clutches & Potlis",
            price = 389,
            mrp = 849,
            rating = 4.5f,
            reviewCount = 874,
            supplierName = "Chandni Crafts",
            supplierCity = "Delhi",
            sizes = listOf("One Size"),
            suggestedMargin = 130,
            fabricOrMaterial = "Raw Silk with Pearl Handle",
            patternOrFinish = "Zari Butti & Tassel Drawstring",
            dispatchTime = "Same-day dispatch",
            description = "Roomy festive potli pouch sized for large smartphones, compact mirror, and keys with braided pearl wrist strap.",
            imageRes = R.drawable.img_hero_festive_1798189007354,
            tintHex = 0x1FC8A24D,
            tag = "Under ₹499",
            visualStyle = ProductVisualStyle.FESTIVE_HERO
        ),
        Product(
            id = "sb-112",
            title = "Heirloom Kundan Maang Tikka & Earring Combo",
            categoryId = "jewellery",
            categoryName = "Jewellery",
            price = 349,
            mrp = 799,
            rating = 4.6f,
            reviewCount = 1120,
            supplierName = "Royal Kundan House",
            supplierCity = "Jaipur",
            sizes = listOf("Standard Set"),
            suggestedMargin = 150,
            fabricOrMaterial = "Antique Gold Plated Alloy",
            patternOrFinish = "Mirror Kundan & Ivory Beads",
            dispatchTime = "Dispatches in 24 hrs",
            description = "Complete bridal accent combo thoughtfully packed in a velvet keepsake box for gifting and boutique reselling.",
            imageRes = R.drawable.img_prod_jewellery_1798189008047,
            tintHex = 0x18C8A24D,
            visualStyle = ProductVisualStyle.BRIDAL_JEWELLERY
        )
    )

    val coupons = listOf(
        Coupon(
            code = "SABINA150",
            title = "Flat ₹150 Off",
            description = "Save ₹150 on orders above ₹799",
            minOrderAmount = 799,
            flatDiscount = 150,
            badge = "POPULAR"
        ),
        Coupon(
            code = "FIRST20",
            title = "20% Off First Order",
            description = "Up to ₹300 off on orders above ₹599",
            minOrderAmount = 599,
            percentDiscount = 20,
            maxDiscount = 300,
            badge = "WELCOME"
        ),
        Coupon(
            code = "FESTIVE300",
            title = "Flat ₹300 Festive Bonus",
            description = "Valid on cart value ₹1,899 or more",
            minOrderAmount = 1899,
            flatDiscount = 300,
            badge = "FESTIVE"
        ),
        Coupon(
            code = "RESELL10",
            title = "Extra 10% Reseller Boost",
            description = "Up to ₹250 extra savings on ₹1,299+",
            minOrderAmount = 1299,
            percentDiscount = 10,
            maxDiscount = 250,
            badge = "RESELLER"
        )
    )

    val trendingSearches = listOf(
        "Kanjivaram Saree",
        "Anarkali Kurti",
        "Kundan Choker",
        "Under ₹499",
        "Banarasi",
        "Bridal Lehenga",
        "Jhumka",
        "Potli Clutch"
    )

    fun getProductById(id: String): Product? = products.find { it.id == id }
    fun getCouponByCode(code: String): Coupon? =
        coupons.find { it.code.equals(code.trim(), ignoreCase = true) }
}
