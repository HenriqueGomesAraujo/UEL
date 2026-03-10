package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Avaliacao;
import br.com.seuapp.model.Questao;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AvaliacaoDAO {

    public List<Avaliacao> listar()
    {
        List<Avaliacao> avaliacoes = new ArrayList<>();

        String sql = "SELECT * FROM Avaliacao";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery())
        {
            while (rs.next())
            {
                Avaliacao avaliacao = new Avaliacao();

                avaliacao.setId(rs.getLong("id"));
                avaliacao.setTitulo(rs.getString("titulo"));
                avaliacao.setDescricao(rs.getString("descricao"));
                avaliacao.setQuestoes(buscarIdsQuestoesPorAvaliacao(avaliacao.getId()));
                avaliacao.setQuestoesDetalhadas(buscarQuestoesPorAvaliacao(avaliacao.getId()));

                avaliacoes.add(avaliacao);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return avaliacoes;
    }

    private List<Long> buscarIdsQuestoesPorAvaliacao(Long idAvaliacao)
    {
        List<Long> questoesIds = new ArrayList<>();

        String sql = "SELECT id_questao FROM Compoe WHERE id_avaliacao = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idAvaliacao);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                questoesIds.add(rs.getLong("id_questao"));
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return questoesIds;
    }

    public Avaliacao buscarPorId(Long id) throws SQLException
    {
        Connection con = ConnectionFactory.getConnection();

        String sql = "SELECT * FROM avaliacao WHERE id = ?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setLong(1, id);
        ResultSet rs = ps.executeQuery();

        Avaliacao avaliacao = null;

        if (rs.next())
        {
            avaliacao = new Avaliacao();
            avaliacao.setId(rs.getLong("id"));
            avaliacao.setTitulo(rs.getString("titulo"));
            avaliacao.setDescricao(rs.getString("descricao"));

            List<Long> ids = buscarIdsQuestoesPorAvaliacao(avaliacao.getId());

            avaliacao.setQuestoes(ids);
            avaliacao.setQuestoesDetalhadas(buscarQuestoesPorAvaliacao(avaliacao.getId()));
        }

        con.close();
        return avaliacao;
    }

    private List<Questao> buscarQuestoesPorAvaliacao(Long idAvaliacao)
    {
        List<Questao> questoes = new ArrayList<>();
        String sql = "SELECT q.id, q.texto, q.tipo, q.valor FROM Questao q " +
                     "JOIN Compoe c ON c.id_questao = q.id " +
                     "WHERE c.id_avaliacao = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idAvaliacao);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Questao q = new Questao();

                q.setId(rs.getLong("id"));
                q.setTexto(rs.getString("texto"));
                q.setTipo(rs.getString("tipo"));
                q.setValor(rs.getInt("valor"));

                if ("MULTIPLA_ESCOLHA".equalsIgnoreCase(q.getTipo()))
                {
                    q.setAlternativas(new AlternativaDAO().listarPorQuestao(q.getId()));
                }

                questoes.add(q);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return questoes;
    }

    public List<Avaliacao> buscarAvaliacoesPorAluno(String emailAluno) throws SQLException
    {
        List<Avaliacao> avaliacoes = new ArrayList<>();

        String sql =
        """
        SELECT a.*
        FROM avaliacao a
        JOIN disciplina d ON d.id = a.id_disciplina
        JOIN matriculado ad ON ad.id_disciplina = d.id
        WHERE ad.id_aluno = ?
        """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, emailAluno);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Avaliacao avaliacao = new Avaliacao();
                avaliacao.setId(rs.getLong("id"));
                avaliacao.setTitulo(rs.getString("titulo"));
                avaliacao.setDescricao(rs.getString("descricao"));
                avaliacao.setIdDisciplina(rs.getInt("id_disciplina"));
                avaliacao.setQuestoes(buscarIdsQuestoesPorAvaliacao(avaliacao.getId()));
                avaliacao.setQuestoesDetalhadas(buscarQuestoesPorAvaliacao(avaliacao.getId()));
                avaliacoes.add(avaliacao);
            }
        }

        return avaliacoes;
    }

    public void inserir(Avaliacao avaliacao) throws SQLException
    {
        Connection con = ConnectionFactory.getConnection();

        String sqlAvaliacao = "INSERT INTO avaliacao (titulo, descricao, id_disciplina) VALUES (?, ?, ?) RETURNING id";

        PreparedStatement psAvaliacao = con.prepareStatement(sqlAvaliacao);
        psAvaliacao.setString(1, avaliacao.getTitulo());
        psAvaliacao.setString(2, avaliacao.getDescricao());
        psAvaliacao.setInt(3, avaliacao.getIdDisciplina());
        ResultSet rs = psAvaliacao.executeQuery();

        if (rs.next())
        {
            long idAvaliacao = rs.getLong("id");

            String sqlRelacao = "INSERT INTO compoe (id_avaliacao, id_questao) VALUES (?, ?)";

            PreparedStatement psRelacao = con.prepareStatement(sqlRelacao);

            for (Long idQuestao : avaliacao.getQuestoes())
            {
                psRelacao.setLong(1, idAvaliacao);
                psRelacao.setLong(2, idQuestao);
                psRelacao.addBatch();
            }

            psRelacao.executeBatch();
        }

        con.close();
    }
}