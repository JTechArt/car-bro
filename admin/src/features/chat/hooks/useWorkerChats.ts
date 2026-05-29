import { useQuery } from '@tanstack/react-query';
import { getWorkerChats } from '../api/chatApi';

export function useWorkerChats() {
  return useQuery({ queryKey: ['chat', 'workers'], queryFn: getWorkerChats });
}
