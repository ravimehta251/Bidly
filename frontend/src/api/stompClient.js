import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

class StompService {
  constructor() {
    this.client = null;
    this.onConnect = null;
  }

  connect(onConnect) {
    if (this.client && this.client.active) {
      this.onConnect = onConnect;
      if (this.client.connected && onConnect) onConnect();
      return;
    }

    this.onConnect = onConnect;
    // SockJS endpoint is configured in backend WebSocketConfig
    // Nginx proxies /ws to the backend apps. Vite dev server proxies it to nginx.
    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      reconnectDelay: 5000,
      heartbeatIncoming: 4000,
      heartbeatOutgoing: 4000,
    });
    this.client = client;

    client.onConnect = () => {
      if (this.client !== client) return;
      console.log('STOMP connected');
      if (this.onConnect) this.onConnect();
    };

    client.onStompError = (frame) => {
      console.error('Broker reported error: ' + frame.headers['message']);
      console.error('Additional details: ' + frame.body);
    };

    client.activate();
  }

  subscribe(topic, callback) {
    if (!this.client || !this.client.connected) {
      console.warn('Cannot subscribe, STOMP client not connected');
      return null;
    }
    return this.client.subscribe(topic, (message) => {
      callback(JSON.parse(message.body));
    });
  }

  disconnect() {
    if (this.client) {
      this.client.deactivate();
      this.client = null;
    }
    this.onConnect = null;
  }
}

export const stompService = new StompService();
