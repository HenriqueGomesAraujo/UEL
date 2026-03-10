package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Disciplina;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
@Repository
public class DisciplinaDAO
{
    public void criar(Disciplina disciplina) throws SQLException
    {
        String sql = "INSERT INTO disciplina (nome, id_professor) VALUES (?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, disciplina.getNome());
            stmt.setString(2, disciplina.getIdProfessor());
            stmt.executeUpdate();
        }
    }

    public List<Disciplina> listarPorProfessor(String emailProfessor) throws SQLException
    {
        String sql = "SELECT * FROM disciplina WHERE id_professor = ?";
        List<Disciplina> disciplinas = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, emailProfessor);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Disciplina d = new Disciplina();
                d.setId(rs.getInt("id"));
                d.setNome(rs.getString("nome"));
                d.setIdProfessor(rs.getString("id_professor"));
                disciplinas.add(d);
            }
        }

        return disciplinas;
    }

    public void adicionarAluno(int idDisciplina, String emailAluno) throws SQLException
    {
        String sql = "INSERT INTO matriculado (id_aluno, id_disciplina) VALUES (?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, emailAluno);
            stmt.setInt(2, idDisciplina);
            stmt.executeUpdate();
        }
    }

    public List<String> listarAlunosPorDisciplina(int idDisciplina) throws SQLException
    {
        String sql = "SELECT id_aluno FROM matriculado WHERE id_disciplina = ?";
        List<String> emails = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setInt(1, idDisciplina);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                emails.add(rs.getString("id_aluno"));
            }
        }

        return emails;
    }
}
