import java.util.*;

public class Main {

    // ================= ENUMS DO AMBIENTE, POÇÕES E PEIXES =================

    enum TimePeriod {
        DAY("Dia"),
        NIGHT("Noite");

        final String label;
        TimePeriod(String label) { this.label = label; }
    }

    enum CelestialEvent {
        NONE("Nenhum"),
        ECLIPSE("Eclipse Solar (+10% Luck, ativa passivas noturnas de dia)"),
        AURORA("Aurora Boreal (7x Luck, +19% chance de passivas)");

        final String label;
        CelestialEvent(String label) { this.label = label; }
    }

    enum Weather {
        CLEAR("Clear (Limpo - Luck Base)"),
        FOGGY("Foggy (Neblina - +10% Luck, -20% Vision)"),
        RAIN("Rain (Chuva - +20% Lurespeed, +Global Sound, +15% Resilience)"),
        STORM("Storm (Tempestade - +40% Luck, +15% Lurespeed, -20 Resilience)");

        final String label;
        Weather(String label) { this.label = label; }
    }

    enum Season {
        SPRING("Spring (Primavera)"),
        SUMMER("Summer (Verão)"),
        AUTUMN("Autumn (Outono)"),
        WINTER("Winter (Inverno)");

        final String label;
        Season(String label) { this.label = label; }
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
        CelestialEvent event;
        Weather weather;
        Season season;
        Potion activePotion;

        public WorldState(Random random, Season season, Potion activePotion) {
            this.season = season;
            this.activePotion = activePotion;

            // 1. Sorteia Dia ou Noite (50% cada)
            this.period = random.nextBoolean() ? TimePeriod.DAY : TimePeriod.NIGHT;

            // 2. Sorteia Evento Celestial (27% Eclipse de dia, 19% Aurora de noite)
            double eventRoll = random.nextDouble();
            if (this.period == TimePeriod.DAY) {
                this.event = (eventRoll < 0.27) ? CelestialEvent.ECLIPSE : CelestialEvent.NONE;
            } else {
                this.event = (eventRoll < 0.19) ? CelestialEvent.AURORA : CelestialEvent.NONE;
            }

            // 3. Sorteia Clima (Storm com menor chance que os demais)
            // Clear: 35% | Foggy: 28% | Rain: 27% | Storm: 10%
            double weatherRoll = random.nextDouble();
            if (weatherRoll < 0.35) {
                this.weather = Weather.CLEAR;
            } else if (weatherRoll < 0.63) {
                this.weather = Weather.FOGGY;
            } else if (weatherRoll < 0.90) {
                this.weather = Weather.RAIN;
            } else {
                this.weather = Weather.STORM;
            }
        }

        public boolean isNightOrEclipse() {
            return period == TimePeriod.NIGHT || event == CelestialEvent.ECLIPSE;
        }

        public void printEnvironment() {
            System.out.println("=== Condições Atuais do Mundo ===");
            System.out.println("  Período : " + period.label);
            System.out.println("  Evento  : " + event.label);
            System.out.println("  Clima   : " + weather.label);
            System.out.println("  Estação : " + season.label);
            System.out.println("  Poção   : " + activePotion.label + "\n");
        }
    }

    // ================= SISTEMA DE PEIXES (BASEADO NAS IMAGENS DA WIKI) =================

    static class Fish {
        String name;
        String location;
        Rarity rarity;
        double minKg, maxKg;
        double baseValuePerKg;
        Weather preferredWeather;       // null = None/Any
        List<Season> preferredSeasons;  // vazia = None/Any
        boolean fixedChanceMode;        // true para Golden Sea Pearl (não afetada por Luck)
        double fixedCatchChance;        // 0.0016 = 0.16% (1/625)

        public Fish(String name, String location, Rarity rarity, double minKg, double maxKg, double baseValuePerKg,
                    Weather preferredWeather, List<Season> preferredSeasons, boolean fixedChanceMode, double fixedCatchChance) {
            this.name = name;
            this.location = location;
            this.rarity = rarity;
            this.minKg = minKg;
            this.maxKg = maxKg;
            this.baseValuePerKg = baseValuePerKg;
            this.preferredWeather = preferredWeather;
            this.preferredSeasons = (preferredSeasons == null) ? new ArrayList<>() : preferredSeasons;
            this.fixedChanceMode = fixedChanceMode;
            this.fixedCatchChance = fixedCatchChance;
        }

