package com.vokalab.app.data.seed

import com.vokalab.app.model.Product
import com.vokalab.app.model.ProductCategory
import com.vokalab.app.model.User
import com.vokalab.app.model.UserRole

object SampleCatalogData {
    fun sampleProducts(now: Long = System.currentTimeMillis()): List<Product> = listOf(
        Product(
            id = "prod_mic_nt1",
            name = "Rode NT1 5th Gen Condenser Mikrofon",
            description = "Ultra düşük kendi gürültü seviyesine (4 dBA) sahip geniş diyaframlı stüdyo vokal mikrofonu. XLR ve 32-bit float USB-C çift çıkışlıdır, shock mount ve pop filtre dahildir.",
            category = ProductCategory.MICROPHONE.displayName,
            priceTry = 13490.0,
            stock = 8,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_56/561426/18111440_800.jpg"),
            createdAt = now - 12_000L,
            updatedAt = now - 12_000L
        ),
        Product(
            id = "prod_mic_at2020",
            name = "Audio-Technica AT2020 Cardioid Mikrofon",
            description = "Ev stüdyoları için fiyat/performans standardı belirleyen kardioid kondenser mikrofon. Yüksek SPL dayanımı ve temiz orta frekans tepkisi ile vokal ve akustik kayıtlar için idealdir.",
            category = ProductCategory.MICROPHONE.displayName,
            priceTry = 5450.0,
            stock = 14,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_18/186943/21772985_800.jpg"),
            createdAt = now - 11_000L,
            updatedAt = now - 11_000L
        ),
        Product(
            id = "prod_mic_sm7b",
            name = "Shure SM7B Dinamik Vokal Mikrofonu",
            description = "Yayın, podcast ve güçlü vokal kayıtları için efsanevi dinamik mikrofon. Dahili hava süspansiyonlu şok izolasyonu ve elektromanyetik uğultu kalkanı ile temiz kayıt sunar.",
            category = ProductCategory.MICROPHONE.displayName,
            priceTry = 19850.0,
            stock = 5,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb//bdbmagic/pics/prod/129929.jpg"),
            createdAt = now - 10_000L,
            updatedAt = now - 10_000L
        ),
        Product(
            id = "prod_if_scarlett",
            name = "Focusrite Scarlett 2i2 4th Gen Ses Kartı",
            description = "69 dB kazanç sunan 2 adet 4. nesil mikrofon preamfisi, Auto Gain ve Clip Safe koruma özellikleriyle ev stüdyosunda zahmetsiz 24-bit/192kHz kayıt sağlar.",
            category = ProductCategory.AUDIO_INTERFACE.displayName,
            priceTry = 9750.0,
            stock = 11,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb//bdbmagic/pics/prod/566684.jpg"),
            createdAt = now - 9_000L,
            updatedAt = now - 9_000L
        ),
        Product(
            id = "prod_if_volt2",
            name = "Universal Audio Volt 2 USB-C Ses Kartı",
            description = "Klasik 610 tüplü preamfi karakterini simüle eden Vintage Mic Preamp modu ile vokallere analog sıcaklık katan 2 giriş / 2 çıkışlı profesyonel USB-C ses kartı.",
            category = ProductCategory.AUDIO_INTERFACE.displayName,
            priceTry = 8990.0,
            stock = 7,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_52/529059/16687249_800.jpg"),
            createdAt = now - 8_000L,
            updatedAt = now - 8_000L
        ),
        Product(
            id = "prod_hp_dt770",
            name = "Beyerdynamic DT 770 Pro 80 Ohm Kulaklık",
            description = "Kapalı arka (closed-back) tasarımı sayesinde vokal kaydı sırasında kulaklıktan mikrofona ses sızmasını minimuma indiren konforlu stüdyo referans kulaklığı.",
            category = ProductCategory.HEADPHONES.displayName,
            priceTry = 7490.0,
            stock = 9,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_17/174334/18443592_800.jpg"),
            createdAt = now - 7_000L,
            updatedAt = now - 7_000L
        ),
        Product(
            id = "prod_hp_m50x",
            name = "Audio-Technica ATH-M50x Stüdyo Kulaklığı",
            description = "45 mm neodim sürücüleri, 90 derece dönebilen kulak kapsülleri ve çıkarılabilir kablo seçenekleriyle hem kayıt hem miks aşamaları için dengeli referans kulaklık.",
            category = ProductCategory.HEADPHONES.displayName,
            priceTry = 6890.0,
            stock = 12,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_33/331905/9592876_800.jpg"),
            createdAt = now - 6_000L,
            updatedAt = now - 6_000L
        ),
        Product(
            id = "prod_pop_dual",
            name = "K&M 23956 Çift Katmanlı Stüdyo Pop Filtre",
            description = "Patlayıcı 'p' ve 'b' ünsüzlerini yüksek frekans kaybı olmadan sönümleyen çift katmanlı akışkan ızgaralı ve esnek kuğu boyunlu stüdyo pop filtresi.",
            category = ProductCategory.POP_FILTER.displayName,
            priceTry = 890.0,
            stock = 25,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_10/106995/604537_800.jpg"),
            createdAt = now - 5_000L,
            updatedAt = now - 5_000L
        ),
        Product(
            id = "prod_pop_reflexion",
            name = "Akustik Masaüstü Vokal İzolasyon Kalkanı",
            description = "Yüksek yoğunluklu piramit akustik sünger ve delikli metal gövdeden oluşan vokal kayıt kalkanı; yalıtımsız odalarda oda yankısını belirgin biçimde azaltır.",
            category = ProductCategory.POP_FILTER.displayName,
            priceTry = 2650.0,
            stock = 6,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_41/414828/12536932_800.jpg"),
            createdAt = now - 4_000L,
            updatedAt = now - 4_000L
        ),
        Product(
            id = "prod_stand_psa1",
            name = "Rode PSA1+ Profesyonel Masaüstü Boom Kol",
            description = "Ağır dinamik ve kondenser mikrofonları sessiz ve sarsıntısız taşıyan paralel yaylı stüdyo kolu. Dahili kablo kanalı ve 360 derece dönüş kabiliyeti sunar.",
            category = ProductCategory.STAND.displayName,
            priceTry = 5190.0,
            stock = 10,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_52/529272/16790194_800.jpg"),
            createdAt = now - 3_000L,
            updatedAt = now - 3_000L
        ),
        Product(
            id = "prod_stand_tripod",
            name = "K&M 210/9 Teleskopik Tripod Mikrofon Standı",
            description = "Ayakta vokal ve enstrüman kayıtları için döküm tabanlı, titreşim emici kauçuk ayaklı ve kilitlenebilir teleskopik bom kollu Alman üretimi sağlam mikrofon sehpası.",
            category = ProductCategory.STAND.displayName,
            priceTry = 3290.0,
            stock = 8,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_10/104942/3564815_800.jpg"),
            createdAt = now - 2_000L,
            updatedAt = now - 2_000L
        ),
        Product(
            id = "prod_cable_mogami",
            name = "Mogami Gold Studio 3m Neutrik XLR Kablo",
            description = "Dört iletkenli (quad) bakır örgü ekranlaması ve altın kaplamalı Neutrik konnektörleri ile RF/EMI parazitlerini engelleyen stüdyo sınıfı dengeli mikrofon kablosu.",
            category = ProductCategory.CABLE.displayName,
            priceTry = 1790.0,
            stock = 18,
            isOnSale = true,
            images = listOf("https://thumbs.static-thomann.de/thumb/padthumb600x600/pics/bdb/_39/398614/11419956_800.jpg"),
            createdAt = now - 1_000L,
            updatedAt = now - 1_000L
        )
    )

