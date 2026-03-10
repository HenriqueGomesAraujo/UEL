import React, { useEffect, useState } from 'react';
import axios from 'axios';

function QuestaoList() {
    const [questoes, setQuestoes] = useState([]);

    useEffect(() => {
        axios.get('http://localhost:8080/questoes')
            .then((response) => setQuestoes(response.data))
            .catch((error) => console.error(error));
    }, []);

    return (
        <div className="questoes-container">
            <h2 className="questoes-titulo">Questões Cadastradas</h2>
            <ul className="questoes-lista">
                {questoes.map((q, index) => (
                    <li key={index} className="questao-item">
                        <p><strong>Tipo:</strong> {q.tipo}</p>
                        <p><strong>Enunciado:</strong> {q.texto}</p>
                    </li>
                ))}
            </ul>
        </div>
    );
}

export default QuestaoList;
