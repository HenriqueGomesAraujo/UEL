package br.com.seuapp.controller;

import br.com.seuapp.dao.CorrigeDAO;
import br.com.seuapp.model.Corrige;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/corrige")
@CrossOrigin(origins = "*")
public class CorrigeController
{
    private final CorrigeDAO dao = new CorrigeDAO();

    @PostMapping
    public ResponseEntity<?> salvarOuAtualizarNota(@RequestBody Corrige corrige)
    {
        try
        {
            dao.salvarOuAtualizar(corrige);
            return ResponseEntity.ok().build();
        }

        catch (Exception e)
        {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Erro ao salvar nota.");
        }
    }
}