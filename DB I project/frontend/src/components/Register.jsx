import React, { useState } from 'react';
import axios from 'axios';

export default function Register() {
    const [nome, setNome] = useState('');
    const [email, setEmail] = useState('');
    const [senha, setSenha] = useState('');
    const [tipo, setTipo] = useState('aluno');

    const handleSubmit = async (e) => {
        e.preventDefault();
        try {
            await axios.post('http://localhost:8080/usuarios', {
                nome, email, senha, tipo
            });
            alert('Cadastro realizado com sucesso!');
        } catch (error) {
            alert('Erro ao registrar.');
        }
    };

    return (
        <form onSubmit={handleSubmit} className="form-container">
            <h2 className="form-title">Registro</h2>

            <input
                type="text"
                value={nome}
                onChange={(e) => setNome(e.target.value)}
                placeholder="Nome"
                required
                className="form-input"
            />
            <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Email"
                required
                className="form-input"
            />
            <input
                type="password"
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                placeholder="Senha"
                required
                className="form-input"
            />
            <select
                value={tipo}
                onChange={(e) => setTipo(e.target.value)}
                className="form-select"
            >
                <option value="aluno">Aluno</option>
                <option value="professor">Professor</option>
            </select>
            <button type="submit" className="form-button">Registrar</button>
        </form>
    );
}
