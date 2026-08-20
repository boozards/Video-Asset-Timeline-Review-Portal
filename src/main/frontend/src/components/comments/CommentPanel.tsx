import React from 'react';
import { MessageSquare } from 'lucide-react';
import type { Comment } from '../../types/comment.types';
import { CommentList } from './CommentList';
import { CommentForm } from './CommentForm';

interface CommentPanelProps {
  comments: Comment[];
  currentTime: number;
  isReady: boolean;
  onSeek: (seconds: number) => void;
  onAddComment: (author: string, content: string) => Promise<void>;
}

export const CommentPanel: React.FC<CommentPanelProps> = ({
  comments,
  currentTime,
  isReady,
  onSeek,
  onAddComment,
}) => {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', height: '60%' }}>
      <div className="panel-header">
        <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
          <MessageSquare size={14} /> Review Comments
        </span>
        <span style={{ fontSize: '0.75rem', opacity: 0.6 }}>{comments.length}</span>
      </div>

      <CommentList comments={comments} onSeek={onSeek} />

      <CommentForm
        currentTime={currentTime}
        disabled={!isReady}
        onAddComment={onAddComment}
      />
    </div>
  );
};
