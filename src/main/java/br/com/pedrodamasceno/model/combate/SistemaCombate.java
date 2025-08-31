package br.com.pedrodamasceno.model.combate;

import br.com.pedrodamasceno.model.itens.Arma;
import br.com.pedrodamasceno.model.personagens.Personagem;
import br.com.pedrodamasceno.model.zumbis.Zumbi;
import br.com.pedrodamasceno.model.status.EfeitoStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Sistema de combate entre personagens e zumbis.
 * Calcula dano considerando buffs, debuffs, moral e efeitos ativos.
 */
public class SistemaCombate {
    private Random random = new Random();
    private Personagem jogador;
    private List<Zumbi> inimigos;
    private int alvoIndex = 0;
    private Zumbi alvoAtual;

    public SistemaCombate(Personagem jogador, List<Zumbi> inimigos) {
        this.jogador = jogador;
        this.inimigos = inimigos;
        if (!inimigos.isEmpty()) {
            this.alvoAtual = inimigos.get(0);
        }
    }

    public int getAlvoIndex() { return alvoIndex; }

    public void setAlvoIndex(int index) {
        this.alvoIndex = index;
        if (index >= 0 && index < inimigos.size()) {
            this.alvoAtual = inimigos.get(index);
        }
    }

    public Zumbi getAlvoAtual() {
        return alvoAtual;
    }

    public List<Zumbi> getInimigos() { return inimigos; }

    public boolean combateTerminado() {
        for (Zumbi zumbi : inimigos) {
            if (zumbi.estaVivo()) {
                return false;
            }
        }
        return true;
    }

    private int calcularDanoJogador() {
        int danoBase = jogador.getForca();

        // ADICIONAR DANO DA ARMA EQUIPADA - CORRIGIDO
        if (jogador.getArmaEquipada() != null) {
            Arma arma = jogador.getArmaEquipada();
            danoBase += arma.getDano();

            // Reduzir durabilidade da arma
            if (!arma.usar()) {
                // Arma quebrou durante o uso
                jogador.desequiparArma();
            }
        }

        // Adicionar bônus de buffs
        danoBase += jogador.getBuff(EfeitoStatus.FORCA);

        // Variação aleatória
        int variacao = random.nextInt(6); // 0-5
        int danoTotal = danoBase + variacao;

        // Aplicar crítico
        if (random.nextInt(100) < jogador.calcularChanceCritico()) {
            danoTotal *= 2;
        }

        return Math.max(0, danoTotal);
    }

    public String jogadorAtacaComDetalhes(int tipoAtaque) {
        StringBuilder resultado = new StringBuilder();

        if (alvoAtual == null || !alvoAtual.estaVivo()) {
            encontrarProximoAlvoVivo();
            if (alvoAtual == null) {
                return "Não há alvos disponíveis!";
            }
        }

        switch (tipoAtaque) {
            case 0 -> executarAtaqueBasico(resultado);
            case 1 -> executarHabilidade1(resultado);
            case 2 -> executarHabilidade2(resultado);
        }

        verificarMorteInimigo(resultado);
        return resultado.toString();
    }

    private void executarAtaqueBasico(StringBuilder resultado) {
        resultado.append(">>> ATAQUE BÁSICO <<<\n");
        int dano = calcularDanoJogador();
        alvoAtual.receberDano(dano);
        resultado.append("Você ataca ").append(alvoAtual.getNome())
                .append(" causando ").append(dano).append(" de dano!");
    }

    private void executarHabilidade1(StringBuilder resultado) {
        resultado.append(">>> ").append(jogador.getDescricaoHabilidade1().split(":")[0].toUpperCase()).append(" <<<\n");
        jogador.usarHabilidadeEspecial1();
        int danoHabilidade = calcularDanoHabilidade(1);
        alvoAtual.receberDano(danoHabilidade);
        resultado.append(jogador.getDescricaoHabilidade1()).append("\n");
        resultado.append("Causou ").append(danoHabilidade).append(" de dano!");
    }

    private void executarHabilidade2(StringBuilder resultado) {
        resultado.append(">>> ").append(jogador.getDescricaoHabilidade2().split(":")[0].toUpperCase()).append(" <<<\n");
        jogador.usarHabilidadeEspecial2();
        int danoHabilidade = calcularDanoHabilidade(2);
        alvoAtual.receberDano(danoHabilidade);
        resultado.append(jogador.getDescricaoHabilidade2()).append("\n");
        resultado.append("Causou ").append(danoHabilidade).append(" de dano!");
    }

