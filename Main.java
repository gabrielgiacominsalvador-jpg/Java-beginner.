import java.util.*;

public class Main {

    // ================= ENUMS DO AMBIENTE, MODIFICADORES E POÇÕES =================

    enum TimePeriod {
        DAY("Dia (12.5 min)"),
        NIGHT("Noite (12.5 min)");

        final String label;
        TimePeriod(String label) { this.label = label; }
    }

    enum Season {
        SPRING("Spring (Primavera)"),
        SUMMER("Summer (Verão)"),
        AUTUMN("Autumn (Outono)"),
        WINTER("Winter (Inverno)");

        final String label;
        Season(String label) { this.label = label; }
    }

    enum Weather {
        CLEAR("Clear (Limpo)", 22.75, 26.09, 1.0, 1.0, 1.0, 1.0, "Boosts Lucid Rod's Passive"),
        FOGGY("Foggy (Neblina)", 22.19, 22.19, 1.0, 1.0, 1.0, 1.0, "Enables Cursed Isle (Spring/Autumn Nights)"),
        WINDY("Windy (Ventania)", 22.18, 22.19, 1.0, 1.0, 1.0, 1.0, "Boosts Wind Elemental / Breeze Caster / Guster"),
        RAIN("Rain (Chuva)", 19.36, 19.36, 1.0, 1.0, 1.0, 1.0, "Boosts Poseidon's Lance"),
        STORMY("Stormy (Tempestade)", 9.09, 9.09, 1.0, 1.20, 0.85, 1.0, "+20% Lure, -15% Resilience, Electric (10%)"),
        ECLIPSE("Eclipse Solar", 4.31, 0.00, 1.0, 1.0, 1.0, 1.0, "+4 Disturbance, Solarblaze (10%)"),
        RAINBOW("Rainbow (Arco-íris)", 0.12, 0.00, 8.0, 1.0, 1.0, 1.5, "8x Luck, 1.5x Sell, Mythical (15%), Rainbow Cluster (5%), Shiny/Sparkling (+5%)"),
        AURORA("Aurora Borealis", 0.00, 0.54, 7.0, 1.0, 1.0, 1.0, "7x Luck, Aurora (1%)"),
        STARFALL("Starfall (Chuva de Estrelas)", 0.00, 0.54, 1.0, 1.0, 1.0, 1.0, "+10% True Progress Speed, Nova (10%)"),
        TROPICAL_SQUALL("Tropical Squall", 0.10, 0.10, 2.0, 1.0, 1.0, 1.0, "2x Luck, Squalled (15%)"),
        RAGING_SQUALL("Raging Squall", 0.10, 0.10, 4.0, 1.0, 1.0, 1.0, "4x Luck, Squalled (25%)");

        final String label;
        final double dayChance, nightChance;
        final double luckMult, lureMult, resMult, sellMult;
        final String effect;

        Weather(String label, double dayChance, double nightChance, double luckMult, double lureMult, double resMult, double sellMult, String effect) {
            this.label = label;
            this.dayChance = dayChance;
            this.nightChance = nightChance;
            this.luckMult = luckMult;
            this.lureMult = lureMult;
            this.resMult = resMult;
            this.sellMult = sellMult;
            this.effect = effect;
        }
    }

    enum SovereignWeather {
        NONE("Nenhum", 99.00, 1.0, ""),
        SURGE("Sovereign Surge", 0.65, 2.0, "2x Luck, Sovereign (5%)"),
        STORM("Sovereign Storm", 0.25, 4.0, "4x Luck, Sovereign (5%)"),
        RECKONING("Sovereign Reckoning", 0.10, 8.0, "8x Luck, Sovereign (5%)");

        final String label;
        final double chance;
        final double luckMult;
        final String effect;

        SovereignWeather(String label, double chance, double luckMult, String effect) {
            this.label = label;
            this.chance = chance;
            this.luckMult = luckMult;
            this.effect = effect;
        }
    }

    enum AstralAnomaly {
        NONE("Nenhuma", 1.0, 1.0, "Sem anomalia astral ativa"),
        ABYSSAL_ALIGNMENT("Abyssal Alignment (Deep Lens)", 1.0, 1.20, "+20% Weight, Abyssal (5%)"),
        CELESTIAL_CONGREGATION("Celestial Congregation (Stellar Lens)", 2.25, 1.0, "2.25x Luck, Celestial (5%)"),
        EVERSHIFTING_ECLIPSE("Evershifting Eclipse (Seasonal Lens)", 1.0, 1.0, "+25% XP, Solarblaze (5%)"),
        LUNAR_ECLIPSE("Lunar Eclipse (Moonlit Lens)", 1.0, 1.0, "Aurora/Celestial/Lunar/Nova (5%)"),
        METEORIC_OUTBURST("Meteoric Outburst (Experimental Lens)", 1.0, 1.0, "Mais loot de meteoros, Chaotic (5%)");

        final String label;
        final double luckMult;
        final double weightMult;
        final String effect;

        AstralAnomaly(String label, double luckMult, double weightMult, String effect) {
            this.label = label;
            this.luckMult = luckMult;
            this.weightMult = weightMult;
            this.effect = effect;
        }
    }

    enum Modifier {
        NONE("Nenhum"),
        NIGHT_OF_FIREFLIES("Night of the Fireflies (Peixes noturnos 2x catch rate)"),
        LUMINOUS("Day/Night of the Luminous (Sparkling +10%)"),
        SHINY_SURGE("Shiny Surge (Shiny +3%)"),
        MUTATION_SURGE("Mutation Surge (Mutation +15%)"),
        ALPHA_ANOMALY("Alpha Anomaly (Alpha +0.4%)"),
        MOONLIT_MIRAGE("Moonlit Mirage (Lunar + stacks de +5% Weight até +25%, Lunar Thread 0.1%)");

        final String label;
        Modifier(String label) { this.label = label; }
    }

    enum MiniModifier {
        NONE("Nenhum"),
        SHINY("Boosted Shiny catch chance"),
        SPARKLING("Boosted Sparkling catch chance"),
        HIGH_WEIGHT("Boosted High-Weight catch chance"),
        MUTATION("Boosted Mutation catch chance"),
        LUCK("Boosted overall fishing luck");

        final String label;
        MiniModifier(String label) { this.label = label; }
    }

    enum Potion {
        NONE("Nenhuma"),
        LURE("Poção de Lure (+50 Lurespeed)"),
        LUCK("Poção de Luck (+100 Luck)"),
        GLITCH("Poção Glitch (+50% chance de duplicação e mutação 0x)"),
        ALL_SEASON("Poção All Season (Ignora restrição de estação e dá +25 em Lure)");

        final String label;
        Potion(String label) { this.label = label; }
    }

    enum Rarity {
        COMMON("Comum"),
        UNCOMMON("Incomum"),
        RARE("Raro"),
        LEGENDARY("Lendário"),
        MYTHICAL("Mítico"),
        EXOTIC("Exótico");

        final String label;
        Rarity(String label) { this.label = label; }
    }

    // ================= ESTADO DO MUNDO =================

    static class WorldState {
        TimePeriod period;
        Weather weather;
        SovereignWeather sovereignWeather;
        AstralAnomaly astralAnomaly;
        Season season;
        Modifier modifier;
        MiniModifier miniModifier;
        double miniModBoost = 1.0;
        Potion activePotion;

        public WorldState(Random random, Season season, Potion activePotion, AstralAnomaly astralAnomaly) {
            this.season = season;
            this.activePotion = activePotion;
            this.period = random.nextBoolean() ? TimePeriod.DAY : TimePeriod.NIGHT;
            this.astralAnomaly = (this.period == TimePeriod.NIGHT && astralAnomaly != null)
                    ? astralAnomaly : AstralAnomaly.NONE;
            this.weather = rollPrimaryWeather(random, this.period);
            this.sovereignWeather = rollSovereignWeather(random);
            this.modifier = rollModifier(random, this.period);

            if (random.nextDouble() < 0.25) {
                MiniModifier[] options = {
                        MiniModifier.SHINY, MiniModifier.SPARKLING,
                        MiniModifier.HIGH_WEIGHT, MiniModifier.MUTATION, MiniModifier.LUCK
                };
                this.miniModifier = options[random.nextInt(options.length)];
                this.miniModBoost = 1.1 + (0.9 * random.nextDouble());
            } else {
                this.miniModifier = MiniModifier.NONE;
                this.miniModBoost = 1.0;
            }
        }

        private Weather rollPrimaryWeather(Random random, TimePeriod period) {
            double total = 0.0;
            for (Weather w : Weather.values()) {
                total += (period == TimePeriod.DAY) ? w.dayChance : w.nightChance;
            }
            double roll = random.nextDouble() * total;
            double cumulative = 0.0;
            for (Weather w : Weather.values()) {
                cumulative += (period == TimePeriod.DAY) ? w.dayChance : w.nightChance;
                if (roll <= cumulative) return w;
            }
            return Weather.CLEAR;
        }

        private SovereignWeather rollSovereignWeather(Random random) {
            double roll = random.nextDouble() * 100.0;
            if (roll < 0.10) return SovereignWeather.RECKONING;
            if (roll < 0.35) return SovereignWeather.STORM;
            if (roll < 1.00) return SovereignWeather.SURGE;
            return SovereignWeather.NONE;
        }

        private Modifier rollModifier(Random random, TimePeriod period) {
            List<Modifier> triggered = new ArrayList<>();
            if (period == TimePeriod.NIGHT) {
                if (random.nextDouble() < (1.0 / 3.0)) triggered.add(Modifier.NIGHT_OF_FIREFLIES);
                if (random.nextDouble() < (1.0 / 3.0)) triggered.add(Modifier.LUMINOUS);
                if (random.nextDouble() < (1.0 / 9.0)) triggered.add(Modifier.SHINY_SURGE);
                if (random.nextDouble() < (2.0 / 9.0)) triggered.add(Modifier.MUTATION_SURGE);
                if (random.nextDouble() < (1.0 / 5.0)) triggered.add(Modifier.ALPHA_ANOMALY);
                if (random.nextDouble() < 0.10) triggered.add(Modifier.MOONLIT_MIRAGE);
            } else {
                if (random.nextDouble() < (1.0 / 3.0)) triggered.add(Modifier.SHINY_SURGE);
                if (random.nextDouble() < (2.0 / 3.0)) triggered.add(Modifier.MUTATION_SURGE);
                if (random.nextDouble() < (1.0 / 3.0)) triggered.add(Modifier.ALPHA_ANOMALY);
            }
            if (triggered.isEmpty()) return Modifier.NONE;
            return triggered.get(random.nextInt(triggered.size()));
        }

