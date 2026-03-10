package br.com.seuapp.controller;

import br.com.seuapp.dao.MatriculadoDAO;
import br.com.seuapp.model.Aluno;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/disciplinas")
@CrossOrigin(origins = "http://localhost:3000")
public class MatriculadoController
{
    private final MatriculadoDAO dao = new MatriculadoDAO();

    @GetMapping("/{id}/alunos")
    public List<Aluno> listarAlunos(@PathVariable int id)
    {
        return dao.listarAlunosDaDisciplina(id);
    }
}
