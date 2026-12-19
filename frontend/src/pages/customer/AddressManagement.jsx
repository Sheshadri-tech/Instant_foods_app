import React, { useEffect, useState } from 'react';
import { toast } from 'react-toastify';
import { FaMapMarkerAlt, FaPlus, FaTrash, FaEdit } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import LoadingSpinner from '../../components/LoadingSpinner';
import EmptyState from '../../components/EmptyState';
import { userService } from '../../services/userService';
import { extractErrorMessage } from '../../services/api';

const EMPTY_FORM = {
  label: 'Home',
  streetAddress: '',
  apartment: '',
  city: '',
  state: '',
  postalCode: '',
  landmark: '',
  isDefault: false
};

const AddressManagement = () => {
  const [addresses, setAddresses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);

  const load = async () => {
    try {
      setLoading(true);
      const list = await userService.getAddresses();
      setAddresses(list || []);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingId) {
        await userService.updateAddress(editingId, form);
        toast.success('Address updated');
      } else {
        await userService.addAddress(form);
        toast.success('Address added');
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleEdit = (addr) => {
    setEditingId(addr.id);
    setForm({
      label: addr.label,
      streetAddress: addr.streetAddress,
      apartment: addr.apartment || '',
      city: addr.city,
      state: addr.state,
      postalCode: addr.postalCode,
      landmark: addr.landmark || '',
      isDefault: addr.default
    });
  };

  const handleDelete = async (id) => {
    try {
      await userService.deleteAddress(id);
      toast.info('Address deleted');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <h2 className="fw-bold mb-4"><FaMapMarkerAlt className="text-orange me-2" />Saved Addresses</h2>
        <div className="row g-4">
          <div className="col-lg-5">
            <div className="if-card p-4">
              <h5 className="fw-bold mb-3">{editingId ? 'Edit Address' : 'Add New Address'}</h5>
              <form onSubmit={handleSubmit}>
                <div className="mb-2">
                  <label className="form-label small fw-semibold">Label</label>
                  <input type="text" className="form-control" value={form.label} onChange={(e) => setForm({ ...form, label: e.target.value })} required />
                </div>
                <div className="mb-2">
                  <label className="form-label small fw-semibold">Street Address</label>
                  <input type="text" className="form-control" value={form.streetAddress} onChange={(e) => setForm({ ...form, streetAddress: e.target.value })} required />
                </div>
                <div className="row g-2 mb-2">
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Apartment / Flat</label>
                    <input type="text" className="form-control" value={form.apartment} onChange={(e) => setForm({ ...form, apartment: e.target.value })} />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">Postal Code</label>
                    <input type="text" className="form-control" value={form.postalCode} onChange={(e) => setForm({ ...form, postalCode: e.target.value })} required />
                  </div>
                </div>
                <div className="row g-2 mb-2">
                  <div className="col-6">
                    <label className="form-label small fw-semibold">City</label>
                    <input type="text" className="form-control" value={form.city} onChange={(e) => setForm({ ...form, city: e.target.value })} required />
                  </div>
                  <div className="col-6">
                    <label className="form-label small fw-semibold">State</label>
                    <input type="text" className="form-control" value={form.state} onChange={(e) => setForm({ ...form, state: e.target.value })} required />
                  </div>
                </div>
                <div className="mb-3">
                  <label className="form-label small fw-semibold">Landmark</label>
                  <input type="text" className="form-control" value={form.landmark} onChange={(e) => setForm({ ...form, landmark: e.target.value })} />
                </div>
                <div className="form-check mb-3">
                  <input type="checkbox" className="form-check-input" id="defaultAddr" checked={form.isDefault} onChange={(e) => setForm({ ...form, isDefault: e.target.checked })} />
                  <label className="form-check-label small" htmlFor="defaultAddr">Set as default address</label>
                </div>
                <div className="d-flex gap-2">
                  <button type="submit" className="btn btn-orange flex-grow-1">
                    <FaPlus size={12} className="me-1" /> {editingId ? 'Update Address' : 'Save Address'}
                  </button>
                  {editingId && (
                    <button type="button" className="btn btn-light" onClick={() => { setEditingId(null); setForm(EMPTY_FORM); }}>
                      Cancel
                    </button>
                  )}
                </div>
              </form>
            </div>
          </div>

          <div className="col-lg-7">
            {loading ? (
              <LoadingSpinner />
            ) : addresses.length === 0 ? (
              <EmptyState icon={FaMapMarkerAlt} title="No saved addresses" message="Add a delivery address to speed up checkout." />
            ) : (
              <div className="row g-3">
                {addresses.map((addr) => (
                  <div className="col-md-6" key={addr.id}>
                    <div className="if-card p-3 h-100 d-flex flex-column justify-content-between">
                      <div>
                        <div className="d-flex justify-content-between align-items-center mb-1">
                          <span className="fw-bold">{addr.label}</span>
                          {addr.default && <span className="badge bg-orange">Default</span>}
                        </div>
                        <p className="small text-muted mb-2">
                          {addr.streetAddress}{addr.apartment ? `, ${addr.apartment}` : ''}<br />
                          {addr.city}, {addr.state} - {addr.postalCode}
                        </p>
                      </div>
                      <div className="d-flex gap-2 pt-2 border-top">
                        <button className="btn btn-sm btn-outline-secondary" onClick={() => handleEdit(addr)}>
                          <FaEdit /> Edit
                        </button>
                        <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(addr.id)}>
                          <FaTrash /> Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </main>
      <Footer />
    </div>
  );
};

export default AddressManagement;
