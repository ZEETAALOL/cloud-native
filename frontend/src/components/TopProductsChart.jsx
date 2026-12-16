import { useEffect, useState } from 'react';
import { Doughnut } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  ArcElement,
  Tooltip,
  Legend
} from 'chart.js';

ChartJS.register(ArcElement, Tooltip, Legend);

const TopProductsChart = ({ data }) => {
  const [chartData, setChartData] = useState(null);

  useEffect(() => {
    if (data && data.length > 0) {
      const colors = [
        'rgba(255, 99, 132, 0.6)',
        'rgba(54, 162, 235, 0.6)',
        'rgba(255, 206, 86, 0.6)',
        'rgba(75, 192, 192, 0.6)',
        'rgba(153, 102, 255, 0.6)',
        'rgba(255, 159, 64, 0.6)',
        'rgba(199, 199, 199, 0.6)',
        'rgba(83, 102, 255, 0.6)',
        'rgba(255, 99, 255, 0.6)',
        'rgba(99, 255, 132, 0.6)'
      ];

      setChartData({
        labels: data.map(p => p.productName),
        datasets: [
          {
            label: 'Revenue ($)',
            data: data.map(p => p.revenue),
            backgroundColor: colors.slice(0, data.length),
            borderColor: colors.slice(0, data.length).map(c => c.replace('0.6', '1')),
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
        position: 'right',
        labels: {
          boxWidth: 15,
          font: {
            size: 11
          }
        }
      },
      title: {
        display: true,
        text: 'Top 10 Productos Más Vendidos',
        font: {
          size: 16
        }
      },
      tooltip: {
        callbacks: {
          label: function(context) {
            const product = data[context.dataIndex];
            return [
              `${product.productName}`,
              `Cantidad: ${product.quantity}`,
              `Revenue: $${product.revenue.toLocaleString('es-CL')}`
            ];
          }
        }
      }
    }
  };

  if (!chartData) {
    return <div className="text-center p-4">Cargando top productos...</div>;
  }

  if (data.length === 0) {
    return (
      <div className="text-center p-4">
        <p>No hay datos de productos disponibles</p>
      </div>
    );
  }

  return (
    <div style={{ height: '350px' }}>
      <Doughnut data={chartData} options={options} />
    </div>
  );
};

export default TopProductsChart;
