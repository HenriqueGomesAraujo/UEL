package br.com.seuapp.model;

public class NotaAvaliacao {
    private String titulo;
    private double nota;

    public NotaAvaliacao(String titulo, double nota) {
        this.titulo = titulo;
        this.nota = nota;
    }

    public String getTitulo() {
        return titulo;
    }

    public double getNota() {
        return nota;
    }
}
