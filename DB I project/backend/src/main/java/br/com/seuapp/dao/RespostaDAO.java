package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Resposta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RespostaDAO
{
    public void salvar(Resposta resposta)
    {
        String sql = "INSERT INTO Responde (id_aluno, id_questao, id_avaliacao, texto) " +
                "VALUES (?, ?, ?, ?) " +
                "ON CONFLICT (id_aluno, id_questao, id_avaliacao) DO UPDATE SET texto = EXCLUDED.texto";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, resposta.getIdAluno());
            stmt.setInt(2, resposta.getIdQuestao());
            stmt.setInt(3, resposta.getIdAvaliacao());
            stmt.setString(4, resposta.getTexto());
            stmt.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao salvar resposta: " + e.getMessage(), e);
        }
    }

    public List<Resposta> buscarPorAvaliacaoEAluno(Long idAvaliacao, String idAluno)
    {
        List<Resposta> respostas = new ArrayList<>();

        String sql =
            """
            SELECT r.id_aluno, r.id_questao, r.id_avaliacao, r.texto,
                   q.valor, c.nota
            FROM Responde r
            JOIN Questao q ON q.id = r.id_questao
            LEFT JOIN Corrige c ON c.id_aluno = r.id_aluno AND c.id_questao = r.id_questao AND c.id_avaliacao = r.id_avaliacao
            WHERE r.id_avaliacao = ? AND r.id_aluno = ?
            ORDER BY r.id_questao
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idAvaliacao);
            stmt.setString(2, idAluno);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Resposta resposta = new Resposta();

                resposta.setIdAluno(rs.getString("id_aluno"));
                resposta.setIdQuestao(rs.getInt("id_questao"));
                resposta.setIdAvaliacao(rs.getInt("id_avaliacao"));
                resposta.setTexto(rs.getString("texto"));
                resposta.setNotaObtida(rs.getObject("nota") != null ? rs.getDouble("nota") : null);
                resposta.setValorQuestao(rs.getDouble("valor"));

                respostas.add(resposta);
            }

        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar respostas por aluno: " + e.getMessage(), e);
        }

        return respostas;
    }

    public List<String> buscarAlunosPorAvaliacao(Long idAvaliacao)
    {
        List<String> alunos = new ArrayList<>();

        String sql = "SELECT DISTINCT id_aluno FROM Responde WHERE id_avaliacao = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idAvaliacao);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                alunos.add(rs.getString("id_aluno"));
            }

        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar alunos da avaliação: " + e.getMessage(), e);
        }

        return alunos;
    }
}
