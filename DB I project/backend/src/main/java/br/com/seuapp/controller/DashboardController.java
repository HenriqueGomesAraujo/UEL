package br.com.seuapp.controller;

import br.com.seuapp.model.MediaAluno;
import br.com.seuapp.model.AvaliacaoMedia;
import br.com.seuapp.model.Disciplina;
import br.com.seuapp.dao.DisciplinaDAO;
import br.com.seuapp.model.Questao;
import br.com.seuapp.dao.QuestaoDAO;
import br.com.seuapp.service.AvaliacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.*;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private AvaliacaoService avaliacaoService;
    @Autowired
    private DisciplinaDAO disciplinaDAO;
    @Autowired
    private QuestaoDAO questaoDAO;

    @GetMapping("/notas-alunos")
    public Map<String, Object> getNotasAlunos(@RequestParam String idDisciplina) {
        List<MediaAluno> alunos = avaliacaoService.getNotasAlunos(idDisciplina);
        double mediaTurma = alunos.stream().mapToDouble(MediaAluno::getMedia).average().orElse(0);

        Map<String, Object> response = new HashMap<>();
        response.put("alunos", alunos);
        response.put("mediaTurma", mediaTurma);
        return response;
    }


    @GetMapping("/distribuicao-questao")
    public List<Integer> getDistribuicaoNotasQuestao(@RequestParam Long idQuestao) {
        return avaliacaoService.calcularDistribuicao(idQuestao);
    }

    @GetMapping("/medias-avaliacoes")
    public List<AvaliacaoMedia> getMediasAvaliacoes(@RequestParam String idDisciplina) {
        return avaliacaoService.getMediasPorAvaliacao(idDisciplina);
    }

    @GetMapping("/disciplinas")
    public List<Disciplina> getDisciplinas(@RequestParam String emailProfessor) throws SQLException {
        return disciplinaDAO.listarPorProfessor(emailProfessor);
    }

    @GetMapping("/questoes")
    public List<Questao> getQuestoes(@RequestParam Long idDisciplina) {
        return questaoDAO.listarPorDisciplina(idDisciplina);
    }


}
