import type { Chat } from '@/types';

interface ConversationItemProps {
  chat: Chat;
  selected: boolean;
  onClick: () => void;
}

export function ConversationItem({ chat, selected, onClick }: ConversationItemProps) {
  return (
    <button
      data-selected={selected}
      onClick={onClick}
      className={`w-full text-left px-4 py-3 border-b border-gray-100 hover:bg-gray-50 transition-colors ${selected ? 'bg-blue-50 border-l-2 border-l-blue-600' : ''}`}
    >
      <div className="flex items-center justify-between">
        <p className="text-sm font-medium text-gray-900 truncate">{chat.participantName}</p>
        {chat.unreadCount > 0 && (
          <span className="bg-red-500 text-white text-xs rounded-full px-1.5 py-0.5 min-w-[1.25rem] text-center">
            {chat.unreadCount}
          </span>
        )}
      </div>
      <p className="text-xs text-gray-500 truncate mt-0.5">{chat.lastMessage}</p>
    </button>
  );
}
