package com.example.game

object ColonyCatalog {
    const val GRID_ROWS = 6
    const val GRID_COLS = 5
    const val SOL_DURATION_SECONDS = 12f

    val buildableTypes: List<BuildingType> = BuildingType.entries.filter { it != BuildingType.COMMAND_HUB }

    val techTree: List<TechUpgrade> = listOf(
        TechUpgrade(
            id = "solar_concentration",
            name = "Perovskite Optics",
            description = "Concentrated solar films increase Solar Array output by +35%.",
            scienceCost = 35,
            effectLabel = "+35% Solar Power"
        ),
        TechUpgrade(
            id = "closed_loop_life",
            name = "Closed-Loop Scrubbers",
            description = "Recycles dome air and water, boosting MOXIE and Ice Extractor yields +30%.",
            scienceCost = 45,
            effectLabel = "+30% O₂ & Water"
        ),
        TechUpgrade(
            id = "hydro_leds",
            name = "Spectrum Hydroponics",
            description = "Tuned LED growth cycles increase Hydroponics food yield by +40%.",
            scienceCost = 55,
            effectLabel = "+40% Food Yield"
        ),
        TechUpgrade(
            id = "deep_core_drills",
            name = "Plasma Boreheads",
            description = "Thermal excavators increase Regolith Mine ore output by +45%.",
            scienceCost = 65,
            effectLabel = "+45% Ore Mining"
        ),
        TechUpgrade(
            id = "reinforced_domes",
            name = "Basalt Shielding",
            description = "Hardens all structures to reduce storm and flare wear by 60%.",
            scienceCost = 80,
            effectLabel = "-60% Storm Wear"
        ),
        TechUpgrade(
            id = "orbital_trade",
            name = "Orbital Freight Network",
            description = "Launch Pads earn +60% Credits and Supply Pods cost 35% less.",
            scienceCost = 100,
            effectLabel = "+60% Trade Credits"
        )
    )

    val missionGoals: List<MissionGoal> = listOf(
        MissionGoal(
            id = "first_outpost",
            title = "Establish Grid",
            description = "Operate at least 7 structures across the sector.",
            rewardCredits = 120,
            rewardOre = 45,
            isComplete = { s -> s.tiles.count { it.building != null } >= 7 }
        ),
        MissionGoal(
            id = "crew_dozen",
            title = "Growing Settlement",
            description = "Reach a thriving population of 12 colonists.",
            rewardCredits = 160,
            rewardOre = 55,
            isComplete = { s -> s.population >= 12 }
        ),
        MissionGoal(
            id = "science_spark",
            title = "Martian Breakthrough",
            description = "Unlock any 2 research technologies.",
            rewardCredits = 200,
            rewardOre = 60,
            isComplete = { s -> s.unlockedTechIds.size >= 2 }
        ),
        MissionGoal(
            id = "orbital_link",
            title = "Orbital Exporter",
            description = "Construct a Launch Pad and survive to Sol 12.",
            rewardCredits = 240,
            rewardOre = 80,
            isComplete = { s -> s.sol >= 12 && s.tiles.any { it.building == BuildingType.LAUNCH_PAD } }
        ),
        MissionGoal(
            id = "self_sustaining",
            title = "Self-Sustaining Mars",
            description = "Reach 20 colonists with 75%+ Morale and 4 Techs.",
            rewardCredits = 500,
            rewardOre = 150,
            isComplete = { s -> s.population >= 20 && s.morale >= 75.0 && s.unlockedTechIds.size >= 4 }
        )
    )

