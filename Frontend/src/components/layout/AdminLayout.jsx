import React, { useEffect, useState } from 'react';
import { Outlet } from 'react-router-dom';
import AdminSidebar from './AdminSidebar';
import Navbar from './Navbar';
import { getAdminData } from '../../services/adminService';
import LoadingSpinner from '../ui/LoadingSpinner';
import { Card } from '../ui/Card';
import Button from '../ui/Button';
import { useNavigate } from 'react-router-dom';

export const AdminLayout = () => {
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [access, setAccess] = useState({ checking: true, error: '' });
  const navigate = useNavigate();
  useEffect(() => {
    getAdminData('overview').then(() => setAccess({ checking: false, error: '' }))
      .catch(error => setAccess({ checking: false, error: error.message || 'Administrator access required.' }));
  }, []);

  if (access.checking) return <div className="min-h-screen grid place-items-center"><LoadingSpinner message="Checking administrator access…" /></div>;
  if (access.error) return <main className="min-h-screen grid place-items-center p-6"><Card className="max-w-md p-7 text-center"><h1 className="text-xl font-bold text-navy-900">Admin access unavailable</h1><p role="alert" className="mt-2 text-sm text-rose-600">{access.error}</p><Button className="mt-5" onClick={() => navigate('/login')}>Go to login</Button></Card></main>;

  return (
    <div className="min-h-screen bg-[#f8fafc] flex">
      <AdminSidebar
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
      />

      <div className="flex-1 flex flex-col min-w-0 lg:pl-64 transition-all duration-300">
        <Navbar onMenuClick={() => setIsSidebarOpen(true)} />

        <main className="flex-1 p-4 md:p-8 max-w-7xl w-full mx-auto animate-fade-in">
          <Outlet />
        </main>

        <footer className="py-4 px-8 text-center text-xs text-navy-400 border-t border-navy-100/60">
          <p>© 2026 StudySync Administration Portal. Internal use only.</p>
        </footer>
      </div>
    </div>
  );
};

export default AdminLayout;
