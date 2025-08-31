package br.com.pedrodamasceno.view;

import br.com.pedrodamasceno.model.personagens.*;

import javax.swing.*;
import java.awt.*;

public class TelaSelecaoPersonagem extends JDialog {
    private Personagem personagemSelecionado;

    public TelaSelecaoPersonagem(JFrame parent) {
        super(parent, "Seleção de Personagem", true);
        setSize(700, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(parent);

        // Fundo preto
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.BLACK);
        setContentPane(mainPanel);

        JPanel painelPersonagens = new JPanel(new GridLayout(6, 1, 10, 10));
        painelPersonagens.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelPersonagens.setBackground(Color.BLACK);

        // Botões para cada personagem
        JButton btnSoldado = criarBotaoPersonagem("Soldado", "Força: 8, Destreza: 6, Inteligência: 4, Constituição: 7\nHabilidades: Postura de Combate, Segunda Chance");
        JButton btnMedico = criarBotaoPersonagem("Médico", "Força: 4, Destreza: 5, Inteligência: 9, Constituição: 5\nHabilidades: Cura de Emergência, Diagnóstico Rápido");
        JButton btnSobrevivente = criarBotaoPersonagem("Sobrevivente", "Força: 6, Destreza: 7, Inteligência: 5, Constituição: 6\nHabilidades: Furtividade, Sorte do Iniciante");
        JButton btnLutador = criarBotaoPersonagem("Lutador", "Força: 9, Destreza: 5, Inteligência: 4, Constituição: 8\nHabilidades: Fúria, Resistência");
        JButton btnEstrategista = criarBotaoPersonagem("Estrategista", "Força: 4, Destreza: 6, Inteligência: 8, Constituição: 4\nHabilidades: Plano de Fuga, Análise de Fraqueza");
        JButton btnEngenheiro = criarBotaoPersonagem("Engenheiro", "Força: 5, Destreza: 6, Inteligência: 8, Constituição: 5\nHabilidades: Armadilha Explosiva, Reparos Rápidos");

        painelPersonagens.add(btnSoldado);
        painelPersonagens.add(btnMedico);
        painelPersonagens.add(btnSobrevivente);
        painelPersonagens.add(btnLutador);
        painelPersonagens.add(btnEstrategista);
        painelPersonagens.add(btnEngenheiro);

        JLabel titulo = new JLabel("Escolha seu personagem:", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(Color.RED);
        titulo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        titulo.setBackground(Color.BLACK);
        titulo.setOpaque(true);

        add(titulo, BorderLayout.NORTH);
        add(painelPersonagens, BorderLayout.CENTER);

        // Configurar ações dos botões
        btnSoldado.addActionListener(e -> {
            personagemSelecionado = new Soldado("Soldado");
            dispose();
        });

        btnMedico.addActionListener(e -> {
            personagemSelecionado = new Medico("Médico");
            dispose();
        });

        btnSobrevivente.addActionListener(e -> {
            personagemSelecionado = new Sobrevivente("Sobrevivente");
            dispose();
        });

        btnLutador.addActionListener(e -> {
            personagemSelecionado = new Lutador("Lutador");
            dispose();
        });

        btnEstrategista.addActionListener(e -> {
            personagemSelecionado = new Estrategista("Estrategista");
            dispose();
        });

        btnEngenheiro.addActionListener(e -> {
            personagemSelecionado = new Engenheiro("Engenheiro");
            dispose();
        });
    }

    private JButton criarBotaoPersonagem(String nome, String descricao) {
        JButton button = new JButton("<html><center><b><font color='red'>" + nome + "</font></b><br>" +
                "<font color='black'>" + descricao.replace("\n", "<br>") + "</font></center></html>");
        button.setFont(new Font("Arial", Font.PLAIN, 12));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setVerticalAlignment(SwingConstants.CENTER);
        button.setPreferredSize(new Dimension(500, 80));
        button.setBackground(Color.BLACK);
        button.setForeground(Color.RED);
        button.setBorder(BorderFactory.createLineBorder(Color.RED, 1));
        button.setFocusPainted(false);

        // Efeito hover
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(30, 0, 0));
                button.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.BLACK);
                button.setForeground(Color.RED);
            }
        });

        return button;
    }

    public Personagem getPersonagemSelecionado() {
        return personagemSelecionado;
    }
}