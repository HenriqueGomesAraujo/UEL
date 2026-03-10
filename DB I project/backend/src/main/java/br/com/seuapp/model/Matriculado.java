package br.com.seuapp.model;

public class Matriculado
{
    private int idQuestao;
    private String idAluno;

    public String getIdAluno()
    {
        return idAluno;
    }
    public void setIdAluno(Long idaluno)
    {
        this.idAluno = idAluno;
    }

    public int getIdQuestao()
    {
        return idQuestao;
    }
    public void setIdQuestao(int idquestao)
    {
        this.idQuestao = idQuestao;
    }
}