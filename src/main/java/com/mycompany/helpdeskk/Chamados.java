package com.mycompany.helpdeskk;

import Dao.ChamadoDao;
import Dao.SetorDao;
import Dao.UsuarioDao;
import Model.Chamado;
import Model.Setor;
import Model.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Lista de chamados com filtros. Duplo clique abre o detalhe do chamado. */
public class Chamados extends BaseTela {

    /** Item de combo: guarda o valor do banco e o texto mostrado. */
    static class Opcao {
        final String valor;
        final String rotulo;

        Opcao(String valor, String rotulo) {
            this.valor = valor;
            this.rotulo = rotulo;
        }

        @Override
        public String toString() {
            return rotulo;
        }
    }

    private static class Dados {
        ArrayList<Chamado> chamados;
        ArrayList<Setor> setores;
        HashMap<Integer, String> nomesUsuarios = new HashMap<>();
    }

    private final JTextField txtBuscar = new JTextField(14);
    private final JComboBox<Opcao> cmbPrioridade = new JComboBox<>(new Opcao[]{
        new Opcao("", "Todas"), new Opcao(Chamado.ALTA, "Alta"),
        new Opcao(Chamado.MEDIA, "Média"), new Opcao(Chamado.BAIXA, "Baixa")});
    private final JComboBox<Opcao> cmbStatus = new JComboBox<>(new Opcao[]{
        new Opcao("", "Todos"), new Opcao(Chamado.ABERTO, "Aberto"),
        new Opcao(Chamado.EM_ATENDIMENTO, "Em atendimento"), new Opcao(Chamado.ENCERRADO, "Encerrado"),
        new Opcao(Chamado.CANCELADO, "Cancelado"), new Opcao(Chamado.ARQUIVADO, "Arquivado")});
    private final JComboBox<Object> cmbSetor = new JComboBox<>();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"N", "Descrição", "Setor", "Prioridade", "Status", "Técnico", "Abertura"}, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    private ArrayList<Chamado> todos = new ArrayList<>();
    private HashMap<Integer, String> nomesSetores = new HashMap<>();
    private HashMap<Integer, String> nomesUsuarios = new HashMap<>();
    private boolean carregando = false;

    public Chamados() {
        super("Chamados", 1);

        JButton btnNovo = botao("+ Novo Chamado");
        btnNovo.addActionListener(e -> abrirNovoChamado());

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtros.setBackground(FUNDO);
        filtros.add(rotulo("Buscar"));
        filtros.add(txtBuscar);
        filtros.add(rotulo("Prioridade"));
        filtros.add(cmbPrioridade);
        filtros.add(rotulo("Status"));
        filtros.add(cmbStatus);
        filtros.add(rotulo("Setor"));
        filtros.add(cmbSetor);
        filtros.add(btnNovo);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(FUNDO);
        topo.add(titulo("Chamados"), BorderLayout.NORTH);
        topo.add(filtros, BorderLayout.CENTER);

        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(380);
        tabela.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirDetalhe();
                }
            }
        });

        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);

        cmbSetor.addItem("Todos");

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        cmbPrioridade.addActionListener(e -> filtrar());
        cmbStatus.addActionListener(e -> filtrar());
        cmbSetor.addActionListener(e -> filtrar());

        carregar();
    }

    /** Busca os dados no banco em outra thread e depois monta a tabela. */
    public void carregar() {
        carregando = true;
        new SwingWorker<Dados, Void>() {
            @Override
            protected Dados doInBackground() {
                Dados d = new Dados();
                if (Sessao.isFuncionario()) {
                    d.chamados = new ChamadoDao().listarPorFuncionario(Sessao.getId());
                } else {
                    d.chamados = new ChamadoDao().listar();
                }
                d.setores = new SetorDao().listar();
                for (Usuario u : new UsuarioDao().listar()) {
                    d.nomesUsuarios.put(u.getIdUsuario(), u.getNome());
                }
                return d;
            }

            @Override
            protected void done() {
                try {
                    Dados d = get();
                    todos = d.chamados;
                    nomesUsuarios = d.nomesUsuarios;
                    nomesSetores = new HashMap<>();
                    Object selecionado = cmbSetor.getSelectedItem();
                    cmbSetor.removeAllItems();
                    cmbSetor.addItem("Todos");
                    for (Setor s : d.setores) {
                        nomesSetores.put(s.getIdSetor(), s.getNome());
                        cmbSetor.addItem(s);
                    }
                    if (selecionado instanceof Setor) {
                        for (Setor s : d.setores) {
                            if (s.getIdSetor() == ((Setor) selecionado).getIdSetor()) {
                                cmbSetor.setSelectedItem(s);
                            }
                        }
                    }
                } catch (Exception ex) {
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(Chamados.this,
                            "Erro ao carregar os chamados: " + causa.getMessage());
                } finally {
                    carregando = false;
                    filtrar();
                }
            }
        }.execute();
    }

    /** Aplica os filtros na lista já carregada (não consulta o banco). */
    private void filtrar() {
        if (carregando) {
            return;
        }
        String busca = txtBuscar.getText().trim().toLowerCase();
        String prioridade = ((Opcao) cmbPrioridade.getSelectedItem()).valor;
        String status = ((Opcao) cmbStatus.getSelectedItem()).valor;
        Object setorSel = cmbSetor.getSelectedItem();
        int idSetor = (setorSel instanceof Setor) ? ((Setor) setorSel).getIdSetor() : 0;

        modelo.setRowCount(0);
        for (Chamado c : todos) {
            if (!prioridade.isEmpty() && !prioridade.equals(c.getPrioridade())) continue;
            if (!status.isEmpty() && !status.equals(c.getStatus())) continue;
            if (idSetor > 0 && c.getIdSetor() != idSetor) continue;
            if (!busca.isEmpty()
                    && !c.getDescricao().toLowerCase().contains(busca)
                    && !String.valueOf(c.getIdChamado()).equals(busca)) continue;
            modelo.addRow(new Object[]{
                c.getIdChamado(),
                c.getDescricao().replace('\n', ' '),
                nomesSetores.getOrDefault(c.getIdSetor(), ""),
                c.getPrioridade(),
                c.getStatus(),
                c.getIdTecnico() > 0 ? nomesUsuarios.getOrDefault(c.getIdTecnico(), "") : "(sem técnico)",
                c.getDataAbertura()
            });
        }
    }

    private void abrirNovoChamado() {
        if (Sessao.getUsuario() == null) {
            JOptionPane.showMessageDialog(this, "Entre pela tela de login para abrir chamados.");
            return;
        }
        // janela separada (não modal): as outras telas continuam abertas
        new NovoChamado(this, this::carregar).setVisible(true);
    }

    private void abrirDetalhe() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            return;
        }
        int id = (int) modelo.getValueAt(tabela.convertRowIndexToModel(linha), 0);
        new DetalheChamado(this, id, this::carregar).setVisible(true);
    }
}
