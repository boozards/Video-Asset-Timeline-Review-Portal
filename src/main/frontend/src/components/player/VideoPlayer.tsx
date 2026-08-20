import React from 'react';
import { Film, AlertTriangle, RefreshCw } from 'lucide-react';
import type { VideoAsset } from '../../types/asset.types';
import { VideoControls } from './VideoControls';

interface VideoPlayerProps {
  asset: VideoAsset | null;
  videoRef: React.RefObject<HTMLVideoElement | null>;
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

export const VideoPlayer: React.FC<VideoPlayerProps> = ({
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
}) => {
  if (!asset) {
    return (
      <div className="video-player-pane">
        <div className="loader-container">
          <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>
            Please select a project to review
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
          <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500 }}>Asset is Ingesting...</h3>
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '300px' }}>
            Adobe cloud services are converting proxy edits and extracting keyframes. Follow progress on the right sidebar.
          </span>
        </div>
      ) : asset.status === 'FAILED' ? (
        <div className="loader-container" style={{ color: 'hsl(var(--status-error))' }}>
          <AlertTriangle size={48} />
          <h3 style={{ fontFamily: 'var(--font-title)', fontWeight: 500, color: 'white' }}>Ingest Pipeline Failed</h3>
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))', textAlign: 'center', maxWidth: '300px', marginBottom: '12px' }}>
            An error occurred during transcoding or rendering. Check task logs to retry.
          </span>
          <button
            className="btn btn-secondary"
            style={{ borderColor: 'hsl(var(--status-error))', color: 'white' }}
            onClick={onRetryPipeline}
          >
            <RefreshCw size={14} /> Recover & Retry Pipeline
          </button>
        </div>
      ) : (
        <div className="loader-container">
          <Film size={48} style={{ color: 'hsl(var(--text-dark))' }} />
          <span style={{ fontSize: '0.85rem', color: 'hsl(var(--text-muted))' }}>Waiting for Cloud Orchestrator...</span>
        </div>
      )}
    </div>
  );
};
