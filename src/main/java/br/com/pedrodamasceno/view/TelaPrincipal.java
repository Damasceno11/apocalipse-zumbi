package br.com.pedrodamasceno.view;

import br.com.pedrodamasceno.controller.ControladorJogo;
import br.com.pedrodamasceno.model.ModeloJogo;
import br.com.pedrodamasceno.model.itens.Item;
import br.com.pedrodamasceno.model.locais.Local;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class TelaPrincipal extends JFrame {
    private ModeloJogo modelo;
    private ControladorJogo controlador;

    private JLabel lblDia, lblSaude, lblLocal, lblMensagem, lblPeriodo;
    private JButton btnExplorar, btnDormir, btnMudarLocal, btnProximoDia, btnUsarItem;
    private JTextArea areaStatus;
    private JPanel painelInventario;

    public TelaPrincipal(ModeloJogo modelo) {
        this.modelo = modelo;
        this.controlador = new ControladorJogo(this);

        setTitle("Apocalipse Zumbi");
        setSize(1000, 700); // Aumentado o tamanho da janela
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Aplicar tema apocalíptico
        aplicarTemaApocaliptico();

        JPanel painelStatus = new JPanel(new GridLayout(5, 1, 5, 5));
        painelStatus.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelStatus.setBackground(Color.BLACK);

        // Aumentar fontes dos labels de status
        Font labelFont = new Font("Arial", Font.BOLD, 16); // Aumentado para 16
        lblDia = new JLabel("Dia: 1");
        lblDia.setFont(labelFont);
        lblDia.setForeground(Color.RED);

        lblPeriodo = new JLabel("Período: Manhã");
        lblPeriodo.setFont(labelFont);
        lblPeriodo.setForeground(Color.RED);

        lblSaude = new JLabel("Saúde: 100/100");
        lblSaude.setFont(labelFont);
        lblSaude.setForeground(Color.RED);

        lblLocal = new JLabel("Local: -");
        lblLocal.setFont(labelFont);
        lblLocal.setForeground(Color.RED);

        lblMensagem = new JLabel("Bem-vindo ao Apocalipse Zumbi!");
        lblMensagem.setFont(new Font("Arial", Font.BOLD, 14));
        lblMensagem.setForeground(Color.WHITE);

        painelStatus.add(lblDia);
        painelStatus.add(lblPeriodo);
        painelStatus.add(lblSaude);
        painelStatus.add(lblLocal);
        painelStatus.add(lblMensagem);

        // Área de status com fonte maior
        areaStatus = new JTextArea();
        areaStatus.setEditable(false);
        areaStatus.setFont(new Font("Arial", Font.BOLD, 14)); // Aumentado para 14
        areaStatus.setBackground(new Color(20, 20, 20));
        areaStatus.setForeground(Color.WHITE);
        areaStatus.setCaretColor(Color.WHITE);
        JScrollPane scrollStatus = new JScrollPane(areaStatus);

        // Painel de inventário com bordas e título melhorado
        painelInventario = new JPanel();
        painelInventario.setLayout(new BoxLayout(painelInventario, BoxLayout.Y_AXIS));
        painelInventario.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.RED, 2),
                "INVENTÁRIO",
                javax.swing.border.TitledBorder.CENTER,
                javax.swing.border.TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 16), // Fonte maior para o título
                Color.RED
        ));
        painelInventario.setBackground(Color.BLACK);
        JScrollPane scrollInventario = new JScrollPane(painelInventario);
        scrollInventario.setPreferredSize(new Dimension(280, 0)); // Largura aumentada

        // Painel de controles com botões maiores
        JPanel painelControles = new JPanel(new GridLayout(1, 5, 10, 10)); // Espaçamento aumentado
        painelControles.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        painelControles.setBackground(Color.BLACK);

        btnExplorar = new JButton("EXPLORAR");
        btnDormir = new JButton("DORMIR");
        btnMudarLocal = new JButton("MUDAR LOCAL");
        btnProximoDia = new JButton("PRÓXIMO DIA");
        btnUsarItem = new JButton("USAR ITEM");

        // Estilizar botões com tamanho maior
        estiloBotaoGrande(btnExplorar);
        estiloBotaoGrande(btnDormir);
        estiloBotaoGrande(btnMudarLocal);
        estiloBotaoGrande(btnProximoDia);
        estiloBotaoGrande(btnUsarItem);

        painelControles.add(btnExplorar);
        painelControles.add(btnDormir);
        painelControles.add(btnMudarLocal);
        painelControles.add(btnProximoDia);
        painelControles.add(btnUsarItem);

        add(painelStatus, BorderLayout.NORTH);
        add(scrollStatus, BorderLayout.CENTER);
        add(scrollInventario, BorderLayout.EAST);
        add(painelControles, BorderLayout.SOUTH);

        controlador = new ControladorJogo(this);
        btnExplorar.addActionListener(e -> controlador.explorar());
        btnDormir.addActionListener(e -> controlador.dormir());
        btnMudarLocal.addActionListener(e -> mostrarSelecaoLocal());
        btnProximoDia.addActionListener(e -> controlador.proximoDia());
        btnUsarItem.addActionListener(e -> mostrarSelecaoItem());

        atualizarInterface();
    }

    private void aplicarTemaApocaliptico() {
        getContentPane().setBackground(Color.BLACK);
    }

    private void estiloBotaoGrande(JButton botao) {
        botao.setFont(new Font("Arial", Font.BOLD, 16)); // Fonte maior
        botao.setBackground(new Color(30, 30, 30)); // Cinza escuro
        botao.setForeground(Color.RED);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        botao.setPreferredSize(new Dimension(150, 50)); // Botões maiores
        botao.setMinimumSize(new Dimension(150, 50));
        botao.setMaximumSize(new Dimension(150, 50));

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

    public void setModelo(ModeloJogo modelo) {
        this.modelo = modelo;
        this.controlador = new ControladorJogo(this);
        atualizarInterface();
    }

    public ModeloJogo getModelo() { return modelo; }

    public void atualizarInterface() {
        if (modelo == null) return;

        lblDia.setText("Dia: " + modelo.getDiaAtual() + "/10");
        lblPeriodo.setText("Período: " + modelo.getPeriodoAtual().getRotulo());
        lblSaude.setText("Saúde: " + modelo.getJogador().getSaude() + "/" + modelo.getJogador().getSaudeMaxima());
        lblLocal.setText("Local: " + (modelo.getLocalAtual() != null ? modelo.getLocalAtual().getNome() : "-"));
        lblMensagem.setText(modelo.getMensagem());


        // Status detalhado com fonte maior
        areaStatus.setText("Dia " + modelo.getDiaAtual() + " (" + modelo.getPeriodoAtual().getRotulo() + ")\n");
        areaStatus.append(modelo.getMensagem() + "\n\n");
        areaStatus.append("ATRIBUTOS:\n");
        areaStatus.append("- Força: " + modelo.getJogador().getForca() + "\n");
        areaStatus.append("- Destreza: " + modelo.getJogador().getDestreza() + "\n");
        areaStatus.append("- Inteligência: " + modelo.getJogador().getInteligencia() + "\n");
        areaStatus.append("- Constituição: " + modelo.getJogador().getConstituicao() + "\n");
        areaStatus.append("INVENTÁRIO: " + modelo.getJogador().getInventario().getTamanhoAtual() +
                "/" + modelo.getJogador().getInventario().getCapacidade() + " itens\n");

        atualizarInventario();
        atualizarBotoes();
    }

    private void atualizarInventario() {
        painelInventario.removeAll();
        if (modelo != null && modelo.getJogador() != null) {
            for (Item item : modelo.getJogador().getInventario().getItens()) {
                JLabel lblItem = new JLabel("• " + item.getNome() + " (" + item.getTipo() + ")");
                lblItem.setFont(new Font("Arial", Font.BOLD, 14)); // Fonte maior
                lblItem.setForeground(Color.WHITE);
                lblItem.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                painelInventario.add(lblItem);
            }
        }
        painelInventario.revalidate();
        painelInventario.repaint();
    }

    private void atualizarBotoes() {
        btnDormir.setEnabled(modelo.podeDormir());
        btnProximoDia.setEnabled(modelo.podeProximoDia());
        btnExplorar.setEnabled(!modelo.isEmCombate());
        btnMudarLocal.setEnabled(!modelo.isEmCombate());
        btnUsarItem.setEnabled(!modelo.isEmCombate() && !modelo.getJogador().getInventario().getItens().isEmpty());
    }

    public void mostrarSelecaoLocal() {
        if (modelo == null) return;

        JDialog dialog = new JDialog(this, "Escolher Local (3 por dia)", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 350); // Tamanho aumentado
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.BLACK);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        List<Local> locais = modelo.getLocaisDoDia();
        for (int i = 0; i < locais.size(); i++) {
            Local l = locais.get(i);
            listModel.addElement((i + 1) + ". " + l.getNome() + " (Perigo: " + l.getNivelPerigo() + "/10)");
        }

        JList<String> lista = new JList<>(listModel);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(new Font("Arial", Font.BOLD, 14)); // Fonte maior
        lista.setBackground(new Color(20, 20, 20));
        lista.setForeground(Color.WHITE);
        lista.setSelectionBackground(new Color(80, 0, 0));
        lista.setSelectionForeground(Color.WHITE);

        JButton btnConfirmar = new JButton("CONFIRMAR");
        btnConfirmar.setFont(new Font("Arial", Font.BOLD, 14));
        btnConfirmar.setBackground(new Color(30, 30, 30));
        btnConfirmar.setForeground(Color.RED);
        btnConfirmar.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
        btnConfirmar.setPreferredSize(new Dimension(120, 40));
        btnConfirmar.addActionListener(e -> {
            int indice = lista.getSelectedIndex();
            if (indice != -1) {
                controlador.mudarLocal(indice);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Selecione um local primeiro!");
            }
        });

        dialog.add(new JScrollPane(lista), BorderLayout.CENTER);

        JPanel painelBotao = new JPanel(new FlowLayout(FlowLayout.CENTER));
        painelBotao.setBackground(Color.BLACK);
        painelBotao.add(btnConfirmar);
        dialog.add(painelBotao, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    public void mostrarSelecaoItem() {
        if (modelo == null || modelo.getJogador().getInventario().getItens().isEmpty()) return;

        JDialog dialog = new JDialog(this, "Usar Item", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(500, 350); // Tamanho aumentado
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(Color.BLACK);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        for (Item item : modelo.getJogador().getInventario().getItens()) {
            listModel.addElement(item.getNome() + " (" + item.getTipo() + ") - " + item.getDescricao());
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
                controlador.usarItem(itemSelecionado);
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
}