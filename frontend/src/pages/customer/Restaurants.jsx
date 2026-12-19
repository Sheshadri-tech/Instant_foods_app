import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { FaStore } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import SearchBar from '../../components/SearchBar';
import FilterSidebar from '../../components/FilterSidebar';
import RestaurantCard from '../../components/RestaurantCard';
import SkeletonLoader from '../../components/SkeletonLoader';
import Pagination from '../../components/Pagination';
import EmptyState from '../../components/EmptyState';
import { restaurantService } from '../../services/restaurantService';
import { useDebounce } from '../../hooks/useDebounce';

const Restaurants = () => {
  const [searchParams] = useSearchParams();
  const [search, setSearch] = useState(searchParams.get('search') || '');
  const debouncedSearch = useDebounce(search, 350);

  const [filters, setFilters] = useState({
    cuisine: '',
    minRating: '',
    maxDeliveryFee: '',
    openOnly: false
  });
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchRestaurants = async () => {
      try {
        setLoading(true);
        const res = await restaurantService.search({
          search: debouncedSearch || undefined,
          cuisine: filters.cuisine || undefined,
          minRating: filters.minRating || undefined,
          maxDeliveryFee: filters.maxDeliveryFee || undefined,
          openOnly: filters.openOnly || undefined,
          page,
          size: 9
        });
        setData(res || { content: [], totalPages: 0 });
      } finally {
        setLoading(false);
      }
    };
    fetchRestaurants();
  }, [debouncedSearch, filters, page]);

  const handleFilterChange = (key, val) => {
    setPage(0);
    setFilters((prev) => ({ ...prev, [key]: val }));
  };

  const resetFilters = () => {
    setSearch('');
    setPage(0);
    setFilters({ cuisine: '', minRating: '', maxDeliveryFee: '', openOnly: false });
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <div className="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-4">
          <div>
            <h2 className="fw-bold mb-1">Discover Restaurants</h2>
            <p className="text-muted small mb-0">Explore approved kitchens delivering fresh meals to your doorstep</p>
          </div>
          <div style={{ minWidth: 320 }}>
            <SearchBar value={search} onChange={(v) => { setPage(0); setSearch(v); }} placeholder="Search name, cuisine, city..." />
          </div>
        </div>

        <div className="row g-4">
          <div className="col-lg-3">
            <FilterSidebar filters={filters} onChange={handleFilterChange} onReset={resetFilters} />
          </div>

          <div className="col-lg-9">
            {loading ? (
              <SkeletonLoader count={6} colClass="col-md-6 col-xl-4" />
            ) : data.content.length === 0 ? (
              <EmptyState
                icon={FaStore}
                title="No restaurants match your filters"
                message="Try clearing some filters or searching for another cuisine."
                action={<button className="btn btn-orange btn-sm" onClick={resetFilters}>Reset Filters</button>}
              />
            ) : (
              <>
                <div className="row g-4">
                  {data.content.map((r) => (
                    <div className="col-md-6 col-xl-4" key={r.id}>
                      <RestaurantCard restaurant={r} />
                    </div>
                  ))}
                </div>
                <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
              </>
            )}
          </div>
        </div>
      </main>
      <Footer />
    </div>
  );
};

export default Restaurants;