        public double calculateSelectionWeight(WorldState world, double finalLuck) {
            if (fixedChanceMode) {
                return 0.0; // Tratado separadamente com chance fixa de 0.16%
            }

            // Peso base escalado pela Luck da vara + clima + eventos
            double weight = 100.0 + (finalLuck * 0.5);

            // Bônus se o clima atual for o favorito do peixe (2.5x)
            if (preferredWeather != null && world.weather == preferredWeather) {
                weight *= 2.5;
            }

            // Bônus se a estação atual estiver nas favoritas ou se estiver usando All Season (2.0x)
            if (!preferredSeasons.isEmpty() && (preferredSeasons.contains(world.season) || world.activePotion == Potion.ALL_SEASON)) {
                weight *= 2.0;
            }

            return weight;
        }
    }

    static List<Fish> createFishCatalog() {
        List<Fish> catalog = new ArrayList<>();

        // 1. Flower Guardian (Living Garden | Exotic | Weather: Clear | Season: Spring | Weight: 704kg | C$/Kg: 1.6)
        catalog.add(new Fish(
                "Flower Guardian", "Living Garden", Rarity.EXOTIC,
                704.0, 704.0, 1.6,
                Weather.CLEAR, Arrays.asList(Season.SPRING),
                false, 0.0
        ));

        // 2. Megalodon (Ancient Isle | Exotic | Weather: None | Season: None | Weight: 50,000 - 140,700kg | C$/Kg: 0.466)
        catalog.add(new Fish(
                "Megalodon", "Ancient Isle", Rarity.EXOTIC,
                50000.0, 140700.0, 0.466,
                null, Collections.emptyList(),
                false, 0.0
        ));

        // 3. Colossal Blue Dragon (Luminescent Cavern | Exotic | Weather: Clear | Season: Spring, Summer | Weight: 50,000 - 200,000kg | C$/Kg: 0.667)
        catalog.add(new Fish(
                "Colossal Blue Dragon", "Luminescent Cavern", Rarity.EXOTIC,
                50000.0, 200000.0, 0.667,
                Weather.CLEAR, Arrays.asList(Season.SPRING, Season.SUMMER),
                false, 0.0
        ));

        // 4. Golden Sea Pearl (Roslit Bay | Exotic | Weather: Any | Season: Any | Weight: 0.1 - 0.6kg | C$/Kg: 8750 | Chance fixa: 0.16%)
        catalog.add(new Fish(
                "Golden Sea Pearl", "Roslit Bay", Rarity.EXOTIC,
                0.1, 0.6, 8750.0,
                null, Collections.emptyList(),
                true, 0.0016
        ));

        return catalog;
    }

    static Fish rollFish(Random random, List<Fish> catalog, WorldState world, double finalLuck) {
        // Primeiro testa peixes com taxa fixa (Golden Sea Pearl - 0.16% não afetado por Luck)
        for (Fish f : catalog) {
            if (f.fixedChanceMode && random.nextDouble() < f.fixedCatchChance) {
                return f;
            }
        }

        // Caso contrário, sorteia entre os outros peixes considerando Luck, Clima e Estação
        double totalWeight = 0.0;
        double[] weights = new double[catalog.size()];

        for (int i = 0; i < catalog.size(); i++) {
            weights[i] = catalog.get(i).calculateSelectionWeight(world, finalLuck);
            totalWeight += weights[i];
        }

        double roll = random.nextDouble() * totalWeight;
        double cumulative = 0.0;

        for (int i = 0; i < catalog.size(); i++) {
            cumulative += weights[i];
            if (roll <= cumulative && weights[i] > 0) {
                return catalog.get(i);
            }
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
            if (world.event == CelestialEvent.AURORA) {
                chance += 0.19;
            }
            if (world.activePotion == Potion.GLITCH) {
                chance += 0.50;
            }
            return Math.min(1.0, chance);
        }

        public boolean tryActivate(Random random, WorldState world) {
            if (requiresNight && !world.isNightOrEclipse()) {
                return false;
            }
            if (requiredSeason != null && world.season != requiredSeason && world.activePotion != Potion.ALL_SEASON) {
                return false;
            }
            return random.nextDouble() < getEffectiveChance(world);
        }
    }

