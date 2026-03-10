import { useEffect, useState } from "react";
import axios from "axios";

export default function DisciplinaManager({ professor }) {
    const [disciplinas, setDisciplinas] = useState([]);
    const [novaDisciplina, setNovaDisciplina] = useState("");
    const [emailAluno, setEmailAluno] = useState("");
    const [disciplinaSelecionada, setDisciplinaSelecionada] = useState(null);

    useEffect(() => {
        axios.get(`http://localhost:8080/disciplinas/professor/${professor.email}`)
            .then(res => setDisciplinas(res.data));
    }, [professor]);

    const criarDisciplina = () => {
        if (!novaDisciplina.trim()) return;

        axios.post("http://localhost:8080/disciplinas", {
            nome: novaDisciplina,
            idProfessor: professor.email
        }).then(() => {
            setNovaDisciplina("");
            return axios.get(`http://localhost:8080/disciplinas/professor/${professor.email}`);
        }).then(res => setDisciplinas(res.data));
    };

    const adicionarAluno = () => {
        if (!emailAluno.trim()) return;

        axios.post(`http://localhost:8080/disciplinas/${disciplinaSelecionada}/alunos`, {
            emailAluno
        }).then(() => {
            alert("Aluno adicionado!");
            setEmailAluno("");
        });
    };

    return (
        <div className="disciplina-container">
            <h2 className="titulo">Gerenciar Disciplinas</h2>

            <div className="form-inline">
                <input
                    type="text"
                    value={novaDisciplina}
                    onChange={e => setNovaDisciplina(e.target.value)}
                    placeholder="Nome da nova disciplina"
                    className="input"
                />
                <button onClick={criarDisciplina} className="botao">
                    Criar
                </button>
            </div>

            <h3 className="subtitulo">Suas Disciplinas</h3>
            <ul className="lista-disciplinas">
                {disciplinas.map(d => (
                    <li key={d.id} className="item-disciplina">
                        <span>{d.nome}</span>
                        <button
                            className="botao-secundario"
                            onClick={() => setDisciplinaSelecionada(d.id)}
                        >
                            Adicionar Aluno
                        </button>
                    </li>
                ))}
            </ul>

            {disciplinaSelecionada && (
                <div className="adicionar-aluno">
                    <h4>Adicionar Aluno à disciplina #{disciplinaSelecionada}</h4>
                    <div className="form-inline">
                        <input
                            type="email"
                            placeholder="Email do aluno"
                            value={emailAluno}
                            onChange={e => setEmailAluno(e.target.value)}
                            className="input"
                        />
                        <button onClick={adicionarAluno} className="botao">
                            Adicionar
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}
