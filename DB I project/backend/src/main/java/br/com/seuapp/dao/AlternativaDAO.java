package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Alternativa;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlternativaDAO
{

    public void inserir(Alternativa alternativa) throws SQLException
    {
        String sql = "INSERT INTO alternativa (id_questao, texto, correta) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, alternativa.getIdQuestao());
            stmt.setString(2, alternativa.getTexto());
            stmt.setBoolean(3, alternativa.isCorreta());
            stmt.executeUpdate();
        }
    }

    public List<Alternativa> listarPorQuestao(Long idQuestao) throws SQLException
    {
        List<Alternativa> lista = new ArrayList<>();
        String sql = "SELECT * FROM alternativa WHERE id_questao = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            stmt.setLong(1, idQuestao);
            ResultSet rs = stmt.executeQuery();

            while (rs.next())
            {
                Alternativa alt = new Alternativa();
                alt.setId(rs.getLong("id"));
                alt.setIdQuestao(rs.getLong("id_questao"));
                alt.setTexto(rs.getString("texto"));
                alt.setCorreta(rs.getBoolean("correta"));
                lista.add(alt);
            }
        }

        return lista;
    }
}