        public void printEnvironment() {
            System.out.println("=== Condições Atuais do Mundo ===");
            System.out.println("  Período           : " + period.label);
            System.out.println("  Estação           : " + season.label);
            System.out.println("  Clima Principal   : " + weather.label + " -> " + weather.effect);
            if (sovereignWeather != SovereignWeather.NONE) {
                System.out.println("  Clima Secundário  : " + sovereignWeather.label + " -> " + sovereignWeather.effect);
            }
            if (astralAnomaly != AstralAnomaly.NONE) {
                System.out.println("  Anomalia Astral   : " + astralAnomaly.label + " -> " + astralAnomaly.effect);
            }
            System.out.println("  Modificador       : " + modifier.label);
            if (miniModifier != MiniModifier.NONE) {
                System.out.printf("  Mini-Modificador  : %s (%.2fx)%n", miniModifier.label, miniModBoost);
            } else {
                System.out.println("  Mini-Modificador  : Nenhum");
            }
            System.out.println("  Poção Ativa       : " + activePotion.label + "\n");
        }
    }

    // ================= SISTEMA DE PEIXES E BESTIÁRIOS =================

    static class Fish {
        String name;
        String location;
        Rarity rarity;
        double minKg, maxKg;
        double baseValuePerKg;
        String preferredBait;
        List<Weather> preferredWeathers;
        List<Season> preferredSeasons;
        TimePeriod preferredTime;
        boolean fixedChanceMode;
        double fixedCatchChance;

        public Fish(String name, String location, Rarity rarity, double minKg, double maxKg, double baseValuePerKg,
                    String preferredBait, List<Weather> preferredWeathers, List<Season> preferredSeasons,
                    TimePeriod preferredTime, boolean fixedChanceMode, double fixedCatchChance) {
            this.name = name;
            this.location = location;
            this.rarity = rarity;
            this.minKg = minKg;
            this.maxKg = maxKg;
            this.baseValuePerKg = baseValuePerKg;
            this.preferredBait = (preferredBait == null) ? "—" : preferredBait;
            this.preferredWeathers = (preferredWeathers == null) ? Collections.emptyList() : preferredWeathers;
            this.preferredSeasons = (preferredSeasons == null) ? Collections.emptyList() : preferredSeasons;
            this.preferredTime = preferredTime;
            this.fixedChanceMode = fixedChanceMode;
            this.fixedCatchChance = fixedCatchChance;
        }

        public double calculateSelectionWeight(WorldState world, double finalLuck, boolean ignoreTimePenalty) {
            if (fixedChanceMode) return 0.0;
            double weight = 100.0 + (finalLuck * 0.5);

            if (!preferredSeasons.isEmpty() && (preferredSeasons.contains(world.season) || world.activePotion == Potion.ALL_SEASON)) {
                weight *= 1.25;
            } else {
                weight *= 0.85;
            }
            if (!preferredWeathers.isEmpty() && preferredWeathers.contains(world.weather)) {
                weight *= 1.35;
            }
            if (preferredTime != null && world.period != preferredTime && !ignoreTimePenalty) {
                weight *= 0.25;
            }
            if (preferredTime == TimePeriod.NIGHT && world.modifier == Modifier.NIGHT_OF_FIREFLIES) {
                weight *= 2.0;
            }
            return weight;
        }
    }

    private static Fish fAvg(String name, String location, String weatherStr, String timeStr, String seasonStr,
                             String bait, double cPerKg, double avgKg) {
        List<Weather> weathers = new ArrayList<>();
        if (weatherStr != null && !weatherStr.isEmpty()) {
            for (String s : weatherStr.split(",")) {
                String t = s.trim().toUpperCase();
                if (t.equals("CLEAR")) weathers.add(Weather.CLEAR);
                else if (t.equals("FOGGY")) weathers.add(Weather.FOGGY);
                else if (t.equals("WINDY")) weathers.add(Weather.WINDY);
                else if (t.equals("RAIN")) weathers.add(Weather.RAIN);
                else if (t.equals("STORMY")) weathers.add(Weather.STORMY);
            }
        }
        List<Season> seasons = new ArrayList<>();
        if (seasonStr != null && !seasonStr.isEmpty()) {
            for (String s : seasonStr.split(",")) {
                String t = s.trim().toUpperCase();
                if (t.equals("SPRING")) seasons.add(Season.SPRING);
                else if (t.equals("SUMMER")) seasons.add(Season.SUMMER);
                else if (t.equals("AUTUMN")) seasons.add(Season.AUTUMN);
                else if (t.equals("WINTER")) seasons.add(Season.WINTER);
            }
        }
        TimePeriod time = null;
        if ("Day".equalsIgnoreCase(timeStr)) time = TimePeriod.DAY;
        else if ("Night".equalsIgnoreCase(timeStr)) time = TimePeriod.NIGHT;

        double avgVal = cPerKg * avgKg;
        Rarity rarity;
        if (avgVal >= 15000) rarity = Rarity.EXOTIC;
        else if (avgVal >= 3000) rarity = Rarity.MYTHICAL;
        else if (avgVal >= 1000) rarity = Rarity.LEGENDARY;
        else if (avgVal >= 180) rarity = Rarity.RARE;
        else if (avgVal >= 50) rarity = Rarity.UNCOMMON;
        else rarity = Rarity.COMMON;

        return new Fish(name, location, rarity, avgKg * 0.7, avgKg * 1.3, cPerKg, bait, weathers, seasons, time, false, 0.0);
    }

