import { request } from './apiClient';
import type { VideoAsset, CreateAssetPayload } from '../types/asset.types';
import type { Comment, CreateCommentPayload } from '../types/comment.types';
import type { WorkflowTask } from '../types/workflow.types';

export const assetApi = {
  getAllAssets(): Promise<VideoAsset[]> {
    return request<VideoAsset[]>('/assets');
  },

  getAssetById(id: number): Promise<VideoAsset> {
    return request<VideoAsset>(`/assets/${id}`);
  },

  createAsset(payload: CreateAssetPayload): Promise<VideoAsset> {
    const formData = new FormData();
    formData.append('file', payload.file);
    formData.append('name', payload.name);
    formData.append('description', payload.description);

    return request<VideoAsset>('/assets', {
      method: 'POST',
      body: formData,
    });
  },

  getComments(assetId: number): Promise<Comment[]> {
    return request<Comment[]>(`/assets/${assetId}/comments`);
  },

  addComment(assetId: number, payload: CreateCommentPayload): Promise<Comment> {
    return request<Comment>(`/assets/${assetId}/comments`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  getWorkflowTasks(assetId: number): Promise<WorkflowTask[]> {
    return request<WorkflowTask[]>(`/assets/${assetId}/tasks`);
  },

  retryWorkflow(assetId: number): Promise<VideoAsset> {
    return request<VideoAsset>(`/assets/${assetId}/retry`, {
      method: 'POST',
    });
  },
};
