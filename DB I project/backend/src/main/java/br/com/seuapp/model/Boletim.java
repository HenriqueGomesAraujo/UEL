package br.com.seuapp.model;

import java.util.List;

public class Boletim {
    private String disciplina;
    private List<NotaAvaliacao> avaliacoes;

    public Boletim(String disciplina, List<NotaAvaliacao> avaliacoes) {
        this.disciplina = disciplina;
        this.avaliacoes = avaliacoes;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public List<NotaAvaliacao> getAvaliacoes() {
        return avaliacoes;
    }
}
