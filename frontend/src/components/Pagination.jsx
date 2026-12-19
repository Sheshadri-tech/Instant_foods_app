import React from 'react';

const Pagination = ({ page, totalPages, onPageChange }) => {
  if (!totalPages || totalPages <= 1) return null;

  return (
    <nav className="d-flex justify-content-center mt-4">
      <ul className="pagination mb-0">
        <li className={`page-item ${page === 0 ? 'disabled' : ''}`}>
          <button className="page-link" onClick={() => onPageChange(page - 1)} disabled={page === 0}>
            Previous
          </button>
        </li>
        {Array.from({ length: totalPages }).map((_, idx) => (
          <li key={idx} className={`page-item ${idx === page ? 'active' : ''}`}>
            <button
              className="page-link"
              style={idx === page ? { backgroundColor: 'var(--if-orange)', borderColor: 'var(--if-orange)' } : {}}
              onClick={() => onPageChange(idx)}
            >
              {idx + 1}
            </button>
          </li>
        ))}
        <li className={`page-item ${page >= totalPages - 1 ? 'disabled' : ''}`}>
          <button className="page-link" onClick={() => onPageChange(page + 1)} disabled={page >= totalPages - 1}>
            Next
          </button>
        </li>
      </ul>
    </nav>
  );
};

export default Pagination;
