import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { useWorkerChats } from '../hooks/useWorkerChats';
import { useChatMessages } from '../hooks/useChatMessages';
import { sendWorkerMessage } from '../api/chatApi';
import { ConversationList } from '../components/ConversationList';
import { MessageList } from '../components/MessageList';
import { ChatInput } from '../components/ChatInput';
import { Spinner } from '@/components/ui/Spinner';

export function WorkerChatsPage() {
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const { data: chats = [], isLoading } = useWorkerChats();
  const { data: messages = [] } = useChatMessages(selectedId);
  const qc = useQueryClient();

  const handleSend = async (body: string) => {
    if (!selectedId) return;
    await sendWorkerMessage(selectedId, body);
    qc.invalidateQueries({ queryKey: ['chat', 'messages', selectedId] });
  };

  return (
    <div className="flex h-screen overflow-hidden">
      <div className="w-72 border-r border-gray-200 flex flex-col flex-shrink-0">
        <div className="px-4 py-3 border-b border-gray-200 bg-white">
          <h1 className="font-semibold text-gray-900">Worker Chats</h1>
        </div>
        {isLoading ? (
          <div className="flex justify-center py-8"><Spinner /></div>
        ) : (
          <ConversationList chats={chats} selectedId={selectedId} onSelect={setSelectedId} />
        )}
      </div>
      <div className="flex-1 flex flex-col bg-white">
        {selectedId ? (
          <>
            <div className="px-5 py-3 border-b border-gray-200">
              <p className="text-sm font-medium text-gray-900">
                {chats.find(c => c.id === selectedId)?.participantName ?? 'Unknown'}
              </p>
            </div>
            <MessageList messages={messages} />
            <ChatInput onSend={handleSend} disabled={false} />
          </>
        ) : (
          <div className="flex-1 flex items-center justify-center text-gray-400 text-sm">
            Select a conversation
          </div>
        )}
      </div>
    </div>
  );
}
