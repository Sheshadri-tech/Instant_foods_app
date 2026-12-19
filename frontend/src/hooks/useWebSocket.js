import { useEffect, useRef } from 'react';
import { createStompClient } from '../services/websocketService';
import { useAuth } from '../contexts/AuthContext';

export function useWebSocket(topic, onMessage, enabled = true) {
  const { token } = useAuth();
  const callbackRef = useRef(onMessage);
  callbackRef.current = onMessage;

  useEffect(() => {
    if (!enabled || !topic || !token) return;

    const client = createStompClient(token, (stompClient) => {
      stompClient.subscribe(topic, (msg) => {
        try {
          const parsed = JSON.parse(msg.body);
          callbackRef.current?.(parsed);
        } catch {
          // ignore malformed frames
        }
      });
    });

    client.activate();
    return () => {
      if (client.active) {
        client.deactivate();
      }
    };
  }, [topic, token, enabled]);
}
