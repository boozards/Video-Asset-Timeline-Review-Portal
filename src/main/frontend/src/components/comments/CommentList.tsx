import { MessageSquare } from 'lucide-react';
import type { Comment } from '../../types/comment.types';
import { CommentItem } from './CommentItem';

interface CommentListProps {
  comments: Comment[];
  onSeek: (seconds: number) => void;
}

export function CommentList({ comments, onSeek }: CommentListProps) {
  if (comments.length === 0) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'hsl(var(--text-dark))', gap: '8px', padding: '24px' }}>
        <MessageSquare size={36} />
        <span style={{ fontSize: '0.8rem', textAlign: 'center' }}>
          No review markers yet. Add notes at any point in the timeline.
        </span>
      </div>
    );
  }

  return (
    <div className="panel-content">
      {comments.map((comment, idx) => (
        <CommentItem key={comment.id || idx} comment={comment} onSeek={onSeek} />
      ))}
    </div>
  );
}
