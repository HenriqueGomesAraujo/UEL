package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Aluno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatriculadoDAO
{
    public void adicionarAluno(String emailAluno, int idDisciplina)
    {
            String sql = "INSERT INTO matriculado (id_aluno, id_disciplina) VALUES (?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, emailAluno);
            stmt.setInt(2, idDisciplina);
            stmt.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao adicionar aluno à disciplina", e);
        }
    }

    public List<Aluno> listarAlunosDaDisciplina(int idDisciplina)
    {
        List<Aluno> alunos = new ArrayList<>();
        String sql = "SELECT a.email, a.nome FROM aluno a " +
                     "JOIN matriculado ad ON a.email = ad.id_aluno " +
                     "WHERE ad.id_disciplina = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setInt(1, idDisciplina);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Aluno aluno = new Aluno();
                aluno.setEmail(rs.getString("email"));
                aluno.setNome(rs.getString("nome"));
                alunos.add(aluno);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao listar alunos da disciplina", e);
        }

        return alunos;
    }
}