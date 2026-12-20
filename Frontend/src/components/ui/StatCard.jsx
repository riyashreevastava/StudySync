import React from 'react';
import Card from './Card';

const themeStyles = {
  blue: {
    bg: 'bg-sky-50 text-sky-600 border-sky-100',
    iconBg: 'bg-primary-50 text-primary-600',
  },
  green: {
    bg: 'bg-emerald-50 text-emerald-600 border-emerald-100',
    iconBg: 'bg-emerald-50 text-emerald-600',
  },
  orange: {
    bg: 'bg-amber-50 text-amber-600 border-amber-100',
    iconBg: 'bg-amber-50 text-amber-500',
  },
  purple: {
    bg: 'bg-violet-50 text-violet-600 border-violet-100',
    iconBg: 'bg-secondary-50 text-secondary-600',
  },
};

export const StatCard = ({
  title,
  value,
  subtitle,
  icon: Icon,
  color = 'blue',
  trend,
  className = '',
}) => {
  const theme = themeStyles[color] || themeStyles.blue;

  return (
    <Card className={`p-5 relative overflow-hidden transition-all duration-200 hover:shadow-card hover:-translate-y-0.5 ${className}`}>
      <div className="flex items-start justify-between">
        <div className="flex-1">
          <p className="text-xs font-semibold text-navy-500 uppercase tracking-wider">{title}</p>
          <h3 className="text-2xl lg:text-3xl font-extrabold text-navy-900 mt-2 tracking-tight">{value}</h3>
          
          {subtitle && (
            <p className="text-xs text-navy-400 font-medium mt-1">{subtitle}</p>
          )}

          {trend && (
            <div className="flex items-center gap-1 mt-2 text-xs font-semibold text-emerald-600">
              <span>↑ {trend}</span>
            </div>
          )}
        </div>

        {Icon && (
          <div className={`w-11 h-11 rounded-2xl flex items-center justify-center shrink-0 border border-transparent shadow-soft ${theme.iconBg}`}>
            <Icon className="w-5 h-5" />
          </div>
        )}
      </div>
    </Card>
  );
};

export default StatCard;
