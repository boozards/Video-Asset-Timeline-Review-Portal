import React, { useState } from 'react';
import type { Comment } from '../../types/comment.types';
import { TimelineMarker } from './TimelineMarker';
import { MarkerTooltip } from './MarkerTooltip';

interface TimelineTrackProps {
  timelineRef: React.RefObject<HTMLDivElement | null>;
  currentTime: number;
  duration: number;
  comments: Comment[];
  isReady: boolean;
  onScrub: (e: React.MouseEvent<HTMLDivElement>) => void;
  onSeek: (seconds: number) => void;
}

export const TimelineTrack: React.FC<TimelineTrackProps> = ({
  timelineRef,
  currentTime,
  duration,
  comments,
  onScrub,
  onSeek,
}) => {
  const [hoveredComment, setHoveredComment] = useState<Comment | null>(null);
  const [tooltipPos, setTooltipPos] = useState({ left: 0 });

  const progressPercent = duration > 0 ? (currentTime / duration) * 100 : 0;

  return (
    <div ref={timelineRef} className="timeline-track-container" onClick={onScrub}>
      <div className="timeline-progress-fill" style={{ width: `${progressPercent}%` }} />
      <div className="timeline-playhead-line" style={{ left: `${progressPercent}%` }} />
      <div className="timeline-playhead-handle" style={{ left: `${progressPercent}%` }} />

      {comments.map((comment, idx) => (
        <TimelineMarker
          key={comment.id || idx}
          comment={comment}
          duration={duration}
          onSeek={onSeek}
          onHover={(c, pos) => {
            setHoveredComment(c);
            setTooltipPos({ left: pos });
          }}
          onLeave={() => setHoveredComment(null)}
        />
      ))}

      {hoveredComment && (
        <MarkerTooltip comment={hoveredComment} positionPercent={tooltipPos.left} />
      )}
    </div>
  );
};