    static List<Fish> createFishCatalog() {
        List<Fish> c = new ArrayList<>();
        Set<String> added = new HashSet<>();

        class Adder {
            void add(Fish f) {
                String key = (f.name + "|" + f.location).toLowerCase();
                if (added.add(key)) c.add(f);
            }
        }
        Adder a = new Adder();

        // --- Exóticos Especiais Anteriores ---
        a.add(new Fish("Flower Guardian", "Living Garden", Rarity.EXOTIC, 704.0, 704.0, 1.6,
                "Kraken Tentacle, Thorn Cluster", Arrays.asList(Weather.CLEAR), Arrays.asList(Season.SPRING), null, false, 0.0));
        a.add(new Fish("Megalodon", "Ancient Isle", Rarity.EXOTIC, 50000.0, 140700.0, 0.466,
                "Shark Head, Tryhard Worm", null, null, null, false, 0.0));
        a.add(new Fish("Colossal Blue Dragon", "Luminescent Cavern", Rarity.EXOTIC, 50000.0, 200000.0, 0.667,
                "Shark Head", Arrays.asList(Weather.CLEAR), Arrays.asList(Season.SPRING, Season.SUMMER), null, false, 0.0));
        a.add(new Fish("Golden Sea Pearl", "Roslit Bay", Rarity.EXOTIC, 0.1, 0.6, 8750.0,
                "None", null, null, null, true, 0.0016));

        // --- Regionless ---
        a.add(fAvg("Boot", "Regionless", "", "", "", "Magnet", 12.5, 1.2));
        a.add(fAvg("Destroyed Fossil", "Regionless", "", "Day", "", "—", 7.78, 2.75));
        a.add(fAvg("Driftwood", "Regionless", "", "", "", "Magnet", 16.67, 0.6));
        a.add(fAvg("Log", "Regionless", "", "", "", "Magnet", 16.53, 6.0));
        a.add(fAvg("Rock", "Regionless", "", "", "", "Magnet", 0.71, 18.0));
        a.add(fAvg("Scrap Metal", "Regionless", "", "Day", "", "—", 8.0, 3.0));
        a.add(fAvg("Seaweed", "Regionless", "", "", "", "Magnet", 30.0, 0.2));
        a.add(fAvg("Stalactite", "Regionless", "", "", "", "Magnet", 2.69, 9.5));
        a.add(fAvg("Tire", "Regionless", "", "", "", "Magnet", 1.82, 11.0));
        a.add(fAvg("Bait Crate", "Regionless", "", "", "", "Magnet", 9.38, 8.0));
        a.add(fAvg("Common Crate", "Regionless", "", "", "", "Magnet", 12.5, 8.0));
        a.add(fAvg("Fish Barrel", "Regionless", "", "", "", "Magnet", 6.67, 15.0));
        a.add(fAvg("Carbon Crate", "Regionless", "", "", "", "Magnet", 21.13, 16.0));
        a.add(fAvg("Quality Bait Crate", "Regionless", "", "", "", "Magnet", 12.5, 12.0));
        a.add(fAvg("Enchant Relic", "Regionless", "", "", "", "—", 166.67, 21.0));

        // --- Above The Clouds ---
        a.add(fAvg("Sky Bass", "Above The Clouds", "Clear", "", "Spring, Summer", "Squid", 10.33, 4.0));
        a.add(fAvg("Winged Carp", "Above The Clouds", "", "", "", "Bagel", 25.6, 3.0));
        a.add(fAvg("Flying Pufferfish", "Above The Clouds", "", "", "Summer", "Seaweed", 188.0, 1.25));
        a.add(fAvg("Harmonic Dove", "Above The Clouds", "Clear", "", "Summer", "Worm", 4500.0, 0.7));
        a.add(fAvg("Wyvern", "Above The Clouds", "Rain", "", "", "Starlight Worm, Truffle Worm", 30.5, 900.0));

        // --- Abyssal Zenith ---
        a.add(fAvg("Leviathan Humpback Anglerfish", "Abyssal Zenith", "Rain", "", "Summer", "Worm", 0.64, 57.5));
        a.add(fAvg("Titanic Black Seadevil", "Abyssal Zenith", "Rain", "", "", "Bagel", 4.86, 8.0));
        a.add(fAvg("Abyssal Bearded Seadevil", "Abyssal Zenith", "", "", "Winter", "Insect", 2.6, 29.0));
        a.add(fAvg("Colossal Saccopharynx", "Abyssal Zenith", "Windy", "", "", "Flakes", 0.54, 140.0));
        a.add(fAvg("Radiant Triplewart Seadevil", "Abyssal Zenith", "Clear", "", "Autumn", "Shrimp", 10.57, 15.5));
        a.add(fAvg("Deeplight Footballfish", "Abyssal Zenith", "Clear", "", "Spring", "Seaweed", 8.15, 28.75));
        a.add(fAvg("Lumin-Lure Lanternfish", "Abyssal Zenith", "Clear", "Night", "Spring, Autumn", "Shrimp", 2950.0, 0.15));
        a.add(fAvg("Infant Giant Seadevil", "Abyssal Zenith", "Clear", "", "Autumn", "Truffle Worm", 1.2, 1150.0));
        a.add(fAvg("Void-Drifter Jelly", "Abyssal Zenith", "Foggy", "Night", "Autumn, Winter", "Seaweed", 1822.22, 1.0));
        a.add(fAvg("Voidglow Ghostfish", "Abyssal Zenith", "Foggy", "", "Spring", "Squid", 0.9, 1550.0));
        a.add(fAvg("Giant Seadevil", "Abyssal Zenith", "Clear", "", "Autumn", "Fish Head", 0.72, 3500.0));
        a.add(fAvg("Anglers Lantern", "Abyssal Zenith", "", "", "", "—", 2462.5, 1.9));
        a.add(fAvg("Crowned Anglerfish", "Abyssal Zenith", "Foggy", "Night", "Autumn", "Truffle Worm", 0.11, 95000.0));

        // --- Astral Observatory ---
        a.add(fAvg("Hagfish", "Astral Observatory", "Foggy", "Night", "Autumn, Winter", "Fish Head", 600.0, 0.5));
        a.add(fAvg("Riftia", "Astral Observatory", "Clear", "Night", "Winter", "Worm", 1200.0, 1.25));
        a.add(fAvg("Comb Jelly", "Astral Observatory", "Clear", "Night", "Spring, Summer", "Shrimp", 14000.0, 0.2));
        a.add(fAvg("Hardened Glass", "Astral Observatory", "", "", "", "Magnet", 708.33, 8.5));
        a.add(fAvg("Stabilizer Core", "Astral Observatory", "Clear", "Night", "", "Magnet", 166.67, 25.0));
        a.add(fAvg("Phytoplankton", "Astral Observatory", "Clear", "Day", "Spring, Summer", "Seaweed", 400.0, 0.1));
        a.add(fAvg("Glacial Crab", "Astral Observatory", "Foggy", "Day", "Winter", "Krill", 168.75, 0.5));
        a.add(fAvg("Heleobia", "Astral Observatory", "Rain", "Night", "Spring", "Worm", 1900.0, 0.15));
        a.add(fAvg("Golden Trout", "Astral Observatory", "Clear", "Day", "Spring", "Insect", 1800.0, 1.5));
        a.add(fAvg("Quartz Glass", "Astral Observatory", "", "", "", "Magnet", 1533.33, 4.0));
        a.add(fAvg("Singularity Control Unit", "Astral Observatory", "Clear", "Night", "", "Magnet", 280.0, 20.0));

        // --- Ancient Archives ---
        a.add(fAvg("Birgeria", "Ancient Archives", "", "Day", "", "Worm", 1.85, 85.0));
        a.add(fAvg("Palaeoniscum", "Ancient Archives", "Clear", "Night", "Spring, Autumn", "Fish Head", 3.07, 36.25));
        a.add(fAvg("Phanerorhynchus", "Ancient Archives", "", "Night", "", "Deep Coral", 2.46, 100.0));
        a.add(fAvg("Diplurus", "Ancient Archives", "", "Day", "", "Shrimp", 11.01, 120.0));
        a.add(fAvg("Amblypterus", "Ancient Archives", "", "Day", "", "Fish Head", 16.84, 125.0));
        a.add(fAvg("Lepidotes", "Ancient Archives", "", "Night", "", "Deep Coral", 15.0, 145.0));

        // --- Ancient Isle ---
        a.add(fAvg("Cladoselache", "Ancient Isle", "", "Day", "", "Worm", 2.25, 21.0));
        a.add(fAvg("Piranha", "Ancient Isle", "", "", "Spring, Winter", "Squid", 10.8, 3.5));
        a.add(fAvg("Anomalocaris", "Ancient Isle", "", "Night", "", "Minnow", 2.73, 25.0));
        a.add(fAvg("Onychodus", "Ancient Isle", "", "Night", "", "—", 0.79, 120.0));
        a.add(fAvg("Starfish", "Ancient Isle", "", "", "Summer", "—", 14.43, 4.5));
        a.add(fAvg("Acanthodii", "Ancient Isle", "", "", "Winter", "Night Shrimp", 13.44, 14.5));
        a.add(fAvg("Hyneria", "Ancient Isle", "Foggy", "", "Spring", "—", 0.12, 1400.0));
        a.add(fAvg("Xiphactinus", "Ancient Isle", "", "Night", "Autumn, Winter", "Fish Head", 1.1, 170.0));
        a.add(fAvg("Cobia", "Ancient Isle", "Rain", "", "Summer, Autumn", "Insect", 4.77, 55.0));
        a.add(fAvg("Hallucigenia", "Ancient Isle", "", "Day", "Autumn", "Flakes", 31.9, 6.5));
        a.add(fAvg("Dunkleosteus", "Ancient Isle", "", "Day", "", "Minnow", 0.63, 2100.0));
        a.add(fAvg("Floppy", "Ancient Isle", "", "", "Autumn", "Super Flakes", 182.1, 9.0));
        a.add(fAvg("Ginsu Shark", "Ancient Isle", "", "Night", "Summer", "Fish Head", 1.88, 890.0));
        a.add(fAvg("Leedsichthys", "Ancient Isle", "Foggy", "Day", "", "Squid", 1.69, 1000.0));
        a.add(fAvg("Helicoprion", "Ancient Isle", "Clear", "", "", "Squid", 8.24, 335.0));
        a.add(fAvg("Meg's Fang", "Ancient Isle", "", "", "", "—", 1250.0, 1.5));
        a.add(fAvg("Meg's Spine", "Ancient Isle", "", "", "", "—", 500.0, 3.75));
        a.add(fAvg("Mosasaurus", "Ancient Isle", "Foggy", "Night", "", "Truffle Worm", 0.25, 12000.0));
        a.add(fAvg("Ancient Megalodon", "Ancient Isle", "", "", "", "Shark Head", 0.54, 60000.0));
        a.add(fAvg("Livyatan", "Ancient Isle", "", "Day", "", "Shark Head", 1.09, 42000.0));
        a.add(fAvg("Banana", "Ancient Isle", "Rain", "", "Summer", "Ant", 5688.0, 0.7));
        a.add(fAvg("Invincible Relic", "Ancient Isle", "", "", "", "—", 238.1, 21.0));
        a.add(fAvg("Ancient Fragment", "Ancient Isle", "", "", "", "—", 5000.0, 0.1));
        a.add(fAvg("Deep Sea Fragment", "Ancient Isle", "", "", "", "—", 0.0, 0.1));
        a.add(fAvg("Earth Fragment", "Ancient Isle", "", "", "", "—", 0.0, 0.1));
        a.add(fAvg("Solar Fragment", "Ancient Isle", "", "", "", "—", 500.0, 0.1));
        a.add(fAvg("Amethyst", "Ancient Isle", "", "", "", "—", 93.75, 1.2));
        a.add(fAvg("Lapis Lazuli", "Ancient Isle", "", "", "", "—", 500.0, 0.9));
        a.add(fAvg("Moonstone", "Ancient Isle", "", "", "", "—", 357.14, 1.65));
        a.add(fAvg("Opal", "Ancient Isle", "", "", "", "—", 156.25, 2.05));
        a.add(fAvg("Ruby", "Ancient Isle", "", "", "", "—", 100.0, 1.35));

        // --- Ocean ---
        a.add(fAvg("Flying Fish", "Ocean", "", "Night", "", "Minnow", 380.0, 3.25));
        a.add(fAvg("Lobster", "Ocean", "Clear", "Day", "Summer, Autumn", "—", 17.86, 1.85));
        a.add(fAvg("Mackerel", "Ocean", "Foggy", "Day", "Spring, Autumn", "Shrimp", 13.0, 2.5));
        a.add(fAvg("Mullet", "Ocean", "Clear, Foggy", "", "Summer, Spring", "Bagel", 27.0, 1.25));
        a.add(fAvg("Mussel", "Ocean", "", "", "Winter", "—", 250.0, 0.15));
        a.add(fAvg("Sand Dollar", "Ocean", "", "", "Summer", "—", 250.0, 0.15));
        a.add(fAvg("Sardine", "Ocean", "Clear", "Day", "Spring, Summer", "—", 170.0, 0.2));
        a.add(fAvg("Sea Bass", "Ocean", "Clear", "", "Spring, Summer", "Squid", 8.67, 4.0));
        a.add(fAvg("Shrimp", "Ocean", "Rain", "Night", "Spring, Autumn", "—", 250.0, 0.15));
        a.add(fAvg("Amberjack", "Ocean", "Clear, Rain", "Day", "Spring", "Minnow", 2.88, 30.0));
        a.add(fAvg("Barracuda", "Ocean", "", "Day", "", "Worm", 10.09, 8.25));
        a.add(fAvg("Cod", "Ocean", "Foggy", "", "Winter, Spring", "Minnow", 10.8, 6.0));
        a.add(fAvg("Crab", "Ocean", "", "", "Spring, Autumn", "—", 72.86, 1.0));
        a.add(fAvg("Prawn", "Ocean", "Rain", "Night", "Summer", "—", 200.0, 0.3));
        a.add(fAvg("Salmon", "Ocean", "Rain, Clear", "", "Spring, Winter", "Worm", 10.8, 7.0));
        a.add(fAvg("Anglerfish", "Ocean", "Foggy", "Night", "Winter, Autumn", "Squid", 174.5, 1.25));
        a.add(fAvg("Bluefin Tuna", "Ocean", "", "", "Summer", "Minnow", 1.6, 160.0));
        a.add(fAvg("Coelacanth", "Ocean", "Clear", "Night", "Spring, Autumn", "Minnow", 34.5, 8.5));
        a.add(fAvg("Halibut", "Ocean", "Rain", "", "Summer, Spring", "Squid", 1.73, 150.0));
        a.add(fAvg("Sailfish", "Ocean", "Windy, Clear", "", "Spring", "Minnow", 5.75, 50.0));
        a.add(fAvg("Sea Urchin", "Ocean", "Foggy", "", "", "—", 333.33, 0.55));
        a.add(fAvg("Stingray", "Ocean", "Clear", "Day", "Summer, Spring", "—", 11.27, 22.5));
        a.add(fAvg("Swordfish", "Ocean", "Windy, Clear", "", "Summer", "Squid", 1.4, 175.0));
        a.add(fAvg("Crown Bass", "Ocean", "Foggy", "Night", "Summer", "Squid", 313.17, 4.0));
        a.add(fAvg("Dolphin", "Ocean", "Clear", "Day", "Summer, Spring", "Minnow", 9.38, 175.0));
        a.add(fAvg("Moonfish", "Ocean", "Clear", "Night", "Winter", "Minnow", 3.92, 375.0));
        a.add(fAvg("Sawfish", "Ocean", "Foggy", "Night", "Autumn", "Fish Head", 3.06, 500.0));
        a.add(fAvg("Colossal Squid", "Ocean", "Foggy", "Night", "Winter", "Night Shrimp", 7.13, 950.0));
        a.add(fAvg("Mythic Fish", "Ocean", "", "Day", "", "Super Flakes, Flakes", 2335.71, 1.0));
        a.add(fAvg("Oarfish", "Ocean", "Foggy", "", "Winter", "Squid", 12.92, 200.0));
        a.add(fAvg("Sea Pickle", "Ocean", "Clear, Foggy", "Night", "Autumn, Summer", "Seaweed", 2812.0, 0.7));
        a.add(fAvg("Long Pike", "Ocean", "Rain", "", "Autumn, Spring", "Insect", 1589.14, 2.35));
        a.add(fAvg("Mustard", "Ocean", "Rain", "", "Summer", "Seaweed", 1422.0, 2.5));
        a.add(fAvg("Device Display", "Ocean", "", "", "", "Magnet", 833.33, 0.25));
        a.add(fAvg("Haddock", "Ocean", "", "Day", "Autumn, Winter", "Worm", 13.0, 2.75));
        a.add(fAvg("Oyster", "Ocean", "", "", "Summer, Autumn", "—", 202.0, 0.35));
        a.add(fAvg("Porgy", "Ocean", "Clear, Foggy", "Day", "Summer, Spring", "Shrimp", 18.0, 1.75));
        a.add(fAvg("Scallop", "Ocean", "", "", "Winter, Autumn", "—", 220.0, 0.35));
        a.add(fAvg("Nurse Shark", "Ocean", "", "Night", "Summer, Autumn", "Minnow", 1.55, 125.0));
        a.add(fAvg("Cookiecutter Shark", "Ocean", "Clear, Foggy", "Night", "Summer, Spring", "Bagel", 234.67, 1.0));
        a.add(fAvg("Pufferfish", "Ocean", "", "", "Summer", "Seaweed, Carrot Sticks", 163.0, 1.25));
        a.add(fAvg("Bull Shark", "Ocean", "Rain, Foggy", "", "Spring", "Fish Head", 13.85, 110.0));
        a.add(fAvg("Rabbitfish", "Ocean", "", "", "", "Seaweed", 303.83, 4.25));
        a.add(fAvg("Great Hammerhead Shark", "Ocean", "Windy", "Day", "Spring", "Fish Head", 26.46, 365.0));
        a.add(fAvg("Great White Shark", "Ocean", "Clear", "", "Autumn", "Fish Head", 11.06, 950.0));
        a.add(fAvg("Megamouth Shark", "Ocean", "", "Night", "Summer", "Krill", 10.0, 1000.0));
        a.add(fAvg("Whale Shark", "Ocean", "Clear", "Day", "Summer, Autumn", "Shrimp", 0.82, 12500.0));
        a.add(fAvg("Baby Bloop Fish", "Ocean", "Rain", "Night", "Autumn", "Luminous Larva", 35.92, 125.0));
        a.add(fAvg("Blobfish", "Ocean", "", "", "", "Shrimp", 1250.0, 4.4));
        a.add(fAvg("Blue Whale", "Ocean", "", "", "Summer", "Shrimp", 0.05, 215000.0));
        a.add(fAvg("Boots", "Ocean", "", "", "", "Magnet", 3481.54, 1.25));
        a.add(fAvg("Fin Whale", "Ocean", "Foggy", "Day", "Winter", "Krill", 0.13, 140000.0));
        a.add(fAvg("Humpback Whale", "Ocean", "Clear", "Day", "Summer", "Squid, Krill", 1.38, 33500.0));
        a.add(fAvg("Orca", "Ocean", "", "", "", "Shark Head", 8.27, 1250.0));
        a.add(fAvg("Sei Whale", "Ocean", "Windy", "Night", "Summer", "Krill", 0.58, 36000.0));
        a.add(fAvg("Ancient Orca", "Ocean", "", "", "", "Shark Head", 5.7, 2250.0));
        a.add(fAvg("Moby", "Ocean", "", "", "Summer", "Squid", 0.04, 150000.0));
        a.add(fAvg("Akkorokamui", "Ocean", "", "", "", "Meteor, Stag Beetle", 0.01, 2500000.0));
        a.add(fAvg("Ancient Hammerhead Shark", "Ocean", "Windy", "Day", "Spring", "Shark Head", 1.06, 36500.0));
        a.add(fAvg("Beluga", "Ocean", "Clear", "Night", "Spring, Summer", "Squid", 5.99, 1900.0));
        a.add(fAvg("Bloop Fish", "Ocean", "Rain", "Night", "Autumn", "Luminous Larva", 0.13, 350000.0));
        a.add(fAvg("Charybdis", "Ocean", "", "Night", "", "Meteor, Stag Beetle, Glitched Beetle", 0.01, 2500000.0));
        a.add(fAvg("Colossal Whale Shark", "Ocean", "Clear", "Day", "Summer, Autumn", "Night Shrimp", 0.03, 1250000.0));
        a.add(fAvg("Dreadfin", "Ocean", "Foggy", "Night", "", "Shark Head", 0.33, 90000.0));
        a.add(fAvg("Greater White Shark", "Ocean", "Clear", "", "Autumn", "Shark Head", 0.44, 95000.0));
        a.add(fAvg("Lusca", "Ocean", "", "Day", "", "Meteor, Stag Beetle", 0.01, 2500000.0));
        a.add(fAvg("Magician Narwhal", "Ocean", "Clear", "", "Summer", "Golden Worm", 0.14, 175000.0));
        a.add(fAvg("Mosslurker", "Ocean", "Rain", "Night", "", "Shark Head", 0.09, 250000.0));
        a.add(fAvg("Narwhal", "Ocean", "Clear", "Day", "Summer", "Shrimp", 8.85, 1270.0));

        // --- Apollo's Song of Light ---
        a.add(fAvg("Broken Arrow", "Apollo's Song of Light", "", "", "", "—", 12.5, 0.25));
        a.add(fAvg("Gleamfin Minnow", "Apollo's Song of Light", "Clear", "Day", "Spring, Summer", "Minnow", 116.67, 0.4));
        a.add(fAvg("Sunscale Tetra", "Apollo's Song of Light", "Clear", "Day", "Summer", "Worm", 88.89, 0.6));
        a.add(fAvg("Beamtail Koi", "Apollo's Song of Light", "Clear", "Day", "Spring, Summer", "Seaweed", 12.92, 8.0));
        a.add(fAvg("Radiant Guppy", "Apollo's Song of Light", "Clear", "Day", "Spring, Summer", "Minnow", 207.14, 0.45));
        a.add(fAvg("Lumen Bass", "Apollo's Song of Light", "Clear, Windy", "Day", "Spring, Autumn", "Minnow", 14.72, 12.5));
        a.add(fAvg("Prismfin Trout", "Apollo's Song of Light", "Clear", "Day", "Spring, Summer", "Insect", 16.47, 11.5));
        a.add(fAvg("Auric Angelfish", "Apollo's Song of Light", "Clear", "Day", "Summer", "Coral", 74.29, 4.5));
        a.add(fAvg("Dawnflare Eel", "Apollo's Song of Light", "Clear, Windy", "Day", "Spring, Summer", "Squid", 57.0, 34.0));
        a.add(fAvg("Solstice Ray", "Apollo's Song of Light", "Clear", "Day", "Summer", "Shrimp", 25.42, 80.0));
        a.add(fAvg("Empyrean Sunwhale", "Apollo's Song of Light", "Clear", "Day", "Summer", "Shark Head", 16.43, 500.0));
        a.add(fAvg("Helios Sunray", "Apollo's Song of Light", "Clear", "Day", "Summer", "Golden Worm", 45.71, 650.0));

        // --- Atlantean Storm ---
        a.add(fAvg("Abyss Snapper", "Atlantean Storm", "Foggy", "", "Autumn", "Fish Head", 27.5, 2.75));
        a.add(fAvg("Tempest Ray", "Atlantean Storm", "Windy", "", "Winter", "Seaweed", 54.5, 1.25));
        a.add(fAvg("Vortex Barracuda", "Atlantean Storm", "Clear", "", "Summer", "Minnow", 14.06, 12.0));
        a.add(fAvg("Whirlpool Marlin", "Atlantean Storm", "Rain", "", "Spring", "Squid", 24.67, 6.5));
        a.add(fAvg("Cyclone Mako", "Atlantean Storm", "Windy", "", "Spring", "Fish Head", 4.36, 60.0));
        a.add(fAvg("Typhoon Tuna", "Atlantean Storm", "Rain", "", "Winter", "Fish Head", 7.58, 32.5));
        a.add(fAvg("Maelstorm Shark", "Atlantean Storm", "Foggy", "", "Autumn", "Truffle Worm", 4.04, 375.0));
        a.add(fAvg("Void Angler", "Atlantean Storm", "Clear", "", "Summer", "Truffle Worm", 2.94, 950.0));

        // --- Bellona's Frenzy of War ---
        a.add(fAvg("Rusty Hook", "Bellona's Frenzy of War", "", "", "", "—", 10.0, 0.3));
        a.add(fAvg("Rustscale Minnow", "Bellona's Frenzy of War", "Clear", "Day", "", "Minnow", 116.67, 0.4));
        a.add(fAvg("Splinterfin Carp", "Bellona's Frenzy of War", "Windy", "Day", "", "Worm", 26.67, 2.0));
        a.add(fAvg("Bladeback Perch", "Bellona's Frenzy of War", "Windy", "Day", "", "Shrimp", 25.0, 4.0));
        a.add(fAvg("Ironjaw Guppy", "Bellona's Frenzy of War", "Clear", "Day", "", "Minnow", 140.0, 0.65));
        a.add(fAvg("Speartail Pike", "Bellona's Frenzy of War", "Rain", "Night", "", "Minnow", 13.0, 14.0));
        a.add(fAvg("Warstripe Bass", "Bellona's Frenzy of War", "Windy", "Night", "", "Minnow", 11.0, 17.0));
        a.add(fAvg("Shieldbearer Koi", "Bellona's Frenzy of War", "Clear", "Day", "", "Coral", 33.33, 10.0));
        a.add(fAvg("Bloodfang Barracuda", "Bellona's Frenzy of War", "Stormy", "Night", "", "Fish Head", 22.22, 60.0));
        a.add(fAvg("Gladiator Eel", "Bellona's Frenzy of War", "Stormy", "Night", "", "Squid", 30.0, 40.0));
        a.add(fAvg("Warlord Sturgeon", "Bellona's Frenzy of War", "Stormy", "Night", "", "Shark Head", 15.0, 350.0));
        a.add(fAvg("Legionnaire Lamprey", "Bellona's Frenzy of War", "", "", "", "Nightmare Larva", 0.55, 52500.0));

        // --- Sunstone Island ---
        a.add(fAvg("Communication Circuit", "Sunstone Island", "", "", "", "Magnet", 221.43, 1.3));
        a.add(fAvg("Glassfish", "Sunstone Island", "Clear", "", "", "Flakes", 127.5, 0.25));
        a.add(fAvg("Sweetfish", "Sunstone Island", "Clear", "", "Autumn", "Worm", 104.0, 0.35));
        a.add(fAvg("Chinfish", "Sunstone Island", "Rain", "", "Autumn, Winter", "—", 26.25, 3.0));
        a.add(fAvg("Longtail Bass", "Sunstone Island", "Foggy", "", "Spring, Summer", "Shrimp", 27.0, 3.0));
        a.add(fAvg("Red Tang", "Sunstone Island", "", "", "Spring, Summer", "Flakes", 72.67, 0.9));
        a.add(fAvg("Trumpetfish", "Sunstone Island", "", "Day", "Autumn, Summer", "Shrimp", 110.0, 1.45));
        a.add(fAvg("Mahi Mahi", "Sunstone Island", "Clear, Windy", "", "Spring", "—", 23.47, 11.0));
        a.add(fAvg("Napoleonfish", "Sunstone Island", "Windy", "Day", "Summer", "—", 9.86, 30.0));
        a.add(fAvg("Ancient Wood", "Sunstone Island", "", "", "", "—", 7500.0, 0.15));
        a.add(fAvg("Sunfish", "Sunstone Island", "Clear", "Day", "Summer", "—", 1.85, 700.0));
        a.add(fAvg("Wiifish", "Sunstone Island", "", "", "Autumn", "—", 45.1, 30.0));
        a.add(fAvg("Voltfish", "Sunstone Island", "Rain", "Night", "", "Super Flakes", 2082.5, 1.2));
        a.add(fAvg("Speed Core", "Sunstone Island", "", "", "", "—", 4250.77, 1.25));
        a.add(fAvg("Tartaruga", "Sunstone Island", "Foggy", "", "Winter", "Mist Worms", 2.9, 2475.0));
        a.add(fAvg("Crustal Colossus", "Sunstone Island", "", "", "", "—", 6.0, 5000.5));

        // --- Grand Reef ---
        a.add(fAvg("Coral Chromis", "Grand Reef", "", "", "", "Flakes", 26.0, 1.25));
        a.add(fAvg("Reef Minnow", "Grand Reef", "", "", "", "Seaweed", 85.0, 0.35));
        a.add(fAvg("Coral Guard", "Grand Reef", "", "", "", "Shrimp", 12.0, 6.5));
        a.add(fAvg("Reef Goby", "Grand Reef", "", "", "", "Worm", 35.0, 2.0));
        a.add(fAvg("Crystal Wrasse", "Grand Reef", "", "", "", "Insect", 24.11, 6.5));
        a.add(fAvg("Reef Parrotfish", "Grand Reef", "", "", "", "Coral", 17.45, 13.5));
        a.add(fAvg("Coral Emperor", "Grand Reef", "", "", "", "Fish Head", 67.9, 22.5));
        a.add(fAvg("Grand Reef Guardian", "Grand Reef", "", "", "", "Truffle Worm", 43.28, 60.0));

        // --- The Depths ---
        a.add(fAvg("Deep-sea Dragonfish", "The Depths", "", "Night", "", "Deep Coral", 13.0, 2.4));
        a.add(fAvg("Deep-sea Hatchetfish", "The Depths", "", "Night", "", "Seaweed", 14.57, 2.0));
        a.add(fAvg("Depth Octopus", "The Depths", "", "Day", "", "Coral", 28.13, 5.5));
        a.add(fAvg("Frilled Shark", "The Depths", "", "Night", "", "Fish Head", 23.89, 6.5));
        a.add(fAvg("Luminescent Minnow", "The Depths", "", "Night", "Spring", "Seaweed", 262.5, 0.5));
        a.add(fAvg("Three-eyed Fish", "The Depths", "", "Night", "", "Seaweed", 35.83, 4.0));
        a.add(fAvg("Black Dragon Fish", "The Depths", "", "Night", "", "Deep Coral", 8.53, 27.5));
        a.add(fAvg("Goblin Shark", "The Depths", "", "Night", "Spring, Summer", "Fish Head", 7.51, 32.5));
        a.add(fAvg("Spider Crab", "The Depths", "", "Day", "Summer", "Deep Coral", 13.2, 16.5));
        a.add(fAvg("Ancient Eel", "The Depths", "", "Night", "Spring, Summer", "Coal", 9.78, 150.0));
        a.add(fAvg("Nautilus", "The Depths", "", "Night", "Spring, Summer", "Super Flakes", 22.53, 60.0));
        a.add(fAvg("Small Spine Chimera", "The Depths", "", "Day", "Spring, Summer", "Seaweed", 12.51, 115.0));
        a.add(fAvg("Barreleye Fish", "The Depths", "", "Night", "Summer", "Deep Coral", 446.67, 10.0));
        a.add(fAvg("Mutated Shark", "The Depths", "", "Night", "Winter", "Fish Head", 10.75, 300.0));
        a.add(fAvg("Sea Snake", "The Depths", "", "Night", "Winter", "Fish Head", 61.25, 55.0));
        a.add(fAvg("Ancient Depth Serpent", "The Depths", "", "Night", "", "Truffle Worm", 31.57, 750.0));

        // --- Terrapin Island ---
        a.add(fAvg("Chinook Salmon", "Terrapin Island", "", "", "Autumn", "Minnow", 5.63, 25.0));
        a.add(fAvg("Gudgeon", "Terrapin Island", "", "Day", "Spring, Summer", "Insect", 166.67, 0.2));
        a.add(fAvg("Smallmouth Bass", "Terrapin Island", "Windy", "", "Spring, Summer", "Worm", 30.59, 1.1));
        a.add(fAvg("Walleye", "Terrapin Island", "", "", "Spring, Autumn", "Minnow", 27.0, 2.9));
        a.add(fAvg("White Bass", "Terrapin Island", "Foggy", "Day", "Spring, Summer", "Minnow", 43.2, 1.4));
        a.add(fAvg("Redeye Bass", "Terrapin Island", "Windy", "Day", "Spring, Autumn", "Flakes", 150.0, 0.9));
        a.add(fAvg("King Oyster", "Terrapin Island", "", "", "Summer, Autumn", "—", 304.0, 0.7));
        a.add(fAvg("Golden Smallmouth Bass", "Terrapin Island", "Foggy", "Day", "Autumn", "Flakes", 370.89, 3.0));
        a.add(fAvg("Olm", "Terrapin Island", "Clear, Foggy", "Night", "", "Flakes", 3987.5, 0.25));
        a.add(fAvg("Sea Turtle", "Terrapin Island", "", "Day", "", "Super Flakes", 20.85, 110.0));
        a.add(fAvg("Manatee", "Terrapin Island", "Clear", "Day", "Spring, Winter", "Seaweed", 3.13, 1250.0));

        // --- Moosewood ---
        a.add(fAvg("Yellowfin Tuna", "Moosewood", "", "", "Summer", "—", 0.81, 90.5));
        a.add(fAvg("Largemouth Bass", "Moosewood", "Rain", "", "Spring, Summer", "Worm", 11.56, 2.75));
        a.add(fAvg("Anchovy", "Moosewood", "Clear", "Day", "Spring", "—", 166.67, 0.2));
        a.add(fAvg("Bream", "Moosewood", "Foggy", "Day", "Spring, Winter", "Worm", 19.26, 1.9));
        a.add(fAvg("Red Snapper", "Moosewood", "", "", "Summer, Autumn", "—", 7.57, 4.0));
        a.add(fAvg("Sockeye Salmon", "Moosewood", "Rain", "", "Autumn, Winter", "Bagel", 7.29, 4.5));
        a.add(fAvg("Trout", "Moosewood", "Clear", "", "", "Insect", 10.4, 2.95));
        a.add(fAvg("Carp", "Moosewood", "", "", "", "Bagel", 21.6, 3.0));
        a.add(fAvg("Goldfish", "Moosewood", "Clear", "Day", "Summer", "Flakes", 145.71, 0.45));
        a.add(fAvg("Eel", "Moosewood", "", "Night", "", "—", 48.22, 2.65));
        a.add(fAvg("Flounder", "Moosewood", "Windy", "Night", "", "Squid", 38.18, 3.5));
        a.add(fAvg("Pike", "Moosewood", "Rain", "", "Autumn, Spring", "Insect", 63.43, 2.35));
        a.add(fAvg("Snook", "Moosewood", "Clear, Foggy", "", "Spring", "Shrimp", 29.71, 5.0));
        a.add(fAvg("Whiptail Catfish", "Moosewood", "", "Night", "Spring, Autumn", "Seaweed", 575.0, 2.0));
        a.add(fAvg("Whisker Bill", "Moosewood", "", "", "", "Truffle Worm", 31.0, 67.5));
        a.add(fAvg("Treble Bass", "Moosewood", "", "", "", "Magnet", 1181.33, 2.75));
        a.add(fAvg("Cataclysm Carp", "Moosewood", "", "", "", "—", 6.0, 5000.5));

        // --- Vertigo ---
        a.add(fAvg("Night Shrimp", "Vertigo", "Clear", "Day", "Summer, Winter", "—", 250.0, 0.15));
        a.add(fAvg("Spiderfish", "Vertigo", "", "", "Winter", "—", 51.0, 0.65));
        a.add(fAvg("Twilight Eel", "Vertigo", "", "", "Winter", "Insect", 5.75, 15.0));
        a.add(fAvg("Fangborn Gar", "Vertigo", "Foggy", "", "", "Fish Head", 6.18, 27.5));
        a.add(fAvg("Abyssacuda", "Vertigo", "", "", "Spring, Summer", "Minnow", 33.45, 8.25));
        a.add(fAvg("Voidfin Mahi", "Vertigo", "Clear, Windy", "", "Spring", "Truffle Worm", 23.74, 11.5));
        a.add(fAvg("Rubber Ducky", "Vertigo", "Rain", "", "", "—", 2537.14, 0.4));
        a.add(fAvg("Isonade", "Vertigo", "", "", "", "Truffle Worm", 2.62, 950.0));
        a.add(fAvg("The Depths Key", "Vertigo", "", "Day", "", "Magnet", 48.88, 75.0));

        // --- Cryogenic Canal ---
        a.add(fAvg("Frost Minnow", "Cryogenic Canal", "", "Day", "Winter", "Worm", 67.5, 1.2));
        a.add(fAvg("Snowflake Smelt", "Cryogenic Canal", "Rain", "Day", "Winter", "Flakes", 54.5, 1.5));
        a.add(fAvg("Iced Perch", "Cryogenic Canal", "", "", "Winter", "Insect", 48.89, 3.25));
        a.add(fAvg("Snowback Char", "Cryogenic Canal", "", "Day", "Winter", "Insect", 29.6, 5.5));
        a.add(fAvg("Chillfin Herring", "Cryogenic Canal", "", "Day", "Winter", "Seaweed", 48.71, 5.0));
        a.add(fAvg("Frozen Pike", "Cryogenic Canal", "", "", "Winter", "Fish Head", 13.8, 17.5));
        a.add(fAvg("Icebreaker Haddock", "Cryogenic Canal", "", "Day", "Winter", "Fish Head", 8.73, 30.0));
        a.add(fAvg("Frostjaw Cod", "Cryogenic Canal", "", "Night", "Winter", "Fish Head", 18.6, 75.0));
        a.add(fAvg("Aurora Trout", "Cryogenic Canal", "Clear", "Night", "Winter", "Truffle Worm", 8.24, 300.0));
        a.add(fAvg("Glacial Sturgeon", "Cryogenic Canal", "", "Night", "Winter", "Truffle Worm", 6.59, 375.0));

        // --- Glacial Grotto ---
        a.add(fAvg("Frostling Goby", "Glacial Grotto", "", "Day", "Winter", "Insect", 38.57, 2.0));
        a.add(fAvg("Snowgill Dace", "Glacial Grotto", "", "Day", "Winter", "Worm", 42.4, 1.75));
        a.add(fAvg("Chillback Whitefish", "Glacial Grotto", "", "", "Winter", "Worm", 39.45, 4.0));
        a.add(fAvg("Icy Walleye", "Glacial Grotto", "", "Night", "Winter", "Minnow", 24.44, 6.5));
        a.add(fAvg("Frostbite Flounder", "Glacial Grotto", "", "", "Winter", "Squid", 11.37, 22.5));
        a.add(fAvg("Glacier Swordfish", "Glacial Grotto", "", "", "Winter", "Fish Head", 7.67, 32.5));
        a.add(fAvg("Icefang Barracuda", "Glacial Grotto", "", "", "Winter", "Fish Head", 7.67, 32.5));
        a.add(fAvg("Shiverfin Haddock", "Glacial Grotto", "", "Day", "Winter", "Fish Head", 28.17, 8.5));
        a.add(fAvg("Borealis Snapper", "Glacial Grotto", "Clear", "Night", "Winter", "Fish Head", 11.99, 120.0));
        a.add(fAvg("Icebeard Shark", "Glacial Grotto", "", "Night", "Winter", "Truffle Worm", 5.65, 450.0));

        // --- Forsaken Shores ---
        a.add(fAvg("Corsair Grouper", "Forsaken Shores", "", "Day", "Spring", "Seaweed", 2.5, 12.5));
        a.add(fAvg("Shortfin Mako Shark", "Forsaken Shores", "Rain", "Night", "", "Deep Coral", 0.52, 62.5));
        a.add(fAvg("Buccaneer Barracuda", "Forsaken Shores", "", "Night", "Winter", "Deep Coral", 4.48, 17.0));
        a.add(fAvg("Galleon Goliath", "Forsaken Shores", "", "Day", "Winter", "Squid", 5.5, 12.5));
        a.add(fAvg("Cutlass Fish", "Forsaken Shores", "", "Day", "Spring", "Worm", 9.2, 16.5));
        a.add(fAvg("Scurvy Sailfish", "Forsaken Shores", "", "Night", "Winter", "Shrimp", 3.36, 42.5));
        a.add(fAvg("Cursed Eel", "Forsaken Shores", "Rain", "Night", "Winter", "Coal", 16.12, 16.5));
        a.add(fAvg("Reefrunner Snapper", "Forsaken Shores", "", "Day", "", "Insect", 15.2, 16.5));
        a.add(fAvg("Shipwreck Barracuda", "Forsaken Shores", "Rain", "Night", "", "Coral", 61.27, 20.0));
        a.add(fAvg("Captain's Goldfish", "Forsaken Shores", "", "Day", "Summer", "Truffle Worm", 2124.0, 1.75));
        a.add(fAvg("Golden Seahorse", "Forsaken Shores", "", "Day", "Summer", "Weird Algae", 3827.5, 0.55));
        a.add(fAvg("Pirate Captain's Goldfish", "Forsaken Shores", "", "Day", "Summer", "Truffle Worm", 6520.33, 2.25));

        // --- Snowcap Island ---
        a.add(fAvg("Ice", "Snowcap Island", "", "", "", "Magnet", 2.5, 5.0));
        a.add(fAvg("Bluegill", "Snowcap Island", "Clear", "", "Summer, Spring", "Insect", 85.0, 0.35));
        a.add(fAvg("Herring", "Snowcap Island", "Clear, Windy", "Day", "Summer, Spring", "Shrimp", 47.27, 0.8));
        a.add(fAvg("Pollock", "Snowcap Island", "Foggy, Rain", "", "Summer", "—", 11.0, 3.0));
        a.add(fAvg("Red Drum", "Snowcap Island", "", "", "Spring, Autumn", "Insect", 22.4, 1.75));
        a.add(fAvg("Arctic Char", "Snowcap Island", "", "", "Spring, Autumn", "Insect", 18.67, 4.0));
        a.add(fAvg("Lingcod", "Snowcap Island", "Windy", "Day", "Autumn, Summer", "Fish Head", 16.29, 9.0));
        a.add(fAvg("Skipjack Tuna", "Snowcap Island", "", "", "", "—", 14.25, 11.5));
        a.add(fAvg("Moon Wood", "Snowcap Island", "", "", "", "—", 7500.0, 0.15));
        a.add(fAvg("Glacierfish", "Snowcap Island", "Rain, Foggy", "Night", "Winter", "Truffle Worm", 52.68, 50.0));
        a.add(fAvg("Ringle", "Snowcap Island", "Clear, Foggy", "Night", "Winter", "Bagel", 7385.0, 0.25));
        a.add(fAvg("Walrus", "Snowcap Island", "Clear", "", "Winter", "Shrimp", 2.14, 1450.0));

        // --- Roslit Bay & Overgrowth Caves ---
        a.add(fAvg("Translator Core", "Roslit Bay", "", "", "", "Magnet", 200.0, 1.3));
        a.add(fAvg("Squid", "Roslit Bay", "Foggy", "Night", "Winter", "Shrimp", 91.2, 1.5));
        a.add(fAvg("Yellow Boxfish", "Roslit Bay", "Rain", "Day", "", "Seaweed", 115.0, 1.25));
        a.add(fAvg("Dumbo Octopus", "Roslit Bay", "Rain", "", "Spring", "Worm", 455.5, 2.75));
        a.add(fAvg("Manta Ray", "Roslit Bay", "", "Night", "Spring, Summer", "Shrimp", 3.13, 887.5));
        a.add(fAvg("Aetherfin", "Roslit Bay", "", "", "", "—", 6.0, 5000.5));
        a.add(fAvg("Glass Diamond", "Overgrowth Caves", "", "", "", "—", 500.0, 3.75));

        return c;
    }

