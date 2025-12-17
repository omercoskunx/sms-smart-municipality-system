import SockJS from 'sockjs-client';
import Stomp from 'webstomp-client';
import { Observable } from 'rxjs';
import { Storage } from 'react-jhipster';

let stompClient = null;
let subscriber = null;
let connection: Promise<any>;
let connectedPromise: any;
let listener: Observable<any>;
let listenerObserver: any;
let alreadyConnectedOnce = false;

const createConnection = () => {
  connection = new Promise((resolve, reject) => {
    connectedPromise = resolve;
  });
};

const createListener = () => {
  listener = new Observable(observer => {
    listenerObserver = observer;
  });
};

const connect = () => {
  if (connectedPromise !== undefined) {
    // 이미 연결 중이므로 기존 연결 사용
    return;
  }
  createConnection();
  createListener();

  // WebSocket 연결 설정
  const url = '/ws';
  const authToken = Storage.local.get('jhi-authenticationToken') || Storage.session.get('jhi-authenticationToken');
  const headers = authToken ? { Authorization: `Bearer ${authToken}` } : {};

  const socket = new SockJS(url);
  stompClient = Stomp.over(socket);
  stompClient.connect(
    headers,
    () => {
      connectedPromise('success');
      connectedPromise = undefined;
      console.warn('WebSocket connection established for real-time notifications.');

      // 개인 알림 구독
      const login = Storage.local.get('user-login') || Storage.session.get('user-login');
      if (login) {
        console.warn(`WebSocket: subscribing to private notifications for ${login}`);
        subscriber = stompClient.subscribe(`/user/${login}/topic/private-notifications`, data => {
          if (listenerObserver) {
            const notification = JSON.parse(data.body);
            listenerObserver.next(notification);
          }
        });
      }

      // 공개 알림 구독
      stompClient.subscribe('/topic/notifications', data => {
        if (listenerObserver) {
          try {
            const notification = JSON.parse(data.body);
            listenerObserver.next(notification);
          } catch (e) {
            console.error('WebSocket message could not be parsed:', e);
          }
        }
      });

      alreadyConnectedOnce = true;
    },
    error => {
      console.error('WebSocket connection error:', error);
      // 3초 후 재연결 시도
      setTimeout(() => {
        if (!stompClient.connected) {
          connect();
        }
      }, 3000);
    },
  );
};

const disconnect = () => {
  if (stompClient !== null) {
    if (subscriber !== null) {
      subscriber.unsubscribe();
    }
    if (stompClient.connected) {
      stompClient.disconnect();
    }
    console.warn('WebSocket connection closed');
  }
  stompClient = null;
  connection = undefined;
  connectedPromise = undefined;
  subscriber = null;
};

const receive = () => listener;

const createWebsocketMiddleware = () => {
  return ({ dispatch }) =>
    next =>
    action => {
      if (action.type === 'WEBSOCKET_CONNECT') {
        connect();
        dispatch({ type: 'WEBSOCKET_CONNECTED' });
      } else if (action.type === 'WEBSOCKET_DISCONNECT') {
        disconnect();
        dispatch({ type: 'WEBSOCKET_DISCONNECTED' });
      }
      return next(action);
    };
};

export default {
  createWebsocketMiddleware,
  connect,
  disconnect,
  receive,
};
