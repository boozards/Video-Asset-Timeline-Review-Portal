import type { Comment } from '../../types/comment.types';

interface TimelineMarkerProps {
  comment: Comment;
  duration: number;
  onSeek: (seconds: number) => void;
  onHover: (comment: Comment, posPercent: number) => void;
  onLeave: () => void;
}

export function TimelineMarker({
  comment,
  duration,
  onSeek,
  onHover,
  onLeave,
}: TimelineMarkerProps) {
  const markerPosPercent = Math.min(100, Math.max(0, (comment.timestampInSeconds / duration) * 100));

  return (
    <div
      className="timeline-marker-dot"
      style={{ left: `${markerPosPercent}%` }}
      onClick={(e) => {
        e.stopPropagation();
        onSeek(comment.timestampInSeconds);
      }}
      onMouseEnter={() => onHover(comment, markerPosPercent)}
      onMouseLeave={onLeave}
    />
  );
}
