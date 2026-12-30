package com.example.game

enum class AppLanguage(val code: String, val nativeName: String) {
    ENGLISH("en", "English"),
    BENGALI("bn", "বাংলা")
}

data class LocalizedStrings(
    val appTitle: String,
    val tagline: String,
    val resumeColony: String,
    val launchNewColony: String,
    val highScores: String,
    val settings: String,
    val selectDifficulty: String,
    val diffExplorer: String,
    val diffExplorerDesc: String,
    val diffCommander: String,
    val diffCommanderDesc: String,
    val diffPioneer: String,
    val diffPioneerDesc: String,
    val navSector: String,
    val navBuild: String,
    val navTech: String,
    val navCrew: String,
    val navLog: String,
    val dashboardTitle: String,
    val dashboardAlert: String,
    val power: String,
    val oxygen: String,
    val water: String,
    val food: String,
    val ore: String,
    val science: String,
    val credits: String,
    val low: String,
    val trendsTitle: String,
    val close: String,
    val cancel: String,
    val startMission: String,
    val soundEffects: String,
    val hapticsFeedback: String,
    val languageLabel: String,
    val replayTutorial: String,
    val noHighScoresYet: String,
    val scorePts: String,
    val victoryBadge: String,
    val evacuatedBadge: String,
    val skip: String,
    val next: String,
    val gotIt: String,
    val onboardingSteps: List<Pair<String, String>>,
    val placingPrefix: String,
    val tapEmptyHint: String,
    val autoSaveNote: String,
    val colonyNameLabel: String,
    val colonyNamePlaceholder: String,
    val missionObjectives: String,
    val colonistRoster: String,
    val researchDivision: String,
    val telemetryLog: String,
    val clearAll: String,
    // Round 2 additions
    val powerOn: String,
    val powerOff: String,
    val poweredOffBadge: String,
    val alwaysOnLabel: String,
    val repairAll: String,
    val repairOne: String,
    val upgradeLabel: String,
    val salvageLabel: String,
    val integrityLabel: String,
    val assignCrewTitle: String,
    val unassign: String,
    val standbyLabel: String,
    val assignedToPrefix: String,
    val specialtyBoostLabel: String,
    val crewBoostLabel: String,
    val achievementsTitle: String,
    val medalsEarnedLabel: String,
    val colonyStatusTitle: String,
    val settlersLabel: String,
    val moraleLabel: String,
    val scoreLabel: String,
    val orderSupplyPod: String,
    val supplyPodReadyIn: String,
    val supplyPodContents: String,
    val placeOnGrid: String,
    val insufficient: String,
    val unlockedLabel: String,
    val doneLabel: String,
    val bonusPrefix: String,
    val bestOnPrefix: String,
    val activeStructures: String,
    val noActiveStructures: String,
    val reserveLabel: String,
    val historySuffix: String,
    val perSolUnit: String,
    val baseLabel: String,
    val alertSuffix: String,
    val victoryTitle: String,
    val evacuatedTitle: String,
    val continueExpanding: String,
    val startNewColony: String,
    val arrivedSolPrefix: String,
    val hpLabel: String,
    val mrlLabel: String,
    val housingLabel: String,
    val capLabel: String,
    val buildEnergyAction: String,
    val buildMoxieAction: String,
    val buildIceAction: String,
    val buildHydroAction: String,
    val sectorLabel: String,
    val tapToAssignHint: String
)

