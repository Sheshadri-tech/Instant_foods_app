import React from 'react';
import { FaSearch, FaTimes } from 'react-icons/fa';

const SearchBar = ({ value, onChange, placeholder = 'Search restaurants, cuisines, or dishes...', onSubmit }) => {
  const handleFormSubmit = (e) => {
    e.preventDefault();
    onSubmit?.(value);
  };

  return (
    <form onSubmit={handleFormSubmit} className="position-relative">
      <FaSearch className="position-absolute top-50 start-0 translate-middle-y ms-3 text-muted" />
      <input
        type="text"
        className="form-control form-control-lg ps-5 pe-5 rounded-pill shadow-sm border-0"
        placeholder={placeholder}
        value={value}
        onChange={(e) => onChange(e.target.value)}
      />
      {value && (
        <button
          type="button"
          className="btn btn-link position-absolute top-50 end-0 translate-middle-y me-2 text-muted"
          onClick={() => onChange('')}
        >
          <FaTimes />
        </button>
      )}
    </form>
  );
};

export default SearchBar;
