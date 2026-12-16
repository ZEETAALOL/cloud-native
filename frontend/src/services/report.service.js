import axios from 'axios';

const REPORT_API_BASE_URL = 'http://98.94.32.6:8087/api/reports';

const reportService = {
  getSalesData: async () => {
    try {
      const response = await axios.get(`${REPORT_API_BASE_URL}/sales`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo datos de ventas:', error);
      throw error;
    }
  },

  getLeadTimeData: async () => {
    try {
      const response = await axios.get(`${REPORT_API_BASE_URL}/leadtime`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo lead time:', error);
      throw error;
    }
  },

  getTopProducts: async (limit = 10) => {
    try {
      const response = await axios.get(`${REPORT_API_BASE_URL}/top-products?limit=${limit}`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo top productos:', error);
      throw error;
    }
  },

  getActiveStatus: async () => {
    try {
      const response = await axios.get(`${REPORT_API_BASE_URL}/active-status`);
      return response.data;
    } catch (error) {
      console.error('Error obteniendo estados activos:', error);
      throw error;
    }
  },

  getHealth: async () => {
    try {
      const response = await axios.get(`${REPORT_API_BASE_URL}/health`);
      return response.data;
    } catch (error) {
      console.error('Error verificando health:', error);
      throw error;
    }
  }
};

export default reportService;
