import { useEffect, useState } from "react";
import axios from "axios";

export default function CorrigirAvaliacoes() {
    const [avaliacoes, setAvaliacoes] = useState([]);
    const [alunos, setAlunos] = useState([]);
    const [avaliacaoSelecionada, setAvaliacaoSelecionada] = useState(null);
    const [alunoSelecionado, setAlunoSelecionado] = useState("");
    const [respostas, setRespostas] = useState([]);
    const usuario = JSON.parse(localStorage.getItem("usuario"));

    useEffect(() => {
        axios.get("http://localhost:8080/avaliacoes")
            .then((res) => setAvaliacoes(res.data));
    }, []);

    const handleSelecionarAvaliacao = (e) => {
        const id = e.target.value;
        setAvaliacaoSelecionada(id);
        setAlunoSelecionado("");
        setRespostas([]);
        axios.get(`http://localhost:8080/avaliacoes/${id}/alunos`)
            .then((res) => setAlunos(res.data));
    };

    const handleSelecionarAluno = (e) => {
        const id = e.target.value;
        setAlunoSelecionado(id);
        axios.get(`http://localhost:8080/avaliacoes/${avaliacaoSelecionada}/respostas/${id}`)
            .then((res) => setRespostas(res.data));
    };

    const handleNotaChange = (index, novaNota) => {
        const novas = [...respostas];
        novas[index].notaObtida = parseFloat(novaNota);
        setRespostas(novas);
    };

    const handleSalvarTodasNotas = () => {
        const promises = respostas.map((resposta) => {
            const payload = {
                idProfessor: usuario.email,
                idAluno: resposta.idAluno,
                idAvaliacao: resposta.idAvaliacao,
                idQuestao: resposta.idQuestao,
                nota: resposta.notaObtida,
            };
            return axios.post("http://localhost:8080/corrige", payload);
        });

        Promise.all(promises)
            .then(() => alert("Todas as notas foram salvas com sucesso!"))
            .catch(() => alert("Erro ao salvar uma ou mais notas."));
    };

    return (
        <div className="corrigir-container">
            <h2 className="corrigir-titulo">Corrigir Avaliações</h2>

            <select onChange={handleSelecionarAvaliacao} className="corrigir-select">
                <option value="">Selecione uma avaliação</option>
                {avaliacoes.map((a) => (
                    <option key={a.id} value={a.id}>
                        {a.titulo}
                    </option>
                ))}
            </select>

            {alunos.length > 0 && (
                <select onChange={handleSelecionarAluno} className="corrigir-select">
                    <option value="">Selecione um aluno</option>
                    {alunos.map((email) => (
                        <option key={email} value={email}>
                            {email}
                        </option>
                    ))}
                </select>
            )}

            {respostas.map((r, index) => (
                <div key={r.idQuestao} className="resposta-box">
                    <p><strong>Questão {r.idQuestao}</strong> (vale {r.valorQuestao})</p>
                    <p className="resposta-label">Resposta:</p>
                    <p className="resposta-texto">{r.texto}</p>
                    <div className="nota-container">
                        <label>Nota:</label>
                        <input
                            type="number"
                            step="0.1"
                            value={r.notaObtida ?? ""}
                            onChange={(e) => handleNotaChange(index, e.target.value)}
                            className="nota-input"
                        />
                    </div>
                </div>
            ))}

            {respostas.length > 0 && (
                <div className="salvar-todas-container">
                    <button onClick={handleSalvarTodasNotas} className="botao-salvar-todas">
                        Salvar Todas as Notas
                    </button>
                </div>
            )}
        </div>
    );
}
