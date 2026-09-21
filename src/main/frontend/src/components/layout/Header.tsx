import { Plus } from 'lucide-react';

interface HeaderProps {
  onNewProjectClick: () => void;
}

export function Header({ onNewProjectClick }: HeaderProps) {
  return (
    <header className="app-header">
      <div className="logo-section">
        <span className="logo-badge">DVA</span>
        <h1 className="logo-title">Cloud Video Ingest & Timeline Review Portal</h1>
      </div>
      <div style={{ display: 'flex', gap: '14px', alignItems: 'center' }}>
        <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>
          Review Workspace
        </span>
        <button className="btn btn-primary" onClick={onNewProjectClick}>
          <Plus size={16} /> New Project
        </button>
      </div>
    </header>
  );
}