    static List<String> getAvailableLocations(List<Fish> catalog) {
        Set<String> locs = new TreeSet<>();
        for (Fish f : catalog) locs.add(f.location);
        List<String> list = new ArrayList<>();
        list.add("TODOS OS LOCAIS");
        list.addAll(locs);
        return list;
    }

    static Fish rollFish(Random random, List<Fish> catalog, String locationFilter,
                         WorldState world, double finalLuck, boolean ignoreTimePenalty) {
        List<Fish> pool = new ArrayList<>();
        for (Fish f : catalog) {
            if ("TODOS OS LOCAIS".equals(locationFilter) || f.location.equalsIgnoreCase(locationFilter)) {
                pool.add(f);
            }
        }
        if (pool.isEmpty()) pool = catalog;

        for (Fish f : pool) {
            if (f.fixedChanceMode && random.nextDouble() < f.fixedCatchChance) return f;
        }
        double totalWeight = 0.0;
        double[] weights = new double[pool.size()];
        for (int i = 0; i < pool.size(); i++) {
            weights[i] = pool.get(i).calculateSelectionWeight(world, finalLuck, ignoreTimePenalty);
            totalWeight += weights[i];
        }
        double roll = random.nextDouble() * totalWeight;
        double cumulative = 0.0;
        for (int i = 0; i < pool.size(); i++) {
            cumulative += weights[i];
            if (roll <= cumulative && weights[i] > 0) return pool.get(i);
        }
        return pool.get(0);
    }

