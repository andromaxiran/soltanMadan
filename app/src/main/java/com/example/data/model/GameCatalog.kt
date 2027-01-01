package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.OreCopperColor
import com.example.ui.theme.OreGoldColor
import com.example.ui.theme.OreGraniteColor
import com.example.ui.theme.OreIronColor
import com.example.ui.theme.OreLeadZincColor
import com.example.ui.theme.OreLimestoneColor
import com.example.ui.theme.OreManganeseColor

enum class ScreenRoute {
    MAIN_MENU,
    MINE,
    EXPLORATION,
    SHOP,
    WORKERS,
    WAREHOUSE,
    FINANCE,
    MISSIONS,
    MAP,
    SETTINGS,
}

enum class WeatherMode(val titleFa: String) {
    CLEAR("آفتابی"),
    DUST("گردوغبار"),
    RAIN("بارانی"),
}

enum class OreType(
    val titleFa: String,
    val baseRawPrice: Long,
    val processedMultiplier: Double,
    val hardness: Float,
    val color: Color,
    val unlockStage: Int,
    val regionNoteFa: String,
) {
    LIMESTONE(
        titleFa = "سنگ آهک",
        baseRawPrice = 8_000_000L,
        processedMultiplier = 1.65,
        hardness = 1.0f,
        color = OreLimestoneColor,
        unlockStage = 1,
        regionNoteFa = "معدن سنگ اولیه، استخراج آسان و مناسب ساخت‌وساز",
    ),
    GRANITE(
        titleFa = "گرانیت",
        baseRawPrice = 14_000_000L,
        processedMultiplier = 1.75,
        hardness = 1.35f,
        color = OreGraniteColor,
        unlockStage = 1,
        regionNoteFa = "سنگ تزئینی مقاوم و پرتقاضا در بازار داخلی",
    ),
    IRON(
        titleFa = "سنگ آهن",
        baseRawPrice = 24_000_000L,
        processedMultiplier = 1.9,
        hardness = 1.7f,
        color = OreIronColor,
        unlockStage = 2,
        regionNoteFa = "ذخیره غنی گل‌گهر و چادرملو، ستون صنعت فولاد",
    ),
    LEAD_ZINC(
        titleFa = "سرب و روی",
        baseRawPrice = 32_000_000L,
        processedMultiplier = 2.0,
        hardness = 1.9f,
        color = OreLeadZincColor,
        unlockStage = 3,
        regionNoteFa = "سنگ معدنی ارزشمند با عیار بالا در لایه‌های میانی",
    ),
    COPPER(
        titleFa = "مس",
        baseRawPrice = 40_000_000L,
        processedMultiplier = 2.15,
        hardness = 2.1f,
        color = OreCopperColor,
        unlockStage = 4,
        regionNoteFa = "رگه‌های فیروزه‌ای سرچشمه، بسیار سودآور پس از فرآوری",
    ),
    MANGANESE(
        titleFa = "منگنز",
        baseRawPrice = 60_000_000L,
        processedMultiplier = 2.2,
        hardness = 2.0f,
        color = OreManganeseColor,
        unlockStage = 3,
        regionNoteFa = "کانی راهبردی صنایع فولاد و آلیاژ؛ ذخیره غنی ونارچ قم",
    ),
    GOLD(
        titleFa = "طلا",
        baseRawPrice = 180_000_000L,
        processedMultiplier = 2.4,
        hardness = 2.6f,
        color = OreGoldColor,
        unlockStage = 5,
        regionNoteFa = "نایاب‌ترین کانی امپراتوری معدنی با بیشترین ارزش فروش",
    ),
}

