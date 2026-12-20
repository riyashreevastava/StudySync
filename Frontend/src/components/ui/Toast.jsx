import React from 'react';
import { CheckCircle2, AlertCircle, Info, AlertTriangle, X } from 'lucide-react';

const icons = {
  success: CheckCircle2,
  error: AlertCircle,
  info: Info,
  warning: AlertTriangle,
};

export const Toast = ({
  type = 'info',
  title,
  message,
  onClose,
  className = '',
}) => {
  const Icon = icons[type] || Info;

  return (
    <div className={`flex items-start gap-3 p-4 rounded-2xl border bg-white shadow-card ${className}`}>
      <Icon className="w-5 h-5 shrink-0 mt-0.5 text-primary-600" />
      <div className="flex-1 text-left">
        {title && <h4 className="text-xs font-bold text-navy-900">{title}</h4>}
        {message && <p className="text-xs text-navy-600 mt-0.5">{message}</p>}
      </div>
      {onClose && (
        <button
          type="button"
          onClick={onClose}
          className="text-navy-400 hover:text-navy-700 p-1 rounded-lg"
        >
          <X className="w-4 h-4" />
        </button>
      )}
    </div>
  );
};

export default Toast;
