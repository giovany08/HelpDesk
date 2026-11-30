package com.mycompany.helpdeskk;

import Dao.ChamadoDao;
import Dao.SetorDao;
import Model.Chamado;
import Model.Setor;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;

/** Formulário para abrir um chamado. Não bloqueia as outras telas; ao salvar, fecha e atualiza a lista. */
public class NovoChamado extends JDialog {

    private final JTextArea txtDescricao = new JTextArea(6, 36);
    private final JComboBox<Chamados.Opcao> cmbPrioridade = new JComboBox<>(new Chamados.Opcao[]{
        new Chamados.Opcao(Chamado.BAIXA, "Baixa"),
        new Chamados.Opcao(Chamado.MEDIA, "Média"),
        new Chamados.Opcao(Chamado.ALTA, "Alta")});
    private final JComboBox<Setor> cmbSetor = new JComboBox<>();
    private final JButton btnSalvar = BaseTela.botao("Salvar");
    private final Runnable aoSalvar;

    public NovoChamado(JFrame dono, Runnable aoSalvar) {
        super(dono, "Novo chamado", false);   // false = não modal
        this.aoSalvar = aoSalvar;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        cmbPrioridade.setSelectedIndex(1);   // Média (mesmo padrão do banco)
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0;

        g.gridy = 0; form.add(BaseTela.rotulo("Descrição do problema"), g);
        g.gridy = 1; form.add(new JScrollPane(txtDescricao), g);
        g.gridy = 2; form.add(BaseTela.rotulo("Setor que precisa de atendimento"), g);
        g.gridy = 3; form.add(cmbSetor, g);
        g.gridy = 4; form.add(BaseTela.rotulo("Prioridade"), g);
        g.gridy = 5; form.add(cmbPrioridade, g);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvar());
        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(btnCancelar);
        rodape.add(btnSalvar);

        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(rodape, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(dono);

        carregarSetores();
    }

    private void carregarSetores() {
        btnSalvar.setEnabled(false);
        new SwingWorker<ArrayList<Setor>, Void>() {
            @Override
            protected ArrayList<Setor> doInBackground() {
                return new SetorDao().listar();
            }

            @Override
            protected void done() {
                try {
                    ArrayList<Setor> setores = get();
                    int meuSetor = Sessao.getUsuario() == null ? 0 : Sessao.getUsuario().getIdSetor();
                    for (Setor s : setores) {
                        cmbSetor.addItem(s);
                        if (s.getIdSetor() == meuSetor) {
                            cmbSetor.setSelectedItem(s);   // sugere o setor do próprio usuário
                        }
                    }
                    if (setores.isEmpty()) {
                        JOptionPane.showMessageDialog(NovoChamado.this,
                                "Não há setores cadastrados. Cadastre um setor em Gerenciar Usuários.");
                    } else {
                        btnSalvar.setEnabled(true);
                    }
                } catch (Exception ex) {
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(NovoChamado.this,
                            "Erro ao carregar os setores: " + causa.getMessage());
                }
            }
        }.execute();
    }

    private void salvar() {
        String descricao = txtDescricao.getText().trim();
        Setor setor = (Setor) cmbSetor.getSelectedItem();
        if (descricao.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Descreva o problema.");
            return;
        }
        if (setor == null) {
            JOptionPane.showMessageDialog(this, "Escolha o setor.");
            return;
        }
        Chamado c = new Chamado();
        c.setIdFuncionario(Sessao.getId());
        c.setIdSetor(setor.getIdSetor());
        c.setDescricao(descricao);
        c.setPrioridade(((Chamados.Opcao) cmbPrioridade.getSelectedItem()).valor);
        c.setStatus(Chamado.ABERTO);

        btnSalvar.setEnabled(false);
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return new ChamadoDao().inserir(c);
            }

            @Override
            protected void done() {
                try {
                    int id = get();
                    JOptionPane.showMessageDialog(NovoChamado.this, "Chamado nº " + id + " aberto!");
                    dispose();
                    aoSalvar.run();
                } catch (Exception ex) {
                    btnSalvar.setEnabled(true);
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(NovoChamado.this,
                            "Erro ao abrir o chamado: " + causa.getMessage());
                }
            }
        }.execute();
    }
}
