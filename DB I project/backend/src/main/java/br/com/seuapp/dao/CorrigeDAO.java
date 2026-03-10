package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Corrige;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CorrigeDAO
{
    public void salvarOuAtualizar(Corrige c)
    {
        String sql =
        """
        INSERT INTO corrige (id_professor, id_aluno, id_avaliacao, id_questao, nota)
        VALUES (?, ?, ?, ?, ?)
        ON CONFLICT (id_professor, id_aluno, id_avaliacao, id_questao)
        DO UPDATE SET nota = EXCLUDED.nota
        """;

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, c.getIdProfessor());
            stmt.setString(2, c.getIdAluno());
            stmt.setInt(3, c.getIdAvaliacao());
            stmt.setInt(4, c.getIdQuestao());
            stmt.setDouble(5, c.getNota());
            stmt.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao salvar/atualizar nota: " + e.getMessage(), e);
        }
    }
}