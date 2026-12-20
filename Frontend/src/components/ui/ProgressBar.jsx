import React from 'react';

const colors = {
  primary: 'bg-primary-600',
  secondary: 'bg-secondary-600',
  success: 'bg-emerald-500',
  warning: 'bg-amber-500',
  danger: 'bg-rose-500',
};

const heights = {
  sm: 'h-1.5',
  md: 'h-2.5',
  lg: 'h-4',
};

export const ProgressBar = ({
  value = 0,
  max = 100,
  label,
  showValue = false,
  color = 'primary',
  size = 'md',
  className = '',
}) => {
  const percentage = Math.min(Math.max(Math.round((value / max) * 100), 0), 100);
  const colorClass = colors[color] || colors.primary;
  const heightClass = heights[size] || heights.md;

  return (
    <div className={`w-full flex flex-col gap-1.5 ${className}`}>
      {(label || showValue) && (
        <div className="flex items-center justify-between text-xs font-semibold text-navy-700">
          {label && <span>{label}</span>}
          {showValue && <span className="text-navy-500">{percentage}%</span>}
        </div>
      )}
      
      <div className={`w-full bg-navy-100 rounded-full overflow-hidden ${heightClass}`}>
        <div
          className={`h-full rounded-full transition-all duration-500 ease-out ${colorClass}`}
          style={{ width: `${percentage}%` }}
          role="progressbar"
          aria-valuenow={percentage}
          aria-valuemin={0}
          aria-valuemax={100}
        />
      </div>
    </div>
  );
};

export default ProgressBar;
