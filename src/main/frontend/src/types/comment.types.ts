export interface Comment {
  id?: number;
  author: string;
  content: string;
  timestampInSeconds: number;
  createdAt?: string;
}

export interface CreateCommentPayload {
  author: string;
  content: string;
  timestampInSeconds: number;
}
