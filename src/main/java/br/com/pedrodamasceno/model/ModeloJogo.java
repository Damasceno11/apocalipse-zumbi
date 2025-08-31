package br.com.pedrodamasceno.model;

import br.com.pedrodamasceno.model.itens.Arma;
import br.com.pedrodamasceno.model.itens.Item;
import br.com.pedrodamasceno.model.locais.Local;
import br.com.pedrodamasceno.model.personagens.Personagem;
import br.com.pedrodamasceno.model.zumbis.Zumbi;

import java.util.*;

public class ModeloJogo {
    private Personagem jogador;
    private int diaAtual;
    private PeriodoDia periodoAtual;
    private boolean emCombate;
    private boolean jogoTerminado;
    private boolean jogoVencido;

    // CONTROLE SIMPLIFICADO DE EXPLORAÇÃO
    private boolean manhaExplorada = false;
    private boolean tardeExplorada = false;
    private boolean noiteExplorada = false;
    private boolean dormiu = false;

    private final List<Local> locaisBase = new ArrayList<>();
    private List<Local> locaisDoDia = new ArrayList<>(3);
    private Local localAtual;
    private List<Zumbi> inimigosAtuais = new ArrayList<>();
    private String mensagem;

    public ModeloJogo() {
        this.diaAtual = 1;
        this.periodoAtual = PeriodoDia.MANHA;
        this.emCombate = false;
        this.jogoTerminado = false;
        this.jogoVencido = false;
        this.mensagem = "Bem-vindo ao Apocalipse Zumbi! Escolha seu personagem.";
        inicializarLocaisBase();
        sortearLocaisDoDia();
    }

    private void inicializarLocaisBase() {
        locaisBase.add(new Local("Supermercado", "Comida e suprimentos.", 4));
        locaisBase.add(new Local("Hospital", "Remédios, muitos zumbis.", 7));
        locaisBase.add(new Local("Delegacia", "Possível encontrar armas.", 5));
        locaisBase.add(new Local("Casa Abandonada", "Abrigo temporário.", 3));
        locaisBase.add(new Local("Farmácia", "Remédios e curativos.", 4));
        locaisBase.add(new Local("Posto de Gasolina", "Risco de explosão.", 6));
        locaisBase.add(new Local("Escola", "Recursos e perigos.", 5));
        locaisBase.add(new Local("Igreja", "Mais seguro de dia.", 3));
        locaisBase.add(new Local("Depósito", "Itens úteis.", 5));
        locaisBase.add(new Local("Base Militar", "Perigoso, ótimos recursos.", 8));
    }

    private void sortearLocaisDoDia() {
        Collections.shuffle(locaisBase, new Random());
        locaisDoDia = new ArrayList<>(locaisBase.subList(0, 3));
        localAtual = locaisDoDia.get(0);
    }

    public void iniciarNovoJogo(Personagem jogador) {
        this.jogador = jogador;
        this.diaAtual = 1;
        this.periodoAtual = PeriodoDia.MANHA;
        this.emCombate = false;
        this.jogoTerminado = false;
        this.jogoVencido = false;

        // RESETAR CONTROLES
        this.manhaExplorada = false;
        this.tardeExplorada = false;
        this.noiteExplorada = false;
        this.dormiu = false;

        this.mensagem = "Dia 1 - Manhã: Você acorda em um supermercado abandonado. O que você faz?";

        if (jogador.getInventario() != null) {
            int cap = 3 + Math.max(0, jogador.getConstituicao());
            jogador.getInventario().setCapacidade(cap);
        }
    }

    public void explorarLocal() {
        explorar();
    }

    public void concluirExploracaoPeriodo(){
        marcarPeriodoExplorado();
        avancarPeriodo();
        mensagem += "\nVocê concluiu a exploiração desse período";
    }


    public void explorar() {
        if (emCombate) {
            mensagem = "Você está em combate! Não pode explorar agora.";
            return;
        }

        if (diaAtual > 10) {
            mensagem = "Você já completou os 10 dias!";
            return;
        }

        // VERIFICAR SE JÁ EXPLOROU ESTE PERÍODO
        if (jaExplorouPeriodoAtual()) {
            mensagem = "Você já explorou durante a " + periodoAtual.toString().toLowerCase() + "!";
            return;
        }

        // EXPLORAÇÃO NORMAL
        localAtual.explorar();
        mensagem = "Você explorou " + localAtual.getNome() + " durante a " + periodoAtual.toString().toLowerCase();

        // MARCAR PERÍODO COMO EXPLORADO
        marcarPeriodoExplorado();

        // VERIFICAR SE ENCONTROU ZUMBIS
        if (encontrarZumbis()) {
            mensagem += "\nMas encontrou zumbis! Prepare-se para lutar!";
        }

        // VERIFICAR SE ENCONTROU ITEM
        Item item = encontrarItem();
        if (item != null) {
            mensagem += "\nEncontrou: " + item.getNome() + "!";
        }
    }

    private boolean jaExplorouPeriodoAtual() {
        return switch (periodoAtual) {
            case MANHA -> manhaExplorada;
            case TARDE -> tardeExplorada;
            case NOITE -> noiteExplorada;
        };
    }

