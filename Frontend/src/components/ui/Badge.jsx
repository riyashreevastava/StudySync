import React from 'react';

const badgeVariants = {
  primary: 'bg-primary-50 text-primary-700 border-primary-200/50',
  secondary: 'bg-secondary-50 text-secondary-700 border-secondary-200/50',
  success: 'bg-emerald-50 text-emerald-700 border-emerald-200/50',
  warning: 'bg-amber-50 text-amber-700 border-amber-200/50',
  danger: 'bg-rose-50 text-rose-700 border-rose-200/50',
  neutral: 'bg-navy-100 text-navy-700 border-navy-200/50',
  outline: 'bg-transparent text-navy-700 border-navy-200',
};

const dotColors = {
  primary: 'bg-primary-500',
  secondary: 'bg-secondary-500',
  success: 'bg-emerald-500',
  warning: 'bg-amber-500',
  danger: 'bg-rose-500',
  neutral: 'bg-navy-400',
  outline: 'bg-navy-500',
};

export const Badge = ({
  children,
  variant = 'primary',
  size = 'md',
  dot = false,
  className = '',
  ...props
}) => {
  const variantClass = badgeVariants[variant] || badgeVariants.primary;
  const sizeClass = size === 'sm' ? 'px-2 py-0.5 text-xs' : 'px-2.5 py-1 text-xs';

  return (
    <span
      className={`inline-flex items-center gap-1.5 font-medium rounded-full border ${variantClass} ${sizeClass} ${className}`}
      {...props}
    >
      {dot && (
        <span className={`w-1.5 h-1.5 rounded-full shrink-0 ${dotColors[variant] || dotColors.primary}`} />
      )}
      {children}
    </span>
  );
};

export default Badge;