    // Verificar se inimigo morreu e mostrar mensagem
    private void verificarMorteInimigo(StringBuilder resultado) {
        if (!alvoAtual.estaVivo()) {
            resultado.append("\n💀 ").append(alvoAtual.getNome()).append(" foi derrotado!");

            // Verificar se era o Zumbi Alfa (chefão final)
            if (alvoAtual.getNome().equalsIgnoreCase("Zumbi Alfa")) {
                resultado.append("\n🎉 VOCÊ DERROTOU O CHEFÃO FINAL! O MUNDO ESTÁ SALVO!");
            }

            encontrarProximoAlvoVivo();
        }
    }

    // Encontrar próximo alvo vivo
    private void encontrarProximoAlvoVivo() {
        for (Zumbi zumbi : inimigos) {
            if (zumbi.estaVivo()) {
                alvoAtual = zumbi;
                return;
            }
        }
        alvoAtual = null;
    }

    private int calcularDanoHabilidade(int numeroHabilidade) {
        int danoBase = jogador.getForca();
        if (numeroHabilidade == 1) {
            return danoBase + 10 + random.nextInt(6);
        } else {
            return danoBase + 15 + random.nextInt(11);
        }
    }

    public List<String> inimigosAtacam() {
        List<String> logs = new ArrayList<>();
        for (Zumbi zumbi : inimigos) {
            if (zumbi.estaVivo()) {
                String log = ataqueZumbiComDetalhes(zumbi);
                logs.add(log);

                // Verificar se jogador morreu
                if (!jogador.estaVivo()) {
                    logs.add("💀 " + jogador.getNome() + " foi derrotado!");
                    break;
                }
            }
        }
        return logs;
    }

    // Ataque do zumbi com detalhes
    private String ataqueZumbiComDetalhes(Zumbi zumbi) {
        int danoOriginal = zumbi.getDano();
        int danoFinal = danoOriginal - jogador.getBuff(EfeitoStatus.RESISTENCIA);
        if (danoFinal < 0) danoFinal = 0;

        jogador.receberDano(danoFinal);

        return zumbi.getNome() + " atacou causando " + danoFinal + " de dano!";
    }

    public boolean jogadorDerrotado() {
        return !jogador.estaVivo();
    }

    public Personagem getJogador() {
        return jogador;
    }

    // MÉTODOS LEGADOS (mantidos para compatibilidade)
    public void ataquePersonagem(Personagem p, Zumbi z) {
        int dano = calcularDanoJogador();
        z.receberDano(dano);
    }

    public void ataqueZumbi(Zumbi z, Personagem p) {
        int dano = z.getDano() + z.getBuff(EfeitoStatus.FORCA);
        dano -= p.getBuff(EfeitoStatus.RESISTENCIA);
        if (dano < 0) dano = 0;

        p.receberDano(dano);
    }

    public void turnoPersonagem(Personagem p, Zumbi z) {
        p.aplicarEfeitosInicioTurno();
        ataquePersonagem(p, z);
        p.aplicarEfeitosFimTurno();
    }

    public void turnoZumbi(Zumbi z, Personagem p) {
        z.aplicarEfeitosInicioTurno();
        ataqueZumbi(z, p);
        z.aplicarEfeitosFimTurno();
    }

    public boolean combateFinalizado(List<Personagem> personagens, List<Zumbi> zumbis) {
        boolean todosMortos = personagens.stream().allMatch(p -> !p.estaVivo());
        boolean todosZumbisMortos = zumbis.stream().allMatch(z -> !z.estaVivo());
        return todosMortos || todosZumbisMortos;
    }

    public boolean jogadorAtaca(int tipoAtaque) {
        if (alvoAtual == null || !alvoAtual.estaVivo()) {
            encontrarProximoAlvoVivo();
            if (alvoAtual == null) return true;
        }

        switch (tipoAtaque) {
            case 0 -> ataquePersonagem(jogador, alvoAtual);
            case 1 -> {
                jogador.usarHabilidadeEspecial1();
                alvoAtual.receberDano(calcularDanoHabilidade(1));
            }
            case 2 -> {
                jogador.usarHabilidadeEspecial2();
                alvoAtual.receberDano(calcularDanoHabilidade(2));
            }
        }

        return combateTerminado();
    }
}