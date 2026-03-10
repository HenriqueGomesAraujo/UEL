package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Professor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProfessorDAO
{
    public Professor buscarProfessorPorEmail(String email)
    {
        String sql = "SELECT p.email, u.nome, u.senha, u.tipo " +
                     "FROM professor p JOIN usuario u ON p.email = u.email " +
                     "WHERE p.email = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next())
            {
                Professor professor = new Professor();
                professor.setNome(rs.getString("nome"));
                professor.setEmail(rs.getString("email"));
                professor.setSenha(rs.getString("senha"));
                professor.setTipo(rs.getString("tipo"));
                return professor;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar professor por email", e);
        }

        return null;
    }
}
