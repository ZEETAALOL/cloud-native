import { useEffect, useState } from 'react';
import reportService from '../services/report.service';
import SalesChart from '../components/SalesChart';
import LeadTimeChart from '../components/LeadTimeChart';
import TopProductsChart from '../components/TopProductsChart';
import './Reports.css';

const Reports = () => {
  const [salesData, setSalesData] = useState(null);
  const [leadTimeData, setLeadTimeData] = useState(null);
  const [topProductsData, setTopProductsData] = useState([]);
  const [activeStatusData, setActiveStatusData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [lastUpdate, setLastUpdate] = useState(null);
  const [simulatingOrder, setSimulatingOrder] = useState(false);

  const simulateOrder = async () => {
    try {
      setSimulatingOrder(true);
      const response = await fetch('http://localhost:8081/api/orders/simulate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          customerName: 'Cliente Demo ' + Math.floor(Math.random() * 100),
          productName: ['Laptop HP', 'Mouse Logitech', 'Teclado Mecánico', 'Monitor Samsung', 'Webcam HD'][Math.floor(Math.random() * 5)],
          quantity: Math.floor(Math.random() * 5) + 1,
          totalAmount: Math.floor(Math.random() * 500000) + 50000
        })
      });
      
      if (response.ok) {
        alert('✅ Pedido simulado y publicado a Kafka exitosamente!');
        setTimeout(() => loadData(), 2000); // Recargar después de 2 segundos
      }
    } catch (err) {
      alert('❌ Error simulando pedido: ' + err.message);
    } finally {
      setSimulatingOrder(false);
    }
  };

  const loadData = async () => {
    try {
      setLoading(true);
      setError(null);

      const [sales, leadTime, topProducts, activeStatus] = await Promise.all([
        reportService.getSalesData(),
        reportService.getLeadTimeData(),
        reportService.getTopProducts(10),
        reportService.getActiveStatus()
      ]);

      setSalesData(sales);
      setLeadTimeData(leadTime);
      setTopProductsData(topProducts);
      setActiveStatusData(activeStatus);
      setLastUpdate(new Date().toLocaleString('es-CL'));
      setLoading(false);
    } catch (err) {
      console.error('Error cargando datos de reportes:', err);
      setError('Error al cargar los datos. Verifica que el servicio de reportes esté funcionando.');
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();

    // Auto-refresh cada 10 segundos
    const interval = setInterval(() => {
      loadData();
    }, 10000);

    return () => clearInterval(interval);
  }, []);

  if (loading && !salesData) {
    return (
      <div className="container mt-5">
        <div className="text-center">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Cargando...</span>
          </div>
          <p className="mt-3">Cargando reportería en tiempo real...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="container mt-5">
        <div className="alert alert-danger" role="alert">
          <h4 className="alert-heading">Error</h4>
          <p>{error}</p>
          <button className="btn btn-primary" onClick={loadData}>
            Reintentar
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="container-fluid reports-container">
      <div className="row mb-4">
        <div className="col-12">
          <div className="d-flex justify-content-between align-items-center">
            <h2>📊 Reportería en Tiempo Real (Kafka Streaming)</h2>
            <div>
              <button 
                className="btn btn-sm btn-success me-2" 
                onClick={simulateOrder}
                disabled={simulatingOrder}
              >
                {simulatingOrder ? '⏳ Simulando...' : '🛒 Simular Pedido'}
              </button>
              <button className="btn btn-sm btn-outline-primary me-2" onClick={loadData}>
                🔄 Actualizar
              </button>
              {lastUpdate && (
                <span className="badge bg-info">
                  Última actualización: {lastUpdate}
                </span>
              )}
            </div>
          </div>
        </div>
      </div>

      {/* KPIs Cards */}
      <div className="row mb-4">
        <div className="col-md-3">
          <div className="card kpi-card">
            <div className="card-body">
              <h6 className="card-subtitle mb-2 text-muted">Total Ventas</h6>
              <h3 className="card-title">${salesData?.totalSales?.toLocaleString('es-CL') || 0}</h3>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card kpi-card">
            <div className="card-body">
              <h6 className="card-subtitle mb-2 text-muted">Total Pedidos</h6>
              <h3 className="card-title">{salesData?.totalOrders || 0}</h3>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card kpi-card">
            <div className="card-body">
              <h6 className="card-subtitle mb-2 text-muted">Lead Time Promedio</h6>
              <h3 className="card-title">
                {leadTimeData?.averageLeadTimeMinutes?.toFixed(1) || 0} min
              </h3>
            </div>
          </div>
        </div>
        <div className="col-md-3">
          <div className="card kpi-card">
            <div className="card-body">
              <h6 className="card-subtitle mb-2 text-muted">Pedidos Activos</h6>
              <h3 className="card-title">{activeStatusData?.totalActiveOrders || 0}</h3>
            </div>
          </div>
        </div>
      </div>

      {/* Gráfico de Ventas */}
      <div className="row mb-4">
        <div className="col-12">
          <div className="card">
            <div className="card-body">
              <SalesChart data={salesData} />
            </div>
          </div>
        </div>
      </div>

      {/* Lead Time y Top Productos */}
      <div className="row mb-4">
        <div className="col-md-6">
          <div className="card">
            <div className="card-body">
              <LeadTimeChart data={leadTimeData} />
            </div>
          </div>
        </div>
        <div className="col-md-6">
          <div className="card">
            <div className="card-body">
              <TopProductsChart data={topProductsData} />
            </div>
          </div>
        </div>
      </div>

      {/* Estados Activos */}
      {activeStatusData && Object.keys(activeStatusData.statusCounts || {}).length > 0 && (
        <div className="row mb-4">
          <div className="col-12">
            <div className="card">
              <div className="card-body">
                <h5 className="card-title">Estados de Pedidos Activos</h5>
                <div className="row">
                  {Object.entries(activeStatusData.statusCounts).map(([status, count]) => (
                    <div key={status} className="col-md-3 mb-3">
                      <div className="status-badge">
                        <span className={`badge bg-${getStatusColor(status)} fs-6`}>
                          {status}: {count}
                        </span>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Info Footer */}
      <div className="row">
        <div className="col-12">
          <div className="alert alert-info" role="alert">
            <strong>ℹ️ Datos en Tiempo Real:</strong> Estos gráficos se actualizan automáticamente cada 10 segundos 
            consumiendo eventos de Kafka publicados por el microservicio de pedidos.
          </div>
        </div>
      </div>
    </div>
  );
};

const getStatusColor = (status) => {
  const colors = {
    'PENDING': 'warning',
    'PROCESSING': 'info',
    'COMPLETED': 'success',
    'CANCELLED': 'danger',
    'EN_PREPARACIÓN': 'primary',
    'DESPACHADO': 'secondary'
  };
  return colors[status] || 'secondary';
};

export default Reports;
