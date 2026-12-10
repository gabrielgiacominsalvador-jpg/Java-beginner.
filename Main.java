import java.util.*;

public class Main {

    // ================= ENUMS DO AMBIENTE E POÇÕES =================

    enum TimePeriod {
        DAY("Dia"),
        NIGHT("Noite");

        final String label;
        TimePeriod(String label) { this.label = label; }
    }

    enum CelestialEvent {
        NONE("Nenhum"),
        ECLIPSE("Eclipse Solar (+10% Luck, ativa passivas noturnas de dia)"),
        AURORA("Aurora Boreal (+7x Luck, +19% chance de passivas)");

        final String label;
        CelestialEvent(String label) { this.label = label; }
    }

    enum Weather {
        CLEAR("Clear (Limpo - Luck Base)"),
        FOGGY("Foggy (Neblina - +10% Luck - -20% Vison)"),
        RAIN("Rain (Chuva - +20% Lurespeed - +Global Sound - +15% Resilience)"),
        STORM("Storm (Tempestade - +40% Luck, 15% Lurespeed - -20 Resilience)");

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

            // 2. Sorteia Evento Celestial com chances aumentadas (Eclipse de dia, Aurora de noite)
            double eventRoll = random.nextDouble();
            if (this.period == TimePeriod.DAY) {
                this.event = (eventRoll < 0.27) ? CelestialEvent.ECLIPSE : CelestialEvent.NONE; // 27% Eclipse
            } else {
                this.event = (eventRoll < 0.19) ? CelestialEvent.AURORA : CelestialEvent.NONE;  // 19% Aurora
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

    // ================= PASSIVAS E VARAS =================

    static class Passive {
        String name;
        double baseChance; // 0.0 a 1.0
        String effectDescription;
        boolean requiresNight;
        Season requiredSeason; // null = qualquer estação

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
                chance += 0.25; // Aurora aumenta em +19% a chance das passivas
            }
            if (world.activePotion == Potion.GLITCH) {
                chance += 0.50; // Poção Glitch aumenta em +50% a chance de duplicação e mutação 0x
            }
            return Math.min(1.0, chance); // Limita a 100%
        }

        public boolean tryActivate(Random random, WorldState world) {
            // Verifica requisito de noite (Eclipse também ativa passivas noturnas)
            if (requiresNight && !world.isNightOrEclipse()) {
                return false;
            }
            // Verifica requisito de estação (Poção All Season libera qualquer estação ignorando a atual)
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

        public void generateStats(Random random, WorldState world) {
            boolean infiniteLure = (minLure == -1);
            double lurespeed = infiniteLure ? -1 : minLure + (maxLure - minLure) * random.nextDouble();
            double luck = minLuck + (maxLuck - minLuck) * random.nextDouble();
            double resilience = minRes + (maxRes - minRes) * random.nextDouble();

            // Aplica modificadores de Clima
            if (world.weather == Weather.FOGGY) {
                luck *= 1.10;
            } else if (world.weather == Weather.RAIN && !infiniteLure) {
                lurespeed *= 1.20;
            } else if (world.weather == Weather.STORM) {
                luck *= 1.40;
                if (!infiniteLure) lurespeed *= 1.30;
            }

            // Aplica modificadores de Eventos Celestiais
            if (world.event == CelestialEvent.ECLIPSE) {
                luck *= 1.50;
            } else if (world.event == CelestialEvent.AURORA) {
                luck *= 2.00;
            }

            // Aplica modificadores de Poções
            switch (world.activePotion) {
                case LURE:
                    if (!infiniteLure) lurespeed += 50.0;
                    break;
                case LUCK:
                    luck += 75.0;
                    break;
                case ALL_SEASON:
                    if (!infiniteLure) lurespeed += 25.0;
                    luck += 25.0;
                    resilience += 25.0;
                    break;
                default:
                    break;
            }

            String lureStr = infiniteLure ? "Inf" : String.format("%.1f", lurespeed);

            System.out.printf("[%d] Grade: %s | Lurespeed = %s, Luck = %.1f, Resilience = %.1f%n",
                    id, name, lureStr, luck, resilience);

            // Rola todas as passivas da vara
            List<Passive> activatedPassives = new ArrayList<>();
            for (Passive p : passives) {
                if (p.tryActivate(random, world)) {
                    activatedPassives.add(p);
                }
            }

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
            System.out.println();
        }
    }

    // ================= MÉTODO PRINCIPAL =================

