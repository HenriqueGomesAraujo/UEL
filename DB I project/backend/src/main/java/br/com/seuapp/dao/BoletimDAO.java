package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.Boletim;
import br.com.seuapp.model.NotaAvaliacao;
import java.sql.*;
import java.util.*;

public class BoletimDAO {

    public List<Boletim> gerarBoletimPorAluno(String emailAluno) {
        String sql = """
            SELECT d.nome AS disciplina,
                   a.titulo AS avaliacao,
                   COALESCE(SUM(c.nota), 0) AS nota
            FROM corrige c
            JOIN avaliacao a ON a.id = c.id_avaliacao
            JOIN disciplina d ON d.id = a.id_disciplina
            WHERE c.id_aluno = ?
            GROUP BY d.nome, a.titulo
            ORDER BY d.nome, a.titulo
        """;

        Map<String, List<NotaAvaliacao>> agrupado = new LinkedHashMap<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, emailAluno);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String disciplina = rs.getString("disciplina");
                String avaliacao = rs.getString("avaliacao");
                double nota = rs.getDouble("nota");

                agrupado
                        .computeIfAbsent(disciplina, k -> new ArrayList<>())
                        .add(new NotaAvaliacao(avaliacao, nota));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        List<Boletim> boletins = new ArrayList<>();
        for (Map.Entry<String, List<NotaAvaliacao>> entry : agrupado.entrySet()) {
            boletins.add(new Boletim(entry.getKey(), entry.getValue()));
        }

        return boletins;
    }
}