object ColonyStrings {
    val english = LocalizedStrings(
        appTitle = "ARES COLONY",
        tagline = "Establish humanity's first self-sustaining settlement on Mars.",
        resumeColony = "Resume Colony",
        launchNewColony = "Launch New Colony",
        highScores = "High Scores",
        settings = "Settings",
        selectDifficulty = "Select Mission Difficulty",
        diffExplorer = "Explorer",
        diffExplorerDesc = "Extra supplies, mild storms, 0.85x score",
        diffCommander = "Commander",
        diffCommanderDesc = "Balanced Martian survival, 1.0x score",
        diffPioneer = "Pioneer",
        diffPioneerDesc = "Lean reserves, harsh storms, 1.4x score",
        navSector = "Sector",
        navBuild = "Build",
        navTech = "Tech",
        navCrew = "Crew",
        navLog = "Log",
        dashboardTitle = "COLONY VITAL DASHBOARD",
        dashboardAlert = "LIFE SUPPORT • ALERT",
        power = "POWER",
        oxygen = "OXYGEN",
        water = "WATER",
        food = "FOOD",
        ore = "ORE",
        science = "SCI",
        credits = "CR",
        low = "LOW",
        trendsTitle = "RESOURCE TRENDS (SOL HISTORY)",
        close = "Close",
        cancel = "Cancel",
        startMission = "Launch Mission",
        soundEffects = "Sound Effects",
        hapticsFeedback = "Haptic Feedback",
        languageLabel = "Language / ভাষা",
        replayTutorial = "Replay Onboarding Guide",
        noHighScoresYet = "No completed or logged missions yet. Launch a colony to climb the board!",
        scorePts = "PTS",
        victoryBadge = "VICTORY",
        evacuatedBadge = "EVACUATED",
        skip = "Skip",
        next = "Next",
        gotIt = "Let's Build",
        onboardingSteps = listOf(
            "Vital Life-Support Dashboard" to "Track Power, Oxygen, Water, and Food live here. Tap any card to inspect active producers and consumers or jump straight to building.",
            "Living Martian Sector Grid" to "Tap empty tiles to build quickly. Look for glowing Ice Veins, Ore Deposits, and Basalt Ridges for a +50% production bonus!",
            "Power Toggles & Crew Synergy" to "Switch non-essential buildings OFF during storms and assign colonists to matching specialty buildings for a +30% output boost.",
            "Tech, Supply Pods & Medals" to "Research breakthroughs in Tech, dispatch orbital Supply Pods in Crew, repair damaged domes in one tap, and earn all 8 colony medals."
        ),
        placingPrefix = "PLACING:",
        tapEmptyHint = "Tap any empty Martian sector",
        autoSaveNote = "Auto-saves locally on device every Sol",
        colonyNameLabel = "Colony Name",
        colonyNamePlaceholder = "Ares Prime",
        missionObjectives = "MISSION OBJECTIVES",
        colonistRoster = "COLONIST ROSTER",
        researchDivision = "RESEARCH DIVISION",
        telemetryLog = "MISSION TELEMETRY LOG",
        clearAll = "Clear",
        powerOn = "Power ON",
        powerOff = "Power OFF",
        poweredOffBadge = "OFF",
        alwaysOnLabel = "Always On",
        repairAll = "Repair All",
        repairOne = "Fix",
        upgradeLabel = "Upgrade",
        salvageLabel = "Salvage",
        integrityLabel = "Integrity",
        assignCrewTitle = "CREW ASSIGNMENT",
        unassign = "Standby",
        standbyLabel = "Standby",
        assignedToPrefix = "Assigned:",
        specialtyBoostLabel = "+30%",
        crewBoostLabel = "+15%",
        achievementsTitle = "ACHIEVEMENT MEDALS",
        medalsEarnedLabel = "Unlocked",
        colonyStatusTitle = "COLONY STATUS",
        settlersLabel = "Settlers",
        moraleLabel = "Morale",
        scoreLabel = "Score",
        orderSupplyPod = "Order Supply Pod",
        supplyPodReadyIn = "Supply Pod Ready in",
        supplyPodContents = "+55 Ore, +35 H₂O/Food",
        placeOnGrid = "Place on Grid",
        insufficient = "Insufficient",
        unlockedLabel = "Unlocked",
        doneLabel = "DONE",
        bonusPrefix = "Bonus: +50% on",
        bestOnPrefix = "Best on",
        activeStructures = "ACTIVE STRUCTURES",
        noActiveStructures = "No structures currently affect",
        reserveLabel = "Reserve",
        historySuffix = "HISTORY",
        perSolUnit = "/ Sol",
        baseLabel = "base",
        alertSuffix = "ALERT",
        victoryTitle = "Self-Sustaining Mars!",
        evacuatedTitle = "Colony Evacuated",
        continueExpanding = "Continue Expanding",
        startNewColony = "Start New Colony",
        arrivedSolPrefix = "Sol",
        hpLabel = "HP",
        mrlLabel = "MRL",
        housingLabel = "Housing",
        capLabel = "Cap",
        buildEnergyAction = "Build Energy",
        buildMoxieAction = "Build MOXIE",
        buildIceAction = "Build Extractors",
        buildHydroAction = "Build Farms",
        sectorLabel = "Sector",
        tapToAssignHint = "Tap crew to assign (+30% match / +15%)"
    )

