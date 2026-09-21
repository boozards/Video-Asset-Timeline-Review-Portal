import type { AssetStatus } from '../../types/asset.types';

interface StatusBadgeProps {
  status: AssetStatus;
}

export function StatusBadge({ status }: StatusBadgeProps) {
  return (
    <span className={`badge-status badge-${status.toLowerCase()}`}>
      {status}
    </span>
  );
}