    // ================= VARAS, RESULTADO DE CAPTURA E ROD MASTERY =================

    static class CatchResult {
        String fishName;
        int quantity;
        double totalValue;
        boolean success;
        boolean meteorTriggered;

        public CatchResult(String fishName, int quantity, double totalValue, boolean success, boolean meteorTriggered) {
            this.fishName = fishName;
            this.quantity = quantity;
            this.totalValue = totalValue;
            this.success = success;
            this.meteorTriggered = meteorTriggered;
        }
    }

    static class GradeInfo {
        int id;
        String name;
        double minLure, maxLure;
        double minLuck, maxLuck;
        double minRes, maxRes;
        double baseControl;
        double maxWeightKg; // -1 = Infinito
        int durability;
        double baseProgressSpeed;
        double baseForcedProgressSpeed;
        int meteorChancePercent = 5;

        public GradeInfo(int id, String name, double minLure, double maxLure,
                         double minLuck, double maxLuck, double minRes, double maxRes,
                         double baseControl, double maxWeightKg, int durability,
                         double baseProgressSpeed, double baseForcedProgressSpeed) {
            this.id = id;
            this.name = name;
            this.minLure = minLure;
            this.maxLure = maxLure;
            this.minLuck = minLuck;
            this.maxLuck = maxLuck;
            this.minRes = minRes;
            this.maxRes = maxRes;
            this.baseControl = baseControl;
            this.maxWeightKg = maxWeightKg;
            this.durability = durability;
            this.baseProgressSpeed = baseProgressSpeed;
            this.baseForcedProgressSpeed = baseForcedProgressSpeed;
        }

