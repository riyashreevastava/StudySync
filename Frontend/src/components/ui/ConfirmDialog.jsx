import React from 'react';
import Modal from './Modal';
import Button from './Button';
import { AlertTriangle, Info, AlertOctagon } from 'lucide-react';

export const ConfirmDialog = ({
  isOpen,
  onClose,
  onConfirm,
  title = 'Are you sure?',
  message = 'This action cannot be undone.',
  confirmText = 'Confirm',
  cancelText = 'Cancel',
  variant = 'danger',
  isLoading = false,
}) => {
  const icons = {
    danger: <div className="w-12 h-12 rounded-2xl bg-rose-50 border border-rose-100 flex items-center justify-center text-rose-600 shrink-0"><AlertOctagon className="w-6 h-6" /></div>,
    warning: <div className="w-12 h-12 rounded-2xl bg-amber-50 border border-amber-100 flex items-center justify-center text-amber-600 shrink-0"><AlertTriangle className="w-6 h-6" /></div>,
    info: <div className="w-12 h-12 rounded-2xl bg-primary-50 border border-primary-100 flex items-center justify-center text-primary-600 shrink-0"><Info className="w-6 h-6" /></div>,
  };

  const buttonVariants = {
    danger: 'danger',
    warning: 'secondary',
    info: 'primary',
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} maxWidth="max-w-md">
      <div className="flex flex-col items-center text-center">
        {icons[variant] || icons.info}
        <h3 className="text-lg font-bold text-navy-900 mt-4 mb-1.5">{title}</h3>
        <p className="text-sm text-navy-500 mb-6 leading-relaxed">{message}</p>
        
        <div className="flex items-center gap-3 w-full">
          <Button
            variant="outline"
            className="flex-1"
            onClick={onClose}
            disabled={isLoading}
          >
            {cancelText}
          </Button>
          <Button
            variant={buttonVariants[variant] || 'primary'}
            className="flex-1"
            onClick={onConfirm}
            isLoading={isLoading}
          >
            {confirmText}
          </Button>
        </div>
      </div>
    </Modal>
  );
};

export default ConfirmDialog;
