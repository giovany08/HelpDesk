package com.mycompany.helpdeskk;

import Dao.LogDao;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Tela de logs de auditoria (somente administrador). */
public class Logs extends JFrame {

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"ID", "Tabela", "Operação", "Usuário do BD", "Dados antigos", "Dados novos", "Data/Hora"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JProgressBar barra = new JProgressBar();
    private final JButton btnAtualizar = new JButton("Atualizar");
    private final JButton btnVoltar = new JButton("Voltar ao Dashboard");

    public Logs() {
        super("HelpDesk - Logs de Auditoria");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        barra.setIndeterminate(true);
        barra.setStringPainted(true);
        barra.setString("Carregando logs...");
        barra.setVisible(false);

        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] larguras = {50, 100, 90, 160, 380, 380, 140};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(btnVoltar);
        topo.add(btnAtualizar);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(barra, BorderLayout.SOUTH);

        btnAtualizar.addActionListener(e -> carregar());
        btnVoltar.addActionListener(e -> {
            Dashboard d = new Dashboard();
            d.setBounds(getBounds());
            d.setExtendedState(getExtendedState());
            d.setVisible(true);
            dispose();
        });

        carregar();
    }

    /** Busca os logs em outra thread para nao travar a tela. */
    private void carregar() {
        btnAtualizar.setEnabled(false);
        barra.setVisible(true);

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                return new LogDao().listar();
            }

            @Override
            protected void done() {
                try {
                    modelo.setRowCount(0);
                    for (Object[] linha : get()) {
                        modelo.addRow(linha);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(Logs.this, "Erro ao carregar os logs: " + e.getMessage());
                } finally {
                    barra.setVisible(false);
                    btnAtualizar.setEnabled(true);
                }
            }
        }.execute();
    }
}
