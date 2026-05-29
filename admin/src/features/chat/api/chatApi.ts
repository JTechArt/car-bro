import { apiClient } from '@/lib/axios';
import type { Chat, Message } from '@/types';

export async function getSupportChats(): Promise<Chat[]> {
  const { data } = await apiClient.get<Chat[]>('/chat/support');
  return data;
}

export async function getWorkerChats(): Promise<Chat[]> {
  const { data } = await apiClient.get<Chat[]>('/chat/workers');
  return data;
}

export async function getChatMessages(chatId: string): Promise<Message[]> {
  const { data } = await apiClient.get<Message[]>(`/chat/${chatId}/messages`);
  return data;
}

export async function sendSupportMessage(chatId: string, body: string): Promise<Message> {
  const { data } = await apiClient.post<Message>(`/chat/support/${chatId}/messages`, { body });
  return data;
}

export async function sendWorkerMessage(chatId: string, body: string): Promise<Message> {
  const { data } = await apiClient.post<Message>(`/chat/workers/${chatId}/messages`, { body });
  return data;
}
