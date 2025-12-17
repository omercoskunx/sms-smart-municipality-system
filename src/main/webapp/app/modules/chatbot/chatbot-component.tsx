import React, { useState } from 'react';
import Chatbot from 'react-chatbot-kit';
import 'react-chatbot-kit/build/main.css';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { useAppSelector } from 'app/config/store';

import config from './config';
import MessageParser from './messageParser';
import ActionProvider from './actionProvider';
import './chatbot.scss';

const ChatbotComponent: React.FC = () => {
  const [showBot, setShowBot] = useState(false);
  const account = useAppSelector(state => state.authentication.account);

  const toggleBot = () => {
    setShowBot(!showBot);
  };

  // Inject authenticated user info into chatbot state
  const getConfig = () => {
    return {
      ...config,
      state: {
        user: account,
      },
    };
  };

  return (
    <div className="chatbot-container">
      {showBot && (
        <div className="chatbot-wrapper">
          <div className="chatbot-header">
            <div className="chatbot-header-content">
              <img src="content/images/sms-logo.svg" alt="Smart Municipality System Logo" className="chatbot-logo" />
              <h5 className="chatbot-title">SMS Chatbot</h5>
            </div>
            <button className="chatbot-close-button" onClick={toggleBot}>
              <FontAwesomeIcon icon="times" />
            </button>
          </div>
          <Chatbot config={getConfig()} messageParser={MessageParser} actionProvider={ActionProvider} />
        </div>
      )}
      {!showBot && (
        <button className="chatbot-button" onClick={toggleBot}>
          <FontAwesomeIcon icon="comment" className="chatbot-icon" />
          <span className="chatbot-text">Help</span>
        </button>
      )}
    </div>
  );
};

export default ChatbotComponent;
