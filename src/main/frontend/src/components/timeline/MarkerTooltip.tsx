import type { Comment } from '../../types/comment.types';
import { formatTime } from '../../utils/formatters';

interface MarkerTooltipProps {
  comment: Comment;
  positionPercent: number;
}

export function MarkerTooltip({ comment, positionPercent }: MarkerTooltipProps) {
  return (
    <div className="marker-tooltip" style={{ left: `${positionPercent}%` }}>
      <p className="tooltip-author">{comment.author}</p>
      <p style={{ fontSize: '0.65rem', color: 'hsl(var(--text-muted))', margin: '2px 0' }}>
        at {formatTime(comment.timestampInSeconds)}
      </p>
      <p className="tooltip-content">{comment.content}</p>
    </div>
  );
}
