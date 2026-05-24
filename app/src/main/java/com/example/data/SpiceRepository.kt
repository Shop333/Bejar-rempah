package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SpiceRepository(private val spiceDao: SpiceDao) {

    val allSpices: Flow<List<SpiceProduct>> = spiceDao.getAllSpices()
    val cartItems: Flow<List<CartItem>> = spiceDao.getCartItems()
    val wishlistItems: Flow<List<WishlistItem>> = spiceDao.getWishlistItems()
    val allOrders: Flow<List<OrderItem>> = spiceDao.getAllOrders()
    val allRecipes: Flow<List<SpiceRecipe>> = spiceDao.getAllRecipes()

    fun isWishlistedFlow(productId: String): Flow<Boolean> = spiceDao.isWishlistedFlow(productId)

    suspend fun getSpiceById(id: String): SpiceProduct? = withContext(Dispatchers.IO) {
        spiceDao.getSpiceById(id)
    }

    suspend fun addSpice(spice: SpiceProduct) = withContext(Dispatchers.IO) {
        spiceDao.insertSpice(spice)
    }

    suspend fun updateSpice(spice: SpiceProduct) = withContext(Dispatchers.IO) {
        spiceDao.updateSpice(spice)
    }

    suspend fun deleteSpice(spice: SpiceProduct) = withContext(Dispatchers.IO) {
        spiceDao.deleteSpice(spice)
    }

    suspend fun addToCart(productId: String, weightGrams: Int, quantity: Int) = withContext(Dispatchers.IO) {
        val existing = spiceDao.getCartItems().first().firstOrNull {
            it.productId == productId && it.weightOptionGrams == weightGrams
        }
        if (existing != null) {
            spiceDao.insertCartItem(existing.copy(quantity = existing.quantity + quantity))
        } else {
            spiceDao.insertCartItem(CartItem(productId = productId, weightOptionGrams = weightGrams, quantity = quantity))
        }
    }

    suspend fun updateCartQty(cartId: Int, newQty: Int) = withContext(Dispatchers.IO) {
        val existing = spiceDao.getCartItems().first().firstOrNull { it.id == cartId }
        if (existing != null) {
            if (newQty <= 0) {
                spiceDao.deleteCartItem(existing)
            } else {
                spiceDao.insertCartItem(existing.copy(quantity = newQty))
            }
        }
    }

    suspend fun removeFromCart(cartId: Int) = withContext(Dispatchers.IO) {
        val existing = spiceDao.getCartItems().first().firstOrNull { it.id == cartId }
        if (existing != null) {
            spiceDao.deleteCartItem(existing)
        }
    }

    suspend fun toggleWishlist(productId: String) = withContext(Dispatchers.IO) {
        val list = spiceDao.getWishlistItems().first()
        val wishlisted = list.any { it.productId == productId }
        if (wishlisted) {
            spiceDao.deleteWishlistItem(WishlistItem(productId))
        } else {
            spiceDao.insertWishlistItem(WishlistItem(productId))
        }
    }

    suspend fun createOrder(
        orderId: String, 
        itemsSummary: String, 
        totalPrice: Double, 
        courier: String, 
        discountName: String?, 
        discountValue: Double
    ) = withContext(Dispatchers.IO) {
        val trackingNo = "RN-${(100000..999999).random()}"
        val order = OrderItem(
            orderId = orderId,
            timestamp = System.currentTimeMillis(),
            status = "Diproses",
            totalPrice = totalPrice,
            itemsSummary = itemsSummary,
            courier = courier,
            trackingNo = trackingNo,
            discountName = discountName,
            discountValue = discountValue
        )
        spiceDao.insertOrder(order)
        spiceDao.clearCart()
    }

    suspend fun updateOrderStatus(orderId: String, status: String) = withContext(Dispatchers.IO) {
        val order = spiceDao.getAllOrders().first().firstOrNull { it.orderId == orderId }
        if (order != null) {
            spiceDao.insertOrder(order.copy(status = status))
        }
    }

    suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        val currentSpices = spiceDao.getAllSpices().first()
        if (currentSpices.isEmpty()) {
            val spices = listOf(
                SpiceProduct(
                    id = "cengkeh_maluku",
                    name = "Cengkeh Premium Maluku",
                    latinName = "Syzygium aromaticum",
                    category = "Rempah Kering",
                    origin = "Maluku",
                    benefits = "Secara tradisional dipercaya membantu meredakan sakit gigi, memiliki kandungan antioksidan tinggi, serta melancarkan sistem pencernaan.",
                    pricePer100g = 85000.0,
                    pricePerKg = 750000.0,
                    stockGrams = 5200.0,
                    rating = 4.9f,
                    isOrganic = true,
                    description = "Cengkeh Maluku Premium dikeringkan secara alami di bawah sinar matahari langsung, menghasilkan kuncup aromatik utuh dengan kadar air minimum dan aroma magis yang pekat.",
                    localImageName = "cengkeh"
                ),
                SpiceProduct(
                    id = "pala_banda",
                    name = "Pala Banda Neira",
                    latinName = "Myristica fragrans",
                    category = "Rempah Kering",
                    origin = "Banda Neira, Maluku",
                    benefits = "Dikenal secara tradisional membantu mengatasi insomnia, meredakan nyeri otot, dan meningkatkan daya ingat serta konsentrasi otak.",
                    pricePer100g = 65000.0,
                    pricePerKg = 590000.0,
                    stockGrams = 3200.0,
                    rating = 4.8f,
                    isOrganic = true,
                    description = "Biji pala utuh langsung dari pulau vulkanik Banda Neira. Memiliki aroma hangat-manis yang khas dan keaslian bumbu tak tertandingi.",
                    localImageName = "pala"
                ),
                SpiceProduct(
                    id = "lada_lampung",
                    name = "Lada Hitam Lampung",
                    latinName = "Piper nigrum",
                    category = "Rempah Kering",
                    origin = "Lampung",
                    benefits = "Dapat membantu meningkatkan metabolisme tubuh, bersifat anti-inflamasi alami, dan membantu memaksimalkan penyerapan zat gizi makanan.",
                    pricePer100g = 45000.0,
                    pricePerKg = 400000.0,
                    stockGrams = 8500.0,
                    rating = 4.7f,
                    isOrganic = false,
                    description = "Butir lada hitam pilihan berkualitas tinggi dari perkebunan Lampung. Dikeringkan sempurna dengan rasa pedas menggigit yang khas rempah Sumatera.",
                    localImageName = "lada"
                ),
                SpiceProduct(
                    id = "kayu_manis_kerinci",
                    name = "Kayu Manis Kerinci",
                    latinName = "Cinnamomum verum",
                    category = "Rempah Kering",
                    origin = "Kerinci, Jambi",
                    benefits = "Membantu menstabilkan kadar gula darah, mengurangi peradangan, dan memberikan efek menenangkan saraf pikiran.",
                    pricePer100g = 35000.0,
                    pricePerKg = 310000.0,
                    stockGrams = 12000.0,
                    rating = 4.9f,
                    isOrganic = true,
                    description = "Kayu manis gulung kualitas ekspor (Korintje Vera) dengan tebal seragam dan rasa manis-pedas aromatik murni.",
                    localImageName = "kayumanis"
                ),
                SpiceProduct(
                    id = "kapulaga_jawa",
                    name = "Kapulaga Hijau Jawa",
                    latinName = "Amomum compactum",
                    category = "Rempah Kering",
                    origin = "Jawa Barat",
                    benefits = "Secara tradisional digunakan untuk meredakan kembung, menjaga kesehatan pernapasan, serta menyegarkan aroma napas.",
                    pricePer100g = 110000.0,
                    pricePerKg = 980000.0,
                    stockGrams = 1500.0,
                    rating = 4.6f,
                    isOrganic = true,
                    description = "Polong kapulaga hijau utuh, dipanen saat tingkat kematangan optimal dan dikeringkan secara hati-hati untuk menjaga rasa kamfer pedas yang eksotis.",
                    localImageName = "kapulaga"
                ),
                SpiceProduct(
                    id = "kunyit_yogyakarta",
                    name = "Kunyit Organik Yogyakarta",
                    latinName = "Curcuma longa",
                    category = "Rempah Basah",
                    origin = "Sleman, Yogyakarta",
                    benefits = "Kaya senyawa kurkuminoid sebagai anti-inflamasi alami, detoks racun hati, dan meredakan masalah asam lambung.",
                    pricePer100g = 6000.0,
                    pricePerKg = 50000.0,
                    stockGrams = 15000.0,
                    rating = 4.9f,
                    isOrganic = true,
                    description = "Rimpang kunyit segar segar premium bebas pestisida, dipanen segar sebelum pengiriman langsung dari petani binaan wilayah Sleman.",
                    localImageName = "kunyit"
                ),
                SpiceProduct(
                    id = "jahe_merah",
                    name = "Jahe Merah Premium",
                    latinName = "Zingiber officinale var. rubrum",
                    category = "Rempah Basah",
                    origin = "Karanganyar, Jawa Tengah",
                    benefits = "Sangat kuat untuk menghangatkan suhu tubuh, meningkatkan sistem imun, meredakan migrain, serta mengatasi mual.",
                    pricePer100g = 8000.0,
                    pricePerKg = 70000.0,
                    stockGrams = 20000.0,
                    rating = 4.9f,
                    isOrganic = true,
                    description = "Jahe merah segar dengan rimpang gemuk dan tua, memiliki kandungan minyak atsiri paling tinggi di kelas jahe-jahean untuk rasa pedas optimal.",
                    localImageName = "jahe"
                ),
                SpiceProduct(
                    id = "kencur_segar",
                    name = "Kencur Segar Jawa Timur",
                    latinName = "Kaempferia galanga",
                    category = "Rempah Herbal & Jamu",
                    origin = "Banyuwangi, Jawa Timur",
                    benefits = "Meredakan gejala batuk berdahak, pegal linu, meningkatkan vitalitas, dan mengembalikan suara serak.",
                    pricePer100g = 6000.0,
                    pricePerKg = 55000.0,
                    stockGrams = 9000.0,
                    rating = 4.8f,
                    isOrganic = true,
                    description = "Rimpang kencur segar utuh, dibersihkan higienis dari sisa tanah, beraroma harum manis tajam.",
                    localImageName = "kencur"
                ),
                SpiceProduct(
                    id = "bumbu_rendang",
                    name = "Bumbu Rendang Lengkap",
                    latinName = "Racikan Autentik Minang",
                    category = "Bumbu Racikan",
                    origin = "Padang, Sumatera Barat",
                    benefits = "Memudahkan pembuatan rendang daging sapi dengan keaslian cita rasa bumbu Minang kuno.",
                    pricePer100g = 17000.0,
                    pricePerKg = 150000.0,
                    stockGrams = 6000.0,
                    rating = 4.9f,
                    isOrganic = false,
                    description = "Racikan instan bumbu basah giling tradisional mendalam yang terdiri dari parutan kelapa gongseng harum, kunyit, jahe, sereh, cabai giling, cengkeh, bumbu daun purut.",
                    localImageName = "rendang"
                ),
                SpiceProduct(
                    id = "bumbu_opor",
                    name = "Bumbu Opor Kuning",
                    latinName = "Racikan Khas Jawa",
                    category = "Bumbu Racikan",
                    origin = "Yogyakarta",
                    benefits = "Kombinasi bumbu siap pakai untuk opor ayam kaya rempah yang gurih lembut.",
                    pricePer100g = 12500.0,
                    pricePerKg = 110000.0,
                    stockGrams = 8000.0,
                    rating = 4.7f,
                    isOrganic = false,
                    description = "Bumbu basah giling siap pakai khas Jawa Tengah untuk memasak opor ayam putih/kuning tradisional. Praktis dan harum aroma kemiri sangrai serta kunyit aromatik.",
                    localImageName = "opor"
                )
            )
            spiceDao.insertSpices(spices)
        }

        val currentRecipes = spiceDao.getAllRecipes().first()
        if (currentRecipes.isEmpty()) {
            val recipes = listOf(
                SpiceRecipe(
                    id = "rec_rendang",
                    title = "Rendang Daging Sapi Paling Autentik",
                    origin = "Padang, Sumatera Barat",
                    difficulty = "Sedang",
                    cookingTime = "4 Jam",
                    tutorialText = "Tutorial Singkat: Rahasia kehangatan aroma rendang terletak pada gabungan bumbu giling sangrai khas, kayu manis Kerinci asli, dan kapulaga Jawa.",
                    instructions = "Haluskan bawang merah, bawang putih, kemiri, cabai merah keriting, kunyit Yogyakarta, jahe merah, dan kencur segar.||Panaskan panci santan kental murni, masukkan sereh memar, lembaran kunyit parut, asam kandis, daun jeruk, serta bumbu halus.||Aduk santan terus-menerus di atas api sedang sampai mengeluarkan minyak merah di permukaannya.||Masukkan potongan daging sapi, kecilkan api kompor, aduk berselang hingga air santan menyusut berganti cokelat pekat gelap dan akhirnya mongering kehitaman.",
                    ingredientsSummary = "bumbu_rendang:500||cengkeh_maluku:100||pala_banda:100||lada_lampung:100",
                    rawIngredientsList = "• 1 kg Daging Sapi segar khas dalam\n• 500g Bumbu Rendang Lengkap Rempah Nusantara\n• 100g Cengkeh Premium Maluku (gunakan 5 butir saja)\n• 100g Pala Banda Neira (gunakan 1/4 parutan biji pala)\n• 100g Lada Hitam Lampung (haluskan secukupnya)\n• 1 Liter Santan Kelapa kental kelapa tua asli"
                ),
                SpiceRecipe(
                    id = "rec_soto",
                    title = "Soto Ayam Lamongan Kuah Kuning",
                    origin = "Lamongan, Jawa Timur",
                    difficulty = "Mudah",
                    cookingTime = "1 Jam",
                    tutorialText = "Tutorial Singkat: Kepekatan bumbu soto lamongan didapat dari parutan halus kunyit Sleman premium.",
                    instructions = "Rebus daging ayam dalam air bersih mendidih bersama jahe memar dan batang sereh.||Tumis bumbu halus (bawang putih, bawang merah, kemiri sangrai, lada hitam Lampung, kunyit Yogyakarta) sampai layu matang harum.||Masukkan bumbu tumis ke dalam air kaldu ayam rebusan, tambahkan garam dan gula secukupnya, biarkan mendidih resap.||Sajikan soto dengan kol, suwiran ayam, potongan telur rebus, kucuran nipis, serta taburan serbuk koya udang yang legendaris.",
                    ingredientsSummary = "kunyit_yogyakarta:250||jahe_merah:250||lada_lampung:100",
                    rawIngredientsList = "• 500g Ayam Kampung segar\n• 250g Kunyit Organik Yogyakarta\n• 250g Jahe Merah Premium\n• 100g Lada Hitam Lampung\n• 4 siung Bawang Putih & 6 siung Bawang Merah\n• Kerupuk udang & Bawang putih goreng (untuk bubuk Koya)"
                ),
                SpiceRecipe(
                    id = "rec_jamu",
                    title = "Jamu Jahe Merah Temulawak Ampuh",
                    origin = "Solo, Jawa Tengah",
                    difficulty = "Mudah",
                    cookingTime = "30 Menit",
                    tutorialText = "Tutorial Singkat: Jamu rimpang segar murni dipercaya mendongkrak ketahanan imun dan menghangatkan organ dalam.",
                    instructions = "Bakar rimpang jahe merah premium, kencur segar, dan kunyit agar rilis minyak patinya.||Kupas bersih rimpang tersebut lalu iris tipis melintang berukuran tipis setebal daun.||Rebus air 600ml bersama bumbu rimpang teriris, sebatang sereh memar, gula merah jawa asli, dan sejumput garam hingga susut separuh volume air.||Saring jamu selagi panas ke dalam gelas saji hangat, lalu kucurkan madu murni secukupnya agar mengimbangi kepekatan herbal rimpang.",
                    ingredientsSummary = "jahe_merah:250||kencur_segar:200||kunyit_yogyakarta:250",
                    rawIngredientsList = "• 250g Jahe Merah Premium\n• 200g Kencur Segar Jawa Timur\n• 250g Kunyit Organik Yogyakarta\n• 1 keping Gula Merah Jawa asli\n• 600ml Air bersih mengalir\n• 2 sendok makan Madu murni segar"
                )
            )
            spiceDao.insertRecipes(recipes)
        }
    }
}
