package br.com.seuapp.model;

import java.util.List;

public class Avaliacao
{
    private Long id;
    private String titulo;
    private String descricao;
    private List<Long> questoes;
    private List<Questao> questoesDetalhadas;
    private List<Long> usuarios;
    private List<Usuario> usuariosDetalhados;
    private int idDisciplina;

    public int getIdDisciplina()
    {
        return idDisciplina;
    }
    public void setIdDisciplina(int idDisciplina)
    {
        this.idDisciplina = idDisciplina;
    }

    public Long getId()
    {
        return id;
    }
    public void setId(Long id)
    {
        this.id = id;
    }

    public String getTitulo()
    {
        return titulo;
    }
    public void setTitulo(String titulo)
    {
        this.titulo = titulo;
    }

    public String getDescricao()
    {
        return descricao;
    }
    public void setDescricao(String descricao)
    {
        this.descricao = descricao;
    }

    public List<Long> getQuestoes()
    {
        return questoes;
    }
    public void setQuestoes(List<Long> questoes)
    {
        this.questoes = questoes;
    }

    public List<Questao> getQuestoesDetalhadas()
    {
        return questoesDetalhadas;
    }
    public void setQuestoesDetalhadas(List<Questao> questoesDetalhadas)
    {
        this.questoesDetalhadas = questoesDetalhadas;
    }

    public List<Long> getUsuarios()
    {
        return usuarios;
    }
    public void setUsuarios(List<Long> usuarios)
    {
        this.usuarios = usuarios;
    }

    public List<Usuario> getUsuariosDetalhados()
    {
        return usuariosDetalhados;
    }
    public void setUsuariosDetalhados(List<Usuario> usuariosDetalhados)
    {
        this.usuariosDetalhados = usuariosDetalhados;
    }
}