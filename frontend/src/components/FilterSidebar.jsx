import React from 'react';
import { FaFilter, FaUndo } from 'react-icons/fa';

const FilterSidebar = ({ filters, onChange, onReset }) => {
  return (
    <div className="if-card p-3">
      <div className="d-flex justify-content-between align-items-center mb-3">
        <h6 className="fw-bold mb-0 d-flex align-items-center gap-2">
          <FaFilter className="text-orange" /> Filters
        </h6>
        <button type="button" className="btn btn-link btn-sm text-orange p-0" onClick={onReset}>
          <FaUndo size={12} className="me-1" /> Reset
        </button>
      </div>

      <div className="mb-3">
        <label className="form-label small fw-semibold">Cuisine</label>
        <select
          className="form-select form-select-sm"
          value={filters.cuisine}
          onChange={(e) => onChange('cuisine', e.target.value)}
        >
          <option value="">All Cuisines</option>
          <option value="Indian">Indian</option>
          <option value="Italian">Italian</option>
          <option value="American">American</option>
          <option value="Biryani">Biryani</option>
          <option value="Pizza">Pizza</option>
          <option value="Burgers">Burgers</option>
        </select>
      </div>

      <div className="mb-3">
        <label className="form-label small fw-semibold">Minimum Rating</label>
        <select
          className="form-select form-select-sm"
          value={filters.minRating}
          onChange={(e) => onChange('minRating', e.target.value)}
        >
          <option value="">Any Rating</option>
          <option value="4.5">4.5★ &amp; above</option>
          <option value="4.0">4.0★ &amp; above</option>
          <option value="3.5">3.5★ &amp; above</option>
        </select>
      </div>

      <div className="mb-3">
        <label className="form-label small fw-semibold">Max Delivery Fee (₹)</label>
        <select
          className="form-select form-select-sm"
          value={filters.maxDeliveryFee}
          onChange={(e) => onChange('maxDeliveryFee', e.target.value)}
        >
          <option value="">Any Fee</option>
          <option value="25">Up to ₹25</option>
          <option value="40">Up to ₹40</option>
          <option value="60">Up to ₹60</option>
        </select>
      </div>

      <div className="form-check form-switch">
        <input
          className="form-check-input"
          type="checkbox"
          id="openOnlyFilter"
          checked={filters.openOnly}
          onChange={(e) => onChange('openOnly', e.target.checked)}
        />
        <label className="form-check-label small fw-medium" htmlFor="openOnlyFilter">
          Open Now Only
        </label>
      </div>
    </div>
  );
};

export default FilterSidebar;
