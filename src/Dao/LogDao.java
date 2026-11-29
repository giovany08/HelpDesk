package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LogDao {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /** Ultimos 500 registros da tabela de auditoria (mais recentes primeiro). */
    public List<Object[]> listar() {
        List<Object[]> linhas = new ArrayList<>();
        String sql = "SELECT id_log, tabela_afetada, operacao, usuario_bd, dados_antigos, dados_novos, data_hora "
                + "FROM tb_log_auditoria ORDER BY id_log DESC LIMIT 500";
        Conexaobanco conexao = new Conexaobanco();
        try {
            if (conexao.conectar()) {
                try (Connection con = conexao.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        linhas.add(new Object[]{
                            rs.getInt("id_log"),
                            rs.getString("tabela_afetada"),
                            rs.getString("operacao"),
                            rs.getString("usuario_bd"),
                            rs.getString("dados_antigos"),
                            rs.getString("dados_novos"),
                            rs.getTimestamp("data_hora") == null ? "" : rs.getTimestamp("data_hora").toLocalDateTime().format(FMT)
                        });
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return linhas;
    }
}
