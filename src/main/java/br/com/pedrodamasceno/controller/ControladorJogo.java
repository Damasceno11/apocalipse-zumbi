package br.com.pedrodamasceno.controller;

import br.com.pedrodamasceno.model.ModeloJogo;
import br.com.pedrodamasceno.model.RoteiroJogo;
import br.com.pedrodamasceno.model.combate.SistemaCombate;
import br.com.pedrodamasceno.model.itens.Arma;
import br.com.pedrodamasceno.model.itens.Item;
import br.com.pedrodamasceno.model.personagens.Personagem;
import br.com.pedrodamasceno.model.status.EfeitoStatus;
import br.com.pedrodamasceno.model.status.StatusEffect;
import br.com.pedrodamasceno.model.zumbis.Zumbi;
import br.com.pedrodamasceno.model.zumbis.ZumbiAlfa;
import br.com.pedrodamasceno.view.*;

import javax.swing.*;
import java.util.List;

public class ControladorJogo {

    private ModeloJogo modelo;
    private TelaPrincipal telaPrincipal;

    public ControladorJogo() { }

    public ControladorJogo(TelaPrincipal telaPrincipal) {
        this.telaPrincipal = telaPrincipal;
        this.modelo = telaPrincipal.getModelo();
    }

    public void iniciarJogo() {
        TelaSelecaoPersonagem telaSelecao = new TelaSelecaoPersonagem(null);
        telaSelecao.setLocationRelativeTo(null);
        telaSelecao.setVisible(true);

        Personagem personagem = telaSelecao.getPersonagemSelecionado();
        if (personagem != null) {
            modelo = new ModeloJogo();
            modelo.iniciarNovoJogo(personagem);

            if (telaPrincipal == null) {
                telaPrincipal = new TelaPrincipal(modelo);
            } else {
                telaPrincipal.setModelo(modelo);
            }

            telaPrincipal.atualizarInterface();
            telaPrincipal.setLocationRelativeTo(null);
            telaPrincipal.setVisible(true);

            mostrarIntroducao();
        }
    }

    private void mostrarIntroducao() {
        JOptionPane.showMessageDialog(telaPrincipal,
                "O mundo foi devastado por um apocalipse zumbi.\n" +
                        "Explore MANHÃ, TARDE e NOITE (3 vezes ao dia).\n" +
                        "Durma após explorar o período para avançar o tempo.\n" +
                        "O botão 'Próximo Dia' só libera após as 3 explorações.",
                "Introdução", JOptionPane.INFORMATION_MESSAGE);
    }

    public void explorar() {
        if (modelo.isEmCombate()) {
            mostrarMensagem("Você está em combate! Não pode explorar agora.");
            return;
        }

        modelo.explorarLocal();

        if (modelo.encontrarZumbis()) {
            iniciarCombate();
        } else {
            processarExploracaoSemCombate();
        }

        telaPrincipal.atualizarInterface();
        verificarFimJogo();
    }

    private void iniciarCombate() {
        SistemaCombate sistema = new SistemaCombate(modelo.getJogador(), modelo.getInimigosAtuais());
        TelaCombate telaCombate = new TelaCombate(telaPrincipal, modelo, modelo.getInimigosAtuais());
        telaCombate.setLocationRelativeTo(telaPrincipal);
        telaCombate.setVisible(true);

        if (!modelo.isEmCombate()) {
            modelo.concluirExploracaoPeriodo();
        }
    }

    private void processarExploracaoSemCombate() {
        Item item = modelo.encontrarItem();
        if (item == null) {
            modelo.setMensagem("Você explorou " + modelo.getLocalAtual().getNome() +
                    ", mas não encontrou nada relevante.");
        }
        modelo.concluirExploracaoPeriodo();
    }

    public void dormir() {
        if (!modelo.podeDormir()) {
            mostrarMensagem("Você só pode dormir após explorar o período.");
            return;
        }
        modelo.dormir();
        telaPrincipal.atualizarInterface();
        verificarFimJogo();
    }

