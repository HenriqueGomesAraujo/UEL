const TabelaMediaAvaliacoes = ({ avaliacoes }) => {
    return (
        <div className="card">
            <h2>Média das Avaliações</h2>
            <table>
                <thead>
                <tr>
                    <th>Avaliação</th>
                    <th>Média</th>
                </tr>
                </thead>
                <tbody>
                {avaliacoes.map((av, i) => (
                    <tr key={i}>
                        <td>{av.titulo}</td>
                        <td>{av.media.toFixed(2)}</td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
};

export default TabelaMediaAvaliacoes;
