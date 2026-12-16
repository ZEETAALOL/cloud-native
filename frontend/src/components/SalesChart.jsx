import { useEffect, useState } from 'react';
import { Line } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
} from 'chart.js';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  Title,
  Tooltip,
  Legend,
  Filler
);

const SalesChart = ({ data }) => {
  const [chartData, setChartData] = useState(null);

  useEffect(() => {
    if (data) {
      setChartData({
        labels: data.labels || [],
        datasets: [
          {
            label: 'Ventas por Hora ($)',
            data: data.data || [],
            borderColor: 'rgb(75, 192, 192)',
            backgroundColor: 'rgba(75, 192, 192, 0.2)',
            fill: true,
            tension: 0.4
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
        position: 'top',
      },
      title: {
        display: true,
        text: 'Ventas por Hora - Últimas 24 Horas',
        font: {
          size: 16
        }
      },
      tooltip: {
        callbacks: {
          label: function(context) {
            return `Ventas: $${context.parsed.y.toLocaleString('es-CL')}`;
          }
        }
      }
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: {
          callback: function(value) {
            return '$' + value.toLocaleString('es-CL');
          }
        }
      }
    }
  };

  if (!chartData) {
    return <div className="text-center p-4">Cargando datos de ventas...</div>;
  }

  return (
    <div style={{ height: '300px' }}>
      <Line data={chartData} options={options} />
      <div className="mt-3 text-center">
        <div className="row">
          <div className="col-md-6">
            <strong>Total Ventas:</strong> ${data?.totalSales?.toLocaleString('es-CL') || 0}
          </div>
          <div className="col-md-6">
            <strong>Total Pedidos:</strong> {data?.totalOrders || 0}
          </div>
        </div>
      </div>
    </div>
  );
};

export default SalesChart;
