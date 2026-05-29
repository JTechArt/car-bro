import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

/**
 * Module-level STOMP singleton.
 * In tests, call disconnectWebSocket() in afterEach to prevent state leakage between tests.
 */
let stompClient: Client | null = null;

export function connectWebSocket(token: string): Client {
  const client = new Client({
    webSocketFactory: () =>
      new SockJS(`${import.meta.env.VITE_WS_URL ?? '/ws'}?token=${token}`),
    reconnectDelay: 5000,
  });
  client.activate();
  stompClient = client;
  return client;
}

export function disconnectWebSocket(): void {
  stompClient?.deactivate();
  stompClient = null;
}

export function getStompClient(): Client | null {
  return stompClient;
}
