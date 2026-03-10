package br.com.seuapp.controller;

import br.com.seuapp.dao.RespostaDAO;
import br.com.seuapp.model.Resposta;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/respostas")
@CrossOrigin(origins = "*")
public class RespostaController
{
    private final RespostaDAO dao = new RespostaDAO();

    @PostMapping
    public void salvarResposta(@RequestBody Resposta resposta)
    {
        dao.salvar(resposta);
    }
}
