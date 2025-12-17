import { MessageParser } from 'react-chatbot-kit';

class MessageParserClass implements MessageParser {
  actionProvider: any;
  state: any;

  constructor(actionProvider: any, state: any) {
    this.actionProvider = actionProvider;
    this.state = state;
  }

  parse(message: string) {
    const lowerCase = message.toLowerCase();

    if (lowerCase.includes('hello') || lowerCase.includes('hi')) {
      return this.actionProvider.greet();
    }

    if (lowerCase.includes('create complaint') || lowerCase.includes('new complaint')) {
      return this.actionProvider.handleCreateComplaint();
    }

    if (lowerCase.includes('view complaints') || lowerCase.includes('my complaints') || lowerCase.includes('show complaints')) {
      return this.actionProvider.handleViewComplaints();
    }

    if (lowerCase.includes('complaint') || lowerCase.includes('request')) {
      return this.actionProvider.handleComplaint();
    }

    if (lowerCase.includes('contact') || lowerCase.includes('address') || lowerCase.includes('phone')) {
      return this.actionProvider.handleContact();
    }

    if (lowerCase.includes('help') || lowerCase.includes('how do i')) {
      return this.actionProvider.handleHelp();
    }

    return this.actionProvider.handleDefault();
  }
}

export default MessageParserClass;
