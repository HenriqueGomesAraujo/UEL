import { Pie } from 'react-chartjs-2';
import { Chart as ChartJS, ArcElement, Tooltip, Legend } from 'chart.js';

ChartJS.register(ArcElement, Tooltip, Legend);

const DistribuicaoQuestaoPie = ({ distribuicao }) => {
    const labels = ['0 - 2', '2 - 4', '4 - 6', '6 - 8', '8 - 10'];
    const cores = ['#5b21b6', '#a855f7', '#fdba74', '#fb7185', '#34d399'];

    const data = {
        labels,
        datasets: [
            {
                data: distribuicao,
                backgroundColor: cores
            }
        ]
    };

    return (
        <div className="grafico-container">
            <h3 className="grafico-titulo">Distribuição de Notas por Questão</h3>
            <Pie data={data} />
        </div>
    );
};

export default DistribuicaoQuestaoPie;