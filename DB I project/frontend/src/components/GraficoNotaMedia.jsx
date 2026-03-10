import { Bar } from 'react-chartjs-2';
import { Chart as ChartJS, BarElement, CategoryScale, LinearScale, Tooltip, Legend } from 'chart.js';

ChartJS.register(BarElement, CategoryScale, LinearScale, Tooltip, Legend);

const GraficoNotaMedia = ({ alunos, mediaTurma }) => {
    const data = {
        labels: alunos.map(a => a.nome || a.emailAluno),
        datasets: [
            {
                label: 'Notas',
                data: alunos.map(a => a.media),
                backgroundColor: '#f87171',
            },
            {
                label: 'Média da Turma',
                data: alunos.map(() => mediaTurma),
                backgroundColor: '#60a5fa',
            }
        ]
    };

    return (
        <div className="grafico-container">
            <h3 className="grafico-titulo">Notas dos Alunos vs. Média da Turma</h3>
            <Bar data={data} options={{ responsive: true }} />
        </div>
    );
};

export default GraficoNotaMedia;