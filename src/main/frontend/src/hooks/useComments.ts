import { useState, useEffect, useCallback } from 'react';
import type { Comment } from '../types/comment.types';
import { assetApi } from '../api/assetApi';

export function useComments(assetId: number | undefined) {
  const [comments, setComments] = useState<Comment[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  const fetchComments = useCallback(async () => {
    if (!assetId) {
      setComments([]);
      return;
    }
    setIsLoading(true);
    try {
      const data = await assetApi.getComments(assetId);
      setComments(data);
    } catch (err) {
      console.error(`Failed to fetch comments for asset ${assetId}:`, err);
    } finally {
      setIsLoading(false);
    }
  }, [assetId]);

  useEffect(() => {
    fetchComments();
  }, [fetchComments]);

  const addComment = async (author: string, content: string, timestampInSeconds: number) => {
    if (!assetId) return;
    try {
      const newComment = await assetApi.addComment(assetId, {
        author,
        content,
        timestampInSeconds,
      });
      setComments(prev => [...prev, newComment].sort((a, b) => a.timestampInSeconds - b.timestampInSeconds));
    } catch (err) {
      console.error('Failed to add comment:', err);
      throw err;
    }
  };

  return {
    comments,
    isLoading,
    fetchComments,
    addComment,
  };
}