    public void usarItem(Item item) {
        if (item == null || modelo == null) return;

        String mensagem = "Você usou: " + item.getNome();
        Personagem jogador = modelo.getJogador();

        if (item instanceof Arma arma) {
            // Equipar arma
            jogador.equiparArma(arma);
            mensagem = "Você equipou: " + arma.getNome() + " (+" + arma.getDano() + " de dano)";
        }
        else {
            switch (item.getTipo().name().toUpperCase()) {
                case "CURA":
                    int cura = item.getValor();
                    int saudeAntes = jogador.getSaude();
                    jogador.curar(cura);
                    int saudeDepois = jogador.getSaude();
                    int curado = saudeDepois - saudeAntes;
                    mensagem += " e recuperou " + curado + " de saúde!";
                    break;

                case "BUFF":
                    jogador.adicionarEfeito(new StatusEffect(EfeitoStatus.FORCA, 3, 2));
                    mensagem += " ganhando +2 de força por 3 turnos!";
                    break;

                default:
                    mensagem += "!";
            }

            jogador.getInventario().removerItem(item);
        }

        modelo.setMensagem(mensagem);
        atualizarTela();
    }

    private String aplicarEfeitoItem(Item item) {
        String mensagem = "Você usou: " + item.getNome();

        switch (item.getTipo().name().toUpperCase()) {
            case "CURA":
                int cura = 30;
                modelo.getJogador().curar(cura);
                mensagem += " e recuperou " + cura + " de saúde!";
                break;
            case "DANO":
                mensagem += " causando dano aos inimigos!";
                break;
            case "BUFF":
                modelo.getJogador().adicionarEfeito(new StatusEffect(EfeitoStatus.FORCA, 3, 2));
                mensagem += " ganhando +2 de força por 3 turnos!";
                break;
            default:
                mensagem += "!";
        }

        return mensagem;
    }

    private void atualizarTela() {
        if (telaPrincipal != null) {
            telaPrincipal.atualizarInterface();
        }
    }

    public void proximoDia() {
        if (!modelo.podeProximoDia()) {
            mostrarMensagem("Explore manhã, tarde e noite antes de avançar o dia.");
            return;
        }

        modelo.proximoDia();
        aplicarEventoEspecialDoDia(); // NOVO: Aplicar evento especial
        telaPrincipal.atualizarInterface();
        verificarFimJogo();
    }

    // NOVO MÉTODO: Aplicar evento especial do dia
    private void aplicarEventoEspecialDoDia() {
        int diaAtual = modelo.getDiaAtual();
        RoteiroJogo.aplicarEventoEspecial(modelo, diaAtual);

        // Adicionar mensagem do evento especial
        String mensagemEvento = RoteiroJogo.getEventoEspecial(diaAtual);
        if (!mensagemEvento.equals("Nenhum evento especial.")) {
            modelo.setMensagem(modelo.getMensagem() + "\n\n" + mensagemEvento);
        }
    }

    public void mudarLocal(int indice) {
        if (modelo.isEmCombate()) {
            mostrarMensagem("Você está em combate! Não pode mudar de local agora.");
            return;
        }
        modelo.selecionarLocalDoDia(indice);
        telaPrincipal.atualizarInterface();
    }

    public void executarTurnoCombate(SistemaCombate sistema, int tipoAtaque, TelaCombate telaCombate) {
        // Executar ataque do jogador
        String resultadoAtaque = sistema.jogadorAtacaComDetalhes(tipoAtaque);
        telaCombate.appendLog(resultadoAtaque);
        telaCombate.atualizarStatus();

        if (sistema.combateTerminado()) {
            // MOSTRAR ALERTA DE VITÓRIA
            mostrarAlertaVitoria(telaCombate);
            finalizarCombateVitoria(telaCombate);
            return;
        }

        // Inimigos atacam
        List<String> logs = sistema.inimigosAtacam();
        for (String log : logs) {
            telaCombate.appendLog(log);
        }

        if (sistema.jogadorDerrotado()) {
            mostrarAlertaDerrota(telaCombate);
            finalizarCombateDerrota(telaCombate);
            return;
        }

        telaCombate.atualizarStatus();
        telaCombate.setMensagem("Sua vez: escolha a ação!");
    }