    val achievements: List<AchievementMedal> = listOf(
        AchievementMedal(
            id = "first_expansion",
            title = "Sector Architect",
            description = "Operate 8 structures simultaneously.",
            accent = com.example.ui.theme.MarsCoral,
            isUnlocked = { s -> s.tiles.count { it.building != null } >= 8 }
        ),
        AchievementMedal(
            id = "storm_survivor",
            title = "Dust Walker",
            description = "Weather and clear your first Martian storm.",
            accent = com.example.ui.theme.PowerAmber,
            isUnlocked = { s -> s.stormsSurvived >= 1 }
        ),
        AchievementMedal(
            id = "green_thumb",
            title = "Red Planet Farmer",
            description = "Operate 2 or more Hydroponics domes.",
            accent = com.example.ui.theme.FoodEmerald,
            isUnlocked = { s -> s.tiles.count { it.building == BuildingType.HYDROPONICS } >= 2 }
        ),
        AchievementMedal(
            id = "master_builder",
            title = "Mk.3 Engineering",
            description = "Upgrade any colony structure to Tier 3.",
            accent = com.example.ui.theme.PowerAmber,
            isUnlocked = { s -> s.tiles.any { it.level >= 3 } }
        ),
        AchievementMedal(
            id = "efficiency_master",
            title = "Peak Synergy",
            description = "Assign 3 colonists to buildings matching their specialty.",
            accent = com.example.ui.theme.OxygenCyan,
            isUnlocked = { s ->
                s.colonists.count { c ->
                    val b = c.assignedTileIndex?.let { idx -> s.tiles.getOrNull(idx)?.building }
                    b != null && b in c.role.preferredBuildings
                } >= 3
            }
        ),
        AchievementMedal(
            id = "deep_thinker",
            title = "Breakthrough Mind",
            description = "Unlock 3 research technologies.",
            accent = com.example.ui.theme.ScienceViolet,
            isUnlocked = { s -> s.unlockedTechIds.size >= 3 }
        ),
        AchievementMedal(
            id = "full_crew",
            title = "Growing City",
            description = "Welcome 15 or more colonists to Mars.",
            accent = com.example.ui.theme.WaterTeal,
            isUnlocked = { s -> s.population >= 15 }
        ),
        AchievementMedal(
            id = "mars_legend",
            title = "Martian Legend",
            description = "Achieve self-sustaining victory on Mars.",
            accent = com.example.ui.theme.FoodEmerald,
            isUnlocked = { s -> s.isVictory }
        )
    )

