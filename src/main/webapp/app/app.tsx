import 'react-toastify/dist/ReactToastify.css';
import './app.scss';
import 'app/config/dayjs';
// Import bootstrap variables
import './_bootstrap-variables.scss';
// Import Leaflet CSS
import 'leaflet/dist/leaflet.css';

import React, { useEffect } from 'react';
import { Card } from 'reactstrap';
import { BrowserRouter, Navigate } from 'react-router-dom';
import { ToastContainer, toast } from 'react-toastify';
import SockJS from 'sockjs-client';
import Stomp from 'webstomp-client';
import { Storage } from 'react-jhipster';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getSession } from 'app/shared/reducers/authentication';
import { getProfile } from 'app/shared/reducers/application-profile';
import Header from 'app/shared/layout/header/header';
import Footer from 'app/shared/layout/footer/footer';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import ErrorBoundary from 'app/shared/error/error-boundary';
import { AUTHORITIES } from 'app/config/constants';
import AppRoutes from 'app/routes';
import { ChatbotComponent } from 'app/modules/chatbot';

const baseHref = document.querySelector('base').getAttribute('href').replace(/\/$/, '');

let stompClient = null;

export const App = () => {
  const dispatch = useAppDispatch();

  useEffect(() => {
    dispatch(getSession());
    dispatch(getProfile());
  }, []);

  // WebSocket connection
  useEffect(() => {
    const connectWebSocket = () => {
      const account = Storage.local.get('user-login') || Storage.session.get('user-login');
      const authToken = Storage.local.get('jhi-authenticationToken') || Storage.session.get('jhi-authenticationToken');
      if (account && authToken) {
        const socket = new SockJS('/ws');
        stompClient = Stomp.over(socket);
        const headers = authToken ? { Authorization: `Bearer ${authToken}` } : {};

        stompClient.connect(
          headers,
          () => {
            console.warn('WebSocket connection established!');

            // User specific notifications
            stompClient.subscribe(`/user/${account}/topic/private-notifications`, message => {
              try {
                const notification = JSON.parse(message.body);
                console.warn('Private notification received:', notification);
                toast.info(notification.message);
              } catch (e) {
                console.error('Failed to handle private WebSocket message:', e);
              }
            });

            // Broadcast notifications
            stompClient.subscribe('/topic/notifications', message => {
              try {
                const notification = JSON.parse(message.body);
                console.warn('Broadcast notification received:', notification);
                if (notification.user && notification.user.login === account) {
                  toast.info(notification.message);
                }
              } catch (e) {
                console.error('Failed to handle broadcast WebSocket message:', e);
              }
            });
          },
          error => {
            console.error('WebSocket connection error:', error);
          },
        );
      }
    };

    connectWebSocket();

    return () => {
      if (stompClient !== null && stompClient.connected) {
        stompClient.disconnect();
        console.warn('WebSocket connection closed');
      }
    };
  }, [dispatch]);

  const currentLocale = useAppSelector(state => state.locale.currentLocale);
  const isAuthenticated = useAppSelector(state => state.authentication.isAuthenticated);
  const account = useAppSelector(state => state.authentication.account);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.ADMIN]));
  const ribbonEnv = useAppSelector(state => state.applicationProfile.ribbonEnv);
  const isInProduction = useAppSelector(state => state.applicationProfile.inProduction);
  const isOpenAPIEnabled = useAppSelector(state => state.applicationProfile.isOpenAPIEnabled);

  const paddingTop = '60px';
  return (
    <BrowserRouter basename={baseHref}>
      <div className="app-container" style={{ paddingTop }}>
        <ToastContainer position="top-left" className="toastify-container" toastClassName="toastify-toast" />
        <ErrorBoundary>
          <Header
            isAuthenticated={isAuthenticated}
            isAdmin={isAdmin}
            currentLocale={currentLocale}
            ribbonEnv={ribbonEnv}
            isInProduction={isInProduction}
            isOpenAPIEnabled={isOpenAPIEnabled}
            account={account}
          />
        </ErrorBoundary>
        <div className="container-fluid view-container" id="app-view-container">
          <Card className="jh-card">
            <ErrorBoundary>
              <AppRoutes />
            </ErrorBoundary>
          </Card>
          <Footer />
        </div>
        <ChatbotComponent />
      </div>
    </BrowserRouter>
  );
};

export default App;
