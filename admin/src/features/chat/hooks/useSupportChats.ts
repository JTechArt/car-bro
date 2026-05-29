import { useQuery } from '@tanstack/react-query';
import { getSupportChats } from '../api/chatApi';

export function useSupportChats() {
  return useQuery({ queryKey: ['chat', 'support'], queryFn: getSupportChats });
}
