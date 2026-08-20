import React from 'react';
import type { AssetStatus } from '../../types/asset.types';

interface StatusBadgeProps {
  status: AssetStatus;
}

export const StatusBadge: React.FC<StatusBadgeProps> = ({ status }) => {
  return (
    <span className={`badge-status badge-${status.toLowerCase()}`}>
      {status}
    </span>
  );
};
