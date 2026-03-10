import { useEffect, useState } from "react";
import axios from "axios";
import GraficoNotaMedia from "./GraficoNotaMedia";
import DistribuicaoQuestaoPie from "./DistribuicaoQuestaoPie";
import TabelaMediaAvaliacoes from "./TabelaMediaAvaliacoes";

const PainelProfessor = ({ professor }) => {
    const [disciplinas, setDisciplinas] = useState([]);
    const [disciplinaSelecionada, setDisciplinaSelecionada] = useState(null);
    const [questoes, setQuestoes] = useState([]);
    const [questaoSelecionada, setQuestaoSelecionada] = useState(null);

    const [alunos, setAlunos] = useState([]);
    const [mediaTurma, setMediaTurma] = useState(0);
    const [distribuicao, setDistribuicao] = useState([]);
    const [avaliacoes, setAvaliacoes] = useState([]);

    useEffect(() => {
        if (professor?.email) {
            axios.get("http://localhost:8080/dashboard/disciplinas", {
                params: { emailProfessor: professor.email }
            }).then(res => setDisciplinas(res.data))
                .catch(err => console.error("Erro ao buscar disciplinas:", err));
        }
    }, [professor]);

    useEffect(() => {
        if (disciplinaSelecionada) {
            axios.get("http://localhost:8080/dashboard/questoes", {
                params: { idDisciplina: disciplinaSelecionada }
            }).then(res => setQuestoes(res.data))
                .catch(err => console.error("Erro ao buscar questões:", err));

            axios.get("http://localhost:8080/dashboard/notas-alunos", {
                params: { idDisciplina: disciplinaSelecionada }
            }).then(res => {
                setAlunos(res.data.alunos);
                setMediaTurma(res.data.mediaTurma);
            }).catch(err => console.error("Erro ao buscar notas dos alunos:", err));

            axios.get("http://localhost:8080/dashboard/medias-avaliacoes", {
                params: { idDisciplina: disciplinaSelecionada }
            }).then(res => setAvaliacoes(res.data))
                .catch(err => console.error("Erro ao buscar médias de avaliações:", err));
        }
    }, [disciplinaSelecionada]);

    useEffect(() => {
        if (questaoSelecionada) {
            axios.get("http://localhost:8080/dashboard/distribuicao-questao", {
                params: { idQuestao: questaoSelecionada }
            }).then(res => setDistribuicao(res.data))
                .catch(err => console.error("Erro ao buscar distribuição:", err));
        }
    }, [questaoSelecionada]);

    return (
        <div className="painel-container">
            <div className="seletor-container">
                <label>Matéria:</label>
                <select value={disciplinaSelecionada || ""} onChange={e => setDisciplinaSelecionada(e.target.value)}>
                    <option value="">Selecione uma matéria</option>
                    {disciplinas.map(d => (
                        <option key={d.id} value={d.id}>{d.nome}</option>
                    ))}
                </select>

                <label>Questão:</label>
                <select value={questaoSelecionada || ""} onChange={e => setQuestaoSelecionada(e.target.value)}>
                    <option value="">Selecione uma questão</option>
                    {questoes.map(q => (
                        <option key={q.id} value={q.id}>{q.texto}</option>
                    ))}
                </select>
            </div>

            <h2 className="painel-titulo">Notas dos Alunos vs Média da Turma</h2>
            <div className="painel-grafico">
                <GraficoNotaMedia alunos={alunos} mediaTurma={mediaTurma} />
            </div>

            <h2 className="painel-titulo">Distribuição de Notas de Questão</h2>
            <div className="painel-grafico">
                <DistribuicaoQuestaoPie distribuicao={distribuicao} />
            </div>

            <h2 className="painel-titulo">Médias das Avaliações</h2>
            <div className="painel-tabela">
                <TabelaMediaAvaliacoes avaliacoes={avaliacoes} />
            </div>
        </div>
    );
};

export default PainelProfessor;