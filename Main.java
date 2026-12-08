import java.util.*;

public class Main {

    // Classe que representa uma passiva individual com sua chance real
    static class Passive {
        String name;
        double chance; // 0.0 a 1.0 (ex: 0.35 = 35%)
        String effectDescription;
        boolean requiresNight;

        public Passive(String name, double chance, String effectDescription, boolean requiresNight) {
            this.name = name;
            this.chance = chance;
            this.effectDescription = effectDescription;
            this.requiresNight = requiresNight;
        }

        public boolean tryActivate(Random random, boolean isNight) {
            if (requiresNight && !isNight) {
                return false;
            }
            return random.nextDouble() < chance;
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

        public GradeInfo addPassive(String name, double chance, String effectDescription, boolean requiresNight) {
            this.passives.add(new Passive(name, chance, effectDescription, requiresNight));
            return this;
        }

        // Sobrecarga para manter compatibilidade com chamadas simples (assume dia por padrão)
        public void generateStats(Random random) {
            generateStats(random, false);
        }

        public void generateStats(Random random, boolean isNight) {
            String lureStr;

            // Se min e max de Lure forem iguais a -1, consideramos 'Infinito' (Caso do Castbound)
            if (minLure == -1) {
                lureStr = "Inf";
            } else {
                double lurespeed = minLure + (maxLure - minLure) * random.nextDouble();
                lureStr = String.format("%.1f", lurespeed);
            }

            double luck = minLuck + (maxLuck - minLuck) * random.nextDouble();
            double resilience = minRes + (maxRes - minRes) * random.nextDouble();

            System.out.printf("[%d] Grade: %s | Lurespeed = %s, Luck = %.1f, Resilience = %.1f%n",
                    id, name, lureStr, luck, resilience);

            // Rola as chances reais de todas as passivas da vara
            List<Passive> activatedPassives = new ArrayList<>();
            for (Passive p : passives) {
                if (p.tryActivate(random, isNight)) {
                    activatedPassives.add(p);
                }
            }

            // Exibe quais passivas foram ativadas simultaneamente
            System.out.println("--- Passivas Ativadas (" + activatedPassives.size() + " de " + passives.size() + ") ---");
            if (activatedPassives.isEmpty()) {
                System.out.println("  Nenhuma passiva ativou nesta tentativa.");
            } else {
                for (Passive p : activatedPassives) {
                    System.out.printf("  [ATIVO] %s (Chance: %.0f%%) -> %s%n",
                            p.name, p.chance * 100, p.effectDescription);
                }
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {

        // Tabela de Configuração usando as Chaves Primitivas (IDs) + Passivas
        Map<Integer, GradeInfo> grades = new HashMap<>();

        grades.put(1, new GradeInfo(1, "Castbound", -1, -1, 390.0, 390.0, 37.2, 37.2)
                .addPassive("Fisgada Instantânea", 1.00, "O peixe morde a isca imediatamente.", false)
                .addPassive("Peso Colossal", 0.30, "Dobra o peso final do peixe capturado (2x Kg).", false)
                .addPassive("Eco do Abismo", 0.15, "Chance de pescar um baú de tesouro junto com o peixe.", false));

        grades.put(2, new GradeInfo(2, "Requiem", 80.0, 90.0, 125.0, 175.0, 20.0, 40.0)
                .addPassive("Mutação Requiem", 0.25, "Aplica mutação espectral (3.5x valor de venda).", false)
                .addPassive("Sinfonia das Almas", 0.40, "+25% de velocidade de progresso na barra.", false)
                .addPassive("Colheita Dupla", 0.10, "Clona o peixe capturado no inventário.", false));

        grades.put(3, new GradeInfo(3, "Noctural", 90.0, 120.0, 180.0, 190.0, 25.0, 50.0)
                .addPassive("Bênção da Lua", 0.80, "+50% de Sorte extra durante a noite.", true)
                .addPassive("Mutação Lunar", 0.35, "Aplica mutação Lunar (2.5x valor) sob o luar.", true)
                .addPassive("Visão Noturna", 0.50, "Reduz a resistência de peixes noturnos em 30%.", false));

        grades.put(4, new GradeInfo(4, "Tryhard", 10.0, 35.0, 55.0, 60.0, 1.0, 10.0)
                .addPassive("Foco Absoluto", 0.45, "+150% de XP bônus na captura.", false)
                .addPassive("Mãos Firmes", 0.30, "Aumenta a barra de controle em 20%.", false)
                .addPassive("Mutação Dourada", 0.12, "Transforma o peixe em Ouro puro (4x valor).", false));

        grades.put(5, new GradeInfo(5, "Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0)
                .addPassive("Quebra-Deuses", 0.60, "Ignora 50% da resistência de peixes Míticos/Exóticos.", false)
                .addPassive("Mutação Celestial", 0.35, "Aplica mutação Celestial (5x valor de venda).", false)
                .addPassive("Ira Divina", 0.20, "Preenche 40% da barra de progresso instantaneamente.", false));

        Random random = new Random();

        // Escolha a Chave Primitiva (ID) do Grade desejado (ex: 1 para Castbound, 2 para Requiem, etc.)
        int selectedKey = 2;
        boolean isNight = true; // Altere entre true (Noite) e false (Dia)

        System.out.println("--- Gerador de Status Por Chave ---");
        System.out.println("Período: " + (isNight ? "Noite" : "Dia") + "\n");

        if (grades.containsKey(selectedKey)) {
            GradeInfo selectedGrade = grades.get(selectedKey);
            selectedGrade.generateStats(random, isNight);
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
} */
