import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import './CookieManager.css';
import api from '../services/api';

const CookieManager = ({ onUpdate }) => {
  const [cookies, setCookies] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    clientName: '',
    clientCookie: '',
    databaseCookie: ''
  });
  const [editingId, setEditingId] = useState(null);

  useEffect(() => {
    fetchCookies();
  }, []);

  const fetchCookies = async () => {
    try {
      const response = await api.get('/cookies');
      setCookies(response.data);
    } catch (error) {
      toast.error('Failed to fetch cookies');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        // Update existing cookie
        await api.post('/cookies', {
          ...formData,
          id: editingId
        });
        toast.success('Cookie updated successfully');
      } else {
        // Create new cookie
        await api.post('/cookies', formData);
        toast.success('Cookie saved successfully');
      }
      fetchCookies();
      resetForm();
      if (onUpdate) onUpdate();
    } catch (error) {
      toast.error('Failed to save cookie');
    }
  };

  const handleEdit = (cookie) => {
    setFormData({
      clientName: cookie.clientName,
      clientCookie: cookie.clientCookie || '',
      databaseCookie: cookie.databaseCookie || ''
    });
    setEditingId(cookie.id);
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (window.confirm('Are you sure you want to delete this cookie?')) {
      try {
        await api.delete(`/cookies/${id}`);
        toast.success('Cookie deleted successfully');
        fetchCookies();
        if (onUpdate) onUpdate();
      } catch (error) {
        toast.error('Failed to delete cookie');
      }
    }
  };

  const resetForm = () => {
    setFormData({
      clientName: '',
      clientCookie: '',
      databaseCookie: ''
    });
    setEditingId(null);
    setShowForm(false);
  };

  return (
    <div className="cookie-manager">
      <div className="cookie-header">
        <h2>Cookie Management</h2>
        <button
          className="btn btn-add"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? '✕ Cancel' : '+ Add Cookie'}
        </button>
      </div>

      {showForm && (
        <form className="cookie-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Client Name</label>
            <input
              type="text"
              value={formData.clientName}
              onChange={(e) => setFormData({ ...formData, clientName: e.target.value })}
              placeholder="Enter client name"
              className="form-input"
              required
            />
          </div>

          <div className="form-group">
            <label>Client Cookie</label>
            <textarea
              value={formData.clientCookie}
              onChange={(e) => setFormData({ ...formData, clientCookie: e.target.value })}
              placeholder="Enter client cookie"
              className="form-input form-textarea"
              rows="3"
              required
            />
          </div>

          <div className="form-group">
            <label>Database Cookie</label>
            <textarea
              value={formData.databaseCookie}
              onChange={(e) => setFormData({ ...formData, databaseCookie: e.target.value })}
              placeholder="Enter database cookie (same for all clients)"
              className="form-input form-textarea"
              rows="3"
              required
            />
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-save">
              {editingId ? 'Update' : 'Save'} Cookie
            </button>
            <button type="button" className="btn btn-cancel" onClick={resetForm}>
              Cancel
            </button>
          </div>
        </form>
      )}

      <div className="cookie-list">
        {cookies.length === 0 ? (
          <p className="no-cookies">No cookies found. Add one to get started.</p>
        ) : (
          cookies.map((cookie) => (
            <div key={cookie.id} className="cookie-item">
              <div className="cookie-info">
                <h4>{cookie.clientName}</h4>
                <p className="cookie-value">
                  <strong>Client Cookie:</strong> {cookie.clientCookie ? cookie.clientCookie.substring(0, 30) + '...' : 'Not set'}
                </p>
                <p className="cookie-value">
                  <strong>Database Cookie:</strong> {cookie.databaseCookie ? cookie.databaseCookie.substring(0, 30) + '...' : 'Not set'}
                </p>
              </div>
              <div className="cookie-actions">
                <button
                  className="btn-icon btn-edit"
                  onClick={() => handleEdit(cookie)}
                  title="Edit"
                >
                  ✏️
                </button>
                <button
                  className="btn-icon btn-delete"
                  onClick={() => handleDelete(cookie.id)}
                  title="Delete"
                >
                  🗑️
                </button>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};

export default CookieManager;
