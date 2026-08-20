import React from 'react';
import { Clock } from 'lucide-react';
import type { Comment } from '../../types/comment.types';
import { formatTime } from '../../utils/formatters';

interface CommentItemProps {
  comment: Comment;
  onSeek: (seconds: number) => void;
}

export const CommentItem: React.FC<CommentItemProps> = ({ comment, onSeek }) => {
  return (
    <div className="comment-item">
      <div className="comment-header">
        <span className="comment-author">{comment.author}</span>
        <span 
          className="comment-time-anchor" 
          onClick={() => onSeek(comment.timestampInSeconds)}
          title={`Seek to ${formatTime(comment.timestampInSeconds)}`}
        >
          <Clock size={10} style={{ display: 'inline', marginRight: '4px', verticalAlign: 'middle' }} />
          {formatTime(comment.timestampInSeconds)}
        </span>
      </div>
      <p className="comment-body">{comment.content}</p>
    </div>
  );
};
