import React, { useState, useEffect } from "react";
import AvaliacaoAnswer from "./components/AvaliacaoAnswer";
import AvaliacaoForm from "./components/AvaliacaoForm";
import QuestaoForm from "./components/QuestaoForm";
import Login from "./components/Login";
import Register from "./components/Register";
import CorrigirAvaliacoes from "./components/CorrigirAvaliacoes";
import DisciplinaManager from "./components/DisciplinaManager";
import BoletimView from "./components/BoletimView";
import PainelProfessor from "./components/PainelProfessor";
import axios from "axios";
import "./App.css";

const App = () => {
    const [usuario, setUsuario] = useState(() => {
        const saved = localStorage.getItem("usuario");
        return saved ? JSON.parse(saved) : null;
    });

    const [pagina, setPagina] = useState(usuario ? "realizar" : "login");
    const [avaliacoes, setAvaliacoes] = useState([]);
    const [avaliacaoSelecionada, setAvaliacaoSelecionada] = useState(null);

    useEffect(() => {
        if (usuario?.tipo === "aluno" && pagina === "realizar") {
            axios
                .get(`http://localhost:8080/avaliacoes/aluno/${usuario.email}`)
                .then(response => {
                    setAvaliacoes(response.data);
                })
                .catch(error => console.error("Erro ao buscar avaliações", error));
        }
    }, [usuario, pagina]);

    const handleLogin = (user) => {
        setUsuario(user);
        localStorage.setItem("usuario", JSON.stringify(user));
        setPagina("realizar");
    };

    const handleLogout = () => {
        setUsuario(null);
        localStorage.removeItem("usuario");
        setPagina("login");
    };

    const renderPagina = () => {
        if (!usuario) {
            if (pagina === "register") return <Register />;
            return <Login onLogin={handleLogin} />;
        }

        switch (pagina) {
            case "realizar":
                if (usuario.tipo !== "aluno") return <p>Professores não podem realizar avaliações.</p>;

                return !avaliacaoSelecionada ? (
                    <div>
                        <h2>Escolha uma avaliação</h2>
                        <ul>
                            {avaliacoes.map(av => (
                                <li key={av.id}>
                                    <button className="nav-button" onClick={() => setAvaliacaoSelecionada(av)}>
                                        {av.titulo}
                                    </button>
                                </li>
                            ))}
                        </ul>
                    </div>
                ) : (
                    <AvaliacaoAnswer
                        avaliacao={avaliacaoSelecionada}
                        voltar={() => setAvaliacaoSelecionada(null)}
                    />
                );

            case "boletim":
                return <BoletimView usuario={usuario} />;

            case "criarAvaliacao":
                return usuario.tipo === "professor" ? <AvaliacaoForm /> : <p>Você não tem permissão.</p>;

            case "criarQuestao":
                return usuario.tipo === "professor" ? <QuestaoForm /> : <p>Você não tem permissão.</p>;

            case "corrigirAvaliacoes":
                return usuario.tipo === "professor" ? <CorrigirAvaliacoes /> : <p>Você não tem permissão.</p>;

            case "gerenciarDisciplinas":
                return usuario.tipo === "professor" ? <DisciplinaManager professor={usuario} /> : <p>Você não tem permissão.</p>;

            case "painel":
                return usuario.tipo === "professor" ? <PainelProfessor professor={usuario} /> : <p>Você não tem permissão.</p>;

            default:
                return <p>Página não encontrada.</p>;
        }
    };

    return (
        <div className="app-container">
            <nav className="navbar">
                {usuario ? (
                    <>
                        <div className="nav-left">
                            {usuario.tipo === "aluno" && (
                                <>
                                    <button className="nav-button" onClick={() => { setPagina("realizar"); setAvaliacaoSelecionada(null); }}>
                                        Realizar Avaliação
                                    </button>
                                    <button className="nav-button" onClick={() => setPagina("boletim")}>
                                        Boletim
                                    </button>
                                </>
                            )}

                            {usuario.tipo === "professor" && (
                                <>
                                    <button className="nav-button" onClick={() => setPagina("corrigirAvaliacoes")}>
                                        Dar Nota
                                    </button>
                                    <button className="nav-button" onClick={() => setPagina("gerenciarDisciplinas")}>
                                        Disciplinas
                                    </button>
                                    <button className="nav-button" onClick={() => setPagina("criarAvaliacao")}>
                                        Criar Avaliação
                                    </button>
                                    <button className="nav-button" onClick={() => setPagina("criarQuestao")}>
                                        Criar Questão
                                    </button>
                                    <button className="nav-button" onClick={() => setPagina("painel")}>
                                        Painel
                                    </button>
                                </>
                            )}
                        </div>

                        <div className="user-info">
                            <span>{usuario.nome} ({usuario.tipo})</span>
                            <button className="logout-button" onClick={handleLogout}>Sair</button>
                        </div>
                    </>
                ) : (
                    <div className="nav-left">
                        <button className="nav-button" onClick={() => setPagina("login")}>
                            Login
                        </button>
                        <button className="nav-button" onClick={() => setPagina("register")}>
                            Registrar
                        </button>
                    </div>
                )}
            </nav>

            <main className="main-content">
                {renderPagina()}
            </main>
        </div>
    );
};

export default App;
