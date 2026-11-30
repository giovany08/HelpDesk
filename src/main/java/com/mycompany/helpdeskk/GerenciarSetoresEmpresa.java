package com.mycompany.helpdeskk;

import Dao.EmpresaDao;
import Model.Empresa;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParseException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;

/** Cadastro de empresas (a tela de setores agora fica em Gerenciar Usuários). */
public class GerenciarSetoresEmpresa extends BaseTela {

    private static final String[] UFS = {"", "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS",
        "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"};

    private final JTextField txtRazao = new JTextField(24);
    private final JFormattedTextField txtCnpj = mascara("##.###.###/####-##");
    private final JFormattedTextField txtCep = mascara("#####-###");
    private final JTextField txtLogradouro = new JTextField(24);
    private final JTextField txtNumero = new JTextField(6);
    private final JTextField txtBairro = new JTextField(14);
    private final JTextField txtCidade = new JTextField(14);
    private final JComboBox<String> cmbUf = new JComboBox<>(UFS);
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"ID", "Razão social", "CNPJ", "CEP", "Cidade", "UF"}, 0) {
        @Override
        public boolean isCellEditable(int l, int c) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);
    private final JButton btnExcluir = botao("Excluir");
    private final JButton btnSalvar = botao("Salvar");
    private ArrayList<Empresa> empresas = new ArrayList<>();
    private Empresa editando = null;

    static JFormattedTextField mascara(String padrao) {
        try {
            MaskFormatter mf = new MaskFormatter(padrao);
            mf.setPlaceholderCharacter('_');
            return new JFormattedTextField(mf);
        } catch (ParseException ex) {
            throw new RuntimeException(ex);
        }
    }

    public GerenciarSetoresEmpresa() {
        super("Gerenciar Empresas", 2);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(FUNDO);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        linha(form, g, 0, "Razão social", txtRazao, "CNPJ", txtCnpj);
        linha(form, g, 1, "CEP", txtCep, "Logradouro", txtLogradouro);
        linha(form, g, 2, "Número", txtNumero, "Bairro", txtBairro);
        linha(form, g, 3, "Cidade", txtCidade, "UF", cmbUf);

        JButton btnNovo = new JButton("Novo");
        btnNovo.addActionListener(e -> limpar());
        btnSalvar.addActionListener(e -> salvar());
        btnExcluir.addActionListener(e -> excluir());
        btnExcluir.setEnabled(false);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.setBackground(FUNDO);
        botoes.add(btnSalvar);
        botoes.add(btnNovo);
        botoes.add(btnExcluir);
        g.gridx = 0; g.gridy = 4; g.gridwidth = 4;
        form.add(botoes, g);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(FUNDO);
        topo.add(titulo("Empresas"), BorderLayout.NORTH);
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

        // ViaCEP: ao sair do campo CEP preenche o endereço (em outra thread)
        txtCep.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                buscarCep();
            }
        });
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

    private void buscarCep() {
        String cep = txtCep.getText().replaceAll("\\D", "");
        if (cep.length() != 8) {
            return;
        }
        new SwingWorker<ViaCepService.Endereco, Void>() {
            @Override
            protected ViaCepService.Endereco doInBackground() throws Exception {
                return ViaCepService.buscar(cep);
            }

            @Override
            protected void done() {
                try {
                    ViaCepService.Endereco e = get();
                    if (e == null) {
                        JOptionPane.showMessageDialog(GerenciarSetoresEmpresa.this, "CEP não encontrado.");
                        return;
                    }
                    txtLogradouro.setText(e.logradouro);
                    txtBairro.setText(e.bairro);
                    txtCidade.setText(e.localidade);
                    cmbUf.setSelectedItem(e.uf);
                } catch (Exception ex) {
                    // sem internet: o usuário pode digitar o endereço manualmente
                }
            }
        }.execute();
    }

    private void carregar() {
        new SwingWorker<ArrayList<Empresa>, Void>() {
            @Override
            protected ArrayList<Empresa> doInBackground() {
                return new EmpresaDao().listar();
            }

            @Override
            protected void done() {
                try {
                    empresas = get();
                    modelo.setRowCount(0);
                    for (Empresa e : empresas) {
                        modelo.addRow(new Object[]{e.getIdEmpresa(), e.getRazaoSocial(), e.getCnpj(),
                            e.getCep(), e.getCidade(), e.getUf()});
                    }
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(GerenciarSetoresEmpresa.this, "Erro ao carregar: " + c.getMessage());
                }
            }
        }.execute();
    }

    private void selecionar() {
        int l = tabela.getSelectedRow();
        if (l < 0 || l >= empresas.size()) {
            return;
        }
        Empresa e = empresas.get(tabela.convertRowIndexToModel(l));
        editando = e;
        txtRazao.setText(e.getRazaoSocial());
        txtCnpj.setText(e.getCnpj());
        txtCep.setText(e.getCep());
        txtLogradouro.setText(e.getLogradouro());
        txtNumero.setText(e.getNumero());
        txtBairro.setText(e.getBairro());
        txtCidade.setText(e.getCidade());
        cmbUf.setSelectedItem(e.getUf() == null ? "" : e.getUf());
        btnExcluir.setEnabled(true);
    }

    private void limpar() {
        editando = null;
        tabela.clearSelection();
        txtRazao.setText("");
        txtCnpj.setValue(null);
        txtCep.setValue(null);
        txtLogradouro.setText("");
        txtNumero.setText("");
        txtBairro.setText("");
        txtCidade.setText("");
        cmbUf.setSelectedIndex(0);
        btnExcluir.setEnabled(false);
        txtRazao.requestFocus();
    }

    private void salvar() {
        String razao = txtRazao.getText().trim();
        String cnpj = txtCnpj.getText().trim();
        String cep = txtCep.getText().trim();
        if (razao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe a razão social.");
            return;
        }
        if (cnpj.replaceAll("\\D", "").length() != 14) {
            JOptionPane.showMessageDialog(this, "CNPJ inválido (14 dígitos).");
            return;
        }
        if (cep.replaceAll("\\D", "").length() != 8) {
            JOptionPane.showMessageDialog(this, "CEP inválido (8 dígitos).");
            return;
        }
        if (txtLogradouro.getText().trim().isEmpty() || txtNumero.getText().trim().isEmpty()
                || txtBairro.getText().trim().isEmpty() || txtCidade.getText().trim().isEmpty()
                || cmbUf.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Preencha logradouro, número, bairro, cidade e UF.");
            return;
        }
        Empresa e = new Empresa();
        if (editando != null) {
            e.setIdEmpresa(editando.getIdEmpresa());
        }
        e.setRazaoSocial(razao);
        e.setCnpj(cnpj);
        e.setCep(cep);
        e.setLogradouro(txtLogradouro.getText().trim());
        e.setNumero(txtNumero.getText().trim());
        e.setBairro(txtBairro.getText().trim());
        e.setCidade(txtCidade.getText().trim());
        e.setUf((String) cmbUf.getSelectedItem());
        final boolean novo = (editando == null);

        btnSalvar.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                if (novo) {
                    new EmpresaDao().inserir(e);
                } else {
                    new EmpresaDao().alterar(e);
                }
                return null;
            }

            @Override
            protected void done() {
                btnSalvar.setEnabled(true);
                try {
                    get();
                    JOptionPane.showMessageDialog(GerenciarSetoresEmpresa.this, "Empresa salva!");
                    limpar();
                    carregar();
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(GerenciarSetoresEmpresa.this,
                            "Erro ao salvar (CNPJ já cadastrado?): " + c.getMessage());
                }
            }
        }.execute();
    }

    private void excluir() {
        if (editando == null) {
            return;
        }
        int id = editando.getIdEmpresa();
        if (JOptionPane.showConfirmDialog(this, "Excluir a empresa \"" + editando.getRazaoSocial() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                new EmpresaDao().excluir(id);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    limpar();
                    carregar();
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(GerenciarSetoresEmpresa.this, "Erro ao excluir: " + c.getMessage());
                }
            }
        }.execute();
    }
}
