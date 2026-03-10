package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Usuario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO
{
    public void inserir(Usuario usuario)
    {
        String sql = "INSERT INTO usuario (nome, email, senha, tipo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getEmail());
            stmt.setString(3, usuario.getSenha());
            stmt.setString(4, usuario.getTipo());
            stmt.executeUpdate();

            if ("aluno".equalsIgnoreCase(usuario.getTipo()))
            {
                inserirAluno(conn, usuario);
            }
            else if ("professor".equalsIgnoreCase(usuario.getTipo()))
            {
                inserirProfessor(conn, usuario);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao inserir usuário", e);
        }
    }

    private void inserirAluno(Connection conn, Usuario usuario) throws SQLException
    {
        String sql = "INSERT INTO aluno (email) VALUES (?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, usuario.getEmail());
            stmt.executeUpdate();
        }
    }

    private void inserirProfessor(Connection conn, Usuario usuario) throws SQLException
    {
        String sql = "INSERT INTO professor (email) VALUES (?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, usuario.getEmail());
            stmt.executeUpdate();
        }
    }

    public Usuario buscarPorEmail(String email)
    {
        String sql = "SELECT * FROM usuario WHERE email = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next())
            {
                Usuario usuario = new Usuario();

                usuario.setNome(rs.getString("nome"));
                usuario.setEmail(rs.getString("email"));
                usuario.setSenha(rs.getString("senha"));
                usuario.setTipo(rs.getString("tipo"));

                return usuario;
            }

        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao buscar usuário por email", e);
        }

        return null;
    }

    public List<Usuario> listarTodos()
    {
        String sql = "SELECT * FROM usuario";

        List<Usuario> usuarios = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery())
        {
            while (rs.next())
            {
                Usuario usuario = new Usuario();
                usuario.setNome(rs.getString("nome"));
                usuario.setEmail(rs.getString("email"));
                usuario.setTipo(rs.getString("tipo"));
                usuarios.add(usuario);
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erro ao listar usuários", e);
        }

        return usuarios;
    }
}