package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Aluno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AlunoDAO
{
    public Aluno buscarAlunoPorEmail(String email)
    {
        String sql = "SELECT a.email, u.nome, u.senha, u.tipo " +
                     "FROM aluno a JOIN usuario u ON a.email = u.email " +
                     "WHERE a.email = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next())
            {
                Aluno aluno = new Aluno();
                aluno.setNome(rs.getString("nome"));
                aluno.setEmail(rs.getString("email"));
                aluno.setSenha(rs.getString("senha"));
                aluno.setTipo(rs.getString("tipo"));
                return aluno;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar aluno por email", e);
        }

        return null;
    }
}
