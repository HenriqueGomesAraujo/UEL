package br.com.seuapp.model;

import java.util.List;

public class Questao
{
    private Long id;
    private String texto;
    private String tipo;
    private Integer valor;
    private List<Alternativa> alternativas;

    public Questao()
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

    public String getTexto()
    {
        return texto;
    }
    public void setTexto(String texto)
    {
        this.texto = texto;
    }

    public String getTipo()
    {
        return tipo;
    }
    public void setTipo(String tipo)
    {
        this.tipo = tipo;
    }

    public Integer getValor()
    {
        return valor;
    }
    public void setValor(Integer valor)
    {
        this.valor = valor;
    }

    public List<Alternativa> getAlternativas()
    {
        return alternativas;
    }
    public void setAlternativas(List<Alternativa> alternativas)
    {
        this.alternativas = alternativas;
    }
}
