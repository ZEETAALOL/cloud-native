import React, { useState, useEffect } from 'react';
import kafkaService from '../services/kafka.service';
import './KafkaMonitor.css';

const KafkaMonitor = () => {
  const [topics, setTopics] = useState([]);
  const [eventosConsumidos, setEventosConsumidos] = useState([]);
  const [stats, setStats] = useState({ totalEventos: 0, topics: 0 });
  const [loading, setLoading] = useState(false);
  const [mensaje, setMensaje] = useState('');
  const [autoRefresh, setAutoRefresh] = useState(true);

  // Formulario de evento
  const [formData, setFormData] = useState({
    pedidoId: '',
    tipoEvento: 'CREADO',
    monto: '',
    clienteId: '',
    estado: 'PENDIENTE',
    detalles: ''
  });

  useEffect(() => {
    cargarDatos();
    
    if (autoRefresh) {
      const interval = setInterval(cargarDatos, 3000); // Refrescar cada 3 segundos
      return () => clearInterval(interval);
    }
  }, [autoRefresh]);

  const cargarDatos = async () => {
    try {
      const [topicsData, eventosData, statsData] = await Promise.all([
        kafkaService.obtenerTopics(),
        kafkaService.obtenerEventos(50),
        kafkaService.obtenerEstadisticas()
      ]);
      
      setTopics(topicsData);
      setEventosConsumidos(eventosData);
      setStats(statsData);
    } catch (error) {
      console.error('Error cargando datos:', error);
    }
  };

  const handleInputChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value
    });
  };

  const enviarEvento = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMensaje('');

    try {
      const eventoData = {
        ...formData,
        monto: parseFloat(formData.monto)
      };

      const response = await kafkaService.enviarEventoPedido(eventoData);
      
      setMensaje('✅ Evento publicado a pedidos.eventos! Espera unos segundos para verlo procesado...');

      // Recargar eventos después de 2 segundos
      setTimeout(() => {
        cargarDatos();
      }, 2000);

      // Limpiar formulario
      setFormData({
        pedidoId: '',
        tipoEvento: 'CREADO',
        monto: '',
        clienteId: '',
        estado: 'PENDIENTE',
        detalles: ''
      });

    } catch (error) {
      setMensaje('❌ Error al enviar evento: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const enviarAnalytics = async () => {
    setLoading(true);
    setMensaje('');

    try {
      const analyticsData = {
        timestamp: new Date().toISOString(),
        metricas: {
          totalPedidos: Math.floor(Math.random() * 1000),
          ventasHoy: Math.floor(Math.random() * 50000),
          clientesActivos: Math.floor(Math.random() * 500)
        },
        tipo: 'REPORTE_DIARIO'
      };

      await kafkaService.enviarAnalytics(analyticsData, 'analytics-' + Date.now());
      
      setMensaje('✅ Datos de analytics publicados a pedidos.analytics!');

      setTimeout(() => {
        cargarDatos();
      }, 2000);

    } catch (error) {
      setMensaje('❌ Error al enviar analytics: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const simularError = async () => {
    setLoading(true);
    setMensaje('');

    try {
      const mensajeInvalido = {
        tipoError: 'DATOS_INVALIDOS',
        descripcion: 'Simulación de mensaje con error para DLQ',
        timestamp: new Date().toISOString()
      };

      await kafkaService.enviarMensaje('pedidos.dlq', 'error-' + Date.now(), JSON.stringify(mensajeInvalido));
      
      setMensaje('✅ Mensaje de error enviado a pedidos.dlq (Dead Letter Queue)!');

      setTimeout(() => {
        cargarDatos();
      }, 2000);

    } catch (error) {
      setMensaje('❌ Error: ' + error.message);
    } finally {
      setLoading(false);
    }
  };

  const getTopicColor = (topic) => {
    if (topic.includes('eventos')) return '#4caf50';
    if (topic.includes('analytics')) return '#2196f3';
    if (topic.includes('dlq')) return '#f44336';
    return '#9e9e9e';
  };

  const getEstadoBadgeClass = (estado) => {
    if (estado === 'PROCESADO') return 'success';
    if (estado === 'ERROR') return 'error';
    if (estado === 'FALLIDO') return 'failed';
    return 'pending';
  };

  return (
    <div className="kafka-monitor">
      <div className="header">
        <h1>🚀 Monitor Apache Kafka - Pedidos360</h1>
        <div className="stats-bar">
          <div className="stat-item">
            <span className="stat-label">Topics:</span>
            <span className="stat-value">{stats.topics}</span>
          </div>
          <div className="stat-item">
            <span className="stat-label">Eventos Procesados:</span>
            <span className="stat-value">{stats.totalEventos}</span>
          </div>
          <div className="stat-item">
            <label className="auto-refresh">
              <input
                type="checkbox"
                checked={autoRefresh}
                onChange={(e) => setAutoRefresh(e.target.checked)}
              />
              Auto-refresh
            </label>
          </div>
        </div>
      </div>

      {/* Topics disponibles */}
      <div className="topics-section">
        <h2>📋 Topics Configurados</h2>
        <div className="topics-list">
          {topics.length > 0 ? (
            topics.map(topic => (
              <div 
                key={topic} 
                className="topic-card"
                style={{ borderLeft: `4px solid ${getTopicColor(topic)}` }}
              >
                <span className="topic-icon">📂</span>
                <div className="topic-info">
                  <span className="topic-name">{topic}</span>
                  <span className="topic-count">
                    {eventosConsumidos.filter(e => e.topic === topic).length} eventos
                  </span>
                </div>
              </div>
            ))
          ) : (
            <p>Cargando topics...</p>
          )}
        </div>
      </div>

      {/* Formulario para enviar eventos */}
      <div className="event-form-section">
        <h2>📤 Publicar Evento de Pedido</h2>
        <p className="form-description">
          Envía un evento al topic <strong>pedidos.eventos</strong> que será consumido por los 3 consumer groups
        </p>
        <form onSubmit={enviarEvento} className="event-form">
          <div className="form-row">
            <div className="form-group">
              <label>ID Pedido:</label>
              <input
                type="text"
                name="pedidoId"
                value={formData.pedidoId}
                onChange={handleInputChange}
                placeholder="PED-001"
                required
              />
            </div>

            <div className="form-group">
              <label>Tipo de Evento:</label>
              <select
                name="tipoEvento"
                value={formData.tipoEvento}
                onChange={handleInputChange}
              >
                <option value="CREADO">CREADO</option>
                <option value="ACTUALIZADO">ACTUALIZADO</option>
                <option value="CANCELADO">CANCELADO</option>
                <option value="COMPLETADO">COMPLETADO</option>
              </select>
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label>Monto:</label>
              <input
                type="number"
                name="monto"
                value={formData.monto}
                onChange={handleInputChange}
                placeholder="15000"
                step="0.01"
                required
              />
            </div>

            <div className="form-group">
              <label>ID Cliente:</label>
              <input
                type="text"
                name="clienteId"
                value={formData.clienteId}
                onChange={handleInputChange}
                placeholder="CLI-123"
                required
              />
            </div>
          </div>

          <div className="form-row">
            <div className="form-group">
              <label>Estado:</label>
              <select
                name="estado"
                value={formData.estado}
                onChange={handleInputChange}
              >
                <option value="PENDIENTE">PENDIENTE</option>
                <option value="PROCESANDO">PROCESANDO</option>
                <option value="COMPLETADO">COMPLETADO</option>
                <option value="CANCELADO">CANCELADO</option>
              </select>
            </div>

            <div className="form-group">
              <label>Detalles:</label>
              <input
                type="text"
                name="detalles"
                value={formData.detalles}
                onChange={handleInputChange}
                placeholder="Descripción del evento"
              />
            </div>
          </div>

          <button type="submit" className="btn-enviar" disabled={loading}>
            {loading ? '⏳ Enviando...' : '🚀 Publicar a Kafka'}
          </button>
        </form>

        {/* Botones rápidos para otros topics */}
        <div className="quick-actions">
          <h3>⚡ Acciones Rápidas</h3>
          <div className="quick-buttons">
            <button 
              className="btn-analytics" 
              onClick={enviarAnalytics}
              disabled={loading}
            >
              📊 Enviar Analytics
            </button>
            <button 
              className="btn-error" 
              onClick={simularError}
              disabled={loading}
            >
              💀 Simular Error (DLQ)
            </button>
          </div>
        </div>

        {mensaje && (
          <div className={`mensaje ${mensaje.includes('✅') ? 'success' : 'error'}`}>
            {mensaje}
          </div>
        )}
      </div>

      {/* Eventos consumidos en tiempo real */}
      <div className="eventos-section">
        <h2>📊 Eventos Consumidos en Tiempo Real</h2>
        <p className="section-description">
          Eventos procesados por los consumers groups de Kafka
        </p>
        {eventosConsumidos.length > 0 ? (
          <div className="eventos-list">
            {eventosConsumidos.map((evento, index) => (
              <div key={index} className="evento-card">
                <div className="evento-header">
                  <div className="evento-title">
                    <h3>
                      {evento.tipoEvento === 'PROCESADO' && '✅ '}
                      {evento.tipoEvento === 'ANALYTICS' && '📈 '}
                      {evento.tipoEvento === 'DEAD_LETTER' && '💀 '}
                      {evento.tipoEvento === 'ERROR' && '❌ '}
                      {evento.data?.pedidoId || evento.tipoEvento}
                    </h3>
                    <span className="evento-topic" style={{ backgroundColor: getTopicColor(evento.topic) }}>
                      {evento.topic}
                    </span>
                  </div>
                  <span className={`badge ${getEstadoBadgeClass(evento.estado)}`}>
                    {evento.estado}
                  </span>
                </div>
                <div className="evento-body">
                  <div className="evento-metadata">
                    <span>📍 Partition: {evento.partition}</span>
                    <span>🔢 Offset: {evento.offset}</span>
                    <span>🔑 Key: {evento.key}</span>
                    <span>⏰ {new Date(evento.timestamp).toLocaleString('es-CL')}</span>
                  </div>
                  {evento.data && typeof evento.data === 'object' && (
                    <div className="evento-data">
                      <strong>Datos del Evento:</strong>
                      {evento.data.tipoEvento && <p>Tipo: {evento.data.tipoEvento}</p>}
                      {evento.data.monto && <p>Monto: ${parseFloat(evento.data.monto).toLocaleString('es-CL')}</p>}
                      {evento.data.clienteId && <p>Cliente: {evento.data.clienteId}</p>}
                      {evento.data.estado && <p>Estado: {evento.data.estado}</p>}
                      {evento.data.detalles && <p>Detalles: {evento.data.detalles}</p>}
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="empty-message">
            <p>📭 No hay eventos procesados aún.</p>
            <p>Envía tu primer evento usando el formulario arriba y aparecerá aquí en tiempo real.</p>
          </div>
        )}
      </div>
    </div>
  );
};

export default KafkaMonitor;
