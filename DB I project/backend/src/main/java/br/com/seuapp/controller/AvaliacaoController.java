package br.com.seuapp.controller;

import br.com.seuapp.dao.AvaliacaoDAO;
import br.com.seuapp.dao.RespostaDAO;
import br.com.seuapp.model.Avaliacao;
import br.com.seuapp.model.Resposta;
import org.springframework.web.bind.annotation.*;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/avaliacoes")
@CrossOrigin(origins = "*")
public class AvaliacaoController
{
    private final AvaliacaoDAO avaliacaoDAO = new AvaliacaoDAO();
    private final RespostaDAO respostaDAO = new RespostaDAO();

    @GetMapping
    public List<Avaliacao> listarAvaliacoes() throws SQLException
    {
        return avaliacaoDAO.listar();
    }

    @GetMapping("/{id}")
    public Avaliacao obterAvaliacao(@PathVariable Long id) throws SQLException
    {
        return avaliacaoDAO.buscarPorId(id);
    }

    @PostMapping
    public void criarAvaliacao(@RequestBody Avaliacao avaliacao) throws SQLException
    {
        avaliacaoDAO.inserir(avaliacao);
    }

    @GetMapping("/{id}/alunos")
    public List<String> listarAlunosDaAvaliacao(@PathVariable Long id)
    {
        return respostaDAO.buscarAlunosPorAvaliacao(id);
    }

    @GetMapping("/{id}/respostas/{alunoId}")
    public List<Resposta> listarRespostasDeAluno(@PathVariable Long id, @PathVariable String alunoId)
    {
        return respostaDAO.buscarPorAvaliacaoEAluno(id, alunoId);
    }

    @GetMapping("/aluno/{email}")
    public List<Avaliacao> listarAvaliacoesPorAluno(@PathVariable String email) throws SQLException
    {
        return avaliacaoDAO.buscarAvaliacoesPorAluno(email);
    }
}
