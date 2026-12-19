import React from 'react';
import { FaMinus, FaPlus, FaTrash, FaLeaf, FaDrumstickBite } from 'react-icons/fa';
import { resolveImageUrl } from '../services/api';

const CartItem = ({ item, onUpdateQuantity, onRemove }) => {
  return (
    <div className="if-card p-3 mb-3 d-flex flex-column flex-sm-row align-items-sm-center justify-content-between gap-3">
      <div className="d-flex align-items-center gap-3">
        <img
          src={resolveImageUrl(item.imageUrl)}
          alt={item.foodName}
          className="rounded-3"
          style={{ width: 72, height: 72, objectFit: 'cover' }}
        />
        <div>
          <div className="d-flex align-items-center gap-2">
            <span className={`if-badge-veg ${item.vegetarian ? 'veg' : 'non-veg'}`}>
              {item.vegetarian ? <FaLeaf size={10} /> : <FaDrumstickBite size={10} />}
            </span>
            <h6 className="fw-bold mb-0">{item.foodName}</h6>
          </div>
          <div className="text-muted small mt-1">₹{Number(item.unitPrice).toFixed(2)} each</div>
          {!item.available && (
            <span className="badge bg-danger mt-1">Currently Unavailable</span>
          )}
        </div>
      </div>

      <div className="d-flex align-items-center justify-content-between justify-content-sm-end gap-3">
        <div className="btn-group border rounded-pill overflow-hidden">
          <button
            className="btn btn-light btn-sm px-3"
            onClick={() => item.quantity > 1 ? onUpdateQuantity(item.id, item.quantity - 1) : onRemove(item.id)}
          >
            <FaMinus size={11} />
          </button>
          <span className="px-3 py-1 fw-bold bg-white">{item.quantity}</span>
          <button
            className="btn btn-light btn-sm px-3"
            onClick={() => onUpdateQuantity(item.id, item.quantity + 1)}
          >
            <FaPlus size={11} />
          </button>
        </div>

        <div className="fw-bold fs-6 text-end" style={{ minWidth: 85 }}>
          ₹{Number(item.lineTotal).toFixed(2)}
        </div>

        <button
          className="btn btn-outline-danger btn-sm rounded-circle p-2"
          onClick={() => onRemove(item.id)}
          title="Remove item"
        >
          <FaTrash size={12} />
        </button>
      </div>
    </div>
  );
};

export default CartItem;
