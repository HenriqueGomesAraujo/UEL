package br.com.seuapp.controller;

import br.com.seuapp.dao.BoletimDAO;
import br.com.seuapp.model.Boletim;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/boletim")
@CrossOrigin(origins = "*")
public class BoletimController {

    private final BoletimDAO boletimDAO = new BoletimDAO();

    @GetMapping("/aluno/{email}")
    public List<Boletim> getBoletimDoAluno(@PathVariable String email) {
        return boletimDAO.gerarBoletimPorAluno(email);
    }
}
