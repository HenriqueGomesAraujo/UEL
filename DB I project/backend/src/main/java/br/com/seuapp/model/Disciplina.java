package br.com.seuapp.model;

public class Disciplina
{
    private int id;
    private String nome;
    private String idProfessor;

    public int getId()
    {
        return id;
    }
    public void setId(int id)
    {
        this.id = id;
    }

    public String getNome()
    {
        return nome;
    }
    public void setNome(String nome)
    {
        this.nome = nome;
    }

    public String getIdProfessor()
    {
        return idProfessor;
    }
    public void setIdProfessor(String idProfessor)
    {
        this.idProfessor = idProfessor;
    }
}

