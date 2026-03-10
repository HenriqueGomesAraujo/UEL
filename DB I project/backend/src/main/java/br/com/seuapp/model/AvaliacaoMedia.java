package br.com.seuapp.model;

public class AvaliacaoMedia
{
    private String titulo;
    private double media;

    public AvaliacaoMedia(String titulo, double media)
    {
        this.titulo = titulo;
        this.media = media;
    }

    public String getTitulo()
    {
        return titulo;
    }

    public double getMedia()
    {
        return media;
    }
}
