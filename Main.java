import java.util.*;

public class Main {

    static class GradeInfo {
        int id;
        String name;
        double minLure, maxLure;
        double minLuck, maxLuck;
        double minRes, maxRes;
        String passiveDescription;

        public GradeInfo(int id, String name, double minLure, double maxLure, 
                         double minLuck, double maxLuck, double minRes, double maxRes, 
                         String passiveDescription) {
            this.id = id;
            this.name = name;
            this.minLure = minLure;
            this.maxLure = maxLure;
            this.minLuck = minLuck;
            this.maxLuck = maxLuck;
            this.minRes = minRes;
            this.maxRes = maxRes;
            this.passiveDescription = passiveDescription;
        }

        public void generateStats(Random random, boolean isNight) {
            double lurespeed = (minLure == -1) ? -1 : minLure + (maxLure - minLure) * random.nextDouble();
            double luck = minLuck + (maxLuck - minLuck) * random.nextDouble();
            double resilience = minRes + (maxRes - minRes) * random.nextDouble();

            // Aplica os efeitos das passivas antes de exibir
            String passiveEffectLog = applyPassive(random, isNight, lurespeed, luck, resilience);

            String lureStr = (lurespeed == -1) ? "Inf" : String.format("%.1f", lurespeed);

            System.out.printf("[%d] Grade: %s | Lurespeed = %s, Luck = %.1f, Resilience = %.1f%n",
                    id, name, lureStr, luck, resilience);
            System.out.println("    Passiva: " + passiveDescription);
            System.out.println("    Efeito no Roll: " + passiveEffectLog);
        }

        private String applyPassive(Random random, boolean isNight, double lure, double luck, double res) {
            switch (name) {
                case "Castbound":
                    // Fisgada instantânea garantida e chance de dobrar o peso do peixe
                    boolean doubleWeight = random.nextDouble() < 0.30; // 30% de chance
                    return doubleWeight ? "Fisgada instantânea ativada! Peixe veio com 2x o peso." 
                                        : "Fisgada instantânea ativada!";

                case "Requiem":
                    // Chance de aplicar mutação especial (ex: Fantasmagórica/Requiem) que multiplica o valor
                    boolean mutation = random.nextDouble() < 0.25; // 25% de chance
                    return mutation ? "Mutação 'Requiem' ativada! Valor de venda do peixe x3.5." 
                                    : "Nenhuma mutação ativada nesta captura.";

                case "Noctural":
                    // Bônus massivo se estiver de noite no jogo
                    if (isNight) {
                        return "Bônus Noturno ATIVO! +50% de Sorte extra e progresso de captura +20% mais rápido.";
                    } else {
                        return "De dia: Passiva inativa (aguardando a noite para bônus máximo).";
                    }

                case "Tryhard":
                    // Alto risco, alta recompensa: bônus enorme se não errar, mas penalidade severa se falhar
                    boolean perfectCatch = random.nextDouble() < 0.40; // 40% de chance de simular captura perfeita
                    return perfectCatch ? "CAPTURA PERFEITA! +150% de XP e +100% de Luck bônus aplicados!" 
                                        : "Falha na captura perfeita: Progresso reduzido pela metade.";

                case "Godbreaker":
                    // Ignora resistência de peixes lendários/míticos e aplica mutação divina
                    boolean divineStrike = random.nextDouble() < 0.35; // 35% de chance
                    return divineStrike ? "Golpe Divino! Ignorou 100% da resistência do peixe + Mutação Celestial (x5 valor)." 
                                        : "Resistência do peixe reduzida em 50% pela força da vara.";

                default:
                    return "Sem efeitos especiais.";
            }
        }
    }

    public static void main(String[] args) {

        // Tabela de Configuração usando as Chaves Primitivas (IDs)
        Map<Integer, GradeInfo> grades = new HashMap<>();
        grades.put(1, new GradeInfo(1, "Castbound",  -1,    -1,   390.0, 390.0, 37.2, 37.2, 
                "Fisgada instantânea (Lure Infinito) e 30% de chance de dobrar o peso do peixe."));
        grades.put(2, new GradeInfo(2, "Requiem",    80.0,  90.0, 125.0, 175.0, 20.0, 40.0, 
                "25% de chance de aplicar a mutação 'Requiem' (3.5x valor)."));
        grades.put(3, new GradeInfo(3, "Noctural",   90.0, 120.0, 180.0, 190.0, 25.0, 50.0, 
                "Ganha +50% de Luck e +20% de velocidade de progresso durante a noite."));
        grades.put(4, new GradeInfo(4, "Tryhard",    10.0,  35.0,  55.0,  60.0,  1.0, 10.0, 
                "Capturas perfeitas garantem +150% XP e +100% Luck, mas erros punem severamente."));
        grades.put(5, new GradeInfo(5, "Godbreaker", 225.0, 300.0, 256.0, 300.0, 45.0, 60.0, 
                "Ignora parte da resistência do peixe e tem 35% de chance de Mutação Celestial (5x valor)."));

        Random random = new Random();

        // Configurações da simulação
        int selectedKey = 3;      // 1: Castbound, 2: Requiem, 3: Noctural, 4: Tryhard, 5: Godbreaker
        boolean isNight = true;   // Simula se está de noite (afeta a Noctural)

        System.out.println("--- Gerador de Status e Passivas ---");
        System.out.println("Horário no jogo: " + (isNight ? "Noite" : "Dia") + "\n");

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
    }
} */
