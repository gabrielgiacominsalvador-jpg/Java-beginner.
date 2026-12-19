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

            // 1. Ciclo Dia / Noite (50% cada - 12.5 min cada)
            this.period = random.nextBoolean() ? TimePeriod.DAY : TimePeriod.NIGHT;

            // Anomalias astrais só podem ser invocadas à noite
            this.astralAnomaly = (this.period == TimePeriod.NIGHT && astralAnomaly != null)
                    ? astralAnomaly : AstralAnomaly.NONE;

            // 2. Clima Principal com as chances exatas da wiki
            this.weather = rollPrimaryWeather(random, this.period);

            // 3. Clima Secundário (Sovereign Weathers naturais)
            this.sovereignWeather = rollSovereignWeather(random);

            // 4. Modificador de Servidor
            this.modifier = rollModifier(random, this.period);

            // 5. Mini-Modificador (25% de chance na virada do ciclo, boost de 1.1x a 2.0x)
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

    // ================= SISTEMA DE PEIXES =================

    static class Fish {
        String name;
        String location;
        Rarity rarity;
        double minKg, maxKg;
        double baseValuePerKg;
        Weather preferredWeather;
        List<Season> preferredSeasons;
        TimePeriod preferredTime; // null = sem preferência
        boolean fixedChanceMode;
        double fixedCatchChance;

        public Fish(String name, String location, Rarity rarity, double minKg, double maxKg, double baseValuePerKg,
                    Weather preferredWeather, List<Season> preferredSeasons, TimePeriod preferredTime,
                    boolean fixedChanceMode, double fixedCatchChance) {
            this.name = name;
            this.location = location;
            this.rarity = rarity;
            this.minKg = minKg;
            this.maxKg = maxKg;
            this.baseValuePerKg = baseValuePerKg;
            this.preferredWeather = preferredWeather;
            this.preferredSeasons = (preferredSeasons == null) ? new ArrayList<>() : preferredSeasons;
            this.preferredTime = preferredTime;
            this.fixedChanceMode = fixedChanceMode;
            this.fixedCatchChance = fixedCatchChance;
        }

        public double calculateSelectionWeight(WorldState world, double finalLuck, boolean ignoreTimePenalty) {
            if (fixedChanceMode) return 0.0;

            double weight = 100.0 + (finalLuck * 0.5);

            // Regra da Wiki: Estação preferida +25%, fora dela -15% (All Season ignora penalidade)
            if (!preferredSeasons.isEmpty() && (preferredSeasons.contains(world.season) || world.activePotion == Potion.ALL_SEASON)) {
                weight *= 1.25;
            } else {
                weight *= 0.85;
            }

            // Regra da Wiki: Clima preferido +35%
            if (preferredWeather != null && world.weather == preferredWeather) {
                weight *= 1.35;
            }

            // Regra da Wiki: Fora do horário preferido -75% (anulado pela Nocturnal Rod)
            if (preferredTime != null && world.period != preferredTime && !ignoreTimePenalty) {
                weight *= 0.25;
            }

            // Night of the Fireflies: peixes noturnos têm 2x catch rate
            if (preferredTime == TimePeriod.NIGHT && world.modifier == Modifier.NIGHT_OF_FIREFLIES) {
                weight *= 2.0;
            }

            return weight;
        }
    }

    static List<Fish> createFishCatalog() {
        List<Fish> catalog = new ArrayList<>();
        catalog.add(new Fish("Flower Guardian", "Living Garden", Rarity.EXOTIC,
                704.0, 704.0, 1.6, Weather.CLEAR, Arrays.asList(Season.SPRING), null, false, 0.0));
        catalog.add(new Fish("Megalodon", "Ancient Isle", Rarity.EXOTIC,
                50000.0, 140700.0, 0.466, null, Collections.emptyList(), null, false, 0.0));
        catalog.add(new Fish("Colossal Blue Dragon", "Luminescent Cavern", Rarity.EXOTIC,
                50000.0, 200000.0, 0.667, Weather.CLEAR, Arrays.asList(Season.SPRING, Season.SUMMER), null, false, 0.0));
        catalog.add(new Fish("Golden Sea Pearl", "Roslit Bay", Rarity.EXOTIC,
                0.1, 0.6, 8750.0, null, Collections.emptyList(), null, true, 0.0016));
        return catalog;
    }

    static Fish rollFish(Random random, List<Fish> catalog, WorldState world, double finalLuck, boolean ignoreTimePenalty) {
        for (Fish f : catalog) {
            if (f.fixedChanceMode && random.nextDouble() < f.fixedCatchChance) {
                return f;
            }
        }
        double totalWeight = 0.0;
        double[] weights = new double[catalog.size()];
        for (int i = 0; i < catalog.size(); i++) {
            weights[i] = catalog.get(i).calculateSelectionWeight(world, finalLuck, ignoreTimePenalty);
            totalWeight += weights[i];
        }
        double roll = random.nextDouble() * totalWeight;
        double cumulative = 0.0;
        for (int i = 0; i < catalog.size(); i++) {
            cumulative += weights[i];
            if (roll <= cumulative && weights[i] > 0) return catalog.get(i);
        }
        return catalog.get(0);
    }

    // ================= PASSIVAS E VARAS =================

    static class Passive {
        String name;
        double baseChance;
        String effectDescription;
        boolean requiresNight;
        Season requiredSeason;

        public Passive(String name, double baseChance, String effectDescription, boolean requiresNight, Season requiredSeason) {
            this.name = name;
            this.baseChance = baseChance;
            this.effectDescription = effectDescription;
            this.requiresNight = requiresNight;
            this.requiredSeason = requiredSeason;
        }

        public double getEffectiveChance(WorldState world) {
            double chance = baseChance;
            if (world.weather == Weather.AURORA) chance += 0.19;
            if (world.activePotion == Potion.GLITCH) chance += 0.50;
            if (world.modifier == Modifier.MUTATION_SURGE && name.startsWith("Mutation")) chance += 0.15;
            if (world.miniModifier == MiniModifier.MUTATION && name.startsWith("Mutation")) chance *= world.miniModBoost;
            return Math.min(1.0, chance);
        }

        public boolean tryActivate(Random random, WorldState world) {
            if (requiresNight && world.period != TimePeriod.NIGHT && world.weather != Weather.ECLIPSE) return false;
            if (requiredSeason != null && world.season != requiredSeason && world.activePotion != Potion.ALL_SEASON) return false;
            return random.nextDouble() < getEffectiveChance(world);
        }
    }

    static class GradeInfo {
        int id;
        String name;
        double minLure, maxLure;
        double minLuck, maxLuck;
        double minRes, maxRes;
        List<Passive> passives = new ArrayList<>();

        public GradeInfo(int id, String name, double minLure, double maxLure,
                         double minLuck, double maxLuck, double minRes, double maxRes) {
            this.id = id;
            this.name = name;
            this.minLure = minLure;
            this.maxLure = maxLure;
            this.minLuck = minLuck;
            this.maxLuck = maxLuck;
            this.minRes = minRes;
            this.maxRes = maxRes;
        }

        public GradeInfo addPassive(String name, double chance, String effectDescription, boolean requiresNight, Season requiredSeason) {
            this.passives.add(new Passive(name, chance, effectDescription, requiresNight, requiredSeason));
            return this;
        }

        public void generateStatsAndCatch(Random random, WorldState world, List<Fish> fishCatalog) {
            boolean infiniteLure = (minLure == -1);
            double lurespeed = infiniteLure ? -1 : minLure + (maxLure - minLure) * random.nextDouble();
            double luck = minLuck + (maxLuck - minLuck) * random.nextDouble();
            double resilience = minRes + (maxRes - minRes) * random.nextDouble();

            // Multiplicadores de Clima Principal
            luck *= world.weather.luckMult;
            if (!infiniteLure) lurespeed *= world.weather.lureMult;
            resilience *= world.weather.resMult;

            // Multiplicadores de Clima Secundário e Anomalia Astral
            luck *= world.sovereignWeather.luckMult;
            luck *= world.astralAnomaly.luckMult;

            // Mini-Modificador de Luck
            if (world.miniModifier == MiniModifier.LUCK) {
                luck *= world.miniModBoost;
            }

            // Poções
            switch (world.activePotion) {
                case LURE: if (!infiniteLure) lurespeed += 50.0; break;
                case LUCK: luck += 100.0; break;
                case ALL_SEASON: if (!infiniteLure) lurespeed += 25.0; break;
                default: break;
            }

            // Rola passivas
            List<Passive> activatedPassives = new ArrayList<>();
            for (Passive p : passives) {
                if (p.tryActivate(random, world)) activatedPassives.add(p);
            }

            for (Passive p : activatedPassives) {
                if (p.name.equals("Luar")) luck *= 1.50;
            }

            String lureStr = infiniteLure ? "Inf" : String.format("%.1f", lurespeed);
            System.out.printf("[%d] Grade: %s | Lurespeed = %s, Luck Final = %.1f, Resilience = %.1f%n",
                    id, name, lureStr, luck, resilience);

            System.out.println("--- Passivas Ativadas (" + activatedPassives.size() + " de " + passives.size() + ") ---");
            if (activatedPassives.isEmpty()) {
                System.out.println("  Nenhuma passiva ativou nesta tentativa.");
            } else {
                for (Passive p : activatedPassives) {
                    System.out.printf("  [ATIVO] %s (Chance efetiva: %.0f%%) -> %s%n",
                            p.name, p.getEffectiveChance(world) * 100, p.effectDescription);
                }
            }

            // Sorteia peixe (Noctural Rod desativa penalidade de horário)
            boolean ignoreTimePenalty = name.equalsIgnoreCase("Noctural");
            Fish caughtFish = rollFish(random, fishCatalog, world, luck, ignoreTimePenalty);

            double fishWeight = (caughtFish.minKg == caughtFish.maxKg)
                    ? caughtFish.minKg
                    : caughtFish.minKg + (caughtFish.maxKg - caughtFish.minKg) * random.nextDouble();

            // Aplica peso extra de Anomalia Astral (Abyssal Alignment +20%) e Mini-Modificador
            fishWeight *= world.astralAnomaly.weightMult;
            if (world.miniModifier == MiniModifier.HIGH_WEIGHT) {
                fishWeight *= world.miniModBoost;
            }

            double valueMultiplier = world.weather.sellMult; // Rainbow vende por 1.5x
            String mutationName = "Nenhuma";
            int quantity = 1;

            for (Passive p : activatedPassives) {
                switch (p.name) {
                    case "Stardust": fishWeight *= 2.0; break;
                    case "Harvest Saturn": quantity += 1; break;
                    case "Star Cry": quantity += 1 + random.nextInt(5); break;
                    case "Mutation Requiem":
                        if (9.3 > valueMultiplier) { valueMultiplier = 9.3; mutationName = "Requiem (9.3x)"; }
                        break;
                    case "Mutation Lunar":
                        if (3.1 > valueMultiplier) { valueMultiplier = 3.1; mutationName = "Lunar (3.1x)"; }
                        break;
                    case "Mutation TryHard":
                    case "Mutation Olympian":
                        if (10.0 > valueMultiplier) { valueMultiplier = 10.0; mutationName = p.name + " (10x)"; }
                        break;
                }
            }

            double totalValue = (fishWeight * caughtFish.baseValuePerKg) * valueMultiplier * quantity;

            System.out.println("\n=== Resultado da Captura ===");
            System.out.printf("  Peixe       : %s [%s]%n", caughtFish.name, caughtFish.rarity.label);
            System.out.printf("  Local       : %s%n", caughtFish.location);
            System.out.printf("  Quantidade  : %dx%n", quantity);
            System.out.printf("  Peso Unit.  : %.2f kg%n", fishWeight);
            System.out.printf("  Mutação     : %s%n", mutationName);
            System.out.printf("  Valor Total : $%.2f C$%n%n", totalValue);
        }
    }

    // ================= MÉTODO PRINCIPAL =================

    public static void main(String[] args) {
        Map<Integer, GradeInfo> grades = new HashMap<>();

        grades.put(1, new GradeInfo(1, "Castbound", -1, -1, 390.0, 390.0, 37.2, 37.2)
                .addPassive("Lure Inf", 1.00, "O peixe morde a isca imediatamente.", false, null)
                .addPassive("Stardust", 0.30, "Dobra o peso final do peixe capturado (2x Kg).", false, null)
                .addPassive("The End?", 0.20, "Sempre corta o peixe enquanto dentro da barra (Bônus imenso durante Mastery).", false, Season.SUMMER));

        grades.put(2, new GradeInfo(2, "Requiem", 80.0, 90.0, 125.0, 175.0, 20.0, 40.0)
                .addPassive("Mutation Requiem", 0.25, "Aplica mutação espectral (9.3x valor de venda).", false, null)
                .addPassive("Soul's Cursed", 0.40, "+25% de velocidade de progresso na barra.", false, null)
                .addPassive("Harvest Saturn", 0.35, "Clona o peixe capturado no inventário (Exclusivo Outono/All Season).", false, Season.AUTUMN));

        grades.put(3, new GradeInfo(3, "Noctural", 90.0, 120.0, 180.0, 190.0, 25.0, 50.0)
                .addPassive("Luar", 0.80, "+50% de Sorte extra durante a noite ou Eclipse.", true, null)
                .addPassive("Mutation Lunar", 0.35, "Aplica mutação Lunar (3.1x valor) sob o luar.", true, null)
                .addPassive("Cryogenic", 0.45, "Reduz a resistência de peixes em 30% (Exclusivo Inverno/All Season).", false, Season.WINTER));

        grades.put(4, new GradeInfo(4, "Tryhard", 10.0, 35.0, 55.0, 60.0, 1.0, 10.0)
                .addPassive("Conqueror", 0.45, "+150% de XP bônus na captura.", false, null)
                .addPassive("Insane", 0.30, "Todos os peixes se movem ridiculamente rápido (+314% de Progress Speed).", false, null)
                .addPassive("Mutation TryHard", 0.15, "Transforma o peixe em uma mutação (10x valor).", false, null));

        grades.put(5, new GradeInfo(5, "Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0)
                .addPassive("Meteor Track", 0.60, "Garante um Perfect Catch com 90% de Progress Speed (começa em 5% e aumenta em 5% até ocorrer e então reseta).", false, null)
                .addPassive("Mutation Olympian", 0.35, "Aplica mutação Olympian (10x valor de venda).", false, null)
                .addPassive("Star Cry", 0.40, "Aplica à vara o control de -15.980635 instantaneamente (Pode entregar de 1 até 5 peixes extras).", false, Season.SPRING));

        List<Fish> fishCatalog = createFishCatalog();
        Random random = new Random();

        // Configurações da simulação
        int selectedKey = 5;                                        // 1: Castbound | 2: Requiem | 3: Noctural | 4: Tryhard | 5: Godbreaker
        Season currentSeason = Season.SUMMER;                       // SPRING, SUMMER, AUTUMN, WINTER
        Potion activePotion = Potion.ALL_SEASON;                    // NONE, LURE, LUCK, GLITCH, ALL_SEASON
        AstralAnomaly lensAnomaly = AstralAnomaly.NONE;             // Só ativa se cair Noite (ex: CELESTIAL_CONGREGATION)

        WorldState world = new WorldState(random, currentSeason, activePotion, lensAnomaly);
        world.printEnvironment();

        if (grades.containsKey(selectedKey)) {
            grades.get(selectedKey).generateStatsAndCatch(random, world, fishCatalog);
        } else {
            System.out.println("Erro: Chave de Grade (" + selectedKey + ") não é válida!");
        }
    }
}
