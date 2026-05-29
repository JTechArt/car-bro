import type { Chat } from '@/types';
import { ConversationItem } from './ConversationItem';

interface ConversationListProps {
  chats: Chat[];
  selectedId: string | null;
  onSelect: (id: string) => void;
}

export function ConversationList({ chats, selectedId, onSelect }: ConversationListProps) {
  if (!chats.length) {
    return <div className="p-4 text-sm text-gray-400 text-center">No conversations</div>;
  }
  return (
    <div className="flex flex-col h-full overflow-y-auto">
      {chats.map(chat => (
        <ConversationItem
          key={chat.id}
          chat={chat}
          selected={selectedId === chat.id}
          onClick={() => onSelect(chat.id)}
        />
      ))}
    </div>
  );
}