    private void marcarPeriodoExplorado() {
        switch (periodoAtual) {
            case MANHA -> manhaExplorada = true;
            case TARDE -> tardeExplorada = true;
            case NOITE -> noiteExplorada = true;
        }
    }

    public boolean encontrarZumbis() {
        if (!localAtual.temZumbis()) return false;
        inimigosAtuais = localAtual.encontrarZumbis();
        if (!inimigosAtuais.isEmpty()) {
            emCombate = true;
            return true;
        }
        return false;
    }

    private Item gerarArmaAleatoria() {
        Random random = new Random();
        int tipo = random.nextInt(100);

        if (tipo < 50) {
            return new Arma("Faca", "Faca afiada de cozinha", 15, 5, 20);
        } else if (tipo < 80) {
            return new Arma("Pistola", "Pistola semi-automática", 30, 12, 8);
        } else {
            return new Arma("Rifle", "Rifle de precisão", 50, 18, 5);
        }
    }

    public Item encontrarItem() {
        if (!localAtual.temItens()) return null;

        Random random = new Random();
        if (random.nextInt(100) < 40) { // 40% de chance de ser arma
            Item arma = gerarArmaAleatoria();
            if (jogador.adicionarItem(arma)) {
                return arma;
            }
        } else {
            // Lógica normal para outros itens
            Item item = localAtual.encontrarItem();
            if (item != null && jogador.adicionarItem(item)) {
                return item;
            }
        }
        return null;
    }

    public void dormir() {
        if (emCombate) {
            mensagem = "Você está em combate! Não pode dormir agora.";
            return;
        }

        if (dormiu) {
            mensagem = "Você já dormiu hoje!";
            return;
        }

        if (!todasExploracoesConcluidas()) {
            mensagem = "Explore todos os períodos (manhã, tarde e noite) antes de dormir!";
            return;
        }

        dormiu = true;
        avancarPeriodo();
        mensagem = "Você dormiu e recuperou energias. Pronto para o próximo dia!";
    }

    public void proximoDia() {
        if (emCombate) {
            mensagem = "Você está em combate! Não pode avançar o dia.";
            return;
        }

        if (!dormiu) {
            mensagem = "Você precisa dormir antes de avançar para o próximo dia!";
            return;
        }

        if (!todasExploracoesConcluidas()) {
            mensagem = "Complete todas as explorações do dia antes de avançar!";
            return;
        }

        // AVANÇAR PARA O PRÓXIMO DIA
        diaAtual++;
        jogador.aumentarDia();

        // RESETAR CONTROLES PARA O NOVO DIA
        periodoAtual = PeriodoDia.MANHA;
        manhaExplorada = false;
        tardeExplorada = false;
        noiteExplorada = false;
        dormiu = false;

        // SORTEAR NOVOS LOCAIS
        sortearLocaisDoDia();

        if (diaAtual > 10) {
            jogoVencido = true;
            mensagem = "Parabéns! Você sobreviveu por 10 dias e venceu o jogo!";
        } else if (!jogador.estaVivo()) {
            jogoTerminado = true;
            mensagem = "Você morreu! Fim de jogo.";
        } else {
            mensagem = "Dia " + diaAtual + " - Manhã: Um novo dia começa. O que você faz?";
        }
    }

    private boolean todasExploracoesConcluidas() {
        return manhaExplorada && tardeExplorada && noiteExplorada;
    }

    private void avancarPeriodo() {
        periodoAtual = periodoAtual.proximo();
    }

    public boolean podeDormir() {
        return !emCombate && todasExploracoesConcluidas() && !dormiu;
    }

    public boolean podeProximoDia() {
        return !emCombate && dormiu && todasExploracoesConcluidas();
    }

    // ===== GETTERS PARA A INTERFACE =====
    public boolean isManhaExplorada() { return manhaExplorada; }
    public boolean isTardeExplorada() { return tardeExplorada; }
    public boolean isNoiteExplorada() { return noiteExplorada; }
    public boolean isDormiu() { return dormiu; }
    public boolean todasExploracoesFeitas() { return todasExploracoesConcluidas(); }

    // ===== GETTERS/SETTERS EXISTENTES =====
    public Personagem getJogador() { return jogador; }
    public int getDiaAtual() { return diaAtual; }
    public PeriodoDia getPeriodoAtual() { return periodoAtual; }
    public boolean isEmCombate() { return emCombate; }
    public void setEmCombate(boolean emCombate) { this.emCombate = emCombate; }
    public Local getLocalAtual() { return localAtual; }
    public List<Local> getLocaisDoDia() { return new ArrayList<>(locaisDoDia); }

    public void selecionarLocalDoDia(int indice) {
        if (indice >= 0 && indice < locaisDoDia.size()) {
            this.localAtual = locaisDoDia.get(indice);
            mensagem = "Você foi para: " + localAtual.getNome() + ". " + localAtual.getDescricao();
        }
    }

    public List<Local> getLocaisBase() { return new ArrayList<>(locaisBase); }
    public List<Local> getLocais() { return getLocaisDoDia(); }
    public List<Zumbi> getInimigosAtuais() { return inimigosAtuais; }
    public void setInimigosAtuais(List<Zumbi> lista) { this.inimigosAtuais = lista; }
    public boolean isJogoTerminado() { return jogoTerminado; }
    public boolean isJogoVencido() { return jogoVencido; }
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }


}