import React, { useState } from 'react';
import { Clock } from 'lucide-react';
import { formatTime } from '../../utils/formatters';

interface CommentFormProps {
  currentTime: number;
  disabled: boolean;
  onAddComment: (author: string, content: string) => Promise<void>;
}

export const CommentForm: React.FC<CommentFormProps> = ({
  currentTime,
  disabled,
  onAddComment,
}) => {
  const [author, setAuthor] = useState('');
  const [content, setContent] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!content.trim() || disabled) return;

    setIsSubmitting(true);
    try {
      await onAddComment(author.trim() || 'Anonymous Editor', content.trim());
      setContent('');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div style={{ padding: '16px', background: 'rgba(0, 0, 0, 0.2)', borderTop: '1px solid hsl(var(--border-color))' }}>
      <form onSubmit={handleSubmit}>
        <div style={{ display: 'flex', gap: '8px', marginBottom: '8px' }}>
          <input
            type="text"
            className="form-input"
            placeholder="Your Name (e.g. Lead Editor)"
            value={author}
            onChange={(e) => setAuthor(e.target.value)}
            disabled={disabled || isSubmitting}
            style={{ flex: 1, padding: '6px 10px', fontSize: '0.75rem' }}
          />
          <span
            className="btn btn-secondary"
            style={{
              padding: '4px 10px',
              fontSize: '0.75rem',
              gap: '4px',
              background: 'rgba(230, 81, 0, 0.08)',
              borderColor: 'rgba(230, 81, 0, 0.25)',
              color: 'hsl(var(--accent-gold))',
            }}
          >
            <Clock size={12} /> {formatTime(currentTime)}
          </span>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <input
            type="text"
            className="form-input"
            placeholder="Add comment at current frame..."
            value={content}
            onChange={(e) => setContent(e.target.value)}
            required
            disabled={disabled || isSubmitting}
            style={{ flex: 1, padding: '6px 10px', fontSize: '0.75rem' }}
          />
          <button
            type="submit"
            className="btn btn-primary"
            disabled={disabled || isSubmitting || !content.trim()}
            style={{ padding: '6px 12px', fontSize: '0.75rem' }}
          >
            {isSubmitting ? 'Adding...' : 'Add'}
          </button>
        </div>
      </form>
    </div>
  );
};
