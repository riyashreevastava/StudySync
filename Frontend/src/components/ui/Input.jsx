import React, { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';

export const Input = React.forwardRef(({
  label,
  error,
  helperText,
  type = 'text',
  leftIcon: LeftIcon,
  rightIcon: RightIcon,
  className = '',
  id,
  required,
  ...props
}, ref) => {
  const [showPassword, setShowPassword] = useState(false);
  const inputId = id || (label ? label.toLowerCase().replace(/\s+/g, '-') : undefined);
  const isPassword = type === 'password';
  const resolvedType = isPassword ? (showPassword ? 'text' : 'password') : type;

  return (
    <div className="w-full flex flex-col gap-1.5 text-left">
      {label && (
        <label htmlFor={inputId} className="text-xs font-semibold text-navy-700 select-none">
          {label} {required && <span className="text-error">*</span>}
        </label>
      )}
      
      <div className="relative flex items-center">
        {LeftIcon && (
          <div className="absolute left-3.5 flex items-center pointer-events-none text-navy-400">
            <LeftIcon className="w-4 h-4" />
          </div>
        )}

        <input
          ref={ref}
          id={inputId}
          type={resolvedType}
          className={`w-full h-11 px-3.5 text-sm bg-white text-navy-900 border rounded-xl placeholder:text-navy-400 transition-all duration-150 focus:outline-none focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 disabled:bg-navy-50 disabled:text-navy-400 disabled:cursor-not-allowed ${
            LeftIcon ? 'pl-10' : ''
          } ${
            isPassword || RightIcon ? 'pr-10' : ''
          } ${
            error ? 'border-error focus:border-error focus:ring-error/20' : 'border-navy-200 hover:border-navy-300'
          } ${className}`}
          {...props}
        />

        {isPassword ? (
          <button
            type="button"
            tabIndex={-1}
            onClick={() => setShowPassword(!showPassword)}
            className="absolute right-3.5 flex items-center text-navy-400 hover:text-navy-600 focus:outline-none transition-colors"
            aria-label={showPassword ? 'Hide password' : 'Show password'}
          >
            {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
          </button>
        ) : RightIcon ? (
          <div className="absolute right-3.5 flex items-center pointer-events-none text-navy-400">
            <RightIcon className="w-4 h-4" />
          </div>
        ) : null}
      </div>

      {error ? (
        <p className="text-xs text-error font-medium">{error}</p>
      ) : helperText ? (
        <p className="text-xs text-navy-500">{helperText}</p>
      ) : null}
    </div>
  );
});

Input.displayName = 'Input';
export default Input;
