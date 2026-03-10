import React, { useState } from 'react';
import axios from 'axios';

function QuestaoForm() {
    const [texto, setTexto] = useState('');
    const [tipo, setTipo] = useState('DISSERTATIVA');
    const [valor, setValor] = useState(1);
    const [alternativas, setAlternativas] = useState([{ texto: '', correta: false }]);

    const handleSubmit = async (e) => {
        e.preventDefault();

        const questao = {
            texto,
            tipo,
            valor,
            alternativas: tipo === 'MULTIPLA_ESCOLHA' ? alternativas : undefined
        };

        try {
            await axios.post('http://localhost:8080/questoes', questao);
            alert('Questão criada com sucesso!');
            setTexto('');
            setTipo('DISSERTATIVA');
            setValor(1);
            setAlternativas([{ texto: '', correta: false }]);
        } catch (error) {
            console.error(error);
            alert('Erro ao criar questão.');
        }
    };

    const handleAlternativaChange = (index, campo, valor) => {
        const novas = [...alternativas];
        novas[index][campo] = campo === 'correta' ? valor.target.checked : valor.target.value;
        setAlternativas(novas);
    };

    const adicionarAlternativa = () => {
        setAlternativas([...alternativas, { texto: '', correta: false }]);
    };

    return (
        <form onSubmit={handleSubmit} className="questao-form">
            <h2 className="form-title">Criar Questão</h2>

            <div className="form-group">
                <label>Texto da Questão:</label><br />
                <textarea
                    value={texto}
                    onChange={(e) => setTexto(e.target.value)}
                    required
                    className="form-textarea"
                />
            </div>

            <div className="form-group">
                <label>Tipo:</label><br />
                <select
                    value={tipo}
                    onChange={(e) => setTipo(e.target.value)}
                    className="form-select"
                >
                    <option value="DISSERTATIVA">Dissertativa</option>
                    <option value="MULTIPLA_ESCOLHA">Múltipla Escolha</option>
                </select>
            </div>

            <div className="form-group">
                <label>Valor:</label><br />
                <input
                    type="number"
                    value={valor}
                    onChange={(e) => setValor(parseInt(e.target.value))}
                    required
                    className="form-input"
                />
            </div>

            {tipo === 'MULTIPLA_ESCOLHA' && (
                <div className="form-group">
                    <h4>Alternativas</h4>
                    {alternativas.map((alt, index) => (
                        <div key={index} className="alternativa-item">
                            <input
                                type="text"
                                placeholder={`Texto da alternativa ${index + 1}`}
                                value={alt.texto}
                                onChange={(e) => handleAlternativaChange(index, 'texto', e)}
                                required
                                className="form-input"
                            />
                            <label className="checkbox-label">
                                <input
                                    type="checkbox"
                                    checked={alt.correta}
                                    onChange={(e) => handleAlternativaChange(index, 'correta', e)}
                                />
                                Correta
                            </label>
                        </div>
                    ))}
                    <button type="button" onClick={adicionarAlternativa} className="btn-secondary">
                        Adicionar Alternativa
                    </button>
                </div>
            )}

            <button type="submit" className="btn-submit">Salvar Questão</button>
        </form>
    );
}

export default QuestaoForm;
