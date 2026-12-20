import React, { useState, useRef, useEffect } from 'react';
import { useLocation, useNavigate, Link } from 'react-router-dom';
import { useToast } from '../../context/ToastContext';
import {
  getNotifications,
  getUnreadNotificationCount,
  markNotificationRead,
  markAllNotificationsRead,
} from '../../services/notificationService';
import {
  Menu,
  Bell,
  ChevronDown,
  User,
  Settings,
  LogOut,
  CheckCircle2,
  Clock
} from 'lucide-react';

const routeTitles = {
  '/dashboard': 'Dashboard',
  '/study-timer': 'Study Timer',
  '/tasks': 'Tasks',
  '/subjects': 'Subjects',
  '/study-sessions': 'Study Sessions',
  '/calendar': 'Calendar',
  '/goals': 'Goals',
  '/analytics': 'Analytics',
  '/reports': 'Reports',
  '/achievements': 'Achievements',
  '/profile': 'Profile',
  '/settings': 'Settings',
  '/feedback': 'Feedback',
  '/quiz': 'Quiz Center',
  '/quiz/history': 'Quiz History',
  '/cv-builder': 'CV Builder',
  '/cv-builder/new': 'Create Resume',
  '/admin': 'Admin Dashboard',
  '/admin/users': 'Admin • Users',
  '/admin/study-sessions': 'Admin • Study Sessions',
  '/admin/tasks': 'Admin • Tasks',
  '/admin/subjects': 'Admin • Subjects',
  '/admin/goals': 'Admin • Goals',
  '/admin/reports': 'Admin • Reports',
  '/admin/analytics': 'Admin • Analytics',
  '/admin/feedback': 'Admin • Feedback',
  '/admin/achievements': 'Admin • Achievements',
  '/admin/settings': 'Admin Settings',
  '/admin/system-logs': 'Admin • System Logs',
  '/admin/support': 'Admin • Support',
};

