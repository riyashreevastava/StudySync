import React from 'react';
import { Inbox } from 'lucide-react';
import Button from './Button';

export const EmptyState = ({
  icon: Icon = Inbox,
  title = 'No data available',
  description = 'There is currently no information to display here.',
  actionText,
  onAction,
  className = '',
}) => {
  return (
    <div className={`flex flex-col items-center justify-center p-8 md:p-12 text-center rounded-2xl bg-navy-50/50 border border-dashed border-navy-200 ${className}`}>
      <div className="w-14 h-14 rounded-2xl bg-white shadow-soft flex items-center justify-center text-primary-500 mb-4 border border-navy-100">
        <Icon className="w-7 h-7" />
      </div>
      <h4 className="text-base font-bold text-navy-800 mb-1">{title}</h4>
      <p className="text-xs md:text-sm text-navy-500 max-w-sm mb-5 leading-relaxed">{description}</p>
      {actionText && onAction && (
        <Button variant="primary" size="sm" onClick={onAction}>
          {actionText}
        </Button>
      )}
    </div>
  );
};

export default EmptyState;
