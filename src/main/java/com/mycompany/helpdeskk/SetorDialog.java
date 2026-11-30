package com.mycompany.helpdeskk;

import Dao.SetorDao;
import Model.Setor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;

/** Cadastro de setores em janela separada (não modal). Avisa a tela de usuários quando algo muda. */
public class SetorDialog extends JDialog {

    public interface Ouvinte {
        /** idSetor = setor recém-criado/alterado (0 se foi excluído). */
        void setoresAlterados(int idSetor);
    }

    private final DefaultListModel<Setor> lista = new DefaultListModel<>();
    private final JList<Setor> jlista = new JList<>(lista);
    private final JTextField txtNome = new JTextField(20);
    private final Ouvinte ouvinte;

    public SetorDialog(JFrame dono, Ouvinte ouvinte) {
        super(dono, "Setores", false);   // não modal
        this.ouvinte = ouvinte;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        jlista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jlista.addListSelectionListener(e -> {
            Setor s = jlista.getSelectedValue();
            if (s != null) {
                txtNome.setText(s.getNome());
            }
        });

        JButton btnSalvar = BaseTela.botao("Salvar");
        JButton btnNovo = new JButton("Novo");
        JButton btnExcluir = new JButton("Excluir");
        btnSalvar.addActionListener(e -> salvar());
        btnNovo.addActionListener(e -> {
            jlista.clearSelection();
            txtNome.setText("");
            txtNome.requestFocus();
        });
        btnExcluir.addActionListener(e -> excluir());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(BaseTela.rotulo("Nome do setor"));
        form.add(txtNome);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btnExcluir);
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        JPanel sul = new JPanel(new BorderLayout());
        sul.add(form, BorderLayout.NORTH);
        sul.add(botoes, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        JScrollPane sp = new JScrollPane(jlista);
        sp.setPreferredSize(new java.awt.Dimension(380, 220));
        raiz.add(sp, BorderLayout.CENTER);
        raiz.add(sul, BorderLayout.SOUTH);
        getContentPane().add(raiz);
        pack();
        setLocationRelativeTo(dono);
        carregar(0);
    }

    private void carregar(int selecionarId) {
        new SwingWorker<ArrayList<Setor>, Void>() {
            @Override
            protected ArrayList<Setor> doInBackground() {
                return new SetorDao().listar();
            }

            @Override
            protected void done() {
                try {
                    lista.clear();
                    for (Setor s : get()) {
                        lista.addElement(s);
                        if (s.getIdSetor() == selecionarId) {
                            jlista.setSelectedValue(s, true);
                        }
                    }
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(SetorDialog.this, "Erro ao carregar: " + c.getMessage());
                }
            }
        }.execute();
    }

    private void salvar() {
        String nome = txtNome.getText().trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Informe o nome do setor.");
            return;
        }
        Setor sel = jlista.getSelectedValue();
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                SetorDao dao = new SetorDao();
                if (sel == null) {
                    return dao.inserir(new Setor(nome));
                }
                Setor s = new Setor(nome);
                s.setIdSetor(sel.getIdSetor());
                dao.alterar(s);
                return sel.getIdSetor();
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    carregar(id);
                    ouvinte.setoresAlterados(id);
                } catch (Exception ex) {
                    Throwable c = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(SetorDialog.this, "Erro ao salvar: " + c.getMessage());
                }
            }
        }.execute();
    }

    private void excluir() {
        Setor sel = jlista.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecione um setor.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Excluir o setor \"" + sel.getNome() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                new SetorDao().excluir(sel.getIdSetor());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    txtNome.setText("");
                    carregar(0);
                    ouvinte.setoresAlterados(0);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(SetorDialog.this,
                            "Não foi possível excluir: o setor está em uso por usuários ou chamados.");
                }
            }
        }.execute();
    }
}
