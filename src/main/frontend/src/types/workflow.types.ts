export type TaskType = 'PROXY_GENERATION' | 'AUDIO_TRANSCRIPTION' | 'THUMBNAIL_EXTRACTION';

export type TaskStatus = 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED';

export interface WorkflowTask {
  id: number;
  type: TaskType;
  status: TaskStatus;
  progressPercentage: number;
  errorMessage?: string;
  startedAt?: string;
  completedAt?: string;
}
