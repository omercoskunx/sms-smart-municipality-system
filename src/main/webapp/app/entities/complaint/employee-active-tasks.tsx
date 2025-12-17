import 'app/modules/employee-panel/employee-panel.scss';

import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Table, Spinner } from 'reactstrap';
import { TextFormat } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getAssignedComplaints } from './complaint.reducer';
import axios from 'axios';

export const EmployeeActiveTasks = () => {
  const dispatch = useAppDispatch();
  const complaints = useAppSelector(state => state.complaint.entities);
  const loading = useAppSelector(state => state.complaint.loading);
  const [processingId, setProcessingId] = useState(null);

  // Load complaints assigned to the current employee
  useEffect(() => {
    dispatch(getAssignedComplaints());
  }, []);

  // Filter only in-progress and pending complaints
  const activeTasks = complaints.filter(complaint => complaint.status === 'IN_PROGRESS' || complaint.status === 'PENDING');

  // Sort by priority (HIGH, MEDIUM, LOW)
  const sortedActiveTasks = [...activeTasks].sort((a, b) => {
    const priorityOrder = { HIGH: 0, MEDIUM: 1, LOW: 2 };
    return priorityOrder[a.priority] - priorityOrder[b.priority];
  });

  const priorityColors = {
    LOW: 'success',
    MEDIUM: 'info',
    HIGH: 'warning',
  };

  const priorityLabels = {
    LOW: 'Low',
    MEDIUM: 'Medium',
    HIGH: 'High',
  };

  const statusColors = {
    PENDING: 'warning',
    IN_PROGRESS: 'info',
    COMPLETED: 'success',
  };

  const statusLabels = {
    PENDING: 'Pending',
    IN_PROGRESS: 'In Progress',
    COMPLETED: 'Completed',
  };

  const handleCompleteComplaint = async complaint => {
    if (complaint && complaint.id) {
      try {
        setProcessingId(complaint.id);
        // Call backend endpoint to mark as completed
        await axios.put(
          `/api/complaints/${complaint.id}/complete`,
          {},
          {
            withCredentials: true,
            headers: {
              'Content-Type': 'application/json',
              Accept: 'application/json',
            },
          },
        );
        // Refresh list after completion
        dispatch(getAssignedComplaints());
      } catch (error) {
        alert('Something went wrong while completing the complaint!');
      } finally {
        setProcessingId(null);
      }
    }
  };

  return (
    <div className="employee-hub">
      <div className="hub-heading">
        <div>
          <p className="hub-eyebrow">Tasks</p>
          <h1>Active Queue</h1>
          <p>Focus on in-progress and pending assignments with quick navigation and bulk actions.</p>
        </div>
        <div className="quick-actions card-panel">
          <Link to="/complaint?filter=status&status=PENDING" className="quick-action-btn">
            <FontAwesomeIcon icon="hourglass-half" className="me-2" />
            Pending tasks
          </Link>
          <Link to="/complaint?filter=status&status=IN_PROGRESS" className="quick-action-btn">
            <FontAwesomeIcon icon="spinner" className="me-2" />
            In progress
          </Link>
          <Button color="primary" className="btn-dashboard-primary" onClick={() => dispatch(getAssignedComplaints())} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} className="me-2" />
            Refresh
          </Button>
        </div>
      </div>

      {loading && (
        <div className="hub-loading card-panel text-center">
          <Spinner color="primary" />
          <p className="mt-3">Loading tasks...</p>
        </div>
      )}

      {!loading && sortedActiveTasks.length === 0 && (
        <div className="hub-alert info">
          <FontAwesomeIcon icon="info-circle" className="me-2" />
          You have no active tasks at the moment.
        </div>
      )}

      <div className="summary-bar card-panel">
        <div className="summary-item">
          <p>Total active</p>
          <h3>{sortedActiveTasks.length}</h3>
          <span>Pending + In progress</span>
        </div>
        <div className="summary-item">
          <p>Pending</p>
          <h3>{activeTasks.filter(c => c.status === 'PENDING').length}</h3>
          <span>Waiting to begin</span>
        </div>
        <div className="summary-item">
          <p>In progress</p>
          <h3>{activeTasks.filter(c => c.status === 'IN_PROGRESS').length}</h3>
          <span>Currently being worked</span>
        </div>
      </div>

      {!loading && sortedActiveTasks.length > 0 && (
        <div className="card-panel">
          <div className="table-responsive">
            <Table responsive hover className="employee-table align-middle">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Title</th>
                  <th>Category</th>
                  <th>Priority</th>
                  <th>Status</th>
                  <th>Date</th>
                  <th>Region</th>
                  <th className="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                {sortedActiveTasks.map(complaint => (
                  <tr key={complaint.id}>
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="complaint-link">
                        #{complaint.id}
                      </Link>
                    </td>
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="complaint-title">
                        {complaint.title}
                      </Link>
                    </td>
                    <td>
                      {complaint.category ? (
                        <span className="chip chip-muted">{complaint.category.name}</span>
                      ) : (
                        <span className="chip chip-warning">Unassigned</span>
                      )}
                    </td>
                    <td>
                      <span className={`priority-chip priority-${(complaint.priority || '').toLowerCase()}`}>
                        {priorityLabels[complaint.priority]}
                      </span>
                    </td>
                    <td>
                      <span className={`status-chip status-${(complaint.status || '').toLowerCase()}`}>
                        {statusLabels[complaint.status]}
                      </span>
                    </td>
                    <td>
                      {complaint.createdDate ? <TextFormat type="date" value={complaint.createdDate} format={APP_DATE_FORMAT} /> : '-'}
                    </td>
                    <td>
                      {complaint.region ? (
                        <span className="chip chip-muted">{complaint.region.name}</span>
                      ) : (
                        <span className="chip chip-warning">Unassigned</span>
                      )}
                    </td>
                    <td className="text-end">
                      <div className="sms-action-buttons">
                        <Link to={`/complaint/${complaint.id}`} className="sms-action-btn neutral">
                          <FontAwesomeIcon icon="eye" /> View
                        </Link>
                        {complaint.status === 'IN_PROGRESS' && (
                          <Button
                            color="success"
                            size="sm"
                            onClick={() => handleCompleteComplaint(complaint)}
                            disabled={processingId === complaint.id}
                          >
                            <FontAwesomeIcon icon="check-circle" className="me-1" />
                            Mark completed
                          </Button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          </div>
        </div>
      )}
    </div>
  );
};

export default EmployeeActiveTasks;
