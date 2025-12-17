import React from 'react';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import './ComplaintOptions.scss';

export interface ComplaintOptionsProps {
  actionProvider: any;
}

const ComplaintOptions: React.FC<ComplaintOptionsProps> = props => {
  const { actionProvider } = props;

  const handleCreateComplaint = () => {
    actionProvider.handleCreateComplaint();
  };

  const handleViewComplaints = () => {
    actionProvider.handleViewComplaints();
  };

  return (
    <div className="complaint-options-container">
      <button className="complaint-option-button" onClick={handleCreateComplaint}>
        <FontAwesomeIcon icon="plus-circle" className="complaint-option-icon" />
        Create Complaint
      </button>
      <button className="complaint-option-button" onClick={handleViewComplaints}>
        <FontAwesomeIcon icon="list" className="complaint-option-icon" />
        View My Complaints
      </button>
    </div>
  );
};

export default ComplaintOptions;
