import React from 'react';
import { Layers } from 'lucide-react';
import type { VideoAsset } from '../../types/asset.types';
import { StatusBadge } from '../common/StatusBadge';
import { formatTime } from '../../utils/formatters';

interface MediaCardProps {
  asset: VideoAsset;
  isActive: boolean;
  onSelect: (asset: VideoAsset) => void;
}

export const MediaCard: React.FC<MediaCardProps> = ({ asset, isActive, onSelect }) => {
  return (
    <div 
      className={`media-card ${isActive ? 'active' : ''}`}
      onClick={() => onSelect(asset)}
    >
      {asset.thumbnailUrl ? (
        <img src={asset.thumbnailUrl} className="media-thumb" alt={asset.name} />
      ) : (
        <div className="media-thumb-placeholder">
          <Layers size={36} />
        </div>
      )}
      <div className="media-info">
        <h4 className="media-title">{asset.name}</h4>
        <div className="media-duration">
          <span>{formatTime(asset.durationInSeconds)}</span>
          <StatusBadge status={asset.status} />
        </div>
      </div>
    </div>
  );
};
