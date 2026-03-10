package br.com.seuapp.controller;

import br.com.seuapp.dao.QuestaoDAO;
import br.com.seuapp.model.Questao;
import org.springframework.web.bind.annotation.*;
import java.sql.SQLException;
import java.util.List;

@RestController
@RequestMapping("/questoes")
@CrossOrigin(origins = "http://localhost:3000")
public class QuestaoController
{
    private final QuestaoDAO dao = new QuestaoDAO();

    @PostMapping
    public void cadastrar(@RequestBody Questao questao) throws SQLException
    {
        dao.inserir(questao);
    }

    @GetMapping
    public List<Questao> listar() throws SQLException
    {
        return dao.listar();
    }

    @GetMapping("/avaliacoes/{id}")
    public List<Questao> listarPorAvaliacao(@PathVariable("id") Long idAvaliacao)
    {
        return dao.listarPorAvaliacao(idAvaliacao);
    }
}