enum class MachineType(
    val titleFa: String,
    val roleFa: String,
    val basePrice: Long,
    val power: Int,
    val capacity: Int,
    val speed: Int,
    val fuelPerMin: Double,
    val repairCost: Long,
    val efficiency: Int,
    val extractionRatePerSec: Double,
    val haulRatePerSec: Double,
    val processingRatePerSec: Double,
    val wearPerMin: Double,
    val unlockStage: Int,
) {
    EXCAVATOR(
        titleFa = "بیل مکانیکی زنجیری",
        roleFa = "حفاری و استخراج مستقیم بلوک‌های سنگی",
        basePrice = 20_000_000_000L,
        power = 72,
        capacity = 58,
        speed = 46,
        fuelPerMin = 1.8,
        repairCost = 80_000_000L,
        efficiency = 78,
        extractionRatePerSec = 0.55,
        haulRatePerSec = 0.0,
        processingRatePerSec = 0.0,
        wearPerMin = 1.4,
        unlockStage = 1,
    ),
    CARGO_TRUCK(
        titleFa = "کامیون حمل سنگ",
        roleFa = "حمل سنگ از پله‌های استخراج به سنگ‌شکن",
        basePrice = 12_000_000_000L,
        power = 60,
        capacity = 68,
        speed = 70,
        fuelPerMin = 1.5,
        repairCost = 60_000_000L,
        efficiency = 74,
        extractionRatePerSec = 0.0,
        haulRatePerSec = 0.70,
        processingRatePerSec = 0.0,
        wearPerMin = 1.2,
        unlockStage = 1,
    ),
    LOADER(
        titleFa = "لودر",
        roleFa = "بارگیری سریع سنگ و باطله‌برداری جاده‌ها",
        basePrice = 18_000_000_000L,
        power = 76,
        capacity = 74,
        speed = 66,
        fuelPerMin = 2.0,
        repairCost = 75_000_000L,
        efficiency = 82,
        extractionRatePerSec = 0.42,
        haulRatePerSec = 0.50,
        processingRatePerSec = 0.0,
        wearPerMin = 1.3,
        unlockStage = 1,
    ),
    DOZER(
        titleFa = "بولدوزر",
        roleFa = "باطله‌برداری و هموارسازی پله‌های جدید",
        basePrice = 28_000_000_000L,
        power = 88,
        capacity = 64,
        speed = 50,
        fuelPerMin = 2.4,
        repairCost = 110_000_000L,
        efficiency = 85,
        extractionRatePerSec = 0.75,
        haulRatePerSec = 0.20,
        processingRatePerSec = 0.0,
        wearPerMin = 1.5,
        unlockStage = 2,
    ),
    CRUSHER(
        titleFa = "سنگ‌شکن",
        roleFa = "خردایش و فرآوری سنگ خام برای فروش گران‌تر",
        basePrice = 35_000_000_000L,
        power = 86,
        capacity = 84,
        speed = 62,
        fuelPerMin = 2.2,
        repairCost = 140_000_000L,
        efficiency = 88,
        extractionRatePerSec = 0.0,
        haulRatePerSec = 0.0,
        processingRatePerSec = 1.15,
        wearPerMin = 1.6,
        unlockStage = 2,
    ),
    DUMP_TRUCK(
        titleFa = "دامپتراک معدنی",
        roleFa = "حمل تناژ بسیار سنگین در معادن بزرگ",
        basePrice = 55_000_000_000L,
        power = 94,
        capacity = 98,
        speed = 58,
        fuelPerMin = 3.1,
        repairCost = 210_000_000L,
        efficiency = 92,
        extractionRatePerSec = 0.0,
        haulRatePerSec = 1.65,
        processingRatePerSec = 0.0,
        wearPerMin = 1.5,
        unlockStage = 3,
    ),
    CONVEYOR(
        titleFa = "نوار نقاله",
        roleFa = "انتقال پیوسته و کم‌مصرف مواد به کارخانه",
        basePrice = 42_000_000_000L,
        power = 68,
        capacity = 90,
        speed = 86,
        fuelPerMin = 0.8,
        repairCost = 160_000_000L,
        efficiency = 94,
        extractionRatePerSec = 0.0,
        haulRatePerSec = 0.85,
        processingRatePerSec = 0.90,
        wearPerMin = 0.9,
        unlockStage = 3,
    ),
    DRILL_RIG(
        titleFa = "دستگاه حفاری",
        roleFa = "شکستن صخره‌های سخت آهن، مس و طلا",
        basePrice = 68_000_000_000L,
        power = 97,
        capacity = 72,
        speed = 64,
        fuelPerMin = 3.0,
        repairCost = 260_000_000L,
        efficiency = 95,
        extractionRatePerSec = 1.90,
        haulRatePerSec = 0.0,
        processingRatePerSec = 0.0,
        wearPerMin = 1.8,
        unlockStage = 4,
    ),
    CRANE(
        titleFa = "جرثقیل",
        roleFa = "جابجایی بلوک‌های عظیم گرانیت و تجهیزات کارخانه",
        basePrice = 85_000_000_000L,
        power = 99,
        capacity = 92,
        speed = 72,
        fuelPerMin = 2.6,
        repairCost = 340_000_000L,
        efficiency = 97,
        extractionRatePerSec = 1.45,
        haulRatePerSec = 1.25,
        processingRatePerSec = 0.80,
        wearPerMin = 1.3,
        unlockStage = 5,
    ),
}

