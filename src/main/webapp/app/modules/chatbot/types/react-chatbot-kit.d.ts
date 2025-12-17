declare module 'react-chatbot-kit' {
  export function createChatBotMessage(message: string, options?: any): any;
  export function createClientMessage(message: string, options?: any): any;

  export interface ActionProvider {
    createChatBotMessage: (message: string, options?: any) => any;
    setState: (state: any) => void;
    createClientMessage: (message: string, options?: any) => any;
  }

  export interface MessageParser {
    actionProvider: ActionProvider;
    state: any;
    parse: (message: string) => void;
  }

  export interface BotConfig {
    initialMessages: any[];
    botName: string;
    customStyles?: {
      botMessageBox?: {
        backgroundColor?: string;
      };
      chatButton?: {
        backgroundColor?: string;
      };
    };
    widgets?: Array<{
      widgetName: string;
      widgetFunc: (props: any) => JSX.Element;
    }>;
  }

  export default function Chatbot(props: {
    config: BotConfig;
    actionProvider: new (...args: any[]) => ActionProvider;
    messageParser: new (...args: any[]) => MessageParser;
  }): JSX.Element;
}

declare module 'react-chatbot-kit/build/main.css';
