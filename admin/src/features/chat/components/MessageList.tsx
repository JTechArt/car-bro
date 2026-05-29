import { useEffect, useRef } from 'react';
import type { Message } from '@/types';

export function MessageList({ messages }: { messages: Message[] }) {
  const endRef = useRef<HTMLDivElement>(null);
  useEffect(() => { endRef.current?.scrollIntoView({ behavior: 'smooth' }); }, [messages]);

  if (!messages.length) {
    return <div className="flex-1 flex items-center justify-center text-gray-400 text-sm">No messages yet</div>;
  }

  return (
    <div className="flex-1 overflow-y-auto p-4 space-y-3">
      {messages.map(msg => (
        <div key={msg.id} className={`flex ${msg.isAdmin ? 'justify-end' : 'justify-start'}`}>
          <div className={`max-w-xs lg:max-w-md px-4 py-2 rounded-2xl text-sm ${msg.isAdmin ? 'bg-blue-600 text-white' : 'bg-gray-100 text-gray-900'}`}>
            {!msg.isAdmin && <p className="text-xs font-medium text-gray-500 mb-1">{msg.senderName}</p>}
            <p>{msg.body}</p>
            <p className={`text-xs mt-1 ${msg.isAdmin ? 'text-blue-200' : 'text-gray-400'}`}>
              {new Date(msg.sentAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
            </p>
          </div>
        </div>
      ))}
      <div ref={endRef} />
    </div>
  );
}
