package br.com.seuapp.model;

public class Corrige
{
    private String idProfessor;
    private String idAluno;
    private int idAvaliacao;
    private int idQuestao;
    private Double nota;

    public Corrige()
    {
    }

    public Corrige(String idProfessor, String idAluno, int idAvaliacao, int idQuestao, Double nota)
    {
        this.idProfessor = idProfessor;
        this.idAluno = idAluno;
        this.idAvaliacao = idAvaliacao;
        this.idQuestao = idQuestao;
        this.nota = nota;
    }

    public String getIdProfessor()
    {
        return idProfessor;
    }
    public void setIdProfessor(String idProfessor)
    {
        this.idProfessor = idProfessor;
    }

    public String getIdAluno()
    {
        return idAluno;
    }
    public void setIdAluno(String idAluno)
    {
        this.idAluno = idAluno;
    }

    public int getIdAvaliacao()
    {
        return idAvaliacao;
    }
    public void setIdAvaliacao(int idAvaliacao)
    {
        this.idAvaliacao = idAvaliacao;
    }

    public int getIdQuestao()
    {
        return idQuestao;
    }
    public void setIdQuestao(int idQuestao)
    {
        this.idQuestao = idQuestao;
    }

    public Double getNota()
    {
        return nota;
    }
    public void setNota(Double nota)
    {
        this.nota = nota;
    }
}