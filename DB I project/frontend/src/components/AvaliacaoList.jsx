import React, { useEffect, useState } from 'react';
import axios from 'axios';

function AvaliacaoList() {
    const [avaliacoes, setAvaliacoes] = useState([]);

    useEffect(() => {
        axios.get('http://localhost:8080/avaliacoes')
            .then(res => setAvaliacoes(res.data))
            .catch(err => console.error(err));
    }, []);

    return (
        <div className="avaliacao-list-container">
            <h2 className="avaliacao-list-title">Avaliações Disponíveis</h2>
            {avaliacoes.map(av => (
                <div key={av.id} className="avaliacao-card">
                    <h3 className="avaliacao-card-title">{av.titulo}</h3>
                    <p><strong>Data:</strong> {av.data}</p>
                    <ul className="avaliacao-questoes-list">
                        {av.questoes.map(q => (
                            <li key={q.id}>
                                {q.descricao || q.tipo}
                            </li>
                        ))}
                    </ul>
                </div>
            ))}
        </div>
    );
}

export default AvaliacaoList;
