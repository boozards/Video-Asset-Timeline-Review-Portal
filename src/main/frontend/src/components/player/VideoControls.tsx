import React from 'react';
import { Play, Pause, RotateCcw } from 'lucide-react';
import { formatTime } from '../../utils/formatters';

interface VideoControlsProps {
  isPlaying: boolean;
  currentTime: number;
  duration: number;
  onPlayPause: () => void;
  onJumpBack: () => void;
}

export const VideoControls: React.FC<VideoControlsProps> = ({
  isPlaying,
  currentTime,
  duration,
  onPlayPause,
  onJumpBack,
}) => {
  return (
    <div className="playback-controls">
      <button className="control-btn" onClick={onJumpBack} title="Jump back 5s">
        <RotateCcw size={16} />
      </button>
      <button className="control-btn active" onClick={onPlayPause} title={isPlaying ? 'Pause' : 'Play'}>
        {isPlaying ? <Pause size={20} fill="currentColor" /> : <Play size={20} fill="currentColor" />}
      </button>
      <span style={{ fontSize: '0.75rem', fontFamily: 'monospace', color: 'white', minWidth: '85px', textAlign: 'center' }}>
        {formatTime(currentTime)} / {formatTime(duration)}
      </span>
    </div>
  );
};
