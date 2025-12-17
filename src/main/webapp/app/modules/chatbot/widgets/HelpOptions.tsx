import React from 'react';
import { Link } from 'react-router-dom';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faComments, faSearch, faAddressBook } from '@fortawesome/free-solid-svg-icons';
import './HelpOptions.scss';

export interface HelpOptionsProps {
  onOptionSelect?: (option: string) => void;
  actionProvider?: any;
}

const HelpOptions = (props: HelpOptionsProps) => {
  const { onOptionSelect, actionProvider } = props;

  const options = [
    {
      id: 'create-complaint',
      icon: faComments,
      text: 'Create a new complaint',
      handler() {
        if (actionProvider?.handleComplaintCreation) {
          actionProvider.handleComplaintCreation();
        }
        if (onOptionSelect) onOptionSelect('create-complaint');
        window.location.href = '/complaint/new';
      },
    },
    {
      id: 'track-complaint',
      icon: faSearch,
      text: 'Track my complaints',
      handler() {
        if (actionProvider?.handleComplaintTracking) {
          actionProvider.handleComplaintTracking();
        }
        if (onOptionSelect) onOptionSelect('track-complaint');
        window.location.href = '/complaint';
      },
    },
    {
      id: 'contact-info',
      icon: faAddressBook,
      text: 'Contact information',
      handler() {
        if (actionProvider?.handleContactInfo) {
          actionProvider.handleContactInfo();
        }
        if (onOptionSelect) onOptionSelect('contact-info');
        window.location.href = '/';
      },
    },
  ];

  return (
    <div className="help-options-container">
      {options.map(option => (
        <button key={option.id} className="help-option-button" onClick={option.handler}>
          <FontAwesomeIcon icon={option.icon} className="help-option-icon" />
          {option.text}
        </button>
      ))}
    </div>
  );
};

export default HelpOptions;
