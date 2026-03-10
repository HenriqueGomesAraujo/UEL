package br.com.seuapp.controller;

import br.com.seuapp.dao.DisciplinaDAO;
import br.com.seuapp.model.Disciplina;
import org.springframework.web.bind.annotation.*;
import java.sql.SQLException;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/disciplinas")
@CrossOrigin(origins = "http://localhost:3000")
public class DisciplinaController
{
    private final DisciplinaDAO dao = new DisciplinaDAO();

    @PostMapping
    public void criar(@RequestBody Disciplina disciplina) throws SQLException
    {
        dao.criar(disciplina);
    }

    @GetMapping("/professor/{email}")
    public List<Disciplina> listarPorProfessor(@PathVariable String email) throws SQLException
    {
        return dao.listarPorProfessor(email);
    }

    @PostMapping("/{idDisciplina}/alunos")
    public void adicionarAluno(@PathVariable int idDisciplina, @RequestBody Map<String, String> body) throws SQLException
    {
        dao.adicionarAluno(idDisciplina, body.get("emailAluno"));
    }

    @GetMapping("/{idDisciplina}/alunos")
    public List<String> listarAlunos(@PathVariable int idDisciplina) throws SQLException
    {
        return dao.listarAlunosPorDisciplina(idDisciplina);
    }
}