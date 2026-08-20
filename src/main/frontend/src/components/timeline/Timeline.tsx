import React from 'react';
import type { Comment } from '../../types/comment.types';
import { formatTime } from '../../utils/formatters';
import { TimelineTrack } from './TimelineTrack';

interface TimelineProps {
  timelineRef: React.RefObject<HTMLDivElement | null>;
  currentTime: number;
  duration: number;
  comments: Comment[];
  isReady: boolean;
  onScrub: (e: React.MouseEvent<HTMLDivElement>) => void;
  onSeek: (seconds: number) => void;
}

export const Timeline: React.FC<TimelineProps> = ({
  timelineRef,
  currentTime,
  duration,
  comments,
  isReady,
  onScrub,
  onSeek,
}) => {
  const activeDuration = duration > 0 ? duration : 1;

  return (
    <div className="timeline-pane">
      <div className="timeline-ruler">
        <span>00:00</span>
        <span>{formatTime(activeDuration * 0.25)}</span>
        <span>{formatTime(activeDuration * 0.5)}</span>
        <span>{formatTime(activeDuration * 0.75)}</span>
        <span>{formatTime(activeDuration)}</span>
      </div>

      <TimelineTrack
        timelineRef={timelineRef}
        currentTime={currentTime}
        duration={activeDuration}
        comments={comments}
        isReady={isReady}
        onScrub={onScrub}
        onSeek={onSeek}
      />

      <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '8px', fontSize: '0.75rem', color: 'hsl(var(--text-muted))' }}>
        <span>Timeline Resolution: Frame-Accurate Scrubbing</span>
        <span>Total Comments: {comments.length}</span>
      </div>
    </div>
  );
};
