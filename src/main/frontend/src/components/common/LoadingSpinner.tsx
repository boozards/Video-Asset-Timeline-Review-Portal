interface LoadingSpinnerProps {
  label?: string;
}

export function LoadingSpinner({ label }: LoadingSpinnerProps) {
  return (
    <div className="loader-container">
      <div className="loader-spinner"></div>
      {label && <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>{label}</span>}
    </div>
  );
}
