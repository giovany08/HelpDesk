package com.mycompany.helpdeskk;

import Dao.SetorDao;
import Dao.UsuarioDao;
import Model.Setor;
import Model.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

/** Cadastro de usuários. O setor é opcional e pode ser criado na hora pelo botão "+ Novo Setor". */
public class GerenciarUsuários extends BaseTela {

    private static final String SEM_SETOR = "(Sem setor)";

    private final JTextField txtNome = new JTextField(20);
    private final JTextField txtLogin = new JTextField(14);
    private final JPasswordField txtSenha = new JPasswordField(14);
    private final JTextField txtCargo = new JTextField(14);
    private final JComboBox<String> cmbSexo = new JComboBox<>(new String[]{"Feminino", "Masculino"});
    private final JComboBox<String> cmbPerfil = new JComboBox<>(
            new String[]{Usuario.FUNCIONARIO, Usuario.TECNICO, Usuario.ADMINISTRADOR});
    private final JComboBox<Object> cmbSetor = new JComboBox<>();
    private final JButton btnSalvar = botao("Salvar");
    private final JButton btnExcluir = botao("Excluir");
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Login", "Cargo", "Perfil", "Setor"}, 0) {
        @Override
        public boolean isCellEditable(int l, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private Usuario editando = null;
    private boolean carregandoLista = false;

    public GerenciarUsuários() {
        super("Gerenciar Usuários", 4);

        JButton btnNovoSetor = new JButton("+ Novo Setor");
        btnNovoSetor.addActionListener(e ->
                new SetorDialog(this, id -> recarregarSetores(id)).setVisible(true));   // não fecha esta tela
        JButton btnNovo = new JButton("Novo");
        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        btnExcluir.setEnabled(false);

        JPanel setorBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        setorBox.setBackground(FUNDO);
        setorBox.add(cmbSetor);
        setorBox.add(btnNovoSetor);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(FUNDO);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        linha(form, g, 0, "Nome", txtNome, "Login", txtLogin);
        linha(form, g, 1, "Senha", txtSenha, "Cargo", txtCargo);
        linha(form, g, 2, "Sexo", cmbSexo, "Perfil", cmbPerfil);
        g.gridy = 3; g.gridwidth = 1;
        g.gridx = 0; form.add(rotulo("Setor"), g);
        g.gridx = 1; g.gridwidth = 3; form.add(setorBox, g);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.setBackground(FUNDO);
        botoes.add(btnSalvar);
        botoes.add(btnNovo);
        botoes.add(btnExcluir);
        g.gridy = 4; g.gridx = 0; g.gridwidth = 4;
        form.add(botoes, g);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(FUNDO);
        topo.add(titulo("Usuários"), BorderLayout.NORTH);
        topo.add(form, BorderLayout.CENTER);

        tabela.setRowHeight(24);
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selecionar();
            }
        });
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(new JScrollPane(tabela), BorderLayout.CENTER);

        cmbSetor.addItem(SEM_SETOR);
        carregar();
    }

    private void linha(JPanel p, GridBagConstraints g, int y, String r1, java.awt.Component c1,
                       String r2, java.awt.Component c2) {
        g.gridy = y; g.gridwidth = 1;
        g.gridx = 0; p.add(rotulo(r1), g);
        g.gridx = 1; p.add(c1, g);
        g.gridx = 2; p.add(rotulo(r2), g);
        g.gridx = 3; p.add(c2, g);
    }

    /** Chamado pela janela de setores: recarrega o combo e já seleciona o setor criado. */
    private void recarregarSetores(int idSelecionar) {
        new SwingWorker<ArrayList<Setor>, Void>() {
            @Override
            protected ArrayList<Setor> doInBackground() {
                return new SetorDao().listar();
            }

            @Override
            protected void done() {
                try {
                    int atual = idSelecionar > 0 ? idSelecionar : setorSelecionado();
                    preencherSetores(get(), atual);
                    carregar();   // atualiza a coluna Setor da tabela
                } catch (Exception ex) {
                    // ignora
                }
            }
        }.execute();
    }

    private int setorSelecionado() {
        Object o = cmbSetor.getSelectedItem();
        return (o instanceof Setor) ? ((Setor) o).getIdSetor() : 0;
    }

    private void preencherSetores(ArrayList<Setor> setores, int idSelecionar) {
        cmbSetor.removeAllItems();
        cmbSetor.addItem(SEM_SETOR);
        for (Setor s : setores) {
            cmbSetor.addItem(s);
            if (s.getIdSetor() == idSelecionar) {
                cmbSetor.setSelectedItem(s);
            }
        }
    }

    private void carregar() {
        carregandoLista = true;
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                return new Object[]{new UsuarioDao().listar(), new SetorDao().listar()};
            }

            @SuppressWarnings("unchecked")
            @Override
            protected void done() {
                try {
                    Object[] r = get();
                    usuarios = (ArrayList<Usuario>) r[0];
                    ArrayList<Setor> setores = (ArrayList<Setor>) r[1];
                    HashMap<Integer, String> nomes = new HashMap<>();
                    for (Setor s : setores) {
                        nomes.put(s.getIdSetor(), s.getNome());
                    }
                    int atual = setorSelecionado();
                    preencherSetores(setores, atual);
                    modelo.setRowCount(0);
                    for (Usuario u : usuarios) {
                        modelo.addRow(new Object[]{u.getIdUsuario(), u.getNome(), u.getLogin(), u.getCargo(),
                            u.getPerfil(), nomes.getOrDefault(u.getIdSetor(), "")});
                    }
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(GerenciarUsuários.this, "Erro ao carregar: " + c.getMessage());
                } finally {
                    carregandoLista = false;
                }
            }
        }.execute();
    }

    private void selecionar() {
        int l = tabela.getSelectedRow();
        if (carregandoLista || l < 0 || l >= usuarios.size()) {
            return;
        }
        Usuario u = usuarios.get(tabela.convertRowIndexToModel(l));
        editando = u;
        txtNome.setText(u.getNome());
        txtLogin.setText(u.getLogin());
        txtSenha.setText("");
        txtCargo.setText(u.getCargo());
        cmbSexo.setSelectedItem(u.getSexo());
        cmbPerfil.setSelectedItem(u.getPerfil());
        cmbSetor.setSelectedIndex(0);
        for (int i = 1; i < cmbSetor.getItemCount(); i++) {
            if (((Setor) cmbSetor.getItemAt(i)).getIdSetor() == u.getIdSetor()) {
                cmbSetor.setSelectedIndex(i);
            }
        }
        btnExcluir.setEnabled(true);
    }

    private void limpar() {
        editando = null;
        tabela.clearSelection();
        txtNome.setText("");
        txtLogin.setText("");
        txtSenha.setText("");
        txtCargo.setText("");
        cmbSexo.setSelectedIndex(0);
        cmbPerfil.setSelectedIndex(0);
        cmbSetor.setSelectedIndex(0);
        btnExcluir.setEnabled(false);
        txtNome.requestFocus();
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        String login = txtLogin.getText().trim();
        String cargo = txtCargo.getText().trim();
        String senha = new String(txtSenha.getPassword());
        if (nome.isEmpty() || login.isEmpty() || cargo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha nome, login e cargo.");
            return;
        }
        if (editando == null && senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a senha do novo usuário.");
            return;
        }
        for (Usuario u : usuarios) {
            if (u.getLogin().equalsIgnoreCase(login)
                    && (editando == null || u.getIdUsuario() != editando.getIdUsuario())) {
                JOptionPane.showMessageDialog(this, "Já existe um usuário com esse login.");
                return;
            }
        }
        String perfil = (String) cmbPerfil.getSelectedItem();
        if (editando != null && Usuario.ADMINISTRADOR.equals(editando.getPerfil())
                && !Usuario.ADMINISTRADOR.equals(perfil) && ultimoAdmin()) {
            JOptionPane.showMessageDialog(this, "Não é possível remover o perfil do único administrador.");
            return;
        }
        Usuario u = new Usuario();
        if (editando != null) {
            u.setIdUsuario(editando.getIdUsuario());
            u.setSenhaHash(editando.getSenhaHash());
        }
        u.setIdSetor(setorSelecionado());
        u.setNome(nome);
        u.setLogin(login);
        u.setCargo(cargo);
        u.setSexo((String) cmbSexo.getSelectedItem());
        u.setPerfil(perfil);
        final boolean novo = (editando == null);
        final String hash = senha.isEmpty() ? null : SenhaUtil.hash(senha);
        if (novo) {
            u.setSenhaHash(hash);
        }

        btnSalvar.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                UsuarioDao dao = new UsuarioDao();
                if (novo) {
                    dao.inserir(u);
                } else {
                    dao.alterar(u);
                    if (hash != null) {
                        dao.alterarSenha(u.getIdUsuario(), hash);
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                btnSalvar.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(GerenciarUsuários.this, "Usuário salvo!");
                    limpar();
                    carregar();
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(GerenciarUsuários.this, "Erro ao salvar: " + c.getMessage());
                }
            }
        }.execute();
    }

    private boolean ultimoAdmin() {
        int n = 0;
        for (Usuario u : usuarios) {
            if (Usuario.ADMINISTRADOR.equals(u.getPerfil())) {
                n++;
            }
        }
        return n <= 1;
    }

    private void excluir() {
        if (editando == null) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.");
            return;
        }
        if (editando.getIdUsuario() == Sessao.getId()) {
            JOptionPane.showMessageDialog(this, "Você não pode excluir o próprio usuário.");
            return;
        }
        if (Usuario.ADMINISTRADOR.equals(editando.getPerfil()) && ultimoAdmin()) {
            JOptionPane.showMessageDialog(this, "Não é possível excluir o único administrador.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir o usuário \"" + editando.getNome() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        int id = editando.getIdUsuario();
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                new UsuarioDao().excluir(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpar();
                    carregar();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GerenciarUsuários.this,
                            "Não foi possível excluir: o usuário possui chamados, respostas ou relatórios vinculados.");
                }
            }
        }.execute();
    }
}