enum class WorkerRole(
    val titleFa: String,
    val benefitFa: String,
    val hireCost: Long,
    val dailyWage: Long,
    val productionBoost: Double,
    val fuelSaveBoost: Double,
    val repairSaveBoost: Double,
    val gradeBoost: Double,
) {
    OPERATOR(
        titleFa = "اپراتور ماشین‌آلات",
        benefitFa = "+۱۲٪ سرعت استخراج و حفاری",
        hireCost = 600_000_000L,
        dailyWage = 45_000_000L,
        productionBoost = 0.12,
        fuelSaveBoost = 0.0,
        repairSaveBoost = 0.0,
        gradeBoost = 0.0,
    ),
    DRIVER(
        titleFa = "راننده کامیون",
        benefitFa = "+۱۵٪ راندمان حمل و بارگیری",
        hireCost = 500_000_000L,
        dailyWage = 38_000_000L,
        productionBoost = 0.08,
        fuelSaveBoost = 0.05,
        repairSaveBoost = 0.0,
        gradeBoost = 0.0,
    ),
    ENGINEER(
        titleFa = "مهندس معدن",
        benefitFa = "−۱۰٪ هزینه تعمیر و استهلاک ماشین‌ها",
        hireCost = 1_100_000_000L,
        dailyWage = 85_000_000L,
        productionBoost = 0.05,
        fuelSaveBoost = 0.06,
        repairSaveBoost = 0.10,
        gradeBoost = 0.02,
    ),
    GEOLOGIST(
        titleFa = "زمین‌شناس",
        benefitFa = "+۶٪ عیار و ارزش کانی‌های استخراجی",
        hireCost = 1_300_000_000L,
        dailyWage = 95_000_000L,
        productionBoost = 0.04,
        fuelSaveBoost = 0.0,
        repairSaveBoost = 0.0,
        gradeBoost = 0.06,
    ),
    MANAGER(
        titleFa = "مدیر معدن",
        benefitFa = "+۱۰٪ بهره‌وری کل و درآمد قراردادها",
        hireCost = 2_200_000_000L,
        dailyWage = 150_000_000L,
        productionBoost = 0.14,
        fuelSaveBoost = 0.04,
        repairSaveBoost = 0.04,
        gradeBoost = 0.04,
    ),
}

data class StageSpec(
    val level: Int,
    val titleFa: String,
    val regionFa: String,
    val descriptionFa: String,
    val unlockCost: Long,
    val requiredExtractedTons: Double,
    val priceMultiplier: Double,
    val ores: List<OreType>,
    val unlockedMachines: List<MachineType>,
)

data class ContractSpec(
    val id: String,
    val titleFa: String,
    val oreType: OreType,
    val targetTons: Double,
    val rewardMoney: Long,
    val rewardXp: Int,
    val minStage: Int,
)

enum class MissionType {
    EXTRACT_IRON,
    LOAD_TRUCKS,
    BUY_EXCAVATOR,
    REPAIR_MACHINES,
    PRODUCE_COPPER,
    UNLOCK_BENCH,
    EARN_MONEY,
    EXTRACT_TOTAL,
    PROCESS_ORE,
}

