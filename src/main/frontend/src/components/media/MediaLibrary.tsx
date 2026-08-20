import React from 'react';
import { Film } from 'lucide-react';
import type { VideoAsset } from '../../types/asset.types';
import { MediaCard } from './MediaCard';
import { LoadingSpinner } from '../common/LoadingSpinner';

interface MediaLibraryProps {
  assets: VideoAsset[];
  selectedAsset: VideoAsset | null;
  isLoading: boolean;
  onSelectAsset: (asset: VideoAsset) => void;
}

export const MediaLibrary: React.FC<MediaLibraryProps> = ({
  assets,
  selectedAsset,
  isLoading,
  onSelectAsset,
}) => {
  return (
    <section className="dva-panel">
      <div className="panel-header">
        <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <Film size={14} /> Media Library
        </span>
        <span style={{ fontSize: '0.75rem', opacity: 0.6 }}>{assets.length} items</span>
      </div>
      <div className="panel-content" style={{ padding: '12px' }}>
        {isLoading ? (
          <LoadingSpinner label="Loading Assets..." />
        ) : (
          assets.map(asset => (
            <MediaCard
              key={asset.id}
              asset={asset}
              isActive={selectedAsset?.id === asset.id}
              onSelect={onSelectAsset}
            />
          ))
        )}
      </div>
    </section>
  );
};