    static class GradeInfo {
        int id;
        String name;
        double minLure, maxLure;
        double minLuck, maxLuck;
        double minRes, maxRes;
        List<Passive> passives;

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
            this.passives = new ArrayList<>();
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

            // 1. Modificadores de Clima
            switch (world.weather) {
                case FOGGY:
                    luck *= 1.10;
                    break;
                case RAIN:
                    if (!infiniteLure) lurespeed *= 1.20;
                    resilience *= 1.15;
                    break;
                case STORM:
                    luck *= 1.40;
                    if (!infiniteLure) lurespeed *= 1.15;
                    resilience -= 20.0;
                    break;
                default:
                    break;
            }

            // 2. Modificadores de Eventos Celestiais
            if (world.event == CelestialEvent.ECLIPSE) {
                luck *= 1.10;
            } else if (world.event == CelestialEvent.AURORA) {
                luck *= 7.00;
            }

            // 3. Modificadores de Poções
            switch (world.activePotion) {
                case LURE:
                    if (!infiniteLure) lurespeed += 50.0;
                    break;
                case LUCK:
                    luck += 100.0;
                    break;
                case ALL_SEASON:
                    if (!infiniteLure) lurespeed += 25.0;
                    break;
                default:
                    break;
            }

            // 4. Rola todas as passivas da vara
            List<Passive> activatedPassives = new ArrayList<>();
            for (Passive p : passives) {
                if (p.tryActivate(random, world)) {
                    activatedPassives.add(p);
                }
            }

            // Aplica bônus de Luck da passiva "Luar" caso ativada
            for (Passive p : activatedPassives) {
                if (p.name.equals("Luar")) {
                    luck *= 1.50;
                }
            }

            String lureStr = infiniteLure ? "Inf" : String.format("%.1f", lurespeed);
            System.out.printf("[%d] Grade: %s | Lurespeed = %s, Luck Final = %.1f, Resilience = %.1f%n",
                    id, name, lureStr, luck, resilience);

            System.out.println("--- Passivas Ativadas (" + activatedPassives.size() + " de " + passives.size() + ") ---");
            if (activatedPassives.isEmpty()) {
                System.out.println("  Nenhuma passiva ativou nesta tentativa.");
            } else {
                for (Passive p : activatedPassives) {
                    double realChance = p.getEffectiveChance(world) * 100;
                    System.out.printf("  [ATIVO] %s (Chance efetiva: %.0f%%) -> %s%n",
                            p.name, realChance, p.effectDescription);
                }
            }

            // 5. Sorteia o peixe da lista das imagens
            Fish caughtFish = rollFish(random, fishCatalog, world, luck);
            double fishWeight = (caughtFish.minKg == caughtFish.maxKg)
                    ? caughtFish.minKg
                    : caughtFish.minKg + (caughtFish.maxKg - caughtFish.minKg) * random.nextDouble();

            double valueMultiplier = 1.0;
            String mutationName = "Nenhuma";
            int quantity = 1;

            // Aplica efeitos das passivas ativas diretamente no peixe capturado
            for (Passive p : activatedPassives) {
                switch (p.name) {
                    case "Stardust":
                        fishWeight *= 2.0;
                        break;
                    case "Harvest Saturn":
                        quantity += 1;
                        break;
                    case "Star Cry":
                        quantity += 1 + random.nextInt(5);
                        break;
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
            System.out.printf("  Peixe      : %s [%s]%n", caughtFish.name, caughtFish.rarity.label);
            System.out.printf("  Local      : %s%n", caughtFish.location);
            System.out.printf("  Quantidade : %dx%n", quantity);
            System.out.printf("  Peso Unit. : %.2f kg%n", fishWeight);
            System.out.printf("  Mutação    : %s%n", mutationName);
            System.out.printf("  Valor Total: $%.2f C$%n%n", totalValue);
        }
    }