object GameCatalog {
    val stages = listOf(
        StageSpec(
            level = 1,
            titleFa = "معدن کوچک سنگ",
            regionFa = "کوهپایه‌های یزد",
            descriptionFa = "شروع با یک بیل مکانیکی قدیمی، کامیون حمل سنگ و رگه‌های آهک و گرانیت.",
            unlockCost = 0L,
            requiredExtractedTons = 0.0,
            priceMultiplier = 1.0,
            ores = listOf(OreType.LIMESTONE, OreType.GRANITE),
            unlockedMachines = listOf(MachineType.EXCAVATOR, MachineType.CARGO_TRUCK, MachineType.LOADER),
        ),
        StageSpec(
            level = 2,
            titleFa = "معدن متوسط",
            regionFa = "ارتفاعات اصفهان",
            descriptionFa = "راه‌اندازی بولدوزر و سنگ‌شکن برای تولید صنعتی و آغاز استخراج سنگ آهن.",
            unlockCost = 12_000_000_000L,
            requiredExtractedTons = 40.0,
            priceMultiplier = 1.18,
            ores = listOf(OreType.LIMESTONE, OreType.GRANITE, OreType.IRON),
            unlockedMachines = listOf(MachineType.DOZER, MachineType.CRUSHER),
        ),
        StageSpec(
            level = 3,
            titleFa = "معدن آهن و منگنز",
            regionFa = "منطقه معدنی گل‌گهر و ونارچ",
            descriptionFa = "استخراج گسترده سنگ آهن، منگنز و سرب و روی با دامپتراک معدنی و نوار نقاله.",
            unlockCost = 45_000_000_000L,
            requiredExtractedTons = 140.0,
            priceMultiplier = 1.38,
            ores = listOf(OreType.IRON, OreType.MANGANESE, OreType.LEAD_ZINC, OreType.GRANITE),
            unlockedMachines = listOf(MachineType.DUMP_TRUCK, MachineType.CONVEYOR),
        ),
        StageSpec(
            level = 4,
            titleFa = "معدن مس",
            regionFa = "دره مس سرچشمه",
            descriptionFa = "بهره‌برداری از رگه‌های فیروزه‌ای مس و منگنز با دستگاه حفاری پیشرفته.",
            unlockCost = 110_000_000_000L,
            requiredExtractedTons = 320.0,
            priceMultiplier = 1.62,
            ores = listOf(OreType.COPPER, OreType.MANGANESE, OreType.IRON, OreType.LEAD_ZINC),
            unlockedMachines = listOf(MachineType.DRILL_RIG),
        ),
        StageSpec(
            level = 5,
            titleFa = "امپراتوری معدنی",
            regionFa = "فلات زرین ایران",
            descriptionFa = "اوج شکوفایی معدن‌داری: کشف رگه‌های طلا، جرثقیل عظیم و قراردادهای کلان.",
            unlockCost = 240_000_000_000L,
            requiredExtractedTons = 650.0,
            priceMultiplier = 1.95,
            ores = listOf(OreType.GOLD, OreType.MANGANESE, OreType.COPPER, OreType.IRON, OreType.LEAD_ZINC),
            unlockedMachines = listOf(MachineType.CRANE),
        ),
    )

    val contracts = listOf(
        ContractSpec("c_limestone_1", "تأمین سیمان یزد", OreType.LIMESTONE, 30.0, 2_500_000_000L, 120, 1),
        ContractSpec("c_granite_1", "سنگ نمای ساختمان‌سازی", OreType.GRANITE, 25.0, 4_200_000_000L, 180, 1),
        ContractSpec("c_iron_1", "قرارداد ذوب‌آهن", OreType.IRON, 45.0, 12_000_000_000L, 350, 2),
        ContractSpec("c_manganese_1", "تأمین منگنز آلیاژی", OreType.MANGANESE, 30.0, 22_000_000_000L, 520, 3),
        ContractSpec("c_lead_1", "صادرات کنسانتره سرب و روی", OreType.LEAD_ZINC, 35.0, 18_000_000_000L, 480, 3),
        ContractSpec("c_copper_1", "تأمین کارخانه مس", OreType.COPPER, 40.0, 34_000_000_000L, 700, 4),
        ContractSpec("c_gold_1", "قرارداد خزانه طلا", OreType.GOLD, 18.0, 55_000_000_000L, 1100, 5),
    )

    fun stageFor(level: Int): StageSpec =
        stages.firstOrNull { it.level == level } ?: stages.first()

    fun machineBuyPrice(type: MachineType, ownedCount: Int): Long {
        val factor = Math.pow(1.22, ownedCount.coerceAtLeast(0).toDouble())
        return (type.basePrice * factor).toLong()
    }

    fun machineUpgradePrice(type: MachineType, currentLevel: Int): Long {
        val factor = Math.pow(1.48, (currentLevel - 1).coerceAtLeast(0).toDouble())
        return ((type.basePrice * 0.48) * factor).toLong()
    }

    fun buildingUpgradeCost(base: Long, currentLevel: Int): Long {
        return (base * Math.pow(1.65, (currentLevel - 1).coerceAtLeast(0).toDouble())).toLong()
    }

    fun oreUnitPrice(type: OreType, stageLevel: Int, marketMultiplier: Double, processed: Boolean): Long {
        val stageMult = stageFor(stageLevel).priceMultiplier
        val procMult = if (processed) type.processedMultiplier else 1.0
        return (type.baseRawPrice * stageMult * marketMultiplier * procMult).toLong()
    }
}
