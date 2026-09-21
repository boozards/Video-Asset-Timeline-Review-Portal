import type { RefObject } from 'react';
import { Film, AlertTriangle, RefreshCw } from 'lucide-react';
import type { VideoAsset } from '../../types/asset.types';
import { VideoControls } from './VideoControls';

interface VideoPlayerProps {
  asset: VideoAsset | null;
  videoRef: RefObject<HTMLVideoElement | null>;
  isPlaying: boolean;
  currentTime: number;
  duration: number;
  isActionLoading: boolean;
  onPlayPause: () => void;
  onSeek: (seconds: number) => void;
  onTimeUpdate: () => void;
  onLoadedMetadata: () => void;
  onRetryPipeline: () => void;
}

export function VideoPlayer({
  asset,
  videoRef,
  isPlaying,
  currentTime,
  duration,
  onPlayPause,
  onSeek,
  onTimeUpdate,
  onLoadedMetadata,
  onRetryPipeline,
}: VideoPlayerProps) {
  if (!asset) {
    return (
      <div className="video-player-pane">
        <div className="loader-container">
          <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>
            Select an asset to begin review
          </span>
        </div>
      </div>
    );
  }

  return (
    <div className="video-player-pane">
      {asset.status === 'READY' ? (
        <>
          <video
            ref={videoRef}
            src={asset.videoUrl}
            className="video-element"
            onTimeUpdate={onTimeUpdate}
            onLoadedMetadata={onLoadedMetadata}
            onClick={onPlayPause}
          />
          <VideoControls
            isPlaying={isPlaying}
            currentTime={currentTime}
            duration={duration}
            onPlayPause={onPlayPause}
            onJumpBack={() => onSeek(Math.max(0, currentTime - 5))}
          />
        </>
      ) : asset.status === 'PROCESSING' ? (
        <div className="loader-container">
          <div className="loader-spinner"></div>
          <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500 }}>Processing Media Asset...</h3>
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '320px' }}>
            Generating playback proxies and extracting keyframe thumbnails. Track progress in the pipeline panel.
          </span>
        </div>
      ) : asset.status === 'FAILED' ? (
        <div className="loader-container" style={{ color: 'hsl(var(--status-error))' }}>
          <AlertTriangle size={48} />
          <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500, color: 'white' }}>Processing Failed</h3>
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '320px', marginBottom: '12px' }}>
            An error occurred during transcode or ingest. Check task logs to retry.
          </span>
          <button
            className="btn btn-secondary"
            style={{ borderColor: 'hsl(var(--status-error))', color: 'white' }}
            onClick={onRetryPipeline}
          >
            <RefreshCw size={14} /> Retry Processing
          </button>
        </div>
      ) : (
        <div className="loader-container">
          <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>Queued for processing...</span>
        </div>
      )}
    </div>
  );
}
