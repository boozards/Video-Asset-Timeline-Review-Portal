export type AssetStatus = 'PENDING' | 'PROCESSING' | 'READY' | 'FAILED';

export interface VideoAsset {
  id: number;
  name: string;
  description: string;
  videoUrl: string;
  thumbnailUrl: string;
  durationInSeconds: number;
  status: AssetStatus;
  createdAt: string;
}

export interface CreateAssetPayload {
  file: File;
  name: string;
  description: string;
}
