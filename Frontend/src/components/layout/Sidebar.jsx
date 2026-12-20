import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Timer,
  CheckSquare,
  BookOpen,
  Clock,
  Calendar,
  Target,
  BarChart3,
  FileText,
  Award,
  User,
  Settings,
  MessageSquare,
  LogOut,
  X,
  ShieldAlert,
  BrainCircuit,
  Briefcase
} from 'lucide-react';

const studentNavItems = [
  { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
  { name: 'Study Timer', path: '/study-timer', icon: Timer },
  { name: 'Tasks', path: '/tasks', icon: CheckSquare },
  { name: 'Subjects', path: '/subjects', icon: BookOpen },
  { name: 'Study Sessions', path: '/study-sessions', icon: Clock },
  { name: 'Calendar', path: '/calendar', icon: Calendar },
  { name: 'Goals', path: '/goals', icon: Target },
  { name: 'Quiz Center', path: '/quiz', icon: BrainCircuit },
  { name: 'CV Builder', path: '/cv-builder', icon: Briefcase },
  { name: 'Analytics', path: '/analytics', icon: BarChart3 },
  { name: 'Reports', path: '/reports', icon: FileText },
  { name: 'Achievements', path: '/achievements', icon: Award },
  { name: 'Profile', path: '/profile', icon: User },
  { name: 'Settings', path: '/settings', icon: Settings },
  { name: 'Feedback', path: '/feedback', icon: MessageSquare },
];

export const Sidebar = ({ isOpen, onClose }) => {
  const navigate = useNavigate();

  // Read real user info from localStorage (set during login)
  const userName = localStorage.getItem('userName') || 'Student';
  const userRole = localStorage.getItem('userRole') || 'STUDENT';
  const userInitials = userName
    .split(' ')
    .map((n) => n[0])
    .slice(0, 2)
    .join('')
    .toUpperCase() || 'S';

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
          className="fixed inset-0 z-40 bg-navy-950/40 backdrop-blur-sm lg:hidden transition-opacity"
          onClick={onClose}
          aria-hidden="true"
        />
      )}

      {/* Sidebar Container */}
      <aside
        className={`fixed top-0 left-0 z-40 h-full w-64 bg-white border-r border-navy-100 flex flex-col justify-between transition-transform duration-300 ease-in-out lg:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {/* Top Header & Logo */}
        <div className="flex flex-col flex-1 min-h-0">
          <div className="h-16 flex items-center justify-between px-6 border-b border-navy-100/80">
            <NavLink to="/dashboard" className="flex items-center gap-3">
              <img
                src="/assets/studysync-logo.png"
                alt="StudySync Logo"
                className="h-8 w-auto object-contain"
                onError={(e) => {
                  e.target.style.display = 'none';
                  e.target.nextSibling.style.display = 'flex';
                }}
              />
              <div className="hidden items-center gap-2">
                <div className="w-8 h-8 rounded-xl bg-primary-600 flex items-center justify-center text-white font-black text-sm">
                  SS
                </div>
                <span className="text-xl font-bold text-navy-900 tracking-tight">
                  Study<span className="text-primary-600">Sync</span>
                </span>
              </div>
            </NavLink>

            {/* Mobile close button */}
            <button
              type="button"
              onClick={onClose}
              className="lg:hidden p-1.5 text-navy-400 hover:text-navy-700 hover:bg-navy-100 rounded-xl"
              aria-label="Close sidebar"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          {/* Navigation Links (Scrollable) */}
          <div className="flex-1 overflow-y-auto px-3.5 py-4 space-y-1">
            <div className="px-3 pb-2 text-[10px] font-bold uppercase tracking-wider text-navy-400">
              Menu
            </div>
            {studentNavItems.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.path}
                  to={item.path}
                  onClick={() => onClose?.()}
                  className={({ isActive }) =>
                    `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold transition-all duration-150 ${
                      isActive
                        ? 'bg-primary-50 text-primary-600 shadow-sm'
                        : 'text-navy-600 hover:text-navy-900 hover:bg-navy-50'
                    }`
                  }
                >
                  <Icon className="w-4 h-4 shrink-0" />
                  <span>{item.name}</span>
                </NavLink>
              );
            })}

            {userRole.toUpperCase() === 'ADMIN' && <>
              <div className="pt-4 px-3 pb-1 text-[10px] font-bold uppercase tracking-wider text-navy-400">
                Administration
              </div>
              <NavLink
                to="/admin"
                onClick={() => onClose?.()}
                className={({ isActive }) =>
                  `flex items-center gap-3 px-3.5 py-2.5 rounded-xl text-xs font-semibold transition-all duration-150 ${
                    isActive
                      ? 'bg-secondary-50 text-secondary-600 shadow-sm'
                      : 'text-navy-500 hover:text-secondary-600 hover:bg-secondary-50/50'
                  }`
                }
              >
                <ShieldAlert className="w-4 h-4 shrink-0 text-secondary-500" />
                <span>Admin Portal</span>
              </NavLink>
            </>}
          </div>
        </div>

        {/* Bottom User & Logout Section */}
        <div className="p-4 border-t border-navy-100 bg-navy-50/40">
          <div className="flex items-center justify-between gap-3">
            <NavLink
              to="/profile"
              onClick={() => onClose?.()}
              className="flex items-center gap-3 flex-1 min-w-0 group"
            >
              <div className="w-9 h-9 rounded-full bg-primary-600 text-white font-bold text-xs flex items-center justify-center shrink-0 shadow-sm group-hover:ring-2 group-hover:ring-primary-400 transition-all">
                {userInitials}
              </div>
              <div className="flex-1 min-w-0 text-left">
                <p className="text-xs font-bold text-navy-900 truncate group-hover:text-primary-600 transition-colors">
                  {userName.split(' ')[0]}
                </p>
                <p className="text-[11px] text-navy-500 truncate">
                  {userRole.charAt(0) + userRole.slice(1).toLowerCase()}
                </p>
              </div>
            </NavLink>

            <button
              type="button"
              onClick={handleLogout}
              className="p-2 text-navy-400 hover:text-rose-600 hover:bg-rose-50 rounded-xl transition-colors shrink-0"
              title="Log out"
              aria-label="Log out"
            >
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        </div>
      </aside>
    </>
  );
};

export default Sidebar;
