import React, { useEffect, useState } from "react";
import axios from "axios";

const BoletimView = ({ usuario }) => {
    const [boletim, setBoletim] = useState([]);

    useEffect(() => {
        if (usuario?.email) {
            axios.get(`http://localhost:8080/boletim/aluno/${usuario.email}`)
                .then(response => setBoletim(response.data))
                .catch(err => console.error("Erro ao carregar boletim", err));
        }
    }, [usuario]);

    return (
        <div className="boletim-container">
            <h2 className="boletim-titulo">Boletim de {usuario.nome}</h2>
            {boletim.map(b => (
                <div key={b.disciplina} className="boletim-disciplina">
                    <h3 className="disciplina-nome">{b.disciplina}</h3>
                    <ul className="avaliacoes-lista">
                        {b.avaliacoes.map((av, idx) => (
                            <li key={idx} className="avaliacao-item">
                                {av.titulo} — <span className="nota">Nota: {av.nota.toFixed(2)}</span>
                            </li>
                        ))}
                    </ul>
                </div>
            ))}
        </div>
    );
};

export default BoletimView;
