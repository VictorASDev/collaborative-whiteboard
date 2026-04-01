let stompClient = null;

export function connectWebSocket(onIdeasEvent) {
  if (!window.StompJs?.Client) return;

  stompClient = new window.StompJs.Client({
    brokerURL: 'ws://' + window.location.host + '/sync-board',
    reconnectDelay: 2000,
  });

  stompClient.onConnect = () => {
    stompClient.subscribe('/topic/ideas', async (message) => {
      try {
        const event = JSON.parse(message.body);
        if (event?.type) await onIdeasEvent();
      } catch (e) {
        console.error('WS message error', e);
      }
    });
  };

  stompClient.onStompError = (frame) => {
    console.error('STOMP error', frame);
  };

  stompClient.activate();
}
