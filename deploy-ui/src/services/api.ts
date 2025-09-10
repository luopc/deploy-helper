import axios from 'axios';
import type { TaskDefinition, TaskSubmissionRequest, TaskResponse } from '../types';

const API_BASE_URL = 'http://localhost:8081/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const taskApi = {
  // Get all task definitions
  getTaskDefinitions: async (): Promise<TaskDefinition[]> => {
    const response = await api.get('/tasks/definitions');
    return response.data;
  },

  // Submit a new task
  submitTask: async (request: TaskSubmissionRequest): Promise<TaskResponse> => {
    const response = await api.post('/tasks/submit', request);
    return response.data;
  },

  // Get active tasks (pending and running)
  getActiveTasks: async (): Promise<TaskResponse[]> => {
    const response = await api.get('/tasks/active');
    return response.data;
  },

  // Get all tasks
  getAllTasks: async (): Promise<TaskResponse[]> => {
    const response = await api.get('/tasks/all');
    return response.data;
  },

  // Get task by ID
  getTaskById: async (id: number): Promise<TaskResponse> => {
    const response = await api.get(`/tasks/${id}`);
    return response.data;
  },

  // Cancel a task
  cancelTask: async (id: number): Promise<void> => {
    await api.post(`/tasks/${id}/cancel`);
  },
};

export default api;