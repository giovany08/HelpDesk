package com.mycompany.helpdeskk;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

/**
 * Tela padrão do sistema: menu lateral azul + área de conteúdo.
 * Chamados, Empresas, Usuários e Relatórios usam esta base.
 */
public abstract class BaseTela extends JFrame {

    public static final Color AZUL = new Color(0, 0, 102);
    public static final Color FUNDO = Color.WHITE;

    protected final JButton btnDashboard = new JButton("   Dashboard");
    protected final JButton btnChamados = new JButton("   Chamados");
    protected final JButton btnSetores = new JButton("   Gerenciar Empresas");
    protected final JButton btnRelatorios = new JButton("   Relatórios");
    protected final JButton btnUsuarios = new JButton("   Gerenciar Usuários");

    /** Área branca onde cada tela coloca o seu conteúdo. */
    protected final JPanel conteudo = new JPanel(new BorderLayout(0, 12));

    /**
     * @param titulo título da janela
     * @param ativo  botão do menu que representa esta tela (fica destacado)
     */
    protected BaseTela(String titulo, int ativo) {
        super("HelpDesk - " + titulo);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);

        JPanel menu = new JPanel();
        menu.setBackground(AZUL);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setPreferredSize(new Dimension(270, 100));

        JLabel logo = new JLabel("   HelpDesk");
        logo.setFont(new Font("Arial Rounded MT Bold", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setBorder(BorderFactory.createEmptyBorder(14, 0, 4, 0));
        menu.add(logo);

        String nome = Sessao.getUsuario() == null ? "" : Sessao.getUsuario().getNome();
        String perfil = Sessao.getUsuario() == null ? "" : Sessao.getUsuario().getPerfil();
        JLabel quem = new JLabel("   " + nome + " (" + perfil + ")");
        quem.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        quem.setForeground(new Color(200, 200, 255));
        quem.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(quem);
        menu.add(Box.createVerticalStrut(18));

        JButton[] botoes = {btnDashboard, btnChamados, btnSetores, btnRelatorios, btnUsuarios};
        for (JButton b : botoes) {
            b.setFont(new Font("Arial Rounded MT Bold", Font.PLAIN, 16));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Short.MAX_VALUE, 35));
            b.setPreferredSize(new Dimension(270, 35));
            menu.add(b);
            menu.add(Box.createVerticalStrut(18));
        }
        menu.add(Box.createVerticalGlue());

        conteudo.setBackground(FUNDO);
        conteudo.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(menu, BorderLayout.WEST);
        getContentPane().add(conteudo, BorderLayout.CENTER);

        Navegacao.configurar(this, botoes[ativo],
                btnDashboard, btnChamados, btnSetores, btnRelatorios, btnUsuarios);
    }

    /** Botão azul padrão das telas. */
    protected static JButton botao(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(AZUL);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setOpaque(true);
        b.setFocusPainted(false);
        return b;
    }

    protected static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return l;
    }

    protected static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return l;
    }
}
