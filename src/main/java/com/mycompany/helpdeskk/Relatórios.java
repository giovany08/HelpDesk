package com.mycompany.helpdeskk;

import Dao.RelatorioDao;
import Model.Relatorio;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFormattedTextField;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Relatórios emitidos, com busca por período (data inicial e final) e emissão de novo relatório. */
public class Relatórios extends BaseTela {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private final JFormattedTextField txtInicio = GerenciarSetoresEmpresa.mascara("##/##/####");
    private final JFormattedTextField txtFim = GerenciarSetoresEmpresa.mascara("##/##/####");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Nº", "Data", "Conteúdo", "Emitido por"}, 0) {
        @Override
        public boolean isCellEditable(int l, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final ArrayList<String> conteudos = new ArrayList<>();

    public Relatórios() {
        super("Relatórios", 3);

        JButton btnBuscar = botao("Buscar");
        JButton btnLimpar = new JButton("Limpar filtro");
        JButton btnEmitir = botao("Emitir Relatório");
        btnBuscar.addActionListener(e -> buscar());
        btnLimpar.addActionListener(e -> {
            txtInicio.setValue(null);
            txtFim.setValue(null);
            buscar();
        });
        btnEmitir.addActionListener(e -> emitir());

        txtInicio.setColumns(8);
        txtFim.setColumns(8);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtros.setBackground(FUNDO);
        filtros.add(rotulo("Período inicial"));
        filtros.add(txtInicio);
        filtros.add(rotulo("Período final"));
        filtros.add(txtFim);
        filtros.add(btnBuscar);
        filtros.add(btnLimpar);
        filtros.add(btnEmitir);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(FUNDO);
        topo.add(titulo("Relatórios"), BorderLayout.NORTH);
        topo.add(filtros, BorderLayout.CENTER);

        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(450);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int l = tabela.getSelectedRow();
                if (e.getClickCount() == 2 && l >= 0) {
                    JTextArea ta = new JTextArea(conteudos.get(tabela.convertRowIndexToModel(l)), 12, 50);
                    ta.setEditable(false);
                    JOptionPane.showMessageDialog(Relatórios.this, new JScrollPane(ta),
                            "Relatório nº " + modelo.getValueAt(tabela.convertRowIndexToModel(l), 0),
                            JOptionPane.PLAIN_MESSAGE);
                }
            }
        });
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);

        buscar();
    }

    /** Lê um campo de data; vazio = null; inválido = lança IllegalArgumentException. */
    private LocalDate ler(JFormattedTextField campo, String nome) {
        String t = campo.getText().trim();
        if (t.replaceAll("[\\D_]", "").isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(t, FMT);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Data " + nome + " inválida (use dd/mm/aaaa).");
        }
    }

    private LocalDate[] periodo() {
        try {
            LocalDate ini = ler(txtInicio, "inicial");
            LocalDate fim = ler(txtFim, "final");
            if (ini != null && fim != null && ini.isAfter(fim)) {
                JOptionPane.showMessageDialog(this, "A data inicial não pode ser maior que a final.");
                return null;
            }
            return new LocalDate[]{ini, fim};
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return null;
        }
    }

    private void buscar() {
        LocalDate[] p = periodo();
        if (p == null) {
            return;
        }
        new SwingWorker<ArrayList<Object[]>, Void>() {
            @Override
            protected ArrayList<Object[]> doInBackground() {
                return new RelatorioDao().buscarPorPeriodo(p[0], p[1]);
            }

            @Override
            protected void done() {
                try {
                    ArrayList<Object[]> linhas = get();
                    modelo.setRowCount(0);
                    conteudos.clear();
                    for (Object[] l : linhas) {
                        String texto = String.valueOf(l[2]);
                        conteudos.add(texto);
                        modelo.addRow(new Object[]{l[0], l[1], texto.replace('\n', ' '), l[3]});
                    }
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(Relatórios.this, "Erro ao buscar: " + c.getMessage());
                }
            }
        }.execute();
    }

    private void emitir() {
        LocalDate[] p = periodo();
        if (p == null) {
            return;
        }
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                RelatorioDao dao = new RelatorioDao();
                String resumo = dao.gerarResumo(p[0], p[1]);
                return dao.inserir(new Relatorio(Sessao.getId(), resumo));
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    JOptionPane.showMessageDialog(Relatórios.this, "Relatório nº " + id + " emitido!");
                    txtInicio.setValue(null);
                    txtFim.setValue(null);
                    buscar();
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(Relatórios.this, "Erro ao emitir: " + c.getMessage());
                }
            }
        }.execute();
    }
}
