import type { MouseEvent, RefObject } from 'react';
import type { Comment } from '../../types/comment.types';
import { formatTime } from '../../utils/formatters';
import { TimelineTrack } from './TimelineTrack';

interface TimelineProps {
  timelineRef: RefObject<HTMLDivElement | null>;
  currentTime: number;
  duration: number;
  comments: Comment[];
  isReady: boolean;
  onScrub: (e: MouseEvent<HTMLDivElement>) => void;
  onSeek: (seconds: number) => void;
}

export function Timeline({
  timelineRef,
  currentTime,
  duration,
  comments,
  isReady,
  onScrub,
  onSeek,
}: TimelineProps) {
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
        <span>24.00 fps • Rec. 709</span>
        <span>{comments.length} marker{comments.length === 1 ? '' : 's'}</span>
      </div>
    </div>
  );
}
