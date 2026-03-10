package br.com.seuapp.model;

public class AlunoNota
{
    private String nome;
    private double media;

    public AlunoNota(String nome, double media)
    {
        this.nome = nome;
        this.media = media;
    }

    public String getNome()
    {
        return nome;
    }

    public double getMedia()
    {
        return media;
    }
}
