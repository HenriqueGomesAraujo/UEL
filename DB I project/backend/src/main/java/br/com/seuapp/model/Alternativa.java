package br.com.seuapp.model;

public class Alternativa
{
    private Long id;
    private Long idQuestao;
    private String texto;
    private boolean correta;

    public Alternativa()
    {
    }

    public Long getId()
    {
        return id;
    }
    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getIdQuestao()
    {
        return idQuestao;
    }
    public void setIdQuestao(Long idQuestao)
    {
        this.idQuestao = idQuestao;
    }

    public String getTexto()
    {
        return texto;
    }
    public void setTexto(String texto)
    {
        this.texto = texto;
    }

    public boolean isCorreta()
    {
        return correta;
    }

    public void setCorreta(boolean correta)
    {
        this.correta = correta;
    }
}