    val bengali = LocalizedStrings(
        appTitle = "অ্যারেস কলোনি",
        tagline = "মঙ্গল গ্রহে মানুষের প্রথম স্বয়ংসম্পূর্ণ বসতি গড়ে তুলুন।",
        resumeColony = "কলোনি চালিয়ে যান",
        launchNewColony = "নতুন কলোনি শুরু করুন",
        highScores = "হাই স্কোর",
        settings = "সেটিংস",
        selectDifficulty = "মিশনের কঠিনতা নির্বাচন করুন",
        diffExplorer = "এক্সপ্লোরার (সহজ)",
        diffExplorerDesc = "বেশি রিসোর্স, হালকা ঝড়, ০.৮৫x স্কোর",
        diffCommander = "কমান্ডার (মাঝারি)",
        diffCommanderDesc = "ব্যালেন্সড মঙ্গল সার্ভাইভাল, ১.০x স্কোর",
        diffPioneer = "পায়োনিয়ার (কঠিন)",
        diffPioneerDesc = "কম রিজার্ভ, তীব্র ঝড়, ১.৪x স্কোর",
        navSector = "সেক্টর",
        navBuild = "বিল্ড",
        navTech = "টেক",
        navCrew = "ক্রু",
        navLog = "লগ",
        dashboardTitle = "কলোনি ভাইটাল ড্যাশবোর্ড",
        dashboardAlert = "লাইফ সাপোর্ট • সতর্কতা",
        power = "পাওয়ার",
        oxygen = "অক্সিজেন",
        water = "পানি",
        food = "খাদ্য",
        ore = "আকরিক",
        science = "বিজ্ঞান",
        credits = "ক্রেডিট",
        low = "কম",
        trendsTitle = "রিসোর্স ট্রেন্ড চার্ট (সোল ইতিহাস)",
        close = "বন্ধ করুন",
        cancel = "বাতিল",
        startMission = "মিশন শুরু করুন",
        soundEffects = "সাউন্ড ইফেক্ট",
        hapticsFeedback = "ভাইব্রেশন ফিডব্যাক",
        languageLabel = "ভাষা / Language",
        replayTutorial = "টিউটোরিয়াল আবার দেখুন",
        noHighScoresYet = "এখনো কোনো স্কোর সংরক্ষিত হয়নি। নতুন কলোনি শুরু করে রেকর্ড গড়ুন!",
        scorePts = "পয়েন্ট",
        victoryBadge = "বিজয়",
        evacuatedBadge = "পরিত্যক্ত",
        skip = "এড়িয়ে যান",
        next = "পরবর্তী",
        gotIt = "শুরু করি",
        onboardingSteps = listOf(
            "ভাইটাল লাইফ-সাপোর্ট ড্যাশবোর্ড" to "এখানে পাওয়ার, অক্সিজেন, পানি ও খাদ্যের লাইভ অবস্থা দেখুন। যেকোনো কার্ডে ট্যাপ করলে বিস্তারিত উৎপাদন/খরচের হিসাব খুলবে।",
            "জীবন্ত মার্টিন সেক্টর গ্রিড" to "খালি টাইলসে ট্যাপ করে বিল্ডিং বানান। বরফ, আকরিক ও ব্যাসাল্ট রিজের ওপর +৫০% বেশি উৎপাদন বোনাস পাবেন!",
            "পাওয়ার সুইচ ও ক্রু সিনার্জি" to "ঝড়ের সময় অপ্রয়োজনীয় বিল্ডিং বন্ধ রাখুন এবং বিশেষজ্ঞ ক্রু নিয়োগ করে +৩০% অতিরিক্ত উৎপাদন নিন।",
            "টেক, সাপ্লাই পড ও মেডেল" to "টেক ট্যাবে গবেষণা করুন, ক্রু ট্যাবে সাপ্লাই পড আনুন, এক ট্যাপে সব ক্ষতিগ্রস্ত ডোম সারান এবং ৮টি মেডেল অর্জন করুন।"
        ),
        placingPrefix = "বসানো হচ্ছে:",
        tapEmptyHint = "যেকোনো খালি সেক্টরে ট্যাপ করুন",
        autoSaveNote = "প্রতি সোলে আপনার প্রোগ্রেস অটোমেটিক ফোনে সেভ হয়",
        colonyNameLabel = "কলোনির নাম",
        colonyNamePlaceholder = "Ares Prime",
        missionObjectives = "মিশন লক্ষ্যসমূহ",
        colonistRoster = "কলোনিস্ট তালিকা",
        researchDivision = "রিসার্চ বিভাগ",
        telemetryLog = "মিশন টেলিমেট্রি লগ",
        clearAll = "মুছুন",
        powerOn = "চালু করুন",
        powerOff = "বন্ধ করুন",
        poweredOffBadge = "বন্ধ",
        alwaysOnLabel = "সর্বদা চালু",
        repairAll = "সব সারান",
        repairOne = "সারান",
        upgradeLabel = "আপগ্রেড",
        salvageLabel = "ভাঙুন",
        integrityLabel = "অবস্থা",
        assignCrewTitle = "ক্রু নিয়োগ",
        unassign = "বিরতি",
        standbyLabel = "প্রস্তুত",
        assignedToPrefix = "দায়িত্ব:",
        specialtyBoostLabel = "+৩০%",
        crewBoostLabel = "+১৫%",
        achievementsTitle = "অ্যাচিভমেন্ট মেডেল",
        medalsEarnedLabel = "অর্জিত",
        colonyStatusTitle = "কলোনির অবস্থা",
        settlersLabel = "বসতিবাসী",
        moraleLabel = "মনোবল",
        scoreLabel = "স্কোর",
        orderSupplyPod = "সাপ্লাই পড আনুন",
        supplyPodReadyIn = "পরবর্তী সাপ্লাই পড:",
        supplyPodContents = "+৫৫ আকরিক, +৩৫ পানি/খাদ্য",
        placeOnGrid = "গ্রিডে বসান",
        insufficient = "অপর্যাপ্ত",
        unlockedLabel = "আনলকড",
        doneLabel = "সম্পন্ন",
        bonusPrefix = "বোনাস: +৫০% এখানে:",
        bestOnPrefix = "সেরা স্থান:",
        activeStructures = "সক্রিয় স্থাপনা",
        noActiveStructures = "কোনো স্থাপনা প্রভাব ফেলছে না:",
        reserveLabel = "রিজার্ভ",
        historySuffix = "ইতিহাস",
        perSolUnit = "/ সোল",
        baseLabel = "বেস",
        alertSuffix = "সতর্কতা",
        victoryTitle = "স্বয়ংসম্পূর্ণ মঙ্গল কলোনি!",
        evacuatedTitle = "কলোনি পরিত্যক্ত",
        continueExpanding = "আরও প্রসারিত করুন",
        startNewColony = "নতুন কলোনি শুরু করুন",
        arrivedSolPrefix = "সোল",
        hpLabel = "স্বাস্থ্য",
        mrlLabel = "মনোবল",
        housingLabel = "আবাসন",
        capLabel = "ক্ষমতা",
        buildEnergyAction = "বিদ্যুৎ বানান",
        buildMoxieAction = "মক্সি বানান",
        buildIceAction = "বরফ ড্রিল বানান",
        buildHydroAction = "ফার্ম বানান",
        sectorLabel = "সেক্টর",
        tapToAssignHint = "ক্রু ট্যাপ করে নিয়োগ দিন (+৩০% মিল / +১৫%)"
    )