export const Navbar = ({ onMenuClick }) => {
  const location = useLocation();
  const navigate = useNavigate();
  const [showNotifications, setShowNotifications] = useState(false);
  const [showUserMenu, setShowUserMenu] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [notificationLoading, setNotificationLoading] = useState(true);
  const [notificationError, setNotificationError] = useState('');
  const [updatingNotificationId, setUpdatingNotificationId] = useState(null);
  const [isMarkingAll, setIsMarkingAll] = useState(false);
  const toast = useToast();

  // Read real user info from localStorage (set during login)
  const userName = localStorage.getItem('userName') || 'Student';
  const userEmail = localStorage.getItem('userEmail') || '';
  const userInitials = userName
    .split(' ')
    .map((n) => n[0])
    .slice(0, 2)
    .join('')
    .toUpperCase() || 'S';

  const loadNotifications = async () => {
    if (!localStorage.getItem('token')) {
      setNotifications([]);
      setUnreadCount(0);
      setNotificationLoading(false);
      return;
    }
    setNotificationLoading(true);
    setNotificationError('');
    try {
      const [items, count] = await Promise.all([
        getNotifications(),
        getUnreadNotificationCount(),
      ]);
      setNotifications(items || []);
      setUnreadCount(count || 0);
    } catch (error) {
      setNotificationError(error.message || 'Could not load notifications.');
    } finally {
      setNotificationLoading(false);
    }
  };

  useEffect(() => {
    loadNotifications();
    // Navbar mounts after login and on refresh, restoring persisted read status.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const openNotification = async (notification) => {
    if (!notification.read) {
      const previousNotifications = notifications;
      const previousCount = unreadCount;
      setUpdatingNotificationId(notification.id);
      setNotificationError('');
      setNotifications((items) => items.map((item) => item.id === notification.id ? { ...item, read: true } : item));
      setUnreadCount((count) => Math.max(0, count - 1));
      try {
        const updated = await markNotificationRead(notification.id);
        setNotifications((items) => items.map((item) => item.id === notification.id ? updated : item));
        toast.success('Notification marked as read.');
        const target = updated.targetPath;
        setShowNotifications(false);
        if (target && target.startsWith('/') && !target.startsWith('//')) navigate(target);
      } catch (error) {
        setNotifications(previousNotifications);
        setUnreadCount(previousCount);
        setNotificationError(error.message || 'Could not mark this notification as read.');
      } finally {
        setUpdatingNotificationId(null);
      }
      return;
    }

    setShowNotifications(false);
    if (notification.targetPath && notification.targetPath.startsWith('/') && !notification.targetPath.startsWith('//')) {
      navigate(notification.targetPath);
    }
  };

  const handleMarkAllRead = async () => {
    if (unreadCount === 0 || isMarkingAll) return;
    const previousNotifications = notifications;
    const previousCount = unreadCount;
    setIsMarkingAll(true);
    setNotificationError('');
    setNotifications((items) => items.map((item) => ({ ...item, read: true })));
    setUnreadCount(0);
    try {
      const result = await markAllNotificationsRead();
      setUnreadCount(result.unreadCount || 0);
      toast.success('All notifications are marked as read.');
    } catch (error) {
      setNotifications(previousNotifications);
      setUnreadCount(previousCount);
      setNotificationError(error.message || 'Could not mark notifications as read.');
    } finally {
      setIsMarkingAll(false);
    }
  };

  const handleLogout = () => {
    setShowUserMenu(false);
    localStorage.removeItem('token');
    localStorage.removeItem('userEmail');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
    localStorage.removeItem('userName');
    sessionStorage.clear();
    navigate('/login');
  };

  const notifRef = useRef(null);
  const userRef = useRef(null);

  let currentTitle = routeTitles[location.pathname];
  if (!currentTitle) {
    if (location.pathname.startsWith('/quiz/take')) {
      currentTitle = 'Take Quiz';
    } else if (location.pathname.startsWith('/quiz/results')) {
      currentTitle = 'Quiz Results';
    } else if (location.pathname.startsWith('/cv-builder') && location.pathname.endsWith('/edit')) {
      currentTitle = 'Edit Resume';
    } else if (location.pathname.startsWith('/cv-builder') && location.pathname.endsWith('/preview')) {
      currentTitle = 'Resume Preview';
    } else {
      currentTitle = 'StudySync';
    }
  }

  // Close dropdowns on outside click
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (notifRef.current && !notifRef.current.contains(event.target)) {
        setShowNotifications(false);
      }
      if (userRef.current && !userRef.current.contains(event.target)) {
        setShowUserMenu(false);
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  return (
    <header className="sticky top-0 z-30 h-16 bg-white/90 backdrop-blur-md border-b border-navy-100/80 px-4 md:px-8 flex items-center justify-between gap-4">
      {/* Left: Mobile Toggle & Page Title */}
      <div className="flex items-center gap-3 md:gap-4">
        <button
          type="button"
          onClick={onMenuClick}
          className="lg:hidden p-2 text-navy-600 hover:text-navy-900 hover:bg-navy-100 rounded-xl transition-colors"
          aria-label="Open menu"
        >
          <Menu className="w-5 h-5" />
        </button>

        <div>
          <h1 className="text-lg md:text-xl font-extrabold text-navy-900 tracking-tight">
            {currentTitle}
          </h1>
        </div>
      </div>

      {/* Right: Notifications & User Avatar */}
      <div className="flex items-center gap-2 md:gap-3">
        {/* Notification Bell */}
        <div className="relative" ref={notifRef}>
          <button
            type="button"
            onClick={() => setShowNotifications(!showNotifications)}
            className="relative p-2 text-navy-600 hover:text-navy-900 hover:bg-navy-100 rounded-xl transition-colors"
            aria-label="Notifications"
          >
            <Bell className="w-5 h-5" />
            {unreadCount > 0 && <span className="absolute -top-1 -right-1 min-w-4 h-4 px-1 bg-rose-500 text-white text-[10px] font-bold rounded-full flex items-center justify-center ring-2 ring-white" aria-label={`${unreadCount} unread notifications`}>
              {unreadCount > 99 ? '99+' : unreadCount}
            </span>}
          </button>

          {/* Notifications Dropdown */}
          {showNotifications && (
            <div className="absolute right-0 mt-2 w-80 bg-white rounded-2xl border border-navy-100 shadow-elevated py-2 z-50 animate-scale-up">
              <div className="px-4 py-2 border-b border-navy-100 flex items-center justify-between gap-3">
                <h4 className="text-xs font-bold text-navy-900">Notifications</h4>
                <button type="button" onClick={handleMarkAllRead} disabled={unreadCount === 0 || isMarkingAll || notificationLoading}
                  className="text-[11px] text-primary-600 font-semibold hover:underline disabled:text-navy-400 disabled:no-underline disabled:cursor-not-allowed">
                  {isMarkingAll ? 'Marking…' : 'Mark all as read'}
                </button>
              </div>
              <div className="py-2 px-2 space-y-1 max-h-[min(65vh,28rem)] overflow-y-auto">
                {notificationLoading ? (
                  <div className="p-5 text-center text-xs text-navy-500" role="status">Loading notifications…</div>
                ) : notificationError ? (
                  <div className="p-4 text-center" role="alert">
                    <p className="text-xs text-rose-600">{notificationError}</p>
                    <button type="button" onClick={loadNotifications} className="mt-2 text-xs font-semibold text-primary-600 hover:underline">Try again</button>
                  </div>
                ) : notifications.length === 0 ? (
                  <div className="p-5 text-center text-xs text-navy-500">You’re all caught up. No notifications yet.</div>
                ) : notifications.map((notification) => (
                  <button key={notification.id} type="button" onClick={() => openNotification(notification)}
                    disabled={updatingNotificationId === notification.id}
                    className={`w-full text-left p-2.5 rounded-xl transition-colors flex items-start gap-3 disabled:opacity-60 ${notification.read ? 'hover:bg-navy-50' : 'bg-primary-50 hover:bg-primary-100'}`}>
                    <div className={`w-8 h-8 rounded-full flex items-center justify-center shrink-0 ${notification.read ? 'bg-navy-100 text-navy-500' : 'bg-primary-100 text-primary-600'}`}>
                      {notification.title?.toLowerCase().includes('task') ? <CheckCircle2 className="w-4 h-4" /> : <Clock className="w-4 h-4" />}
                    </div>
                    <div className="text-left flex-1 min-w-0">
                      <p className={`text-xs ${notification.read ? 'font-medium text-navy-700' : 'font-bold text-navy-900'}`}>{notification.title}</p>
                      <p className="text-[11px] text-navy-500 mt-0.5">{notification.message}</p>
                      <span className="text-[10px] text-navy-400 mt-1 block">{notification.createdAt ? new Date(notification.createdAt).toLocaleString() : ''}</span>
                    </div>
                    {!notification.read && <span className="mt-1.5 w-2 h-2 rounded-full bg-primary-600 shrink-0" aria-label="Unread" />}
                  </button>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* User Profile Pill */}
        <div className="relative" ref={userRef}>
          <button
            type="button"
            onClick={() => setShowUserMenu(!showUserMenu)}
            className="flex items-center gap-2.5 p-1.5 pl-2 rounded-xl hover:bg-navy-100/80 transition-colors"
          >
            <div className="w-8 h-8 rounded-full bg-primary-600 text-white font-bold text-xs flex items-center justify-center shrink-0 shadow-sm">
              {userInitials}
            </div>
            <span className="hidden sm:inline-block text-xs font-bold text-navy-900">
              {userName.split(' ')[0]}
            </span>
            <ChevronDown className="w-4 h-4 text-navy-400" />
          </button>

          {/* User Menu Dropdown */}
          {showUserMenu && (
            <div className="absolute right-0 mt-2 w-56 bg-white rounded-2xl border border-navy-100 shadow-elevated py-2 z-50 animate-scale-up">
              <div className="px-4 py-2.5 border-b border-navy-100">
                <p className="text-xs font-bold text-navy-900">{userName}</p>
                <p className="text-[11px] text-navy-400 truncate">{userEmail}</p>
              </div>

              <div className="py-1.5 px-2">
                <Link
                  to="/profile"
                  onClick={() => setShowUserMenu(false)}
                  className="flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-navy-700 hover:bg-navy-50 hover:text-navy-900 rounded-xl transition-colors"
                >
                  <User className="w-4 h-4 text-navy-400" />
                  <span>My Profile</span>
                </Link>
                <Link
                  to="/settings"
                  onClick={() => setShowUserMenu(false)}
                  className="flex items-center gap-2.5 px-3 py-2 text-xs font-medium text-navy-700 hover:bg-navy-50 hover:text-navy-900 rounded-xl transition-colors"
                >
                  <Settings className="w-4 h-4 text-navy-400" />
                  <span>Settings</span>
                </Link>
              </div>

              <div className="border-t border-navy-100 pt-1.5 px-2">
                <button
                  type="button"
                  onClick={handleLogout}
                  className="w-full flex items-center gap-2.5 px-3 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-50 rounded-xl transition-colors text-left"
                >
                  <LogOut className="w-4 h-4" />
                  <span>Log out</span>
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  );
};

export default Navbar;