    // ================= MÉTODO PRINCIPAL =================

    public static void main(String[] args) {

        Map<Integer, GradeInfo> grades = new HashMap<>();

        // 1. Castbound
        grades.put(1, new GradeInfo(1, "Castbound", -1, -1, 390.0, 390.0, 37.2, 37.2)
                .addPassive("Lure Inf", 1.00, "O peixe morde a isca imediatamente.", false, null)
                .addPassive("Stardust", 0.30, "Dobra o peso final do peixe capturado (2x Kg).", false, null)
                .addPassive("The End?", 0.20, "Sempre corta o peixe enquanto dentro da barra (Bônus imenso durante Mastery).", false, Season.SUMMER));

        // 2. Requiem
        grades.put(2, new GradeInfo(2, "Requiem", 80.0, 90.0, 125.0, 175.0, 20.0, 40.0)
                .addPassive("Mutation Requiem", 0.25, "Aplica mutação espectral (9.3x valor de venda).", false, null)
                .addPassive("Soul's Cursed", 0.40, "+25% de velocidade de progresso na barra.", false, null)
                .addPassive("Harvest Saturn", 0.35, "Clona o peixe capturado no inventário (Exclusivo Outono/All Season).", false, Season.AUTUMN));

        // 3. Noctural
        grades.put(3, new GradeInfo(3, "Noctural", 90.0, 120.0, 180.0, 190.0, 25.0, 50.0)
                .addPassive("Luar", 0.80, "+50% de Sorte extra durante a noite ou Eclipse.", true, null)
                .addPassive("Mutation Lunar", 0.35, "Aplica mutação Lunar (3.1x valor) sob o luar.", true, null)
                .addPassive("Cryogenic", 0.45, "Reduz a resistência de peixes em 30% (Exclusivo Inverno/All Season).", false, Season.WINTER));

        // 4. Tryhard
        grades.put(4, new GradeInfo(4, "Tryhard", 10.0, 35.0, 55.0, 60.0, 1.0, 10.0)
                .addPassive("Conqueror", 0.45, "+150% de XP bônus na captura.", false, null)
                .addPassive("Insane", 0.30, "Todos os peixes se movem ridiculamente rápido (+314% de Progress Speed).", false, null)
                .addPassive("Mutation TryHard", 0.15, "Transforma o peixe em uma mutação (10x valor).", false, null));

        // 5. Godbreaker
        grades.put(5, new GradeInfo(5, "Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0)
                .addPassive("Meteor Track", 0.60, "Garante um Perfect Catch com 90% de Progress Speed (começa em 5% e aumenta em 5% até ocorrer e então reseta).", false, null)
                .addPassive("Mutation Olympian", 0.35, "Aplica mutação Olympian (10x valor de venda).", false, null)
                .addPassive("Star Cry", 0.40, "Aplica à vara o control de -15.980635 instantaneamente (Pode entregar de 1 até 5 peixes extras).", false, Season.SPRING));

        List<Fish> fishCatalog = createFishCatalog();
        Random random = new Random();

        // Configurações da simulação (altere para testar combinações)
        int selectedKey = 5;                      // 1: Castbound | 2: Requiem | 3: Noctural | 4: Tryhard | 5: Godbreaker
        Season currentSeason = Season.SPRING;     // SPRING, SUMMER, AUTUMN, WINTER
        Potion activePotion = Potion.ALL_SEASON;  // NONE, LURE, LUCK, GLITCH, ALL_SEASON

        // Gera o estado do mundo (Dia/Noite, Eclipse/Aurora, Clima)
        WorldState world = new WorldState(random, currentSeason, activePotion);
        world.printEnvironment();

        if (grades.containsKey(selectedKey)) {
            grades.get(selectedKey).generateStatsAndCatch(random, world, fishCatalog);
        } else {
            System.out.println("Erro: Chave de Grade (" + selectedKey + ") não é válida!");
        }
    }
}
