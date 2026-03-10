package br.com.seuapp.dao;

import br.com.seuapp.config.ConnectionFactory;
import br.com.seuapp.model.MediaAluno;
import br.com.seuapp.model.AvaliacaoMedia;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class EstatisticaDAO {

    public List<Integer> distribuirNotasPorFaixa(long idQuestao) {
        String sql = """
            SELECT
              COUNT(*) FILTER (WHERE c.nota < 2) AS faixa1,
              COUNT(*) FILTER (WHERE c.nota >= 2 AND c.nota < 4) AS faixa2,
              COUNT(*) FILTER (WHERE c.nota >= 4 AND c.nota < 6) AS faixa3,
              COUNT(*) FILTER (WHERE c.nota >= 6 AND c.nota < 8) AS faixa4,
              COUNT(*) FILTER (WHERE c.nota >= 8) AS faixa5
            FROM corrige c
            WHERE c.id_questao = ?
        """;

        List<Integer> faixas = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, idQuestao);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                for (int i = 1; i <= 5; i++) {
                    faixas.add(rs.getInt("faixa" + i));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao distribuir notas por faixa: " + e.getMessage(), e);
        }

        return faixas;
    }

    public List<AvaliacaoMedia> buscarMediasPorAvaliacaoDaDisciplina(long idDisciplina) {
        String sql = """
            SELECT a.titulo, AVG(c.nota) AS media
            FROM avaliacao a
            JOIN responde r ON a.id = r.id_avaliacao
            JOIN corrige c ON r.id_questao = c.id_questao AND r.id_aluno = c.id_aluno
            WHERE a.id_disciplina = ?
            GROUP BY a.titulo
        """;

        List<AvaliacaoMedia> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, idDisciplina);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                String titulo = rs.getString("titulo");
                double media = rs.getDouble("media");
                lista.add(new AvaliacaoMedia(titulo, media));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar médias da disciplina: " + e.getMessage(), e);
        }

        return lista;
    }

    public List<MediaAluno> buscarMediaPorAlunoNaDisciplina(long idDisciplina) {
        String sql = """
            SELECT u.nome, r.id_aluno, SUM(c.nota) AS media
            FROM responde r
            JOIN avaliacao a ON a.id = r.id_avaliacao
            JOIN corrige c ON r.id_questao = c.id_questao AND r.id_aluno = c.id_aluno
            JOIN usuario u ON u.email = r.id_aluno
            WHERE a.id_disciplina = ?
            GROUP BY u.nome, r.id_aluno
        """;

        List<MediaAluno> lista = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, idDisciplina);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                MediaAluno m = new MediaAluno();
                m.setEmailAluno(rs.getString("id_aluno"));
                m.setNome(rs.getString("nome"));
                m.setMedia(rs.getDouble("media"));
                lista.add(m);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar média dos alunos: " + e.getMessage(), e);
        }

        return lista;
    }
}
