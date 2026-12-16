import { useEffect, useState } from 'react';
import { Bar } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
} from 'chart.js';

ChartJS.register(
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend
);

const LeadTimeChart = ({ data }) => {
  const [chartData, setChartData] = useState(null);

  useEffect(() => {
    if (data) {
      setChartData({
        labels: ['Promedio', 'Mínimo', 'Máximo'],
        datasets: [
          {
            label: 'Lead Time (minutos)',
            data: [
              data.averageLeadTimeMinutes || 0,
              data.minLeadTimeMinutes || 0,
              data.maxLeadTimeMinutes || 0
            ],
            backgroundColor: [
              'rgba(54, 162, 235, 0.6)',
              'rgba(75, 192, 192, 0.6)',
              'rgba(255, 99, 132, 0.6)'
            ],
            borderColor: [
              'rgb(54, 162, 235)',
              'rgb(75, 192, 192)',
              'rgb(255, 99, 132)'
            ],
            borderWidth: 2
          }
        ]
      });
    }
  }, [data]);

  const options = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        display: false
      },
      title: {
        display: true,
        text: 'Lead Time de Pedidos',
        font: {
          size: 16
        }
      },
      tooltip: {
        callbacks: {
          label: function(context) {
            return `${context.parsed.y.toFixed(1)} minutos`;
          }
        }
      }
    },
    scales: {
      y: {
        beginAtZero: true,
        title: {
          display: true,
          text: 'Tiempo (minutos)'
        }
      }
    }
  };

  if (!chartData) {
    return <div className="text-center p-4">Cargando datos de lead time...</div>;
  }

  return (
    <div style={{ height: '300px' }}>
      <Bar data={chartData} options={options} />
      <div className="mt-3 text-center">
        <strong>Pedidos Completados:</strong> {data?.completedOrders || 0}
      </div>
    </div>
  );
};

export default LeadTimeChart;
