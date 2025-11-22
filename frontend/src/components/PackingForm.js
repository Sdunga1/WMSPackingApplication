import React, { useState } from 'react';
import './PackingForm.css';
import api from '../services/api';
import { toast } from 'react-toastify';

const PackingForm = ({
  clients,
  selectedClient,
  setSelectedClient,
  orderId,
  setOrderId,
  onConfirmPacking,
  onGenerateShippingLabel,
  loading,
  onOrderInfoFetched
}) => {
  const [clientCookie, setClientCookie] = useState('');
  const [databaseCookie, setDatabaseCookie] = useState('');
  const [orderInfo, setOrderInfo] = useState(null);
  const [fetchingOrderInfo, setFetchingOrderInfo] = useState(false);

  const handleFetchOrderInfo = async () => {
    if (!selectedClient || !orderId) {
      toast.error('Please select a client and enter an order ID');
      return;
    }

    if (!clientCookie || !databaseCookie) {
      toast.error('Please enter both client cookie and database cookie');
      return;
    }

    setFetchingOrderInfo(true);
    try {
      // First save/update cookies
      await api.post('/cookies', {
        clientName: selectedClient,
        clientCookie: clientCookie,
        databaseCookie: databaseCookie
      });

      // Then fetch order info
      const response = await api.post('/packing/order-info', {
        clientName: selectedClient,
        orderId: orderId
      });

      if (response.data.success) {
        setOrderInfo({
          location: response.data.location,
          itemIds: response.data.itemIds
        });
        toast.success('Order information fetched successfully!');
        if (onOrderInfoFetched) {
          onOrderInfoFetched(response.data);
        }
      } else {
        toast.error(response.data.message || 'Error fetching order information');
      }
    } catch (error) {
      const errorMsg = error.response?.data?.message || 'Failed to fetch order information';
      toast.error(errorMsg);
    } finally {
      setFetchingOrderInfo(false);
    }
  };

  // Load cookies when client is selected
  React.useEffect(() => {
    const loadCookies = async () => {
      if (selectedClient) {
        try {
          const response = await api.get(`/cookies/${selectedClient}`);
          if (response.data) {
            setClientCookie(response.data.clientCookie || '');
            setDatabaseCookie(response.data.databaseCookie || '');
          }
        } catch (error) {
          // Cookie not found, that's okay
          setClientCookie('');
          setDatabaseCookie('');
        }
      } else {
        setClientCookie('');
        setDatabaseCookie('');
      }
    };
    loadCookies();
  }, [selectedClient]);

  return (
    <div className="packing-form">
      <h2>Centralized Packing Screen</h2>
      
      <div className="form-group">
        <label htmlFor="client">Select Client</label>
        <select
          id="client"
          value={selectedClient}
          onChange={(e) => setSelectedClient(e.target.value)}
          className="form-input"
        >
          <option value="">-- Select Client --</option>
          {clients.map((client, index) => (
            <option key={index} value={client}>
              {client}
            </option>
          ))}
        </select>
      </div>

      <div className="form-group">
        <label htmlFor="orderId">Order ID</label>
        <input
          id="orderId"
          type="text"
          value={orderId}
          onChange={(e) => setOrderId(e.target.value)}
          placeholder="Enter Order ID"
          className="form-input"
        />
      </div>

      <div className="cookie-fields">
        <div className="form-group">
          <label htmlFor="clientCookie">Client Cookie</label>
          <textarea
            id="clientCookie"
            value={clientCookie}
            onChange={(e) => setClientCookie(e.target.value)}
            placeholder="Enter client cookie"
            className="form-input form-textarea"
            rows="3"
          />
        </div>

        <div className="form-group">
          <label htmlFor="databaseCookie">Database Cookie</label>
          <textarea
            id="databaseCookie"
            value={databaseCookie}
            onChange={(e) => setDatabaseCookie(e.target.value)}
            placeholder="Enter database cookie (same for all clients)"
            className="form-input form-textarea"
            rows="3"
          />
        </div>
      </div>

      <div className="button-group">
        <button
          className="btn btn-info"
          onClick={handleFetchOrderInfo}
          disabled={fetchingOrderInfo || !selectedClient || !orderId || !clientCookie || !databaseCookie}
        >
          {fetchingOrderInfo ? 'Fetching...' : '🔍 Fetch Order Info'}
        </button>
      </div>

      {orderInfo && (
        <div className="order-info-card">
          <h3>Order Information</h3>
          <div className="info-item">
            <strong>Location:</strong> {orderInfo.location}
          </div>
          <div className="info-item">
            <strong>Item IDs to Scan:</strong> {orderInfo.itemIds}
          </div>
        </div>
      )}

      <div className="button-group">
        <button
          className="btn btn-primary"
          onClick={onConfirmPacking}
          disabled={loading || !selectedClient || !orderId}
        >
          {loading ? 'Processing...' : '✅ Confirm Packing'}
        </button>
        
        <button
          className="btn btn-secondary"
          onClick={onGenerateShippingLabel}
          disabled={loading || !selectedClient || !orderId}
        >
          {loading ? 'Processing...' : '📦 Shipping Label & Invoice'}
        </button>
      </div>
    </div>
  );
};

export default PackingForm;