        public CatchResult generateStatsAndCatch(Random random, WorldState world, List<Fish> fishCatalog,
                                                 String locationFilter, boolean perfectCatch,
                                                 boolean masteryEnabled, boolean compactLog) {
            boolean infiniteLure = (minLure == -1);
            double lurespeed = infiniteLure ? -1 : minLure + (maxLure - minLure) * random.nextDouble();
            double luck = minLuck + (maxLuck - minLuck) * random.nextDouble();
            double resilience = minRes + (maxRes - minRes) * random.nextDouble();
            double control = baseControl;
            double progressSpeed = baseProgressSpeed;
            double forcedProgressSpeed = baseForcedProgressSpeed;
            int currentDurability = durability;

            luck *= world.weather.luckMult * world.sovereignWeather.luckMult * world.astralAnomaly.luckMult;
            if (!infiniteLure) lurespeed *= world.weather.lureMult;
            resilience *= world.weather.resMult;
            if (world.miniModifier == MiniModifier.LUCK) luck *= world.miniModBoost;

            switch (world.activePotion) {
                case LURE: if (!infiniteLure) lurespeed += 50.0; break;
                case LUCK: luck += 100.0; break;
                case ALL_SEASON: if (!infiniteLure) lurespeed += 25.0; break;
                default: break;
            }

            double xpMult = 1.0;
            if (world.astralAnomaly == AstralAnomaly.EVERSHIFTING_ECLIPSE) xpMult *= 1.25;

            boolean ignoreTimePenalty = name.equalsIgnoreCase("Nocturnal Rod");
            Fish caughtFish = rollFish(random, fishCatalog, locationFilter, world, luck, ignoreTimePenalty);

            double fishWeight = (caughtFish.minKg == caughtFish.maxKg)
                    ? caughtFish.minKg
                    : caughtFish.minKg + (caughtFish.maxKg - caughtFish.minKg) * random.nextDouble();
            fishWeight *= world.astralAnomaly.weightMult;
            if (world.miniModifier == MiniModifier.HIGH_WEIGHT) fishWeight *= world.miniModBoost;

            boolean overweight = (maxWeightKg != -1 && fishWeight > maxWeightKg);

            List<String> passiveLogs = new ArrayList<>();
            double valueMult = world.weather.sellMult;
            String mutationName = "Nenhuma";
            int totalQuantity = 1;
            String extraFishLog = null;
            boolean meteorTriggered = false;

            double mutationBonus = 0.0;
            if (world.modifier == Modifier.MUTATION_SURGE) mutationBonus += 0.15;
            if (world.activePotion == Potion.GLITCH) mutationBonus += 0.50;

            switch (id) {
                case 1: // CASTBOUND
                    xpMult *= 1.15;
                    passiveLogs.add("+15% XP de todos os peixes.");
                    if (masteryEnabled) {
                        currentDurability += 200;
                        passiveLogs.add("[MASTERY] +200 Durability, +50% Slash Rate, +5 Starting Progress e +10% base em Cosmos/Nebula/Energy/Fury.");
                    }
                    if (perfectCatch) {
                        control = -0.15;
                        passiveLogs.add("Slash Passives ativas (0.8s -> 0.1s, 5% -> 1% progresso). Control reduzido até -0.15 (barra 15%).");
                    } else {
                        control = -0.15;
                        forcedProgressSpeed += 30.0;
                        passiveLogs.add("Perfect Catch perdido: Slash desativado, Control fixado em -0.15 e +30% Forced Progress Speed.");
                    }
                    double castboundExtraChance = masteryEnabled ? 0.60 : 0.50;
                    if (random.nextDouble() < castboundExtraChance) {
                        String[] muts = {"Cosmos (8.55x)", "Nebula (9.2x)", "Energy (10.85x)", "Fury (11.7x)"};
                        String chosen = muts[random.nextInt(muts.length)];
                        totalQuantity += 1;
                        extraFishLog = "Peixe extra ganho com mutação: " + chosen;
                        passiveLogs.add("Passiva de Mutação (" + (int)(castboundExtraChance * 100) + "%): " + extraFishLog);
                    }
                    break;

                case 2: // OLYMPIAN GODBREAKER
                    passiveLogs.add("Durability " + currentDurability + " (pesca em qualquer líquido). +35% Progress Speed base.");
                    double pullProg = masteryEnabled ? 6.0 : 3.0;
                    passiveLogs.add("Gravity Pull (50% a cada 1.25s): puxa o peixe e dá +" + (int)pullProg + "% progresso.");
                    if (masteryEnabled) {
                        passiveLogs.add("[MASTERY] +10% chance Olympian (5x2%), -0.0981 Control no Starcaller Cry, +2 duração Disturbance, +1 peixe no Black Hole e Fixed Speed -75% -> -60%.");
                    }

                    boolean starcallerActive = random.nextDouble() < 0.30;
                    boolean hasGravitas = random.nextDouble() < Math.min(1.0, 0.30 + mutationBonus);
                    boolean hasCragged = !hasGravitas && random.nextDouble() < Math.min(1.0, 0.30 + mutationBonus);

                    if (hasGravitas) {
                        valueMult = Math.max(valueMult, 9.81);
                        mutationName = "Gravitas (9.81x)";
                    } else if (hasCragged) {
                        valueMult = Math.max(valueMult, 7.0);
                        mutationName = "Cragged (7x)";
                    }

                    if (starcallerActive) {
                        double ctrlPenalty = masteryEnabled ? 0.0981 : 0.15;
                        control -= ctrlPenalty;
                        int distCatches = masteryEnabled ? 5 : 3;
                        passiveLogs.add(String.format("Starcaller Cry ATIVO! Control -%.4f e +5 Disturbance por %d capturas.", ctrlPenalty, distCatches));
                        if (perfectCatch) {
                            int extra = (2 + random.nextInt(4)) + (masteryEnabled ? 1 : 0);
                            totalQuantity += extra;
                            passiveLogs.add("Black Hole invocado! Concedeu +" + extra + " peixes extras (70% Cragged / 30% Gravitas).");
                        } else {
                            passiveLogs.add("Perfect Catch falhou: Black Hole foi cancelado!");
                        }
                        if (hasGravitas) {
                            fishWeight *= 1.981;
                            passiveLogs.add("Collapsing Gravity ATIVO! Peso final multiplicado por 1.981x.");
                        }
                    }

                    if (random.nextDouble() < (meteorChancePercent / 100.0)) {
                        meteorTriggered = true;
                        passiveLogs.add("METEOR SHOWER INVOCADO (" + meteorChancePercent + "% chance)! 12 meteoros (+6% progresso cada). Chance resetada para 5%.");
                        meteorChancePercent = 5;
                    } else {
                        int oldChance = meteorChancePercent;
                        meteorChancePercent = Math.min(100, meteorChancePercent + 5);
                        passiveLogs.add("Meteor Shower não ativou (" + oldChance + "% -> agora " + meteorChancePercent + "%).");
                    }
                    break;

                case 3: // NOCTURNAL ROD
                    passiveLogs.add("Remove todas as penalidades de Luck por horário do dia.");
                    if (world.period == TimePeriod.NIGHT) {
                        progressSpeed += 10.0;
                        passiveLogs.add("Bônus Noturno: +10% Progress Speed.");
                        if (random.nextDouble() < Math.min(1.0, 0.08 + mutationBonus)) {
                            valueMult = Math.max(valueMult, 6.5);
                            mutationName = "Luminescent (6.5x)";
                            passiveLogs.add("Mutação Luminescent (8% à noite) ativada!");
                        }
                    }
                    break;

                case 4: // REQUIEM
                    double lockedClick = masteryEnabled ? 2.5 : 2.0;
                    passiveLogs.add("Cada início/fim de input concede +5% Progress (+" + lockedClick + "% em Progress Locked <= -50%).");
                    double huskChance = Math.min(1.0, (masteryEnabled ? 0.25 : 0.20) + mutationBonus);
                    if (masteryEnabled) {
                        passiveLogs.add("[MASTERY] +5% chance de Husk (25% base) e +0.5% click progress.");
                    }
                    if (random.nextDouble() < huskChance) {
                        mutationName = "Husk (0.14x)";
                        valueMult = 0.14;
                        double originalWeight = fishWeight;
                        fishWeight *= 0.4;
                        totalQuantity += 1;
                        extraFishLog = String.format("Arcane Finality: Duplicata com Requies (9.8x) e %.2f kg (1.6x peso base)!", originalWeight * 1.6);
                        passiveLogs.add("Husk ativado -> " + extraFishLog);
                    }
                    break;

                case 5: // TRYHARD ROD
                    mutationName = "Tryhard (10x)";
                    valueMult = Math.max(valueMult, 10.0);
                    if (masteryEnabled) {
                        if (!infiniteLure) lurespeed *= 1.20;
                        forcedProgressSpeed += 15.0;
                        progressSpeed += 10.0;
                        passiveLogs.add("[MASTERY] +20% Lure Speed, +15% Forced Progress Speed e +10% Progress Speed.");
                    }
                    passiveLogs.add("100% chance de mutação Tryhard (10x).");
                    break;
            }

            if (overweight) {
                if (compactLog) {
                    System.out.printf("  [FALHA] %s (%.1f kg) excedeu limite da vara.%n", caughtFish.name, fishWeight);
                } else {
                    System.out.printf("%n[FALHA] %s pesa %.2f kg e excedeu o limite da vara!%n%n", caughtFish.name, fishWeight);
                }
                return new CatchResult(caughtFish.name, 0, 0.0, false, meteorTriggered);
            }

            double totalValue = (fishWeight * caughtFish.baseValuePerKg) * valueMult * totalQuantity;

            if (compactLog) {
                String mTag = meteorTriggered ? " [METEOR SHOWER!]" : (id == 2 ? " [Meteor: " + meteorChancePercent + "%]" : "");
                System.out.printf("  %s (%s) | %dx | %.1f kg | Mutação: %s | $%.2f C$%s%n",
                        caughtFish.name, caughtFish.location, totalQuantity, fishWeight, mutationName, totalValue, mTag);
            } else {
                String lureStr = infiniteLure ? "Inf" : String.format("%.1f", lurespeed);
                String maxWeightStr = (maxWeightKg == -1) ? "Infinito" : String.format("%,.0f kg", maxWeightKg);
                double barWidthPercent = Math.max(3.0, (0.30 + control) * 100.0);

                System.out.printf("[%d] Vara: %s | Mastery (Lv 1000): %s%n", id, name, (masteryEnabled ? "LIGADO" : "DESLIGADO"));
                System.out.printf("    Lurespeed: %s | Luck Final: %.1f | Resilience: %.1f%n", lureStr, luck, resilience);
                System.out.printf("    Control: %.4f (Barra: %.1f%%) | Peso Máx: %s | Durability: %d%n", control, barWidthPercent, maxWeightStr, currentDurability);
                System.out.printf("    Progress Speed: +%.0f%% | Forced Progress Speed: +%.0f%% | XP Mult: %.2fx%n", progressSpeed, forcedProgressSpeed, xpMult);

                System.out.println("\n--- Passivas e Mecânicas ---");
                for (String log : passiveLogs) {
                    System.out.println("  • " + log);
                }

                System.out.println("\n=== Resultado da Captura ===");
                System.out.printf("  Peixe       : %s [%s] (%s)%n", caughtFish.name, caughtFish.rarity.label, caughtFish.location);
                System.out.printf("  Isca Pref.  : %s%n", caughtFish.preferredBait);
                System.out.printf("  Quantidade  : %dx%n", totalQuantity);
                System.out.printf("  Peso Unit.  : %.2f kg%n", fishWeight);
                System.out.printf("  Mutação     : %s%n", mutationName);
                if (extraFishLog != null) {
                    System.out.printf("  Extra       : %s%n", extraFishLog);
                }
                System.out.printf("  Valor Total : $%.2f C$%n%n", totalValue);
            }

            return new CatchResult(caughtFish.name, totalQuantity, totalValue, true, meteorTriggered);
        }
    }

