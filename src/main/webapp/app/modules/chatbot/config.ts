import { createChatBotMessage } from 'react-chatbot-kit';
import { BotConfig } from 'react-chatbot-kit';
import 'react-chatbot-kit/build/main.css';
import Options from './widgets/options';
import HelpOptions from './widgets/HelpOptions';
import ComplaintOptions from './widgets/ComplaintOptions';

const config: BotConfig = {
  initialMessages: [
    createChatBotMessage('Hello! I am the Smart Municipality chatbot. How can I support you today?', {
      widget: 'options',
    }),
  ],
  botName: 'SMS Chatbot',
  customStyles: {
    botMessageBox: {
      backgroundColor: '#3f51b5',
    },
    chatButton: {
      backgroundColor: '#3f51b5',
    },
  },
  widgets: [
    {
      widgetName: 'options',
      widgetFunc(props) {
        return Options(props) as any;
      },
    },
    {
      widgetName: 'helpOptions',
      widgetFunc(props) {
        return HelpOptions(props) as any;
      },
    },
    {
      widgetName: 'complaintOptions',
      widgetFunc(props) {
        return ComplaintOptions(props) as any;
      },
    },
  ],
  // Personalized greetings are handled by the ActionProvider
};

export default config;
