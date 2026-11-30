package com.mycompany.helpdeskk;

import Dao.ChamadoDao;
import Dao.RespostaDao;
import Dao.SetorDao;
import Dao.UsuarioDao;
import Model.Chamado;
import Model.Resposta;
import Model.Setor;
import Model.Usuario;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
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

/** Detalhe de um chamado: histórico de respostas e, para técnico/administrador, mudança de status e resposta. */
public class DetalheChamado extends JDialog {

    private static class Dados {
        Chamado chamado;
        ArrayList<Resposta> respostas;
        HashMap<Integer, Usuario> usuarios = new HashMap<>();
        String setor = "";
    }

    private final int idChamado;
    private final Runnable aoSalvar;
    private Chamado chamado;

    private final JLabel lblInfo = new JLabel("Carregando...");
    private final JTextArea txtDescricao = new JTextArea(4, 40);
    private final JTextArea txtHistorico = new JTextArea(8, 40);
    private final JTextArea txtResposta = new JTextArea(4, 40);
    private final JComboBox<Chamados.Opcao> cmbStatus = new JComboBox<>(new Chamados.Opcao[]{
        new Chamados.Opcao(Chamado.ABERTO, "Aberto"),
        new Chamados.Opcao(Chamado.EM_ATENDIMENTO, "Em atendimento"),
        new Chamados.Opcao(Chamado.ENCERRADO, "Encerrado"),
        new Chamados.Opcao(Chamado.CANCELADO, "Cancelado"),
        new Chamados.Opcao(Chamado.ARQUIVADO, "Arquivado")});
    private final JComboBox<Chamados.Opcao> cmbPrioridade = new JComboBox<>(new Chamados.Opcao[]{
        new Chamados.Opcao(Chamado.BAIXA, "Baixa"),
        new Chamados.Opcao(Chamado.MEDIA, "Média"),
        new Chamados.Opcao(Chamado.ALTA, "Alta")});
    private final JComboBox<Object> cmbTecnico = new JComboBox<>();
    private final JButton btnSalvar = BaseTela.botao("Salvar");
    private final JButton btnCancelarChamado = new JButton("Cancelar chamado");

