package Dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import Model.Relatorio;

public class RelatorioDao {

    private Conexaobanco conexao;

    private static final DateTimeFormatter FMT_TELA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);

    private static final String COLUNAS = "id_administrador=?, conteudo=?";

    public RelatorioDao() {
        this.conexao = new Conexaobanco();
    }

    public int inserir(Relatorio r) {
        String sql = "INSERT INTO relatorio SET " + COLUNAS;

        try {
            if (this.conexao.conectar()) {
                PreparedStatement sentenca = this.conexao.getConnection()
                        .prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS);

                preencher(sentenca, r);
                sentenca.execute();

                int novoId = 0;
                ResultSet rs = sentenca.getGeneratedKeys();
                if (rs.next()) novoId = rs.getInt(1);
                rs.close();
                sentenca.close();
                this.conexao.getConnection().close();
                return novoId;
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return 0;
    }

    public Relatorio buscarPorId(int idRelatorio) {
        String sql = "SELECT * FROM relatorio WHERE id_relatorio=?";
        Relatorio r = null;

        try {
            if (this.conexao.conectar()) {
                PreparedStatement sentenca = this.conexao.getConnection().prepareStatement(sql);
                sentenca.setInt(1, idRelatorio);
                ResultSet rs = sentenca.executeQuery();

                if (rs.next()) r = mapear(rs);

                rs.close();
                sentenca.close();
                this.conexao.getConnection().close();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return r;
    }

    public ArrayList<Relatorio> listar() {
        ArrayList<Relatorio> lista = new ArrayList<>();
        String sql = "SELECT * FROM relatorio ORDER BY data_relatorio DESC";

        try {
            if (this.conexao.conectar()) {
                PreparedStatement sentenca = this.conexao.getConnection().prepareStatement(sql);
                ResultSet rs = sentenca.executeQuery();

                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                rs.close();
                sentenca.close();
                this.conexao.getConnection().close();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return lista;
    }

    private static Timestamp inicioDoDia(LocalDate d) {
        return d == null ? Timestamp.valueOf("1970-01-02 00:00:00") : Timestamp.valueOf(d.atStartOfDay());
    }

    // fim exclusivo: dia seguinte as 00:00 (inclui o dia final inteiro)
    private static Timestamp fimDoDia(LocalDate d) {
        return d == null ? Timestamp.valueOf("2999-12-31 00:00:00") : Timestamp.valueOf(d.plusDays(1).atStartOfDay());
    }

    /**
     * Busca relatorios emitidos entre duas datas (inclusive). Data nula = sem limite.
     * Cada linha: {id, data, conteudo, nome do administrador}.
     */
    public ArrayList<Object[]> buscarPorPeriodo(LocalDate inicio, LocalDate fim) {
        ArrayList<Object[]> linhas = new ArrayList<>();
        String sql = "SELECT r.id_relatorio, r.data_relatorio, r.conteudo, u.nome "
                + "FROM relatorio r JOIN usuario u ON u.id_usuario = r.id_administrador "
                + "WHERE r.data_relatorio >= ? AND r.data_relatorio < ? "
                + "ORDER BY r.data_relatorio DESC, r.id_relatorio DESC";
        try {
            if (this.conexao.conectar()) {
                PreparedStatement sentenca = this.conexao.getConnection().prepareStatement(sql);
                sentenca.setTimestamp(1, inicioDoDia(inicio));
                sentenca.setTimestamp(2, fimDoDia(fim));
                ResultSet rs = sentenca.executeQuery();
                while (rs.next()) {
                    linhas.add(new Object[]{
                        rs.getInt(1),
                        rs.getTimestamp(2).toLocalDateTime().format(FMT_TELA),
                        rs.getString(3),
                        rs.getString(4)
                    });
                }
                rs.close();
                sentenca.close();
                this.conexao.getConnection().close();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return linhas;
    }

    /** Monta o texto do relatorio com os chamados ABERTOS dentro do periodo. */
    public String gerarResumo(LocalDate inicio, LocalDate fim) {
        DateTimeFormatter dia = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        StringBuilder sb = new StringBuilder();
        sb.append("Periodo: ")
          .append(inicio == null ? "inicio" : inicio.format(dia))
          .append(" a ")
          .append(fim == null ? "hoje" : fim.format(dia)).append("\n");
        try {
            if (this.conexao.conectar()) {
                java.sql.Connection con = this.conexao.getConnection();
                int total = 0;
                StringBuilder porStatus = new StringBuilder();
                StringBuilder porPrioridade = new StringBuilder();
                total = contar(con, "status", inicio, fim, porStatus);
                contar(con, "prioridade", inicio, fim, porPrioridade);
                sb.append("Chamados abertos no periodo: ").append(total).append("\n");
                sb.append("Por status: ").append(porStatus.length() == 0 ? "-" : porStatus).append("\n");
                sb.append("Por prioridade: ").append(porPrioridade.length() == 0 ? "-" : porPrioridade);
                con.close();
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return sb.toString();
    }

    private int contar(java.sql.Connection con, String coluna, LocalDate inicio, LocalDate fim,
            StringBuilder texto) throws SQLException {
        String sql = "SELECT " + coluna + ", COUNT(*) FROM chamado "
                + "WHERE data_abertura >= ? AND data_abertura < ? GROUP BY " + coluna + " ORDER BY " + coluna;
        int total = 0;
        PreparedStatement sentenca = con.prepareStatement(sql);
        sentenca.setTimestamp(1, inicioDoDia(inicio));
        sentenca.setTimestamp(2, fimDoDia(fim));
        ResultSet rs = sentenca.executeQuery();
        while (rs.next()) {
            if (texto.length() > 0) texto.append(", ");
            texto.append(rs.getString(1)).append(": ").append(rs.getInt(2));
            total += rs.getInt(2);
        }
        rs.close();
        sentenca.close();
        return total;
    }

    public int proximoId() {
        String sql = "SELECT COALESCE(MAX(id_relatorio), 0) + 1 AS prox FROM relatorio";

        try {
            if (this.conexao.conectar()) {
                PreparedStatement sentenca = this.conexao.getConnection().prepareStatement(sql);
                ResultSet rs = sentenca.executeQuery();

                int prox = 1;
                if (rs.next()) prox = rs.getInt("prox");

                rs.close();
                sentenca.close();
                this.conexao.getConnection().close();
                return prox;
            }
        } catch (SQLException ex) {
            throw new RuntimeException(ex);
        }
        return 1;
    }

    private void preencher(PreparedStatement sentenca, Relatorio r) throws SQLException {
        sentenca.setInt(1, r.getIdAdministrador());
        sentenca.setString(2, r.getConteudo());
    }

    private Relatorio mapear(ResultSet rs) throws SQLException {
        Relatorio r = new Relatorio();
        r.setIdRelatorio(rs.getInt("id_relatorio"));
        r.setIdAdministrador(rs.getInt("id_administrador"));
        r.setConteudo(rs.getString("conteudo"));
        r.setDataRelatorio(rs.getTimestamp("data_relatorio").toLocalDateTime().format(FMT_TELA));
        return r;
    }
}