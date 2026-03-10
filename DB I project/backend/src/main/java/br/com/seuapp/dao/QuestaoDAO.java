package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Alternativa;
import br.com.seuapp.model.Questao;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
@Repository
public class QuestaoDAO
{
    public void inserir(Questao questao) throws SQLException
    {
        String sql = "INSERT INTO questao (texto, tipo, valor) VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, questao.getTexto());
            stmt.setString(2, questao.getTipo());
            stmt.setInt(3, questao.getValor());
            ResultSet rs = stmt.executeQuery();

            if (rs.next())
            {
                long idQuestao = rs.getLong("id");
                questao.setId(idQuestao);

                if ("MULTIPLA_ESCOLHA".equalsIgnoreCase(questao.getTipo()) && questao.getAlternativas() != null)
                {
                    AlternativaDAO alternativaDAO = new AlternativaDAO();
                    for (Alternativa alt : questao.getAlternativas())
                    {
                        alt.setIdQuestao(idQuestao);
                        alternativaDAO.inserir(alt);
                    }
                }
            }
        }
    }

    public List<Questao> listar() throws SQLException
    {
        String sql = "SELECT * FROM questao";
        List<Questao> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql))
        {
            AlternativaDAO alternativaDAO = new AlternativaDAO();

            while (rs.next())
            {
                Questao q = new Questao();

                q.setId(rs.getLong("id"));
                q.setTexto(rs.getString("texto"));
                q.setTipo(rs.getString("tipo"));
                q.setValor(rs.getInt("valor"));

                if ("MULTIPLA_ESCOLHA".equalsIgnoreCase(q.getTipo()))
                {
                    q.setAlternativas(alternativaDAO.listarPorQuestao(q.getId()));
                }

                lista.add(q);
            }
        }

        return lista;
    }

    public List<Questao> listarPorAvaliacao(Long idAvaliacao)
    {
        List<Questao> lista = new ArrayList<>();
        String sql =
            """
            SELECT q.* FROM Questao q
            INNER JOIN Compoe c ON q.id = c.id_questao
            WHERE c.id_avaliacao = ?
            """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idAvaliacao);
            ResultSet rs = stmt.executeQuery();

            AlternativaDAO alternativaDAO = new AlternativaDAO();

            while (rs.next())
            {
                Questao q = new Questao();
                q.setId(rs.getLong("id"));
                q.setTexto(rs.getString("texto"));
                q.setTipo(rs.getString("tipo"));
                q.setValor(rs.getInt("valor"));

                if ("MULTIPLA_ESCOLHA".equalsIgnoreCase(q.getTipo()))
                {
                    q.setAlternativas(alternativaDAO.listarPorQuestao(q.getId()));
                }

                lista.add(q);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar questões por avaliação: " + e.getMessage(), e);
        }

        return lista;
    }

    public List<Questao> listarPorDisciplina(long idDisciplina) {
        String sql = """
        SELECT q.*
        FROM questao q
        JOIN compoe c ON q.id = c.id_questao
        JOIN avaliacao a ON c.id_avaliacao = a.id
        WHERE a.id_disciplina = ?
    """;

        List<Questao> questoes = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, idDisciplina);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Questao q = new Questao();
                q.setId(rs.getLong("id"));
                q.setTexto(rs.getString("texto"));
                q.setTipo(rs.getString("tipo"));
                q.setValor(rs.getInt("valor"));
                q.setAlternativas(new ArrayList<>());
                questoes.add(q);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar questões por disciplina: " + e.getMessage(), e);
        }

        return questoes;
    }



}
