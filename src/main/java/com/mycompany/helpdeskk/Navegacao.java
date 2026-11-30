package com.mycompany.helpdeskk;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Supplier;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import java.awt.Window;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;

public class Navegacao {

    private static final Color AZUL = new Color(0, 0, 102);
    private static final Color BRANCO = Color.WHITE;

   
    public static void configurar(JFrame atual, JButton ativo,
        JButton dashboard, JButton chamados,
        JButton setores, JButton relatorios, JButton usuarios) {

    setores.setText("   Gerenciar Empresas");
    usuarios.setText("   Gerenciar Usuários");
    // Barra de menu: "Administração" (so admin) e botao "Sair" no canto direito (todos)
    JMenuBar barra = new JMenuBar();
    if (Sessao.isAdmin()) {
        JMenuItem itemLogs = new JMenuItem("Logs de Auditoria");
        itemLogs.addActionListener(e -> ir(atual, new Logs()));
        JMenu menu = new JMenu("Administração");
        menu.add(itemLogs);
        barra.add(menu);
    } else {
        setores.setVisible(false);
        relatorios.setVisible(false);
        usuarios.setVisible(false);
    }
    barra.add(Box.createHorizontalGlue());
    JButton btnSair = new JButton("Sair");
    btnSair.setCursor(new Cursor(Cursor.HAND_CURSOR));
    btnSair.setFocusPainted(false);
    btnSair.addActionListener(e -> sair(atual));
    barra.add(btnSair);
    atual.setJMenuBar(barra);

    ligar(atual, ativo, dashboard, Dashboard::new);
    ligar(atual, ativo, chamados, Chamados::new);
    ligar(atual, ativo, setores, GerenciarSetoresEmpresa::new);
    ligar(atual, ativo, relatorios, Relatórios::new);
    ligar(atual, ativo, usuarios, GerenciarUsuários::new);
}

    private static void ligar(JFrame atual, JButton ativo, JButton btn, Supplier<JFrame> tela) {
        btn.setContentAreaFilled(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (btn == ativo) {
            pintar(btn, true);         
            return;
        }

        pintar(btn, false);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { pintar(btn, true); }

            @Override
            public void mouseExited(MouseEvent e) { pintar(btn, false); }
        });
        btn.addActionListener(e -> ir(atual, tela.get()));
    }

    private static void ir(JFrame atual, JFrame destino) {
        destino.setBounds(atual.getBounds());            
        destino.setExtendedState(atual.getExtendedState());
        destino.setVisible(true);
        atual.dispose();
    }

    private static void pintar(JButton btn, boolean destacado) {
        btn.setBackground(destacado ? BRANCO : AZUL);
        btn.setForeground(destacado ? AZUL : BRANCO);
    }

    /** Desloga o usuario, fecha todas as janelas abertas e volta para a tela de login. */
    public static void sair(JFrame atual) {
        int r = JOptionPane.showConfirmDialog(atual, "Deseja sair da conta?", "Sair",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        Sessao.iniciar(null);
        for (Window w : Window.getWindows()) {
            w.dispose();   // fecha tambem os dialogos abertos (novo chamado, detalhe, setores)
        }
        new Login().setVisible(true);
    }
}
