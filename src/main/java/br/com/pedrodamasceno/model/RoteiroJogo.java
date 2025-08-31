package br.com.pedrodamasceno.model;

import br.com.pedrodamasceno.model.itens.Arma;

public class RoteiroJogo {
    private static final String[] MENSAGENS_DIA = {
            // Dia 1
            "Dia 1: Você acorda em um supermercado abandonado. O mundo mudou completamente.\n" +
                    "Os zumbis dominaram las cidades. Sua primeira missão é encontrar suprimentos e uma arma.",

            // Dia 2
            "Dia 2: A noite foi longe e assustadora. Você ouviu gritos ao longe.\n" +
                    "Hoje você precisa encontrar um lugar mais seguro para se esconder.",

            // Dia 3
            "Dia 3: Seus recursos estão ficando escassos. É hora de procurar mais comida e água.\n" +
                    "Cuidado com os zumbis que estão ficando mais organizados.",

            // Dia 4
            "Dia 4: Você encontrou outros sobreviventes, mas eles parecem hostis.\n" +
                    "Melhor evitar conflitos e focar em encontrar medicamentos.",

            // Dia 5
            "Dia 5: Metade do caminho percorrido. Você está mais experiente agora.\n" +
                    "Os zumbis parecem mais fortes e numerosos. Cuidado redobrado.",

            // Dia 6
            "Dia 6: Uma tempestade se aproxima. Você precisa encontrar abrigo seguro.\n" +
                    "O barulho da chuva pode atrair ainda mais zumbis.",

            // Dia 7
            "Dia 7: Você ouviu rumores de um grupo de sobreviventes fortificados.\n" +
                    "Talvez eles possam ajudar, ou talvez sejam uma ameaça.",

            // Dia 8
            "Dia 8: Os zumbis estão se tornando mais inteligentes.\n" +
                    "Eles parecem estar sendo liderados por algo ou alguém.",

            // Dia 9
            "Dia 9: Último dia antes do resgate! Mas algo sinistro está no ar.\n" +
                    "Prepare-se para o pior, o líder zumbi deve estar próximo.",

            // Dia 10
            "Dia 10: O dia do resgate chegou! Mas primeiro você precisa enfrentar\n" +
                    "o Zumbi Alfa, o líder desta horda mortal. Boa sorte!"
    };

    private static final String[] EVENTOS_ESPECIAIS = {
            // Eventos para cada dia
            "Encontrou uma mochila que aumenta sua capacidade de carga.",
            "Descobriu um esconderijo subterrâneo com suprimentos.",
            "Aprendeu a fabricar armas caseiras com materiais encontrados.",
            "Resgatou um sobrevivente que compartilhou seus conhecimentos.",
            "Encontrou um rádio que capta sinais de resgate.",
            "Descobriu que certos zumbis são sensíveis à luz solar.",
            "Aprendeu a criar distrações para desviar os zumbis.",
            "Encontrou um jipe funcionando que pode ser útil para fugir.",
            "Descobriu um diário com informações sobre a origem do vírus.",
            "Recebeu uma mensagem confirmando que o resgate chegará amanhã."
    };

    public static String getMensagemDia(int dia) {
        if (dia >= 1 && dia <= 10) {
            return MENSAGENS_DIA[dia - 1];
        }
        return "Dia desconhecido.";
    }

    public static String getEventoEspecial(int dia) {
        if (dia >= 1 && dia <= 10) {
            return EVENTOS_ESPECIAIS[dia - 1];
        }
        return "Nenhum evento especial.";
    }

    public static void aplicarEventoEspecial(ModeloJogo modelo, int dia) {
        if (dia >= 1 && dia <= 10) {
            switch (dia) {
                case 1:
                    // Aumenta capacidade do inventário
                    modelo.getJogador().getInventario().aumentarCapacidade(2);
                    modelo.setMensagem(modelo.getMensagem() + "\n\n" + getEventoEspecial(dia));
                    break;
                case 3:
                    // Encontra uma faca no dia 3
                    modelo.getJogador().adicionarItem(
                            new Arma("Faca", "Faca caseira afiada", 15, 5, 20)
                    );
                    modelo.setMensagem(modelo.getMensagem() + "\n\n" + getEventoEspecial(dia));
                    break;

                case 7:
                    // Encontra uma pistola no dia 7
                    modelo.getJogador().adicionarItem(
                            new Arma("Pistola", "Pistola encontrada", 30, 12, 8)
                    );
                    modelo.setMensagem(modelo.getMensagem() + "\n\n" + getEventoEspecial(dia));
                    break;

                case 9:
                    // Encontra rifle para o chefão final
                    modelo.getJogador().adicionarItem(
                            new Arma("Rifle", "Rifle de precisão", 50, 18, 5)
                    );
                    modelo.setMensagem(modelo.getMensagem() + "\n\n" + getEventoEspecial(dia));
                    break;

                default:
                    modelo.setMensagem(modelo.getMensagem() + "\n\n" + getEventoEspecial(dia));
                    break;
            }
        }
    }
}