    fun sampleUsers(now: Long = System.currentTimeMillis()): List<User> = listOf(
        User("demo_user_01", "Emre", "Geyikçioğlu", "emre.geyikcioglu@vokalab.com", UserRole.ADMIN, true, now - 100_000L, now - 100_000L),
        User("demo_user_02", "Selin", "Aydın", "selin.aydin@vokalab.com", UserRole.USER, true, now - 90_000L, now - 90_000L),
        User("demo_user_03", "Kerem", "Demir", "kerem.demir@vokalab.com", UserRole.USER, true, now - 80_000L, now - 80_000L),
        User("demo_user_04", "Zeynep", "Kaya", "zeynep.kaya@vokalab.com", UserRole.USER, true, now - 70_000L, now - 70_000L),
        User("demo_user_05", "Burak", "Çelik", "burak.celik@vokalab.com", UserRole.USER, true, now - 60_000L, now - 60_000L),
        User("demo_user_06", "Defne", "Yılmaz", "defne.yilmaz@vokalab.com", UserRole.USER, true, now - 50_000L, now - 50_000L),
        User("demo_user_07", "Mert", "Arslan", "mert.arslan@vokalab.com", UserRole.USER, true, now - 40_000L, now - 40_000L),
        User("demo_user_08", "Ece", "Şahin", "ece.sahin@vokalab.com", UserRole.USER, true, now - 30_000L, now - 30_000L),
        User("demo_user_09", "Can", "Öztürk", "can.ozturk@vokalab.com", UserRole.USER, false, now - 20_000L, now - 20_000L),
        User("demo_user_10", "Deniz", "Koç", "deniz.koc@vokalab.com", UserRole.USER, true, now - 10_000L, now - 10_000L)
    )
}