    public static void main(String[] args) {

        Map<Integer, GradeInfo> grades = new HashMap<>();

        // 1. Castbound
        grades.put(1, new GradeInfo(1, "Castbound", -1, -1, 390.0, 390.0, 37.2, 37.2)
                .addPassive("Lure inf", 1.00, "O peixe morde a isca imediatamente.", false, null)
                .addPassive("Stardust", 0.30, "Dobra o peso final do peixe capturado (2x Kg).", false, null)
                .addPassive("The End?", 0.20, "Sempre corta o peixe enquanto dentro da barra (Bônus imenso durante Maestry).", false, Season.SUMMER));

        // 2. Requiem
        grades.put(2, new GradeInfo(2, "Requiem", 80.0, 90.0, 125.0, 175.0, 20.0, 40.0)
                .addPassive("Mutation Requiem", 0.25, "Aplica mutação espectral (9.3x valor de venda).", false, null)
                .addPassive("Soul's Cused", 0.40, "+25% de velocidade de progresso na barra.", false, null)
                .addPassive("Haverst Satunm", 0.35, "Clona o peixe capturado no inventário (Exclusivo Outono/All Season).", false, Season.AUTUMN));

        // 3. Noctural
        grades.put(3, new GradeInfo(3, "Noctural", 90.0, 120.0, 180.0, 190.0, 25.0, 50.0)
                .addPassive("Luar", 0.80, "+50% de Sorte extra durante a noite ou Eclipse.", true, null)
                .addPassive("Mutation Lunar", 0.35, "Aplica mutação Lunar (3.1x valor) sob o luar.", true, null)
                .addPassive("Chryogenic", 0.45, "Reduz a resistência de peixes em 30% (Exclusivo Inverno/All Season).", false, Season.WINTER));

        // 4. Tryhard
        grades.put(4, new GradeInfo(4, "Tryhard", 10.0, 35.0, 55.0, 60.0, 1.0, 10.0)
                .addPassive("Conqueror", 0.45, "+150% de XP bônus na captura.", false, null)
                .addPassive("Insane", 0.30, "Todos os peixes se movem ridiculamente rapido (+314% de progress Speed).", false, null)
                .addPassive("Mutation TryHard", 0.15, "Transforma o peixe em uma mutação (10x valor).", false, null));

        // 5. Godbreaker
        grades.put(5, new GradeInfo(5, "Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0)
                .addPassive("Meteor Track", 0.60, "Garante um Perfect Catch com 90% de Progress Speed ( começa em 5% e aumenta em %5 até ocorrer e então reseta).", false, null)
                .addPassive("Mutation Olympian", 0.35, "Aplica mutação Olympian (10x valor de venda).", false, null)
                .addPassive("Star Cry", 0.40, "Aplica a vara o control de -15.980635 instantaneamente (Pode-lhe entregar de 1 até 5 peixes Extras).", false, Season.SPRING));

        Random random = new Random();

        // Configurações da simulação (altere para testar combinações)
        int selectedKey = 3;                      // 1: Castbound | 2: Requiem | 3: Noctural | 4: Tryhard | 5: Godbreaker
        Season currentSeason = Season.SUMMER;     // SPRING, SUMMER, AUTUMN, WINTER
        Potion activePotion = Potion.ALL_SEASON;  // NONE, LURE, LUCK, GLITCH, ALL_SEASON

        // Gera o estado do mundo (Dia/Noite, Eclipse/Aurora, Clima)
        WorldState world = new WorldState(random, currentSeason, activePotion);
        world.printEnvironment();

        if (grades.containsKey(selectedKey)) {
            grades.get(selectedKey).generateStats(random, world);
        } else {
            System.out.println("Erro: Chave de Grade (" + selectedKey + ") não é válida!");
        }
    }
}

/* Esse código abaixo é uma versão anterior que não utiliza a tabela de configuração e gera os status diretamente com base na entrada do usuário. Mantido para referência. Ok?
{

    System.out.println(
        "Enter Grade varying from Castbound,Requiem,Noctural,Tryhard,Godbreaker");
    String grade = "Castbound";

    Random random = new Random();

    if (grade.equals("Castbound")) {
        double Luck = 390.0;
        double Resilience = 37.2;
       System.out.printf("Lurespeed = Inf, Luck = %.1f, Resilience = %.1f%n", luck, resilience);
    }
    else if (grade.equals("Requiem")) {
        double Lurespeed = 80.0 + (90.0 - 80.0) * random.nextDouble();
        double Luck = 125.0 + (175.0 - 125.0) * random.nextDouble();
        double Resilience = 20.0 + (40.0 - 20.0) * random.nextDouble();

       System.out.printf("Lurespeed = %.1f, Luck = %.1f, Resilience = %.1f%n", lurespeed, luck, resilience);
    }
    else if (grade.equals("Noctural")) {
        double Lurespeed = 90.0 + (120.0 - 90.0) * random.nextDouble();
        double Luck = 180.0 + (190.0 - 180.0) * random.nextDouble();
        double Resilience =  25.0 + (50.0 - 25.0) * random.nextDouble();

       System.out.printf("Lurespeed = %.1f, Luck = %.1f, Resilience = %.1f%n", lurespeed, luck, resilience);
    }

    else if (grade.equals("Tryhard")) {
        double lurespeed = 10.0 + (35.0 - 10.0) * random.nextDouble();
        double luck = 55.0 + (60.0 - 55.0) * random.nextDouble();
        double resilience = 1.0 + (10.0 - 1.0) * random.nextDouble();

        System.out.printf("Lurespeed = %.1f, Luck = %.1f, Resilience = %.1f%n", lurespeed, luck, resilience);
    }

    else if (grade.equals("Godbreaker")) {
        double Lurespeed = 225.0 + (300.0 - 225.0) * random.nextDouble();
        double Luck = 256.0 + (300.0 - 256.0) * random.nextDouble();
        double Resilience = 45.0 + (60.0 - 45.0) * random.nextDouble();

        System.out.printf("Lurespeed = %.1f, Luck = %.1f, Resilience = %.1f%n", lurespeed, luck, resilience);
    }
    else {
        System.out.println("The grade you entered is not valid!");
    }
}
