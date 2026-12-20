import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Users,
  Clock,
  CheckSquare,
  BookOpen,
  Target,
  FileText,
  BarChart3,
  MessageSquare,
  Award,
  Settings,
  Terminal,
  HelpCircle,
  LogOut,
  X,
  GraduationCap
} from 'lucide-react';

const adminNavItems = [
  { name: 'Dashboard', path: '/admin', icon: LayoutDashboard, exact: true },
  { name: 'Users', path: '/admin/users', icon: Users },
  { name: 'Study Sessions', path: '/admin/study-sessions', icon: Clock },
  { name: 'Tasks', path: '/admin/tasks', icon: CheckSquare },
  { name: 'Subjects', path: '/admin/subjects', icon: BookOpen },
  { name: 'Goals', path: '/admin/goals', icon: Target },
  { name: 'Reports', path: '/admin/reports', icon: FileText },
  { name: 'Analytics', path: '/admin/analytics', icon: BarChart3 },
  { name: 'Feedback', path: '/admin/feedback', icon: MessageSquare },
  { name: 'Achievements', path: '/admin/achievements', icon: Award },
  { name: 'Admin Settings', path: '/admin/settings', icon: Settings },
  { name: 'System Logs', path: '/admin/system-logs', icon: Terminal },
  { name: 'Support', path: '/admin/support', icon: HelpCircle },
];

const AdminSidebar = ({ isOpen, onClose }) => {
  const navigate = useNavigate();
  const userName = localStorage.getItem('userName') || 'Administrator';
  const userEmail = localStorage.getItem('userEmail') || '';
  const initials = userName.split(' ').map((part) => part[0]).slice(0, 2).join('').toUpperCase() || 'AD';

  const handleLogout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    localStorage.removeItem('userName');
    sessionStorage.clear();
    navigate('/login');
  };

  return (
    <>
      {/* Mobile Backdrop */}
      {isOpen && (
        <div
          className="fixed inset-0 z-40 bg-navy-950/40 backdrop-blur-sm lg:hidden"
          onClick={onClose}
          aria-hidden="true"
        />
      )}

      <aside
        className={`fixed top-0 left-0 z-40 h-full w-64 bg-white border-r border-navy-100 flex flex-col justify-between transition-transform duration-300 ease-in-out lg:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        <div className="flex flex-col flex-1 min-h-0">
          {/* Top Logo & Admin Badge */}
          <div className="h-16 flex items-center justify-between px-6 border-b border-navy-100/80">
            <div className="flex items-center gap-2.5">
              <img
                src="/assets/studysync-logo.png"
                alt="StudySync"
                className="h-7 w-auto object-contain"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'inline';
                }}
              />
              <span className="hidden font-bold text-navy-900">StudySync</span>
              <span className="px-2 py-0.5 text-[10px] font-bold rounded-md bg-secondary-100 text-secondary-700 uppercase tracking-wider">
                Admin
              </span>
            </div>

            <button
              type="button"
              onClick={onClose}
              className="lg:hidden p-1.5 text-navy-400 hover:text-navy-700 rounded-xl"
              aria-label="Close sidebar"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Admin Navigation */}
          <div className="flex-1 overflow-y-auto px-3.5 py-4 space-y-1">
            <div className="px-3 pb-2 text-[10px] font-bold uppercase tracking-wider text-navy-400">
              Admin Portal
            </div>

            {adminNavItems.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.path}
                  to={item.path}
                  end={item.exact}
                  onClick={() => onClose?.()}
                  className={({ isActive }) =>
                    `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold transition-all duration-150 ${
                      isActive
                        ? 'bg-secondary-50 text-secondary-700 shadow-sm'
                        : 'text-navy-600 hover:text-navy-900 hover:bg-navy-50'
                    }`
                  }
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span>{item.name}</span>
                </NavLink>
              );
            })}

            {/* Link back to Student Portal */}
            <div className="pt-4 px-3 pb-1 text-[10px] font-bold uppercase tracking-wider text-navy-400">
              Switch View
            </div>
            <NavLink
              to="/dashboard"
              onClick={() => onClose?.()}
              className="flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold text-primary-600 hover:bg-primary-50 transition-colors"
            >
              <GraduationCap className="w-4 h-4 shrink-0 text-primary-500" />
              <span>Student Dashboard</span>
            </NavLink>
          </div>
        </div>

        {/* Admin Footer */}
        <div className="p-4 border-t border-navy-100 bg-navy-50/40">
          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-3 flex-1 min-w-0">
              <div className="w-9 h-9 rounded-full bg-secondary-600 text-white font-bold text-xs flex items-center justify-center shrink-0 shadow-sm">
                {initials}
              </div>
              <div className="flex-1 min-w-0 text-left">
                <p className="text-xs font-bold text-navy-900 truncate">{userName}</p>
                <p className="text-[11px] text-navy-500 truncate">{userEmail || 'Administrator'}</p>
              </div>
            </div>

            <button
              type="button"
              onClick={handleLogout}
              className="p-2 text-navy-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition-colors shrink-0"
              title="Log out"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </aside>
    </>
  );
};

export default AdminSidebar;
