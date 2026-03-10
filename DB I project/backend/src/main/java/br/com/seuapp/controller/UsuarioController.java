package br.com.seuapp.controller;

import br.com.seuapp.dao.AlunoDAO;
import br.com.seuapp.dao.ProfessorDAO;
import br.com.seuapp.dao.UsuarioDAO;
import br.com.seuapp.model.Usuario;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "http://localhost:3000")
public class UsuarioController
{
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final AlunoDAO alunoDAO = new AlunoDAO();
    private final ProfessorDAO professorDAO = new ProfessorDAO();

    @PostMapping
    public void registrar(@RequestBody Usuario usuario)
    {
        usuarioDAO.inserir(usuario);
    }

    @PostMapping("/login")
    public Object login(@RequestBody Usuario usuarioLogin)
    {
        Usuario usuario = usuarioDAO.buscarPorEmail(usuarioLogin.getEmail());

        if (usuario != null && usuario.getSenha().equals(usuarioLogin.getSenha()))
        {
            usuario.setSenha(null);

            if ("aluno".equalsIgnoreCase(usuario.getTipo()))
            {
                return alunoDAO.buscarAlunoPorEmail(usuario.getEmail());
            }
            else if ("professor".equalsIgnoreCase(usuario.getTipo()))
            {
                return professorDAO.buscarProfessorPorEmail(usuario.getEmail());
            }

            return usuario;
        }

        return null;
    }

    @GetMapping
    public List<Usuario> listar()
    {
        return usuarioDAO.listarTodos();
    }
}