    public DetalheChamado(JFrame dono, int idChamado, Runnable aoSalvar) {
        super(dono, "Chamado nº " + idChamado, false);   // não modal
        this.idChamado = idChamado;
        this.aoSalvar = aoSalvar;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        for (JTextArea t : new JTextArea[]{txtDescricao, txtHistorico, txtResposta}) {
            t.setLineWrap(true);
            t.setWrapStyleWord(true);
        }
        txtDescricao.setEditable(false);
        txtHistorico.setEditable(false);

        boolean atende = Sessao.isTecnico() || Sessao.isAdmin();

        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.add(lblInfo, BorderLayout.NORTH);
        JPanel desc = new JPanel(new BorderLayout());
        desc.setBorder(BorderFactory.createTitledBorder("Descrição"));
        desc.add(new JScrollPane(txtDescricao));
        topo.add(desc, BorderLayout.CENTER);

        JPanel hist = new JPanel(new BorderLayout());
        hist.setBorder(BorderFactory.createTitledBorder("Histórico de respostas"));
        hist.add(new JScrollPane(txtHistorico));

        JPanel centro = new JPanel(new GridLayout(2, 1, 0, 6));
        centro.add(topo);
        centro.add(hist);

        JPanel sul = new JPanel(new BorderLayout(0, 6));
        if (atende) {
            JPanel campos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            campos.add(new JLabel("Status"));
            campos.add(cmbStatus);
            campos.add(new JLabel("Prioridade"));
            campos.add(cmbPrioridade);
            if (Sessao.isAdmin()) {
                campos.add(new JLabel("Técnico"));
                campos.add(cmbTecnico);
            }
            JPanel resp = new JPanel(new BorderLayout());
            resp.setBorder(BorderFactory.createTitledBorder("Nova resposta"));
            resp.add(new JScrollPane(txtResposta));
            sul.add(campos, BorderLayout.NORTH);
            sul.add(resp, BorderLayout.CENTER);
        }
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton fechar = new JButton("Fechar");
        fechar.addActionListener(e -> dispose());
        btnCancelarChamado.addActionListener(e -> cancelarChamado());
        btnCancelarChamado.setVisible(false);
        btnSalvar.addActionListener(e -> salvar());
        btnSalvar.setVisible(atende);
        btnSalvar.setEnabled(false);
        botoes.add(btnCancelarChamado);
        botoes.add(fechar);
        botoes.add(btnSalvar);
        sul.add(botoes, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        raiz.add(centro, BorderLayout.CENTER);
        raiz.add(sul, BorderLayout.SOUTH);
        getContentPane().add(raiz);
        setPreferredSize(new Dimension(640, atende ? 700 : 560));
        pack();
        setLocationRelativeTo(dono);

        carregar();
    }

    private void carregar() {
        new SwingWorker<Dados, Void>() {
            @Override
            protected Dados doInBackground() {
                Dados d = new Dados();
                d.chamado = new ChamadoDao().buscarPorId(idChamado);
                d.respostas = new RespostaDao().listarPorChamado(idChamado);
                for (Usuario u : new UsuarioDao().listar()) {
                    d.usuarios.put(u.getIdUsuario(), u);
                }
                if (d.chamado != null) {
                    Setor s = new SetorDao().buscarPorId(d.chamado.getIdSetor());
                    d.setor = (s == null) ? "" : s.getNome();
                }
                return d;
            }

            @Override
            protected void done() {
                try {
                    Dados d = get();
                    if (d.chamado == null) {
                        JOptionPane.showMessageDialog(DetalheChamado.this, "Chamado não encontrado.");
                        dispose();
                        return;
                    }
                    mostrar(d);
                } catch (Exception ex) {
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(DetalheChamado.this,
                            "Erro ao carregar o chamado: " + causa.getMessage());
                }
            }
        }.execute();
    }

    private void mostrar(Dados d) {
        chamado = d.chamado;
        Usuario func = d.usuarios.get(chamado.getIdFuncionario());
        Usuario tec = d.usuarios.get(chamado.getIdTecnico());
        lblInfo.setText("<html><b>Aberto por:</b> " + (func == null ? "-" : func.getNome())
                + " &nbsp; <b>Setor:</b> " + d.setor
                + " &nbsp; <b>Abertura:</b> " + chamado.getDataAbertura()
                + "<br><b>Técnico:</b> " + (tec == null ? "(sem técnico)" : tec.getNome())
                + (chamado.getDataFechamento() == null || chamado.getDataFechamento().isEmpty()
                        ? "" : " &nbsp; <b>Fechamento:</b> " + chamado.getDataFechamento())
                + "</html>");
        txtDescricao.setText(chamado.getDescricao());
        txtDescricao.setCaretPosition(0);

        StringBuilder sb = new StringBuilder();
        for (Resposta r : d.respostas) {
            Usuario autor = d.usuarios.get(r.getIdTecnico());
            sb.append("[").append(r.getDataResposta()).append("] ")
              .append(autor == null ? "?" : autor.getNome()).append(":\n")
              .append(r.getTexto()).append("\n\n");
        }
        if (d.respostas.isEmpty()) {
            sb.append("(nenhuma resposta ainda)");
        }
        if (chamado.getResolucao() != null && !chamado.getResolucao().isEmpty()) {
            sb.append("Resolução: ").append(chamado.getResolucao());
        }
        txtHistorico.setText(sb.toString());
        txtHistorico.setCaretPosition(0);

        selecionar(cmbStatus, chamado.getStatus());
        selecionar(cmbPrioridade, chamado.getPrioridade());

        cmbTecnico.removeAllItems();
        cmbTecnico.addItem("(sem técnico)");
        for (Usuario u : d.usuarios.values()) {
            if ("TECNICO".equals(u.getPerfil()) || "ADMINISTRADOR".equals(u.getPerfil())) {
                cmbTecnico.addItem(u);
                if (u.getIdUsuario() == chamado.getIdTecnico()) {
                    cmbTecnico.setSelectedItem(u);
                }
            }
        }

        boolean aberto = Chamado.ABERTO.equals(chamado.getStatus())
                || Chamado.EM_ATENDIMENTO.equals(chamado.getStatus());
        btnSalvar.setEnabled(true);
        // funcionário pode cancelar o próprio chamado enquanto estiver aberto
        btnCancelarChamado.setVisible(Sessao.isFuncionario() && aberto
                && chamado.getIdFuncionario() == Sessao.getId());
    }

    private static void selecionar(JComboBox<Chamados.Opcao> combo, String valor) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).valor.equals(valor)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void salvar() {
        if (chamado == null) {
            return;
        }
        String status = ((Chamados.Opcao) cmbStatus.getSelectedItem()).valor;
        String prioridade = ((Chamados.Opcao) cmbPrioridade.getSelectedItem()).valor;
        String texto = txtResposta.getText().trim();

        if (Chamado.ENCERRADO.equals(status) && texto.isEmpty()
                && (chamado.getResolucao() == null || chamado.getResolucao().isEmpty())) {
            JOptionPane.showMessageDialog(this, "Para encerrar, escreva a resposta/resolução.");
            return;
        }
        int idTecnico = chamado.getIdTecnico();
        if (Sessao.isAdmin()) {
            Object t = cmbTecnico.getSelectedItem();
            idTecnico = (t instanceof Usuario) ? ((Usuario) t).getIdUsuario() : 0;
        } else if (idTecnico <= 0) {
            idTecnico = Sessao.getId();   // técnico assume o chamado ao atendê-lo
        }
        final int tecnicoFinal = idTecnico;
        final String resolucao = Chamado.ENCERRADO.equals(status) && !texto.isEmpty() ? texto : null;

        btnSalvar.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                if (!texto.isEmpty()) {
                    new RespostaDao().inserir(new Resposta(idChamado, Sessao.getId(), texto));
                }
                new ChamadoDao().atualizarAtendimento(idChamado, status, prioridade, tecnicoFinal, resolucao);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(DetalheChamado.this, "Chamado atualizado!");
                    dispose();
                    aoSalvar.run();
                } catch (Exception ex) {
                    btnSalvar.setEnabled(true);
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(DetalheChamado.this, "Erro ao salvar: " + causa.getMessage());
                }
            }
        }.execute();
    }

    private void cancelarChamado() {
        if (JOptionPane.showConfirmDialog(this, "Cancelar este chamado?", "Confirmar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                new ChamadoDao().cancelar(idChamado);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    dispose();
                    aoSalvar.run();
                } catch (Exception ex) {
                    Throwable causa = (ex.getCause() != null) ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(DetalheChamado.this, "Erro: " + causa.getMessage());
                }
            }
        }.execute();
    }
}
