import React, { useEffect, useState } from "react";
import axios from "axios";

const AvaliacaoAnswer = ({ avaliacao, voltar }) => {
    const [respostas, setRespostas] = useState({});
    const [email, setEmail] = useState("");

    useEffect(() => {
        const usuario = JSON.parse(localStorage.getItem("usuarioLogado"));
        if (usuario?.email) {
            setEmail(usuario.email);
        }
    }, []);

    const handleRespostaChange = (questaoId, texto) => {
        setRespostas({ ...respostas, [questaoId]: texto });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!email) {
            alert("Usuário não autenticado.");
            return;
        }

        try {
            const questoes = avaliacao.questoesDetalhadas || avaliacao.questoes || [];
            for (const questao of questoes) {
                await axios.post("http://localhost:8080/respostas", {
                    idAluno: email,
                    idQuestao: questao.id,
                    idAvaliacao: avaliacao.id,
                    texto: respostas[questao.id] || ""
                });
            }
            alert("Respostas enviadas!");
            voltar();
        } catch (error) {
            console.error("Erro ao enviar respostas:", error);
            alert("Erro ao enviar respostas.");
        }
    };

    const questoes = avaliacao.questoesDetalhadas || avaliacao.questoes || [];

    return (
        <div className="avaliacao-container">
            <h2 className="avaliacao-titulo">{avaliacao.titulo}</h2>
            <form onSubmit={handleSubmit} className="avaliacao-form">
                {questoes.map((questao) => {
                    const tipo = questao.tipo?.toUpperCase();
                    const alternativas = Array.isArray(questao.alternativas) ? questao.alternativas : [];

                    return (
                        <div key={questao.id} className="questao-box">
                            <p className="questao-texto">{questao.texto}</p>

                            {tipo === "DISSERTATIVA" ? (
                                <textarea
                                    className="questao-textarea"
                                    value={respostas[questao.id] || ""}
                                    onChange={(e) =>
                                        handleRespostaChange(questao.id, e.target.value)
                                    }
                                />
                            ) : tipo === "MULTIPLA_ESCOLHA" && alternativas.length > 0 ? (
                                <div className="alternativas-container">
                                    {alternativas.map((alt, index) => (
                                        <label key={index} className="alternativa-label">
                                            <input
                                                type="radio"
                                                name={`questao-${questao.id}`}
                                                value={alt.texto}
                                                checked={respostas[questao.id] === alt.texto}
                                                onChange={() =>
                                                    handleRespostaChange(questao.id, alt.texto)
                                                }
                                            />{" "}
                                            {alt.texto}
                                        </label>
                                    ))}
                                </div>
                            ) : (
                                <div className="erro-questao">
                                    Tipo: {tipo || "N/A"} - Nenhuma alternativa encontrada.
                                </div>
                            )}
                        </div>
                    );
                })}

                <div className="botoes-container">
                    <button type="submit" className="botao botao-enviar">
                        Enviar Respostas
                    </button>
                    <button
                        type="button"
                        className="botao botao-voltar"
                        onClick={voltar}
                    >
                        Voltar
                    </button>
                </div>
            </form>
        </div>
    );
};

export default AvaliacaoAnswer;
