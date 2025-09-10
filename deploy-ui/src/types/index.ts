export interface TaskDefinition {
  id: number;
  taskName: string;
  description: string;
  commandTemplate: string;
  timeoutMinutes: number;
  failureStrategy: string;
}

export interface TaskSubmissionRequest {
  taskName: string;
  version: string;
  parameters?: string;
  timeoutStrategy: string;
  timeoutHours?: number;
}

export interface TaskResponse {
  id: number;
  taskName: string;
  version: string;
  parameters?: string;
  status: TaskStatus;
  timeoutStrategy: string;
  createdAt: string;
  startedAt?: string;
  completedAt?: string;
  executionLog?: string;
  errorMessage?: string;
  retryCount: number;
  timeoutHours?: number;
}

export const TaskStatus = {
  PENDING: 'PENDING',
  RUNNING: 'RUNNING',
  COMPLETED: 'COMPLETED',
  FAILED: 'FAILED',
  CANCELLED: 'CANCELLED'
} as const;

export type TaskStatus = typeof TaskStatus[keyof typeof TaskStatus];

export interface ApiResponse<T> {
  data: T;
  status: number;
  message?: string;
}