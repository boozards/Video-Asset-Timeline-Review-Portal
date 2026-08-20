import React from 'react';
import { Plus } from 'lucide-react';

interface HeaderProps {
  onNewProjectClick: () => void;
}

export const Header: React.FC<HeaderProps> = ({ onNewProjectClick }) => {
  return (
    <header className="app-header">
      <div className="logo-section">
        <span className="logo-badge">DVA</span>
        <h1 className="logo-title">Cloud Video Ingest & Timeline Review Portal</h1>
      </div>
      <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
        <span style={{ fontSize: '0.8rem', color: 'hsl(var(--text-muted))' }}>
          Adobe SE Prep Workspace
        </span>
        <button className="btn btn-primary" onClick={onNewProjectClick}>
          <Plus size={16} /> New Asset Project
        </button>
      </div>
    </header>
  );
};
