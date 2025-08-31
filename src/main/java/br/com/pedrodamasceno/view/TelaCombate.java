package br.com.pedrodamasceno.view;

import br.com.pedrodamasceno.model.ModeloJogo;
import br.com.pedrodamasceno.model.combate.SistemaCombate;
import br.com.pedrodamasceno.model.itens.Item;
import br.com.pedrodamasceno.model.zumbis.Zumbi;
import br.com.pedrodamasceno.controller.ControladorJogo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TelaCombate extends JDialog {
    private final ModeloJogo modelo;
    private final SistemaCombate sistema;
    private final JTextArea areaLog;
    private final JComboBox<String> comboAlvos;
    private final JButton btnBasico, btnHab1, btnHab2, btnUsarItem;
    private final JLabel lblJogador, lblAlvo, lblCargas;

    public TelaCombate(JFrame parent, ModeloJogo modelo, List<Zumbi> inimigos) {
        super(parent, "COMBATE", true); // Título em maiúsculo
        this.modelo = modelo;
        this.sistema = new SistemaCombate(modelo.getJogador(), inimigos);
        modelo.setEmCombate(true);
        modelo.setInimigosAtuais(inimigos);

        setSize(700, 550); // Tamanho aumentado
        setLayout(new BorderLayout());
        setLocationRelativeTo(parent);
        getContentPane().setBackground(Color.BLACK);

        // topo: status com fontes maiores
        JPanel topo = new JPanel(new GridLayout(3,1));
        topo.setBackground(Color.BLACK);
        topo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        Font statusFont = new Font("Arial", Font.BOLD, 16); // Fonte maior
        lblJogador = new JLabel("Jogador: " + modelo.getJogador().getSaude() + "/" + modelo.getJogador().getSaudeMaxima());
        lblJogador.setFont(statusFont);
        lblJogador.setForeground(Color.RED);

        lblAlvo = new JLabel("Alvo: -");
        lblAlvo.setFont(statusFont);
        lblAlvo.setForeground(Color.RED);

        lblCargas = new JLabel("Cargas H1=" + modelo.getJogador().getCargasHabilidade1() + " H2=" + modelo.getJogador().getCargasHabilidade2());
        lblCargas.setFont(statusFont);
        lblCargas.setForeground(Color.RED);

        topo.add(lblJogador);
        topo.add(lblAlvo);
        topo.add(lblCargas);
        add(topo, BorderLayout.NORTH);

        // centro: log e alvos com fontes maiores
        areaLog = new JTextArea();
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Arial", Font.BOLD, 16)); // Fonte maior
        areaLog.setBackground(new Color(20, 20, 20));
        areaLog.setForeground(Color.WHITE);
        areaLog.setCaretColor(Color.WHITE);
        JScrollPane scroll = new JScrollPane(areaLog);

        comboAlvos = new JComboBox<>();
        comboAlvos.setFont(new Font("Arial", Font.BOLD, 16)); // Fonte maior
        comboAlvos.setBackground(new Color(20, 20, 20));
        comboAlvos.setForeground(Color.BLACK);
        atualizarListaAlvos();
        comboAlvos.addActionListener(e -> {
            int idx = comboAlvos.getSelectedIndex();
            if (idx >= 0) {
                sistema.setAlvoIndex(idx);
            }
            atualizarStatus();
        });

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBackground(Color.BLACK);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblAlvos = new JLabel("ALVOS:");
        lblAlvos.setFont(new Font("Arial", Font.BOLD, 14));
        lblAlvos.setForeground(Color.RED);
        centro.add(lblAlvos, BorderLayout.NORTH);
        centro.add(comboAlvos, BorderLayout.CENTER);
        centro.add(scroll, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        // baixo: ações com botões maiores
        JPanel baixo = new JPanel(new BorderLayout());
        baixo.setBackground(Color.BLACK);
        baixo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel botoes = new JPanel(new GridLayout(1,4,10,10)); // Espaçamento aumentado
        botoes.setBackground(Color.BLACK);

        btnBasico = new JButton("ATAQUE BÁSICO");
        btnHab1 = new JButton("HABILIDADE 1");
        btnHab2 = new JButton("HABILIDADE 2");
        btnUsarItem = new JButton("USAR ITEM");

        // Estilizar botões com tamanho maior
        estiloBotaoCombateGrande(btnBasico);
        estiloBotaoCombateGrande(btnHab1);
        estiloBotaoCombateGrande(btnHab2);
        estiloBotaoCombateGrande(btnUsarItem);

        botoes.add(btnBasico);
        botoes.add(btnHab1);
        botoes.add(btnHab2);
        botoes.add(btnUsarItem);

        btnBasico.addActionListener(e -> new Thread(() -> executarAcao(0)).start());
        btnHab1.addActionListener(e -> new Thread(() -> executarAcao(1)).start());
        btnHab2.addActionListener(e -> new Thread(() -> executarAcao(2)).start());
        btnUsarItem.addActionListener(e -> mostrarSelecaoItemCombate());

        baixo.add(botoes, BorderLayout.NORTH);

        JLabel lblLog = new JLabel("LOG DO COMBATE:");
        lblLog.setFont(new Font("Arial", Font.BOLD, 14));
        lblLog.setForeground(Color.RED);
        baixo.add(lblLog, BorderLayout.SOUTH);

        add(baixo, BorderLayout.SOUTH);

        atualizarStatus();
        configurarBotoesHabilidades();
    }

    private void estiloBotaoCombateGrande(JButton botao) {
        botao.setFont(new Font("Arial", Font.BOLD, 14)); // Fonte maior
        botao.setBackground(new Color(30, 30, 30)); // Cinza escuro
        botao.setForeground(Color.RED);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        botao.setPreferredSize(new Dimension(160, 45)); // Botões maiores

        // Efeito hover
        botao.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                botao.setBackground(new Color(60, 0, 0));
                botao.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                botao.setBackground(new Color(30, 30, 30));
                botao.setForeground(Color.RED);
            }
        });
    }

    // Resto dos métodos permanecem iguais...
    private void configurarBotoesHabilidades() {
        btnHab1.setToolTipText(modelo.getJogador().getDescricaoHabilidade1());
        btnHab2.setToolTipText(modelo.getJogador().getDescricaoHabilidade2());

        btnHab1.setText("HAB 1 (" + modelo.getJogador().getCargasHabilidade1() + ")");
        btnHab2.setText("HAB 2 (" + modelo.getJogador().getCargasHabilidade2() + ")");
    }

    private void executarAcao(int tipoAtaque) {
        ControladorJogo controller = new ControladorJogo((TelaPrincipal)getParent());
        controller.executarTurnoCombate(sistema, tipoAtaque, this);
        atualizarStatus();
        configurarBotoesHabilidades();
    }

    private void mostrarSelecaoItemCombate() {
        if (modelo.getJogador().getInventario().getItens().isEmpty()) {
            appendLog("Você não tem itens para usar!");
            return;
        }

        JDialog dialog = new JDialog(this, "Usar Item no Combate", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 350); // Tamanho aumentado
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.BLACK);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (int i = 0; i < modelo.getJogador().getInventario().getItens().size(); i++) {
            Item item = modelo.getJogador().getInventario().getItens().get(i);
            listModel.addElement((i + 1) + ". " + item.getNome() + " - " + item.getDescricao());
        }

        JList<String> lista = new JList<>(listModel);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(new Font("Arial", Font.BOLD, 12)); // Fonte maior
        lista.setBackground(new Color(20, 20, 20));
        lista.setForeground(Color.WHITE);
        lista.setSelectionBackground(new Color(80, 0, 0));
        lista.setSelectionForeground(Color.WHITE);

        JButton btnUsar = new JButton("USAR ITEM");
        btnUsar.setFont(new Font("Arial", Font.BOLD, 14));
        btnUsar.setBackground(new Color(30, 30, 30));
        btnUsar.setForeground(Color.RED);
        btnUsar.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        btnUsar.setPreferredSize(new Dimension(120, 40));
        btnUsar.addActionListener(e -> {
            int indice = lista.getSelectedIndex();
            if (indice != -1) {
                Item itemSelecionado = modelo.getJogador().getInventario().getItens().get(indice);
                ControladorJogo controller = new ControladorJogo((TelaPrincipal)getParent());
                controller.usarItemCombate(itemSelecionado, sistema, this);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Selecione um item primeiro!");
            }
        });

        dialog.add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelBotao.setBackground(Color.BLACK);
        painelBotao.add(btnUsar);
        dialog.add(painelBotao, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public void atualizarListaAlvos() {
        comboAlvos.removeAllItems();
        List<Zumbi> inimigos = modelo.getInimigosAtuais();
        if (inimigos.isEmpty()) {
            comboAlvos.addItem("NENHUM");
        } else {
            for (int i = 0; i < inimigos.size(); i++) {
                Zumbi z = inimigos.get(i);
                if (z.estaVivo()) {
                    comboAlvos.addItem((i+1) + " - " + z.getNome() + " (" + z.getSaude() + " HP)");
                }
            }
        }
        if (comboAlvos.getItemCount() > 0) {
            comboAlvos.setSelectedIndex(0);
        }
        // CORREÇÃO: Forçar a cor preta para o texto do combobox
        comboAlvos.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    label.setForeground(Color.BLACK); // Texto preto
                    label.setFont(new Font("Arial", Font.BOLD, 14)); // Negrito e maior
                    label.setBackground(isSelected ? new Color(200, 0, 0) : Color.WHITE); // Fundo branco ou vermelho quando selecionado
                }
                return c;
            }
        });
    }

    public void appendLog(String linha) {
        // Destacar habilidades em negrito
        if (linha.contains("habilidade") || linha.contains("Habilidade") ||
                linha.contains("usa") || linha.contains("Usa") ||
                linha.contains("special") || linha.contains("Special")) {
            areaLog.append(">>> " + linha.toUpperCase() + " <<<\n");
        } else {
            areaLog.append(linha + "\n");
        }
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    public void atualizarStatus() {
        lblJogador.setText("Jogador: " + modelo.getJogador().getSaude() + "/" + modelo.getJogador().getSaudeMaxima());
        lblCargas.setText("Cargas H1=" + modelo.getJogador().getCargasHabilidade1() + " H2=" + modelo.getJogador().getCargasHabilidade2());

        Zumbi alvoAtual = null;
        List<Zumbi> inimigos = modelo.getInimigosAtuais();
        for (Zumbi z : inimigos) {
            if (z.estaVivo()) {
                alvoAtual = z;
                break;
            }
        }

        if (alvoAtual != null) {
            lblAlvo.setText("Alvo: " + alvoAtual.getNome() + " - " + alvoAtual.getSaude() + " HP");
        } else {
            lblAlvo.setText("Alvo: -");
        }

        atualizarListaAlvos();
        configurarBotoesHabilidades();

        // Atualizar estado do botão de itens
        btnUsarItem.setEnabled(!modelo.getJogador().getInventario().getItens().isEmpty());
    }

    public void setMensagem(String mensagem) {
        appendLog(mensagem);
    }
}