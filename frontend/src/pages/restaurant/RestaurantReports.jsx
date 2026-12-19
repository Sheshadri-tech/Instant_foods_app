import React, { useEffect, useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';
import DashboardLayout from '../../components/DashboardLayout';
import LoadingSpinner from '../../components/LoadingSpinner';
import { RESTAURANT_NAV_ITEMS } from './RestaurantNav';
import { restaurantService } from '../../services/restaurantService';

const RestaurantReports = () => {
  const [restaurants, setRestaurants] = useState([]);
  const [selectedId, setSelectedId] = useState(null);
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const init = async () => {
      const list = await restaurantService.getMyRestaurants();
      setRestaurants(list || []);
      if (list?.length > 0) setSelectedId(list[0].id);
      else setLoading(false);
    };
    init();
  }, []);

  useEffect(() => {
    if (!selectedId) return;
    const load = async () => {
      setLoading(true);
      try {
        const res = await restaurantService.getDashboard(selectedId);
        setDashboard(res);
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [selectedId]);

  return (
    <DashboardLayout portalTitle="Restaurant Partner" pageTitle="Restaurant Performance Reports" navItems={RESTAURANT_NAV_ITEMS}>
      <div className="mb-3">
        <select className="form-select" style={{ maxWidth: 280 }} value={selectedId || ''} onChange={(e) => setSelectedId(Number(e.target.value))}>
          {restaurants.map((r) => <option key={r.id} value={r.id}>{r.name}</option>)}
        </select>
      </div>

      {loading ? (
        <LoadingSpinner />
      ) : dashboard && (
        <div className="if-card p-4">
          <h6 className="fw-bold mb-4">Top Selling Dishes (Revenue ₹)</h6>
          <div style={{ width: '100%', height: 320 }}>
            <ResponsiveContainer>
              <BarChart data={dashboard.popularFoodItems || []}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="foodName" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="totalRevenue" fill="#ff5722" radius={[8, 8, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}
    </DashboardLayout>
  );
};

export default RestaurantReports;
