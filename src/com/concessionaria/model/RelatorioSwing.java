package com.concessionaria.model;
//imports swing
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class RelatorioSwing {

    public static void abrir(Concessionaria concessionaria) {
        // Copia os dados na thread JavaFX antes de abrir a janela Swing.
        Object[][] linhas = new Object[concessionaria.getVendas().size()][5];
        double total = 0; int i = 0;

        for(Venda v : concessionaria.getVendas()) {
            linhas[i++] = new Object[]{v.getDataVenda().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    v.getVeiculo().getModelo(),
                    v.getCliente().getNome(),
                    v.getVendedor().getNome(),Componentes.moeda(v.getValorFinal())}; total += v.getValorFinal();
        }

        String resumo = "Vendas: "+linhas.length+" | Faturamento: "+Componentes.moeda(total);

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("POO AUTO — Relatório comercial");

            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel painel = new JPanel(new BorderLayout(15,15));

            painel.setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
            painel.setBackground(new Color(21,30,44));

            JLabel titulo = new JLabel(resumo); titulo.setForeground(Color.WHITE);
            titulo.setFont(new Font("Segoe UI",Font.BOLD,20));

            JTable tabela = new JTable(new DefaultTableModel(linhas,new String[]
                    {"Data","Veículo","Cliente","Vendedor","Valor"})
            { public boolean isCellEditable(int r,int c) { return false; } });

            tabela.setRowHeight(28);

            JButton fechar = new JButton("Fechar relatório");

            fechar.addActionListener(e -> janela.dispose());

            painel.add(titulo,BorderLayout.NORTH);
            painel.add(new JScrollPane(tabela),BorderLayout.CENTER);
            painel.add(fechar,BorderLayout.SOUTH);

            janela.setContentPane(painel);
            janela.setSize(850,450);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
