import axios from 'axios';

const client = axios.create({
  baseURL: 'http://localhost:8080',
  headers: { 'Content-Type': 'application/json' },
});

export const getAgents = () => client.get('/agents');
export const getSuggestions = (status) =>
  client.get('/suggestions', { params: status ? { status } : {} });
export const acceptSuggestion = (id) => client.patch(`/suggestions/${id}/accept`);
export const rejectSuggestion = (id) => client.patch(`/suggestions/${id}/reject`);
export const patchAgentStatus = (id, status, reason) =>
  client.patch(`/agents/${id}/status`, { status, reason });
export const resetData = () => client.post('/admin/reset');
