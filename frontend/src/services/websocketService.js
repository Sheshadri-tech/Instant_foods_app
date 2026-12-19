import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { WS_BASE_URL } from './api';

export function createStompClient(token, onConnect, onError) {
  const client = new Client({
    webSocketFactory: () => new SockJS(WS_BASE_URL),
    connectHeaders: token ? { Authorization: `Bearer ${token}` } : {},
    reconnectDelay: 5000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000,
    onConnect: (frame) => {
      if (onConnect) onConnect(client, frame);
    },
    onStompError: (frame) => {
      if (onError) onError(frame);
    }
  });
  return client;
}
