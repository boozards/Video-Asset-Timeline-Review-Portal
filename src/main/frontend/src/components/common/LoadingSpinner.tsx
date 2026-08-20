import React from 'react';

interface LoadingSpinnerProps {
  label?: string;
}

export const LoadingSpinner: React.FC<LoadingSpinnerProps> = ({ label }) => {
  return (
    <div className="loader-container">
      <div className="loader-spinner"></div>
      {label && <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>{label}</span>}
    </div>
  );
};
