import { describe, it, expect, vi } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { ConversationList } from '../../../features/chat/components/ConversationList';
import type { Chat } from '../../../types';

const chats: Chat[] = [
  { id: 'c1', participantId: 'u1', participantName: 'Ani P.', lastMessage: 'Hello', lastMessageAt: '2024-01-01T10:00:00Z', unreadCount: 2 },
  { id: 'c2', participantId: 'u2', participantName: 'Karen G.', lastMessage: 'Help?', lastMessageAt: '2024-01-01T09:00:00Z', unreadCount: 0 },
];

describe('ConversationList', () => {
  it('renders conversation items', () => {
    render(<ConversationList chats={chats} selectedId={null} onSelect={vi.fn()} />);
    expect(screen.getByText('Ani P.')).toBeInTheDocument();
    expect(screen.getByText('Karen G.')).toBeInTheDocument();
  });

  it('calls onSelect when item clicked', async () => {
    const onSelect = vi.fn();
    const user = userEvent.setup();
    render(<ConversationList chats={chats} selectedId={null} onSelect={onSelect} />);
    await user.click(screen.getByText('Ani P.'));
    expect(onSelect).toHaveBeenCalledWith('c1');
  });

  it('highlights selected conversation', () => {
    const { container } = render(<ConversationList chats={chats} selectedId="c1" onSelect={vi.fn()} />);
    const firstItem = container.querySelector('[data-selected="true"]');
    expect(firstItem).toBeInTheDocument();
  });
});