    fun of(language: AppLanguage): LocalizedStrings = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.BENGALI -> bengali
    }

    fun buildingName(type: BuildingType, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) type.displayName else when (type) {
        BuildingType.COMMAND_HUB -> "কমান্ড হাব"
        BuildingType.SOLAR_ARRAY -> "সোলার অ্যারে"
        BuildingType.WIND_TURBINE -> "উইন্ড টারবাইন"
        BuildingType.BATTERY_BANK -> "ব্যাটারি ব্যাংক"
        BuildingType.MOXIE_PLANT -> "মক্সি প্ল্যান্ট"
        BuildingType.ICE_EXTRACTOR -> "আইস এক্সট্রাক্টর"
        BuildingType.HYDROPONICS -> "হাইড্রোপনিক্স"
        BuildingType.REGOLITH_MINE -> "রেগোলিথ মাইন"
        BuildingType.RESEARCH_LAB -> "রিসার্চ ল্যাব"
        BuildingType.LAUNCH_PAD -> "লঞ্চ প্যাড"
        BuildingType.HAB_DOME -> "হ্যাবিট্যাট ডোম"
        BuildingType.REC_DOME -> "বায়োস্ফিয়ার পার্ক"
    }

    fun buildingDesc(type: BuildingType, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) type.description else when (type) {
        BuildingType.COMMAND_HUB -> "কেন্দ্রীয় লাইফ-সাপোর্ট কোর ও মিশন রিলে।"
        BuildingType.SOLAR_ARRAY -> "উচ্চ-দক্ষতার সোলার প্যানেল। ধূলিঝড়ে উৎপাদন কমে।"
        BuildingType.WIND_TURBINE -> "ঝড়-সহনশীল টারবাইন। ধূলিঝড়ে বিদ্যুৎ উৎপাদন বাড়ে!"
        BuildingType.BATTERY_BANK -> "+১২০ MW গ্রিড স্টোরেজ ও ব্যাকআপ রিজার্ভ যোগ করে।"
        BuildingType.MOXIE_PLANT -> "মঙ্গলের CO₂ থেকে শ্বাসযোগ্য অক্সিজেন তৈরি করে।"
        BuildingType.ICE_EXTRACTOR -> "মাটির নিচ থেকে বরফ তুলে বিশুদ্ধ পানি সংগ্রহ করে।"
        BuildingType.HYDROPONICS -> "LED গ্রিনহাউসে তাজা ফসল ও খাদ্য উৎপাদন করে।"
        BuildingType.REGOLITH_MINE -> "নির্মাণ ও রপ্তানির জন্য আয়রন আকরিক উত্তোলন করে।"
        BuildingType.RESEARCH_LAB -> "নতুন প্রযুক্তি আনলক করতে বিজ্ঞান পয়েন্ট তৈরি করে।"
        BuildingType.LAUNCH_PAD -> "আকরিক রপ্তানি করে ক্রেডিট ও অরবিটাল ট্রেড চালু করে।"
        BuildingType.HAB_DOME -> "+৮ জন কলোনিস্টের থাকার জন্য চাপযুক্ত ডোম।"
        BuildingType.REC_DOME -> "বোটানিক্যাল উদ্যান যা ক্রুদের মনোবল ব্যাপক বাড়ায়।"
    }

    fun categoryLabel(category: BuildingCategory, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) category.label else when (category) {
        BuildingCategory.LIFE_SUPPORT -> "লাইফ সাপোর্ট"
        BuildingCategory.ENERGY -> "শক্তি"
        BuildingCategory.INDUSTRY -> "শিল্প"
        BuildingCategory.HABITAT -> "আবাসন"
    }

    fun terrainLabel(terrain: TerrainType, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) terrain.label else when (terrain) {
        TerrainType.REGOLITH -> "রেগোলিথ"
        TerrainType.ICE_VEIN -> "বরফের স্তর"
        TerrainType.ORE_DEPOSIT -> "আকরিক খনি"
        TerrainType.RIDGE -> "ব্যাসাল্ট রিজ"
    }

    fun terrainHint(terrain: TerrainType, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) terrain.bonusHint else when (terrain) {
        TerrainType.REGOLITH -> "সাধারণ ভূমি"
        TerrainType.ICE_VEIN -> "+৫০% আইস এক্সট্রাক্টর বোনাস"
        TerrainType.ORE_DEPOSIT -> "+৫০% রেগোলিথ মাইন বোনাস"
        TerrainType.RIDGE -> "+৫০% উইন্ড টারবাইন বোনাস"
    }

    fun weatherLabel(weather: WeatherState, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) weather.displayName else when (weather) {
        WeatherState.CLEAR -> "পরিষ্কার আকাশ"
        WeatherState.DUST_STORM -> "ধূলিঝড়"
        WeatherState.SOLAR_FLARE -> "সোলার সার্জ"
        WeatherState.COLD_SNAP -> "তীব্র শৈত্যপ্রবাহ"
    }

    fun roleTitle(role: ColonistRole, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) role.title else when (role) {
        ColonistRole.ENGINEER -> "ইঞ্জিনিয়ার"
        ColonistRole.BOTANIST -> "বোটানিস্ট"
        ColonistRole.SCIENTIST -> "বিজ্ঞানী"
        ColonistRole.GEOLOGIST -> "ভূতত্ত্ববিদ"
        ColonistRole.MEDIC -> "চিকিৎসক"
    }

    fun resourceLabel(resource: ResourceType, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) resource.label else when (resource) {
        ResourceType.POWER -> "পাওয়ার"
        ResourceType.OXYGEN -> "অক্সিজেন"
        ResourceType.WATER -> "পানি"
        ResourceType.FOOD -> "খাদ্য"
        ResourceType.ORE -> "আকরিক"
        ResourceType.SCIENCE -> "বিজ্ঞান"
        ResourceType.CREDITS -> "ক্রেডিট"
    }

    fun techName(tech: TechUpgrade, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) tech.name else when (tech.id) {
        "solar_concentration" -> "পেরভস্কাইট অপটিক্স"
        "closed_loop_life" -> "ক্লোজড-লুপ স্ক্রাবার"
        "hydro_leds" -> "স্পেকট্রাম হাইড্রোপনিক্স"
        "deep_core_drills" -> "প্লাজমা বোরহেড"
        "reinforced_domes" -> "ব্যাসাল্ট শিল্ডিং"
        "orbital_trade" -> "অরবিটাল ফ্রেট নেটওয়ার্ক"
        else -> tech.name
    }

    fun techDesc(tech: TechUpgrade, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) tech.description else when (tech.id) {
        "solar_concentration" -> "উন্নত সোলার ফিল্ম সোলার অ্যারের উৎপাদন +৩৫% বাড়ায়।"
        "closed_loop_life" -> "বায়ু ও পানি রিসাইক্লিং করে মক্সি ও আইস ড্রিলের উৎপাদন +৩০% বাড়ায়।"
        "hydro_leds" -> "বিশেষ LED আলো হাইড্রোপনিক্সের খাদ্য উৎপাদন +৪০% বাড়ায়।"
        "deep_core_drills" -> "থার্মাল এক্সকাভেটর রেগোলিথ মাইনের আকরিক +৪৫% বাড়ায়।"
        "reinforced_domes" -> "সব স্থাপনা মজবুত করে ঝড় ও ফ্লেয়ারের ক্ষতি ৬০% কমায়।"
        "orbital_trade" -> "লঞ্চ প্যাড +৬০% বেশি ক্রেডিট দেয় ও সাপ্লাই পডের দাম ৩৫% কমে।"
        else -> tech.description
    }

    fun techEffect(tech: TechUpgrade, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) tech.effectLabel else when (tech.id) {
        "solar_concentration" -> "+৩৫% সোলার পাওয়ার"
        "closed_loop_life" -> "+৩০% অক্সিজেন ও পানি"
        "hydro_leds" -> "+৪০% খাদ্য উৎপাদন"
        "deep_core_drills" -> "+৪৫% আকরিক উত্তোলন"
        "reinforced_domes" -> "-৬০% ঝড়ের ক্ষতি"
        "orbital_trade" -> "+৬০% ট্রেড ক্রেডিট"
        else -> tech.effectLabel
    }

    fun missionTitle(goal: MissionGoal, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) goal.title else when (goal.id) {
        "first_outpost" -> "গ্রিড প্রতিষ্ঠা করুন"
        "crew_dozen" -> "ক্রমবর্ধমান বসতি"
        "science_spark" -> "মঙ্গলীয় উদ্ভাবন"
        "orbital_link" -> "অরবিটাল রপ্তানিকারক"
        "self_sustaining" -> "স্বয়ংসম্পূর্ণ মঙ্গল"
        else -> goal.title
    }

    fun missionDesc(goal: MissionGoal, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) goal.description else when (goal.id) {
        "first_outpost" -> "সেক্টরে অন্তত ৭টি স্থাপনা চালু রাখুন।"
        "crew_dozen" -> "১২ জন কলোনিস্টের বসতি গড়ে তুলুন।"
        "science_spark" -> "যেকোনো ২টি গবেষণা প্রযুক্তি আনলক করুন।"
        "orbital_link" -> "একটি লঞ্চ প্যাড বানান ও সোল ১২ পর্যন্ত টিকে থাকুন।"
        "self_sustaining" -> "২০ জন কলোনিস্ট, ৭৫%+ মনোবল ও ৪টি টেক আনলক করুন।"
        else -> goal.description
    }

    fun achievementTitle(medal: AchievementMedal, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) medal.title else when (medal.id) {
        "first_expansion" -> "সেক্টর আর্কিটেক্ট"
        "storm_survivor" -> "ডাস্ট ওয়াকার"
        "green_thumb" -> "লাল গ্রহের কৃষক"
        "master_builder" -> "এমকে.৩ ইঞ্জিনিয়ারিং"
        "efficiency_master" -> "সর্বোচ্চ সিনার্জি"
        "deep_thinker" -> "উদ্ভাবনী মন"
        "full_crew" -> "বর্ধনশীল শহর"
        "mars_legend" -> "মঙ্গল কিংবদন্তি"
        else -> medal.title
    }

    fun achievementDesc(medal: AchievementMedal, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) medal.description else when (medal.id) {
        "first_expansion" -> "একসাথে ৮টি স্থাপনা চালু রাখুন।"
        "storm_survivor" -> "প্রথম মঙ্গলীয় ঝড় মোকাবেলা করে টিকে থাকুন।"
        "green_thumb" -> "২টি বা তার বেশি হাইড্রোপনিক্স ডোম চালান।"
        "master_builder" -> "যেকোনো স্থাপনা টিয়ার ৩-এ আপগ্রেড করুন।"
        "efficiency_master" -> "৩ জন ক্রুকে তাদের পছন্দের স্থাপনায় নিয়োগ দিন।"
        "deep_thinker" -> "৩টি গবেষণা প্রযুক্তি আনলক করুন।"
        "full_crew" -> "১৫ জন বা তার বেশি কলোনিস্ট স্বাগত জানান।"
        "mars_legend" -> "মঙ্গল গ্রহে স্বয়ংসম্পূর্ণ বিজয় অর্জন করুন।"
        else -> medal.description
    }

    fun eventSeverity(severity: String, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) severity else when (severity) {
        "WEATHER" -> "আবহাওয়া"
        "DISCOVERY" -> "আবিষ্কার"
        "OPPORTUNITY" -> "সুযোগ"
        "MORALE" -> "মনোবল"
        "ALERT" -> "সতর্কতা"
        else -> severity
    }

    fun eventTitle(event: ActiveColonyEvent, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) event.title else when (event.id) {
        "dust_front" -> "ধূলিঝড় আসছে"
        "subsurface_aquifer" -> "মাটির নিচে বরফ স্তর"
        "earth_grant" -> "পৃথিবী থেকে সরাসরি সম্প্রচার"
        "hydro_bloom" -> "গ্রিনহাউসে বাম্পার ফলন"
        "solar_flare" -> "সোলার ফ্লেয়ার সতর্কতা"
        "salvage_rover" -> "পুরনো প্রোবের সিগন্যাল"
        else -> event.title
    }

    fun eventDesc(event: ActiveColonyEvent, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) event.description else when (event.id) {
        "dust_front" -> "স্যাটেলাইট একটি ঘন ধূলিঝড় আসতে দেখছে। সোলার কমে যাবে তবে উইন্ড টারবাইন বেশি বিদ্যুৎ দেবে।"
        "subsurface_aquifer" -> "উত্তর সেক্টরের নিচে বিশুদ্ধ বরফের স্তর পাওয়া গেছে। পানি তুলুন অথবা নমুনা নিয়ে গবেষণা করুন।"
        "earth_grant" -> "আপনার কলোনির দৃশ্য পৃথিবীতে ভাইরাল হয়েছে! স্পনসররা বিশেষ বোনাস প্যাকেজ দিচ্ছে।"
        "hydro_bloom" -> "চমৎকার CO₂ ভারসাম্যের কারণে হাইড্রোপনিক্সে প্রত্যাশার চেয়ে বেশি ফসল হয়েছে।"
        "solar_flare" -> "সোলার অবজারভেটরি তীব্র ফ্লেয়ার শনাক্ত করেছে। আশ্রয় নিলে মনোবল সামান্য কমবে তবে গ্রিড সুরক্ষিত থাকবে।"
        "salvage_rover" -> "১২ কিমি পূর্বে বালিয়াড়িতে চাপা পড়া একটি পুরনো প্রোব থেকে সিগন্যাল আসছে।"
        else -> event.description
    }

    fun eventChoiceLabel(choice: EventChoice, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) choice.label else when (choice.id) {
        "hunker_down" -> "ডোম সিল ও শক্তিশালী করুন"
        "harvest_wind" -> "ঝোড়ো হাওয়া কাজে লাগান"
        "pump_water" -> "পানির মজুদ তুলুন"
        "study_core" -> "জীবাণুর নমুনা বিশ্লেষণ করুন"
        "cash_grant" -> "অর্থায়ন গ্রহণ করুন"
        "hardware_drop" -> "অ্যালয় ও রেশন আনান"
        "feast" -> "ফসল উৎসব পালন করুন"
        "preserve" -> "অতিরিক্ত ফসল সংরক্ষণ করুন"
        "full_shield" -> "হাবের ভেতর আশ্রয় নিন"
        "boost_panels" -> "সোলার প্যানেল ওভারক্লক করুন"
        "salvage_parts" -> "টাইটানিয়াম ফ্রেম সংগ্রহ করুন"
        "restore_beacon" -> "আর্কাইভ ডেটা ডাউনলোড করুন"
        else -> choice.label
    }

    fun eventChoiceSummary(choice: EventChoice, lang: AppLanguage): String = if (lang == AppLanguage.ENGLISH) choice.summary else when (choice.id) {
        "hunker_down" -> "-২০ আকরিক, স্থাপনায় +৫% মেরামত"
        "harvest_wind" -> "বিনামূল্যে, +৩৫ MW, সামান্য ক্ষতি (-৮%)"
        "pump_water" -> "+৪৫ পানি, +২৫ আকরিক"
        "study_core" -> "+৩২ বিজ্ঞান, +৮ মনোবল"
        "cash_grant" -> "+১৮০ ক্রেডিট, +৫ মনোবল"
        "hardware_drop" -> "+৫৫ আকরিক, +৩০ খাদ্য"
        "feast" -> "+১৪ মনোবল, +২০ খাদ্য"
        "preserve" -> "+৫০ খাদ্য, +৬০ ক্রেডিট"
        "full_shield" -> "-৬ মনোবল, +১২ বিজ্ঞান"
        "boost_panels" -> "+৪৫ MW, +২০ ক্রেডিট, -৭% ক্ষতি"
        "salvage_parts" -> "+৪৮ আকরিক, +১৫ বিজ্ঞান"
        "restore_beacon" -> "+৩৮ বিজ্ঞান, +৮৫ ক্রেডিট"
        else -> choice.summary
    }
}
