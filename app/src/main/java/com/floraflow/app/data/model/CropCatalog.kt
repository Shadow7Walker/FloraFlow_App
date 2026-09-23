package com.floraflow.app.data.model

object CropCatalog {
    val profiles = listOf(
        CropProfile(
            id = "tomato",
            name = "Cherry Tomato",
            scientificName = "Solanum lycopersicum",
            minMoisture = 45f,
            maxMoisture = 65f,
            minPh = 6.0f,
            maxPh = 6.8f,
            minEc = 1.8f,
            maxEc = 2.5f,
            fertFormula = "15-15-30 Liquid Seaweed",
            description = "High potash demand for flowering and sugar accumulation. Sensitive to blossom end rot if moisture fluctuates."
        ),
        CropProfile(
            id = "basil",
            name = "Culinary Basil",
            scientificName = "Ocimum basilicum",
            minMoisture = 50f,
            maxMoisture = 70f,
            minPh = 6.2f,
            maxPh = 7.0f,
            minEc = 1.2f,
            maxEc = 1.8f,
            fertFormula = "20-20-20 High Nitrogen",
            description = "Lush foliage demand. Requires steady moisture and nitrogen buffer to prevent early woody flowering."
        ),
        CropProfile(
            id = "spinach",
            name = "Organic Spinach",
            scientificName = "Spinacia oleracea",
            minMoisture = 60f,
            maxMoisture = 80f,
            minPh = 6.5f,
            maxPh = 7.2f,
            minEc = 1.5f,
            maxEc = 2.0f,
            fertFormula = "10-10-10 Humic Acid",
            description = "Shallow fibrous root system. Requires high root zone hydration without pooling saucers."
        ),
        CropProfile(
            id = "microgreens",
            name = "Microgreens & Mint",
            scientificName = "Mentha spicata & Brassicaceae",
            minMoisture = 65f,
            maxMoisture = 85f,
            minPh = 5.8f,
            maxPh = 6.5f,
            minEc = 0.8f,
            maxEc = 1.4f,
            fertFormula = "0.5x Dilute Bio-Extract",
            description = "Fast turnaround cycle. Requires gentle capillary misting and ultra-low electrical conductivity."
        ),
        CropProfile(
            id = "peppers",
            name = "Balcony Chilies",
            scientificName = "Capsicum annuum",
            minMoisture = 40f,
            maxMoisture = 60f,
            minPh = 6.0f,
            maxPh = 6.5f,
            minEc = 2.0f,
            maxEc = 2.8f,
            fertFormula = "10-25-25 Bloom Booster",
            description = "Prefers cyclical dry-downs to stimulate capsaicin synthesis and fruit firmness."
        )
    )

    fun getById(id: String): CropProfile {
        return profiles.find { it.id == id } ?: profiles.first()
    }
}
