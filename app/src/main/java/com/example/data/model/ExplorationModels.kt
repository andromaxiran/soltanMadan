package com.example.data.model

enum class ExplorationStep(
    val orderIndex: Int,
    val titleFa: String,
    val shortTitleFa: String,
    val descriptionFa: String,
    val costMultiplier: Double,
    val fuelCost: Double,
    val rewardXp: Int,
    val sampleOreFactor: Double,
) {
    GEOLOGY(
        orderIndex = 0,
        titleFa = "نقشه‌برداری و زمین‌شناسی",
        shortTitleFa = "نقشه‌برداری",
        descriptionFa = "برداشت توپوگرافی، بررسی رخنمون‌های سنگی و تعیین محدوده کانی‌سازی.",
        costMultiplier = 0.7,
        fuelCost = 6.0,
        rewardXp = 55,
        sampleOreFactor = 0.0,
    ),
    ROAD_BUILDING(
        orderIndex = 1,
        titleFa = "راهسازی و جاده دسترسی",
        shortTitleFa = "راهسازی",
        descriptionFa = "تسطیح و احداث جاده خاکی کوهستانی برای انتقال بولدوزر و دستگاه حفاری.",
        costMultiplier = 1.0,
        fuelCost = 14.0,
        rewardXp = 85,
        sampleOreFactor = 0.0,
    ),
    TRENCHING(
        orderIndex = 2,
        titleFa = "ترانشه‌برداری",
        shortTitleFa = "ترانشه",
        descriptionFa = "حفر شیارها و ترانشه‌های اکتشافی برای نمونه‌برداری مستقیم از رگه معدنی.",
        costMultiplier = 1.25,
        fuelCost = 16.0,
        rewardXp = 110,
        sampleOreFactor = 0.30,
    ),
    DRILLING(
        orderIndex = 3,
        titleFa = "حفاری اکتشافی و مغزه‌گیری",
        shortTitleFa = "حفاری",
        descriptionFa = "گمانه‌زنی عمیق با دستگاه حفاری و ارسال مغزه‌های سنگی به آزمایشگاه.",
        costMultiplier = 1.65,
        fuelCost = 22.0,
        rewardXp = 155,
        sampleOreFactor = 0.55,
    ),
    ASSAY_RESERVE(
        orderIndex = 4,
        titleFa = "تخمین ذخیره و ثبت معدن",
        shortTitleFa = "ثبت ذخیره",
        descriptionFa = "محاسبه نهایی عیار، تناژ ذخیره قطعی و دریافت پاداش کشف ذخیره جدید.",
        costMultiplier = 0.9,
        fuelCost = 8.0,
        rewardXp = 220,
        sampleOreFactor = 1.0,
    ),
}

data class ExplorationZoneSpec(
    val id: String,
    val titleFa: String,
    val regionFa: String,
    val oreType: OreType,
    val minStage: Int,
    val baseStepCost: Long,
    val reserveTons: Double,
    val expectedGradePercent: Int,
    val discoveryBonusMoney: Long,
    val summaryFa: String,
)

object ExplorationCatalog {
    val zones = listOf(
        ExplorationZoneSpec(
            id = "exp_ardakan",
            titleFa = "گنبد آهکی اردکان",
            regionFa = "استان یزد",
            oreType = OreType.LIMESTONE,
            minStage = 1,
            baseStepCost = 110_000L,
            reserveTons = 22.0,
            expectedGradePercent = 68,
            discoveryBonusMoney = 420_000L,
            summaryFa = "محدوده‌ای کم‌عمق با دسترسی مناسب برای اولین عملیات راهسازی و ترانشه.",
        ),
        ExplorationZoneSpec(
            id = "exp_bafq",
            titleFa = "آنومالی آهن بافق",
            regionFa = "استان یزد",
            oreType = OreType.IRON,
            minStage = 1,
            baseStepCost = 240_000L,
            reserveTons = 34.0,
            expectedGradePercent = 76,
            discoveryBonusMoney = 950_000L,
            summaryFa = "رخنمون‌های قرمز اکسید آهن با ذخیره قابل‌توجه برای تغذیه کارخانه.",
        ),
        ExplorationZoneSpec(
            id = "exp_angouran",
            titleFa = "کمربند سرب و روی انگوران",
            regionFa = "استان زنجان",
            oreType = OreType.LEAD_ZINC,
            minStage = 2,
            baseStepCost = 420_000L,
            reserveTons = 28.0,
            expectedGradePercent = 82,
            discoveryBonusMoney = 1_850_000L,
            summaryFa = "لایه معدنی پرعیار که نیازمند جاده‌سازی کوهستانی و حفاری عمیق است.",
        ),
        ExplorationZoneSpec(
            id = "exp_sungun",
            titleFa = "توده مس سونگون",
            regionFa = "آذربایجان شرقی",
            oreType = OreType.COPPER,
            minStage = 3,
            baseStepCost = 680_000L,
            reserveTons = 36.0,
            expectedGradePercent = 88,
            discoveryBonusMoney = 3_400_000L,
            summaryFa = "رگه‌های ارزشمند مس پورفیری با بازده بسیار بالا پس از کشف قطعی.",
        ),
        ExplorationZoneSpec(
            id = "exp_mouteh",
            titleFa = "زون طلای موته",
            regionFa = "استان اصفهان",
            oreType = OreType.GOLD,
            minStage = 4,
            baseStepCost = 1_150_000L,
            reserveTons = 18.0,
            expectedGradePercent = 94,
            discoveryBonusMoney = 6_200_000L,
            summaryFa = "پتانسیل کم‌نظیر طلا در کویر مرکزی؛ اوج مهندسی اکتشاف و حفاری.",
        ),
    )

    fun zoneFor(id: String): ExplorationZoneSpec =
        zones.firstOrNull { it.id == id } ?: zones.first()

    fun stepCost(zone: ExplorationZoneSpec, step: ExplorationStep): Long =
        (zone.baseStepCost * step.costMultiplier).toLong()
}
