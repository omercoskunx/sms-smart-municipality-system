import { ActionProvider } from 'react-chatbot-kit';

class ActionProviderClass implements ActionProvider {
  createChatBotMessage: any;
  setState: any;
  createClientMessage: any;
  state: any;

  constructor(createChatBotMessage: any, setState: any, createClientMessage: any, state: any) {
    this.createChatBotMessage = createChatBotMessage;
    this.setState = setState;
    this.createClientMessage = createClientMessage;
    this.state = state;
  }

  updateChatbotState(message: any) {
    this.setState((prevState: any) => ({
      ...prevState,
      messages: [...prevState.messages, message],
    }));
  }

  greet() {
    const user = this.state?.user;
    let messageText = 'Hello! I am the SMS chatbot. How can I help you today?';

    if (user?.firstName) {
      messageText = `Hello ${user.firstName}! I am the SMS chatbot. How can I help you today?`;
    }

    const message = this.createChatBotMessage(messageText);
    this.updateChatbotState(message);
  }

  handleComplaint() {
    const user = this.state?.user;
    let messageText =
      'You can use the "Create Complaint" action to submit a request, or I can guide you there. Please describe the issue clearly and include any useful details.';

    if (user?.firstName) {
      messageText = `${user.firstName}, you can use the "Create Complaint" option or I can redirect you. Include as many relevant details as possible.`;
    }

    const message = this.createChatBotMessage(messageText, {
      widget: 'complaintOptions',
    });
    this.updateChatbotState(message);
  }

  handleContact() {
    const message = this.createChatBotMessage(
      'Smart Municipality System Contact Details:\nAddress: Innovation Avenue 42, Metro City 10000\nPhone: +1 (234) 567-890\nEmail: support@smartmunicipality.example',
    );
    this.updateChatbotState(message);
  }

  handleHelp() {
    const user = this.state?.user;
    let messageText =
      'I can assist you with:\n- Creating a new complaint\n- Tracking the status of an existing complaint\n- Finding contact information\n- Learning more about the platform';

    if (user?.firstName) {
      messageText = `${user.firstName}, I can help you with:\n- Creating a new complaint\n- Tracking an existing complaint\n- Contact details\n- General information`;
    }

    const message = this.createChatBotMessage(messageText, {
      widget: 'helpOptions',
    });
    this.updateChatbotState(message);
  }

  handleCreateComplaint() {
    const user = this.state?.user;
    let messageText = 'Redirecting you to the complaint creation page...';

    if (user?.firstName) {
      messageText = `${user.firstName}, taking you to the complaint creation page...`;
    }

    const message = this.createChatBotMessage(messageText);
    this.updateChatbotState(message);

    setTimeout(() => {
      window.location.href = '/complaint/new';
    }, 1000);
  }

  handleViewComplaints() {
    const user = this.state?.user;
    let messageText = 'Opening the page where you can review all of your complaints...';

    if (user?.firstName) {
      messageText = `${user.firstName}, opening the page where you can review all of your complaints...`;
    }

    const message = this.createChatBotMessage(messageText);
    this.updateChatbotState(message);

    setTimeout(() => {
      window.location.href = '/complaint';
    }, 1000);
  }

  handleDefault() {
    const user = this.state?.user;
    let messageText = 'Sorry, I could not understand that. Could you rephrase your request or type "help" to see what I can do?';

    if (user?.firstName) {
      messageText = `${user.firstName}, sorry, I could not understand that. Please rephrase your request or type "help" to see what I can do.`;
    }

    const message = this.createChatBotMessage(messageText);
    this.updateChatbotState(message);
  }
}

export default ActionProviderClass;