    // NOVO MÉTODO: Alerta de vitória
    private void mostrarAlertaVitoria(TelaCombate telaCombate) {
        StringBuilder mensagem = new StringBuilder("🎉 VOCÊ VENCEU!\n\n");

        for (Zumbi zumbi : modelo.getInimigosAtuais()) {
            if (!zumbi.estaVivo()) {
                mensagem.append("💀 ").append(zumbi.getNome()).append(" foi derrotado!\n");
            }
        }

        mensagem.append("\nRecuperando 20% de saúde pela vitória!");

        // Recuperar saúde após vitória
        modelo.getJogador().curar(modelo.getJogador().getSaudeMaxima() / 5);

        JOptionPane.showMessageDialog(telaCombate, mensagem.toString(), "Vitória!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarAlertaDerrota(TelaCombate telaCombate) {
        JOptionPane.showMessageDialog(telaCombate,
                "💀 Você foi derrotado!\n\nSua jornada termina aqui...",
                "Derrota", JOptionPane.WARNING_MESSAGE);
    }

    private void executarAtaqueJogador(SistemaCombate sistema, int tipoAtaque, TelaCombate telaCombate) {
        String resultadoAtaque = sistema.jogadorAtacaComDetalhes(tipoAtaque);
        telaCombate.appendLog(resultadoAtaque);
        telaCombate.atualizarStatus();
    }

    private void executarAtaqueInimigos(SistemaCombate sistema, TelaCombate telaCombate) {
        List<String> logs = sistema.inimigosAtacam();
        for (String log : logs) {
            telaCombate.appendLog(log);
        }
    }

    private void finalizarCombateVitoria(TelaCombate telaCombate) {
        telaCombate.setMensagem("Você derrotou todos os inimigos!");
        modelo.setEmCombate(false);
        telaPrincipal.atualizarInterface();
        telaCombate.dispose();
    }

    private void finalizarCombateDerrota(TelaCombate telaCombate) {
        telaCombate.setMensagem("Você foi derrotado!");
        modelo.setEmCombate(false);
        modelo.setInimigosAtuais(null);
        telaCombate.dispose();
        verificarFimJogo();
    }

    public void usarItemCombate(Item item, SistemaCombate sistema, TelaCombate tela) {
        if (item == null || sistema == null) return;

        String mensagem = processarUsoItemCombate(item);
        tela.appendLog(mensagem);
        tela.atualizarStatus();
    }

    private String processarUsoItemCombate(Item item) {
        Personagem jogador = modelo.getJogador();
        String mensagem = "Usou " + item.getNome();

        switch (item.getTipo().name().toLowerCase()) {
            case "cura":
                int cura = 30;
                jogador.curar(cura);
                mensagem += " e recuperou " + cura + " de saúde!";
                break;
            case "dano":
                aplicarDanoTodosInimigos(15);
                mensagem += " causando 15 de dano a todos os inimigos!";
                break;
            case "buff":
                jogador.adicionarEfeito(new StatusEffect(EfeitoStatus.FORCA, 3, 2));
                mensagem += " ganhando +2 de força por 3 turnos!";
                break;
            default:
                mensagem += "!";
        }

        jogador.getInventario().removerItem(item);
        return mensagem;
    }

    private void aplicarDanoTodosInimigos(int dano) {
        for (Zumbi zumbi : modelo.getInimigosAtuais()) {
            if (zumbi.estaVivo()) {
                zumbi.receberDano(dano);
            }
        }
    }

    public void iniciarDiaFinal() {
        if (modelo.getDiaAtual() == 10 && !modelo.isEmCombate()) {
            int resposta = JOptionPane.showConfirmDialog(telaPrincipal,
                    "Este é o décimo dia! O Zumbi Alfa aparecerá!\nDeseja enfrentá-lo agora?",
                    "Dia Final", JOptionPane.YES_NO_OPTION);

            if (resposta == JOptionPane.YES_OPTION) {
                iniciarCombateZumbiAlfa();
            }
        }
    }

    private void iniciarCombateZumbiAlfa() {
        ZumbiAlfa zumbiAlfa = new ZumbiAlfa();
        modelo.setInimigosAtuais(List.of(zumbiAlfa));
        modelo.setEmCombate(true);

        SistemaCombate sistema = new SistemaCombate(modelo.getJogador(), modelo.getInimigosAtuais());
        TelaCombate telaCombate = new TelaCombate(telaPrincipal, modelo, modelo.getInimigosAtuais());
        telaCombate.setLocationRelativeTo(telaPrincipal);
        telaCombate.setVisible(true);
    }

    private void verificarFimJogo() {
        if (modelo.isJogoTerminado() || modelo.isJogoVencido()) {
            boolean vitoria = modelo.isJogoVencido();
            int dias = modelo.getJogador().getDiasSobrevividos();
            exibirTelaGameOver(vitoria, dias);
        }
    }

    private void exibirTelaGameOver(boolean vitoria, int dias) {
        TelaGameOver telaGameOver = new TelaGameOver(telaPrincipal, vitoria, dias);
        telaGameOver.setLocationRelativeTo(telaPrincipal);
        telaGameOver.setVisible(true);
    }

    private void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(telaPrincipal, mensagem);
    }

}