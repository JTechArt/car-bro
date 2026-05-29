import { useQuery } from '@tanstack/react-query';
import { getChatMessages } from '../api/chatApi';

export function useChatMessages(chatId: string | null) {
  return useQuery({
    queryKey: ['chat', 'messages', chatId],
    queryFn: () => getChatMessages(chatId!),
    enabled: !!chatId,
  });
}
