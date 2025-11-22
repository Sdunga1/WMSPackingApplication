import React, { useState, useEffect } from 'react';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import './App.css';
import PackingForm from './components/PackingForm';
import api from './services/api';

function App() {
  const [clients, setClients] = useState([]);
  const [selectedClient, setSelectedClient] = useState('');
  const [orderId, setOrderId] = useState('');
  const [loading, setLoading] = useState(false);
  const [packingStatus, setPackingStatus] = useState(null);
  const [shippingData, setShippingData] = useState(null);
  const [orderInfo, setOrderInfo] = useState(null);

  useEffect(() => {
    fetchClients();
  }, []);

  const fetchClients = async () => {
    try {
      const response = await api.get('/cookies');
      const cookies = response.data;
      const clientNames = [...new Set(cookies.map(c => c.clientName))];
      setClients(clientNames);
    } catch (error) {
      toast.error('Failed to fetch clients');
    }
  };

  const handleConfirmPacking = async () => {
    if (!selectedClient || !orderId) {
      toast.error('Please select a client and enter an order ID');
      return;
    }

    setLoading(true);
    try {
      const response = await api.post('/packing/confirm', {
        clientName: selectedClient,
        orderId: orderId
      });

      if (response.data.success) {
        setPackingStatus({ status: 'SUCCESS', message: response.data.message });
        toast.success('Packing confirmed successfully!');
      } else {
        setPackingStatus({ status: 'ERROR', message: response.data.message });
        toast.error(response.data.message || 'Error confirming packing');
      }
    } catch (error) {
      const errorMsg = error.response?.data?.message || 'Failed to confirm packing';
      setPackingStatus({ status: 'ERROR', message: errorMsg });
      toast.error(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const handleGenerateShippingLabel = async () => {
    if (!selectedClient || !orderId) {
      toast.error('Please select a client and enter an order ID');
      return;
    }

    setLoading(true);
    try {
      const response = await api.post('/packing/shipping-label', {
        clientName: selectedClient,
        orderId: orderId
      });

      if (response.data.success) {
        setShippingData({
          shippingLabelPdf: response.data.shippingLabelPdf,
          invoicePdf: response.data.invoicePdf
        });
        toast.success('Shipping label and invoice generated successfully!');
      } else {
        toast.error(response.data.message || 'Error generating shipping label');
      }
    } catch (error) {
      const errorMsg = error.response?.data?.message || 'Failed to generate shipping label';
      toast.error(errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const downloadPdf = (pdfData, filename) => {
    if (!pdfData) {
      toast.error('No PDF data available');
      return;
    }
    
    // If PDF is base64 encoded
    const link = document.createElement('a');
    link.href = `data:application/pdf;base64,${pdfData}`;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="app">
      <ToastContainer
        position="top-right"
        autoClose={5000}
        hideProgressBar={false}
        newestOnTop={false}
        closeOnClick
        rtl={false}
        pauseOnFocusLoss
        draggable
        pauseOnHover
        theme="dark"
      />
      
      <div className="app-container">
        <header className="app-header">
          <h1>📦 Packing Application</h1>
          <p>Manage your packing and shipping labels</p>
        </header>

        <div className="main-content">
          <div className="form-section">
            <PackingForm
              clients={clients}
              selectedClient={selectedClient}
              setSelectedClient={setSelectedClient}
              orderId={orderId}
              setOrderId={setOrderId}
              onConfirmPacking={handleConfirmPacking}
              onGenerateShippingLabel={handleGenerateShippingLabel}
              loading={loading}
              onOrderInfoFetched={(info) => setOrderInfo(info)}
            />

            {packingStatus && (
              <div className={`status-card ${packingStatus.status.toLowerCase()}`}>
                <h3>Packing Status</h3>
                <p><strong>Status:</strong> {packingStatus.status}</p>
                <p><strong>Message:</strong> {packingStatus.message}</p>
              </div>
            )}

            {shippingData && (
              <div className="shipping-section">
                <h3>Shipping Documents</h3>
                <div className="pdf-buttons">
                  <button
                    className="btn btn-download"
                    onClick={() => downloadPdf(shippingData.shippingLabelPdf, 'shipping-label.pdf')}
                  >
                    📄 Download Shipping Label
                  </button>
                  <button
                    className="btn btn-download"
                    onClick={() => downloadPdf(shippingData.invoicePdf, 'invoice.pdf')}
                  >
                    📄 Download Invoice
                  </button>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;

