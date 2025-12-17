import React from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import './options.scss';

interface OptionsProps {
  actionProvider: {
    handleComplaint: () => void;
    handleContact: () => void;
    handleHelp: () => void;
    handleCreateComplaint: () => void;
    handleViewComplaints: () => void;
  };
}

const Options = (props: OptionsProps) => {
  const options = [
    {
      text: 'Create Complaint',
      handler: () => props.actionProvider.handleCreateComplaint(),
      id: 1,
    },
    {
      text: 'View Complaints',
      handler: () => props.actionProvider.handleViewComplaints(),
      id: 2,
    },
    {
      text: 'Contact Information',
      handler: () => props.actionProvider.handleContact(),
      id: 3,
    },
    {
      text: 'Help',
      handler: () => props.actionProvider.handleHelp(),
      id: 4,
    },
  ];

  return (
    <div className="options-container">
      {options.map(option => (
        <button className="option-button" onClick={option.handler} key={option.id}>
          {option.id === 1 && <FontAwesomeIcon icon="plus-circle" className="option-icon" />}
          {option.id === 2 && <FontAwesomeIcon icon="list" className="option-icon" />}
          {option.id === 3 && <FontAwesomeIcon icon="address-book" className="option-icon" />}
          {option.id === 4 && <FontAwesomeIcon icon="question-circle" className="option-icon" />}
          <span>{option.text}</span>
        </button>
      ))}
    </div>
  );
};

export default Options;
