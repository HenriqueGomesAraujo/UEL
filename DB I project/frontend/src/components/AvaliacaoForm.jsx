import React, { useEffect, useState } from 'react';
import axios from 'axios';

function AvaliacaoForm() {
    const [titulo, setTitulo] = useState('');
    const [descricao, setDescricao] = useState('');
    const [questoes, setQuestoes] = useState([]);
    const [selecionadas, setSelecionadas] = useState([]);
    const [disciplinas, setDisciplinas] = useState([]);
    const [disciplinaSelecionada, setDisciplinaSelecionada] = useState('');

    const usuario = JSON.parse(localStorage.getItem('usuarioLogado'));
    const emailProfessor = usuario?.email;

    useEffect(() => {
        axios.get('http://localhost:8080/questoes')
            .then(res => setQuestoes(res.data))
            .catch(err => console.error('Erro ao carregar questões:', err));

        if (emailProfessor) {
            axios.get(`http://localhost:8080/disciplinas/professor/${emailProfessor}`)
                .then(res => setDisciplinas(res.data))
                .catch(err => console.error('Erro ao carregar disciplinas:', err));
        }
    }, [emailProfessor]);

    const toggleQuestao = (id) => {
        setSelecionadas(prev =>
            prev.includes(id) ? prev.filter(qid => qid !== id) : [...prev, id]
        );
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        const payload = {
            titulo,
            descricao,
            questoes: selecionadas,
            idDisciplina: parseInt(disciplinaSelecionada)
        };

        try {
            await axios.post('http://localhost:8080/avaliacoes', payload);
            alert('Avaliação criada com sucesso!');
            setTitulo('');
            setDescricao('');
            setSelecionadas([]);
            setDisciplinaSelecionada('');
        } catch (error) {
            console.error('Erro ao criar avaliação:', error);
            if (error.response?.data) {
                alert(`Erro: ${error.response.data.message}`);
            } else {
                alert('Erro ao criar avaliação. Veja o console.');
            }
        }
    };

    return (
        <form onSubmit={handleSubmit} className="avaliacao-form">
            <h2 className="form-title">Criar Nova Avaliação</h2>

            <div className="form-group">
                <label>Disciplina:</label><br />
                <select
                    value={disciplinaSelecionada}
                    onChange={e => setDisciplinaSelecionada(e.target.value)}
                    required
                    className="form-select"
                >
                    <option value="">Selecione...</option>
                    {disciplinas.map(d => (
                        <option key={d.id} value={d.id}>{d.nome}</option>
                    ))}
                </select>
            </div>

            <div className="form-group">
                <label>Título:</label><br />
                <input
                    type="text"
                    value={titulo}
                    onChange={e => setTitulo(e.target.value)}
                    required
                    className="form-input"
                />
            </div>

            <div className="form-group">
                <label>Descrição:</label><br />
                <textarea
                    value={descricao}
                    onChange={e => setDescricao(e.target.value)}
                    required
                    className="form-textarea"
                />
            </div>

            <div className="form-group">
                <label>Questões:</label><br />
                <div className="questoes-list">
                    {questoes.map(q => (
                        <div key={q.id} className="questao-item">
                            <label>
                                <input
                                    type="checkbox"
                                    checked={selecionadas.includes(q.id)}
                                    onChange={() => toggleQuestao(q.id)}
                                />
                                <span> ({q.tipo}) {q.texto}</span>
                            </label>
                        </div>
                    ))}
                </div>
            </div>

            <button type="submit" className="btn-submit">Salvar Avaliação</button>
        </form>
    );
}

export default AvaliacaoForm;
