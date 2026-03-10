package br.com.seuapp.service;

import br.com.seuapp.dao.EstatisticaDAO;
import br.com.seuapp.model.AlunoNota;
import br.com.seuapp.model.AvaliacaoMedia;
import br.com.seuapp.model.MediaAluno;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvaliacaoService {

    @Autowired
    private EstatisticaDAO estatisticaDAO;

    public List<MediaAluno> getNotasAlunos(String idDisciplina) {
        return estatisticaDAO.buscarMediaPorAlunoNaDisciplina(Long.parseLong(idDisciplina));
    }


    public List<Integer> calcularDistribuicao(Long idQuestao) {
        return estatisticaDAO.distribuirNotasPorFaixa(idQuestao);
    }

    public List<AvaliacaoMedia> getMediasPorAvaliacao(String idDisciplina) {
        return estatisticaDAO.buscarMediasPorAvaliacaoDaDisciplina(Long.parseLong(idDisciplina));
    }

}