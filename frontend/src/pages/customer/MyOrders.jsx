import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { FaReceipt } from 'react-icons/fa';
import Navbar from '../../components/Navbar';
import Footer from '../../components/Footer';
import OrderCard from '../../components/OrderCard';
import LoadingSpinner from '../../components/LoadingSpinner';
import EmptyState from '../../components/EmptyState';
import Pagination from '../../components/Pagination';
import { orderService } from '../../services/orderService';

const MyOrders = () => {
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const load = async () => {
      try {
        setLoading(true);
        const res = await orderService.getMyOrders({ page, size: 10 });
        setData(res || { content: [], totalPages: 0 });
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [page]);

  return (
    <div className="d-flex flex-column min-vh-100">
      <Navbar />
      <main className="container py-4 flex-grow-1">
        <h2 className="fw-bold mb-4">My Orders</h2>
        {loading ? (
          <LoadingSpinner />
        ) : data.content.length === 0 ? (
          <EmptyState
            icon={FaReceipt}
            title="No orders yet"
            message="Once you place an order, you can track it live right here."
            action={<Link to="/restaurants" className="btn btn-orange">Order Food</Link>}
          />
        ) : (
          <>
            {data.content.map((order) => <OrderCard key={order.id} order={order} />)}
            <Pagination page={page} totalPages={data.totalPages} onPageChange={setPage} />
          </>
        )}
      </main>
      <Footer />
    </div>
  );
};

export default MyOrders;
