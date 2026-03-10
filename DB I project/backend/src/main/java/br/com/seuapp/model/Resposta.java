package br.com.seuapp.model;

public class Resposta
{
    private String idAluno;
    private int idQuestao;
    private int idAvaliacao;
    private String texto;
    private Double notaObtida;
    private Double valorQuestao;

    public Resposta()
    {
    }

    public Resposta(String idAluno, int idQuestao, int idAvaliacao, String texto)
    {
        this.idAluno = idAluno;
        this.idQuestao = idQuestao;
        this.idAvaliacao = idAvaliacao;
        this.texto = texto;
    }

    public String getIdAluno()
    {
        return idAluno;
    }
    public void setIdAluno(String idAluno)
    {
        this.idAluno = idAluno;
    }

    public int getIdQuestao()
    {
        return idQuestao;
    }
    public void setIdQuestao(int idQuestao)
    {
        this.idQuestao = idQuestao;
    }

    public int getIdAvaliacao()
    {
        return idAvaliacao;
    }
    public void setIdAvaliacao(int idAvaliacao)
    {
        this.idAvaliacao = idAvaliacao;
    }

    public String getTexto()
    {
        return texto;
    }
    public void setTexto(String texto)
    {
        this.texto = texto;
    }

    public Double getNotaObtida()
    {
        return notaObtida;
    }
    public void setNotaObtida(Double notaObtida)
    {
        this.notaObtida = notaObtida;
    }

    public Double getValorQuestao()
    {
        return valorQuestao;
    }
    public void setValorQuestao(Double valorQuestao)
    {
        this.valorQuestao = valorQuestao;
    }
}