    // ================= MENU INTERATIVO COM SCANNER =================

    private static int readInt(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
            } catch (NumberFormatException ignored) {}
            System.out.printf("  Valor inválido! Digite um número entre %d e %d.%n", min, max);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();
        List<Fish> fishCatalog = createFishCatalog();
        List<String> locations = getAvailableLocations(fishCatalog);

        Map<Integer, GradeInfo> grades = new HashMap<>();
        grades.put(1, new GradeInfo(1, "Castbound", -1, -1, 390.0, 390.0, 37.2, 37.2,
                0.14, -1, 100, 0.0, 0.0));
        grades.put(2, new GradeInfo(2, "Olympian Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0,
                0.18, -1, 200, 35.0, 0.0));
        grades.put(3, new GradeInfo(3, "Nocturnal Rod", 90.0, 120.0, 180.0, 190.0, 25.0, 50.0,
                0.10, 200000.0, 100, 0.0, 0.0));
        grades.put(4, new GradeInfo(4, "Requiem", 80.0, 90.0, 125.0, 175.0, 20.0, 40.0,
                0.10, 1500000.0, 100, 0.0, 0.0));
        grades.put(5, new GradeInfo(5, "Tryhard Rod", 10.0, 35.0, 55.0, 60.0, -50.0, -50.0,
                -0.27, -1, 100, 165.0, 135.0));