    val eventDeck: List<ActiveColonyEvent> = listOf(
        ActiveColonyEvent(
            id = "dust_front",
            title = "Incoming Dust Front",
            description = "Orbital satellites track a dense crimson dust storm sweeping across Valles Marineris. Solar arrays will drop sharply, though turbines will surge.",
            severity = "WEATHER",
            choices = listOf(
                EventChoice(
                    id = "hunker_down",
                    label = "Seal & Reinforce Domes",
                    summary = "-20 Ore, -5% wear across structures",
                    oreDelta = -20.0,
                    repairAll = 5.0,
                    weatherOverride = WeatherState.DUST_STORM,
                    logNote = "Crew anchored exterior panels before the storm hit."
                ),
                EventChoice(
                    id = "harvest_wind",
                    label = "Ride Out the Gusts",
                    summary = "Free, +35 MW surge, slight wear (-8%)",
                    powerDelta = 35.0,
                    damageAll = 8.0,
                    weatherOverride = WeatherState.DUST_STORM,
                    logNote = "Wind banks captured storm gusts at the cost of light hull abrasion."
                )
            )
        ),
        ActiveColonyEvent(
            id = "subsurface_aquifer",
            title = "Buried Ice Lens Found",
            description = "Core scanners detected a shallow glacial pocket beneath Sector North. Crew can pump it for water or log samples for science.",
            severity = "DISCOVERY",
            choices = listOf(
                EventChoice(
                    id = "pump_water",
                    label = "Extract Reserves",
                    summary = "+45 Water, +25 Ore",
                    waterDelta = 45.0,
                    oreDelta = 25.0,
                    logNote = "Ice extraction team hauled clean glacial reserves to storage."
                ),
                EventChoice(
                    id = "study_core",
                    label = "Analyze Microbial Traces",
                    summary = "+32 Science, +8 Morale",
                    scienceDelta = 32.0,
                    moraleDelta = 8.0,
                    logNote = "Lab published rare subsurface sediment telemetry to Earth!"
                )
            )
        ),
        ActiveColonyEvent(
            id = "earth_grant",
            title = "Earth Media Broadcast",
            description = "Your colony's dawn skyline went viral back on Earth. Sponsors are offering an expedited bonus package.",
            severity = "OPPORTUNITY",
            choices = listOf(
                EventChoice(
                    id = "cash_grant",
                    label = "Accept Funding Wire",
                    summary = "+180 Credits, +5 Morale",
                    creditDelta = 180.0,
                    moraleDelta = 5.0,
                    logNote = "Orbital consortium wired expansion credits."
                ),
                EventChoice(
                    id = "hardware_drop",
                    label = "Request Alloy Crate",
                    summary = "+55 Ore, +30 Food",
                    oreDelta = 55.0,
                    foodDelta = 30.0,
                    logNote = "Express tether pod delivered reinforced alloy and rations."
                )
            )
        ),
        ActiveColonyEvent(
            id = "hydro_bloom",
            title = "Greenhouse Bumper Crop",
            description = "Optimal CO₂ mix triggered an unexpected surge in hydroponic tomatoes and greens.",
            severity = "MORALE",
            choices = listOf(
                EventChoice(
                    id = "feast",
                    label = "Host Colony Harvest Feast",
                    summary = "+14 Morale, +20 Food",
                    moraleDelta = 14.0,
                    foodDelta = 20.0,
                    logNote = "Crew celebrated with fresh Martian salads under the dome."
                ),
                EventChoice(
                    id = "preserve",
                    label = "Freeze-Dry Surplus",
                    summary = "+50 Food, +60 Credits",
                    foodDelta = 50.0,
                    creditDelta = 60.0,
                    logNote = "Surplus produce stocked for long-term mission security."
                )
            )
        ),
        ActiveColonyEvent(
            id = "solar_flare",
            title = "Coronal Mass Ejection",
            description = "Solar observatory flags a bright flare arriving within hours. Shielding crews lowers morale slightly but protects power grids.",
            severity = "ALERT",
            choices = listOf(
                EventChoice(
                    id = "full_shield",
                    label = "Shelter Inside Hubs",
                    summary = "-6 Morale, +12 Science",
                    moraleDelta = -6.0,
                    scienceDelta = 12.0,
                    weatherOverride = WeatherState.SOLAR_FLARE,
                    logNote = "Colonists sheltered safely while sensors tracked the radiation wave."
                ),
                EventChoice(
                    id = "boost_panels",
                    label = "Overclock Arrays",
                    summary = "+45 MW, +20 Credits, -7% wear",
                    powerDelta = 45.0,
                    creditDelta = 20.0,
                    damageAll = 7.0,
                    weatherOverride = WeatherState.SOLAR_FLARE,
                    logNote = "Overclocked solar wings absorbed peak flare output."
                )
            )
        ),
        ActiveColonyEvent(
            id = "salvage_rover",
            title = "Derelict Probe Signal",
            description = "A weak beacon pings 12 km east — an older agency probe buried in wind-blown dunes.",
            severity = "DISCOVERY",
            choices = listOf(
                EventChoice(
                    id = "salvage_parts",
                    label = "Salvage Titanium Frame",
                    summary = "+48 Ore, +15 Science",
                    oreDelta = 48.0,
                    scienceDelta = 15.0,
                    logNote = "Rover recovery team stripped pristine aerospace alloys."
                ),
                EventChoice(
                    id = "restore_beacon",
                    label = "Download Archival Logs",
                    summary = "+38 Science, +85 Credits",
                    scienceDelta = 38.0,
                    creditDelta = 85.0,
                    logNote = "Archived atmospheric data unlocked agency bounty credits."
                )
            )
        )
    )

    private val firstNames = listOf(
        "Elena", "Marcus", "Sora", "Devon", "Priya", "Lukas", "Nadia", "Kenji",
        "Amara", "Tomas", "Yuki", "Mateo", "Hana", "Tariq", "Zoe", "Owen",
        "Mei", "Ibrahim", "Claire", "Kofi", "Astrid", "Rafael", "Lin", "Samir"
    )
    private val lastNames = listOf(
        "Vance", "Okafor", "Takahashi", "Chen", "Reyes", "Kowalski", "Patel", "Solis",
        "Lindqvist", "Bauer", "Haddad", "Moreau", "Sato", "Ibarra", "Mercer", "Nair"
    )

    fun generateColonist(id: Int, sol: Int): Colonist {
        val f = firstNames[(id * 7 + sol) % firstNames.size]
        val l = lastNames[(id * 5 + sol * 3) % lastNames.size]
        val role = ColonistRole.entries[id % ColonistRole.entries.size]
        return Colonist(
            id = id,
            name = "$f $l",
            role = role,
            morale = 78 + (id * 7) % 16,
            health = 92 + (id * 3) % 8,
            arrivedSol = sol
        )
    }
}
