import React from 'react';
import { resolveImageUrl } from '../services/api';

const CategoryCard = ({ category, active, onClick }) => {
  return (
    <button
      type="button"
      onClick={() => onClick?.(category)}
      className={`if-card p-3 text-center border-2 w-100 h-100 ${
        active ? 'border-warning bg-orange-soft' : 'border-transparent'
      }`}
      style={{ cursor: 'pointer', borderColor: active ? 'var(--if-orange)' : 'var(--if-border)' }}
    >
      <img
        src={resolveImageUrl(category.imageUrl)}
        alt={category.name}
        className="rounded-circle mb-2 mx-auto d-block"
        style={{ width: 64, height: 64, objectFit: 'cover' }}
      />
      <div className="fw-bold small text-dark">{category.name}</div>
    </button>
  );
};

export default CategoryCard;
