import React from 'react';
import { Loader2 } from 'lucide-react';

const sizes = {
  sm: 'w-4 h-4',
  md: 'w-6 h-6',
  lg: 'w-8 h-8',
  xl: 'w-12 h-12',
};

export const LoadingSpinner = ({
  size = 'md',
  color = 'text-primary-600',
  className = '',
  fullPage = false,
  message,
}) => {
  const spinnerSize = sizes[size] || sizes.md;

  const content = (
    <div className={`flex flex-col items-center justify-center gap-3 ${className}`}>
      <Loader2 className={`animate-spin ${spinnerSize} ${color}`} />
      {message && <p className="text-xs font-medium text-navy-500">{message}</p>}
    </div>
  );

  if (fullPage) {
    return (
      <div className="min-h-[400px] w-full flex items-center justify-center">
        {content}
      </div>
    );
  }

  return content;
};

export default LoadingSpinner;