        int selectedRodId = 2;
        int selectedLocationIdx = 0;
        boolean masteryEnabled = false;
        boolean perfectCatch = true;
        Season currentSeason = Season.SPRING;
        Potion activePotion = Potion.ALL_SEASON;
        AstralAnomaly lensAnomaly = AstralAnomaly.NONE;
        WorldState world = new WorldState(random, currentSeason, activePotion, lensAnomaly);

        boolean running = true;
        while (running) {
            GradeInfo currentRod = grades.get(selectedRodId);
            String currentLocation = locations.get(selectedLocationIdx);
            System.out.println("\n================ SIMULADOR FISCH (" + fishCatalog.size() + " entradas) ================");
            System.out.printf("Vara atual : [%d] %s%s%n", currentRod.id, currentRod.name,
                    (currentRod.id == 2 ? " (Meteor Shower: " + currentRod.meteorChancePercent + "%)" : ""));
            System.out.printf("Bestiário  : %s%n", currentLocation);
            System.out.printf("Rod Mastery: %s | Perfect Catch: %s%n",
                    (masteryEnabled ? "LIGADO (Lv 1000)" : "DESLIGADO"),
                    (perfectCatch ? "SIM" : "NÃO"));
            System.out.printf("Ambiente   : %s | %s | %s | Poção: %s%n",
                    world.period.label, world.season.label, world.weather.label, world.activePotion.name());
            System.out.println("-----------------------------------------------------------------");
            System.out.println("1. Pescar 1 vez (detalhado)");
            System.out.println("2. Simular várias pescarias seguidas (acumula Meteor Shower)");
            System.out.println("3. Trocar Vara");
            System.out.println("4. Ligar / Desligar Rod Mastery (nível 1000)");
            System.out.println("5. Alternar Perfect Catch (SIM / NÃO)");
            System.out.println("6. Alterar Estação / Poção / Lente Astral");
            System.out.println("7. Girar novo Dia/Noite e Clima");
            System.out.println("8. Ver detalhes completos do ambiente atual");
            System.out.println("9. Trocar Local / Bestiário");
            System.out.println("0. Sair");
            System.out.println("=================================================================");

            int option = readInt(sc, "Escolha uma opção: ", 0, 9);

            switch (option) {
                case 1:
                    System.out.println();
                    world.printEnvironment();
                    currentRod.generateStatsAndCatch(random, world, fishCatalog, currentLocation, perfectCatch, masteryEnabled, false);
                    break;

                case 2:
                    int count = readInt(sc, "Quantas pescarias deseja simular? (1 a 100): ", 1, 100);
                    System.out.printf("%n--- Simulando %d pescarias em [%s] com %s (Mastery: %s) ---%n",
                            count, currentLocation, currentRod.name, (masteryEnabled ? "ON" : "OFF"));

                    double totalEarned = 0.0;
                    int totalFish = 0;
                    int failures = 0;
                    int meteors = 0;

                    for (int i = 1; i <= count; i++) {
                        System.out.printf("#%02d:", i);
                        CatchResult res = currentRod.generateStatsAndCatch(random, world, fishCatalog, currentLocation, perfectCatch, masteryEnabled, true);
                        if (res.success) {
                            totalEarned += res.totalValue;
                            totalFish += res.quantity;
                        } else {
                            failures++;
                        }
                        if (res.meteorTriggered) meteors++;
                    }

                    System.out.println("--- Resumo da Simulação ---");
                    System.out.printf("  Peixes capturados : %d | Falhas (peso): %d%n", totalFish, failures);
                    if (currentRod.id == 2) {
                        System.out.printf("  Meteor Showers    : %d (Chance atual acumulada: %d%%)%n",
                                meteors, currentRod.meteorChancePercent);
                    }
                    System.out.printf("  Lucro Total       : $%.2f C$%n", totalEarned);
                    break;

                case 3:
                    System.out.println("\nEscolha a vara:");
                    for (int i = 1; i <= 5; i++) {
                        System.out.printf("  %d. %s%n", i, grades.get(i).name);
                    }
                    selectedRodId = readInt(sc, "ID da vara: ", 1, 5);
                    break;

                case 4:
                    masteryEnabled = !masteryEnabled;
                    System.out.println("  >> Rod Mastery (Lv 1000) agora está: " + (masteryEnabled ? "LIGADO" : "DESLIGADO"));
                    break;

                case 5:
                    perfectCatch = !perfectCatch;
                    System.out.println("  >> Perfect Catch agora está: " + (perfectCatch ? "SIM" : "NÃO"));
                    break;

                case 6:
                    System.out.println("\nEstações: 1-SPRING | 2-SUMMER | 3-AUTUMN | 4-WINTER");
                    int s = readInt(sc, "Escolha a estação: ", 1, 4);
                    currentSeason = Season.values()[s - 1];

                    System.out.println("Poções: 1-NONE | 2-LURE | 3-LUCK | 4-GLITCH | 5-ALL_SEASON");
                    int p = readInt(sc, "Escolha a poção: ", 1, 5);
                    activePotion = Potion.values()[p - 1];

                    System.out.println("Lentes (Anomalias Astrais - só à Noite):");
                    AstralAnomaly[] anomalies = AstralAnomaly.values();
                    for (int i = 0; i < anomalies.length; i++) {
                        System.out.printf("  %d. %s%n", i + 1, anomalies[i].label);
                    }
                    int a = readInt(sc, "Escolha a lente: ", 1, anomalies.length);
                    lensAnomaly = anomalies[a - 1];

                    world = new WorldState(random, currentSeason, activePotion, lensAnomaly);
                    System.out.println("  >> Ambiente atualizado com as novas configurações!");
                    break;

                case 7:
                    world = new WorldState(random, currentSeason, activePotion, lensAnomaly);
                    System.out.println("  >> Novo ciclo de Dia/Noite e clima sorteado!");
                    world.printEnvironment();
                    break;

                case 8:
                    System.out.println();
                    world.printEnvironment();
                    break;

                case 9:
                    System.out.println("\nEscolha o Local / Bestiário:");
                    for (int i = 0; i < locations.size(); i++) {
                        System.out.printf("  %d. %s%n", i + 1, locations.get(i));
                    }
                    selectedLocationIdx = readInt(sc, "Número do local: ", 1, locations.size()) - 1;
                    System.out.println("  >> Local alterado para: " + locations.get(selectedLocationIdx));
                    break;

                case 0:
                    running = false;
                    System.out.println("Saindo do simulador. Boas pescarias!");
                    break;
            }
        }
        sc.close();
    }
}
