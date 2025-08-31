package br.com.pedrodamasceno.view;

import br.com.pedrodamasceno.controller.ControladorJogo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TelaGameOver extends JDialog {
    public TelaGameOver(JFrame parent, boolean vitoria, int diasSobrevividos) {
        super(parent, "Fim de Jogo", true);
        setSize(400, 250);
        setLayout(new BorderLayout());
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Color.BLACK);

        JLabel lblMensagem;
        if (vitoria) {
            lblMensagem = new JLabel("<html><center><font size='5' color='green'>VITÓRIA!</font><br><font color='white'>Parabéns! Você sobreviveu por " + diasSobrevividos + " dias.</font></center></html>", SwingConstants.CENTER);
        } else {
            lblMensagem = new JLabel("<html><center><font size='5' color='red'>GAME OVER</font><br><font color='white'>Você sobreviveu por " + diasSobrevividos + " dias.</font></center></html>", SwingConstants.CENTER);
        }

        JButton btnReiniciar = new JButton("Reiniciar Jogo");
        JButton btnSair = new JButton("Sair");

        // Estilizar botões
        btnReiniciar.setFont(new Font("Arial", Font.BOLD, 14));
        btnReiniciar.setBackground(Color.BLACK);
        btnReiniciar.setForeground(Color.RED);
        btnReiniciar.setBorder(BorderFactory.createLineBorder(Color.RED, 1));

        btnSair.setFont(new Font("Arial", Font.BOLD, 14));
        btnSair.setBackground(Color.BLACK);
        btnSair.setForeground(Color.RED);
        btnSair.setBorder(BorderFactory.createLineBorder(Color.RED, 1));

        // Efeito hover
        btnReiniciar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnReiniciar.setBackground(new Color(30, 0, 0));
                btnReiniciar.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnReiniciar.setBackground(Color.BLACK);
                btnReiniciar.setForeground(Color.RED);
            }
        });

        btnSair.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSair.setBackground(new Color(30, 0, 0));
                btnSair.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSair.setBackground(Color.BLACK);
                btnSair.setForeground(Color.RED);
            }
        });

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        painelBotoes.setBackground(Color.BLACK);
        painelBotoes.add(btnReiniciar);
        painelBotoes.add(btnSair);

        add(lblMensagem, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);

        btnReiniciar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
                if (parent != null) {
                    parent.dispose();
                }
                new ControladorJogo().iniciarJogo();
            }
        });

        btnSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }
}