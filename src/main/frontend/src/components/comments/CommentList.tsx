import React from 'react';
import { MessageSquare } from 'lucide-react';
import type { Comment } from '../../types/comment.types';
import { CommentItem } from './CommentItem';

interface CommentListProps {
  comments: Comment[];
  onSeek: (seconds: number) => void;
}

export const CommentList: React.FC<CommentListProps> = ({ comments, onSeek }) => {
  if (comments.length === 0) {
    return (
      <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', height: '100%', color: 'hsl(var(--text-dark))', gap: '8px', padding: '24px' }}>
        <MessageSquare size={36} />
        <span style={{ fontSize: '0.8rem', textAlign: 'center' }}>
          No review markers on this timeline. Add comments to get started!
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
};
