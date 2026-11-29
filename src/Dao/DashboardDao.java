package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** Consultas usadas pelos graficos e pelos cartoes do Dashboard. */
public class DashboardDao {

    public Map<String, Integer> chamadosPorStatus() {
        return agrupar("SELECT status, COUNT(*) FROM chamado GROUP BY status");
    }

    public Map<String, Integer> chamadosPorPrioridade() {
        return agrupar("SELECT prioridade, COUNT(*) FROM chamado GROUP BY prioridade");
    }

    /** Chamados que ainda nao tem tecnico responsavel. */
    public int semTecnico() {
        Map<String, Integer> r = agrupar("SELECT 'semTecnico', COUNT(*) FROM chamado WHERE id_tecnico IS NULL");
        return r.getOrDefault("semTecnico", 0);
    }

    private Map<String, Integer> agrupar(String sql) {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        Conexaobanco conexao = new Conexaobanco();
        try {
            if (conexao.conectar()) {
                try (Connection con = conexao.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        mapa.put(rs.getString(1), rs.getInt(2));
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return mapa;
    }
}
