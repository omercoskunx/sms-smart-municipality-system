import 'app/modules/employee-panel/employee-panel.scss';

import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Table, Spinner, Modal, ModalHeader, ModalBody, ModalFooter, Badge } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getAssignedComplaints, updateEntity } from './complaint.reducer';
import { analyzeComplaint } from 'app/shared/services/openai.service';
import axios from 'axios';
import { Storage, TextFormat } from 'react-jhipster';

export const EmployeeAssignedComplaints = () => {
  const dispatch = useAppDispatch();
  const complaints = useAppSelector(state => state.complaint.entities);
  const loading = useAppSelector(state => state.complaint.loading);
  const updating = useAppSelector(state => state.complaint.updating);
  const updateSuccess = useAppSelector(state => state.complaint.updateSuccess);
  const aiAnalysis = useAppSelector(state => state.openai.analysisEntity);
  const aiLoading = useAppSelector(state => state.openai.loading);

  const [aiModalOpen, setAiModalOpen] = useState(false);
  const [selectedComplaint, setSelectedComplaint] = useState(null);
  const [processingId, setProcessingId] = useState(null);
  const [smsAnalyzedIds, setSmsAnalyzedIds] = useState<number[]>([]);

  useEffect(() => {
    dispatch(getAssignedComplaints());
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      dispatch(getAssignedComplaints());
    }
  }, [updateSuccess]);

  // Sort complaints by priority (HIGH, MEDIUM, LOW)
  const sortedComplaints = [...complaints].sort((a, b) => {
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

  const toggleAiModal = () => setAiModalOpen(!aiModalOpen);

  const handleAnalyzeComplaint = async complaint => {
    setSelectedComplaint(complaint);
    setAiModalOpen(true);
    await dispatch(analyzeComplaint(complaint.description));
    setSmsAnalyzedIds(prev => (prev.includes(complaint.id) ? prev : [...prev, complaint.id]));
  };

  const handleProcessComplaint = async complaint => {
    if (complaint && complaint.id) {
      try {
        setProcessingId(complaint.id);
        // Call special endpoint to mark complaint as in-progress
        const response = await axios.put(
          `/api/complaints/${complaint.id}/process`,
          {},
          {
            withCredentials: true,
            headers: {
              'Content-Type': 'application/json',
              Accept: 'application/json',
            },
          },
        );
        console.warn('Complaint is now in progress:', response.data);
        // Reload assignments after status change
        dispatch(getAssignedComplaints());
      } catch (error) {
        console.error('Unable to move complaint to in-progress:', error);
        alert(`An error occurred while updating the complaint: ${error.response?.data?.title || error.message}`);
      } finally {
        setProcessingId(null);
      }
    }
  };

  const handleCompleteComplaint = async complaint => {
    if (complaint && complaint.id) {
      try {
        setProcessingId(complaint.id);
        // Hit endpoint that marks the complaint as completed
        const response = await axios.put(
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
        console.warn('Complaint marked complete:', response.data);
        dispatch(getAssignedComplaints());
      } catch (error) {
        console.error('Unable to mark complaint complete:', error);
        alert(`An error occurred while closing the complaint: ${error.response?.data?.title || error.message}`);
      } finally {
        setProcessingId(null);
      }
    }
  };

  const pendingCount = sortedComplaints.filter(c => c.status === 'PENDING').length;
  const inProgressCount = sortedComplaints.filter(c => c.status === 'IN_PROGRESS').length;
  const completedCount = sortedComplaints.filter(c => c.status === 'COMPLETED').length;
  const highPriorityCount = sortedComplaints.filter(c => c.priority === 'HIGH').length;

  const quickActions = [
    { to: '/complaint?filter=status&status=PENDING', label: 'Pending queue', icon: 'hourglass-half' },
    { to: '/complaint?priority=HIGH', label: 'High priority', icon: 'exclamation-triangle' },
    { to: '/dashboard#ai-analysis', label: 'SMS insights', icon: 'robot' },
  ];

  return (
    <div className="employee-hub">
      <div className="hub-heading">
        <div>
          <p className="hub-eyebrow">Assignments</p>
          <h1>Assigned Complaints</h1>
          <p>Act on your queue with live metrics, quick actions, and SMS guidance.</p>
        </div>
        <div className="quick-actions card-panel">
          {quickActions.map(action => (
            <Link key={action.label} to={action.to} className="quick-action-btn">
              <FontAwesomeIcon icon={action.icon as any} className="me-2" />
              {action.label}
            </Link>
          ))}
          <Button
            color="primary"
            className="btn-dashboard-primary"
            onClick={() => dispatch(getAssignedComplaints())}
            disabled={loading || updating}
          >
            <FontAwesomeIcon icon="sync" spin={loading || updating} className="me-2" />
            Refresh list
          </Button>
        </div>
      </div>

      {loading && (
        <div className="hub-loading card-panel text-center">
          <Spinner color="primary" />
          <p className="mt-3">Loading complaints...</p>
        </div>
      )}

      {!loading && sortedComplaints.length === 0 && (
        <div className="hub-alert info">
          <FontAwesomeIcon icon="info-circle" className="me-2" />
          You do not have any assigned complaints at the moment.
        </div>
      )}

      <div className="summary-bar card-panel">
        <div className="summary-item">
          <p>Total</p>
          <h3>{loading ? '--' : sortedComplaints.length}</h3>
          <span>Active assignments</span>
        </div>
        <div className="summary-item">
          <p>Pending</p>
          <h3>{loading ? '--' : pendingCount}</h3>
          <span>Waiting to start</span>
        </div>
        <div className="summary-item">
          <p>In progress</p>
          <h3>{loading ? '--' : inProgressCount}</h3>
          <span>Currently being handled</span>
        </div>
        <div className="summary-item">
          <p>Urgent</p>
          <h3>{loading ? '--' : highPriorityCount}</h3>
          <span>High priority cases</span>
        </div>
      </div>

      {!loading && sortedComplaints.length > 0 && (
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
                {sortedComplaints.map(complaint => (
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
                      {complaint.region && complaint.region.id ? (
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
                        <Button color="dark" size="sm" className="btn-ai" onClick={() => handleAnalyzeComplaint(complaint)}>
                          <FontAwesomeIcon icon="robot" className="me-1" />
                          SMS
                        </Button>
                        {complaint.status === 'PENDING' && (
                          <Button
                            color="warning"
                            size="sm"
                            onClick={() => handleProcessComplaint(complaint)}
                            disabled={processingId === complaint.id}
                          >
                            <FontAwesomeIcon icon="play-circle" className="me-1" />
                            Start
                          </Button>
                        )}
                        {complaint.status === 'IN_PROGRESS' && (
                          <Button
                            color="success"
                            size="sm"
                            onClick={() => handleCompleteComplaint(complaint)}
                            disabled={processingId === complaint.id}
                          >
                            <FontAwesomeIcon icon="check" className="me-1" />
                            Complete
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

      <Modal isOpen={aiModalOpen} toggle={toggleAiModal} size="md">
        <ModalHeader toggle={toggleAiModal}>
          <FontAwesomeIcon icon="robot" className="me-2" /> SMS Complaint Analysis
        </ModalHeader>
        <ModalBody>
          {aiLoading ? (
            <div className="text-center py-5">
              <Spinner color="primary" />
              <p className="mt-3">Analyzing complaint with SMS...</p>
            </div>
          ) : (
            <div>
              {selectedComplaint && (
                <div className="mb-4">
                  <h5 className="mb-3">Complaint Description</h5>
                  <div className="p-3 bg-light rounded">
                    <p>{selectedComplaint.description}</p>
                  </div>
                </div>
              )}

              {aiAnalysis && (
                <div className="mt-4">
                  <h5 className="mb-3">Analysis Summary</h5>

                  <div className="card">
                    <div className="card-body">
                      <div className="row mb-3">
                        <div className="col-5 fw-bold">Suggested Priority</div>
                        <div className="col-7">
                          <Badge color={priorityColors[aiAnalysis.priority || 'MEDIUM']} className="px-3 py-2">
                            {priorityLabels[aiAnalysis.priority || 'MEDIUM']}
                          </Badge>
                        </div>
                      </div>

                      <div className="row mb-3">
                        <div className="col-5 fw-bold">Suggested Category</div>
                        <div className="col-7">{aiAnalysis.categoryName || 'Not detected'}</div>
                      </div>

                      {aiAnalysis.analysis && (
                        <div className="row">
                          <div className="col-12 fw-bold mb-2">Detailed Insight</div>
                          <div className="col-12">
                            <div className="p-3 bg-light rounded">
                              <p>{aiAnalysis.analysis}</p>
                            </div>
                          </div>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}
        </ModalBody>
        <ModalFooter>
          <Button color="secondary" onClick={toggleAiModal}>
            Close
          </Button>
          {aiAnalysis && selectedComplaint && !aiLoading && (
            <Button
              color="primary"
              onClick={() => {
                // Apply AI suggested priority to the complaint
                if (aiAnalysis.priority) {
                  setProcessingId(selectedComplaint.id);

                  // Fetch JWT token for secured endpoint
                  const authToken = Storage.local.get('jhi-authenticationToken') || Storage.session.get('jhi-authenticationToken');

                  // Call dedicated priority update endpoint
                  axios
                    .put(
                      `/api/complaints/${selectedComplaint.id}/update-priority?priority=${aiAnalysis.priority}`,
                      {},
                      {
                        headers: {
                          'Content-Type': 'application/json',
                          Accept: 'application/json',
                          Authorization: `Bearer ${authToken}`,
                        },
                      },
                    )
                    .then(response => {
                      console.warn('Priority updated:', response.data);
                      alert('Priority successfully applied.');
                      dispatch(getAssignedComplaints());
                      setAiModalOpen(false);
                    })
                    .catch(error => {
                      console.error('Priority update error:', error);
                      alert(`An error occurred: ${error.response?.status} - ${error.response?.data?.title || error.message}`);
                    })
                    .finally(() => {
                      setProcessingId(null);
                    });
                }
              }}
              disabled={!aiAnalysis?.priority || processingId === selectedComplaint.id}
            >
              {processingId === selectedComplaint.id ? (
                <>
                  <FontAwesomeIcon icon="spinner" spin /> Applying...
                </>
              ) : (
                <>
                  <FontAwesomeIcon icon="check-circle" className="me-1" />
                  Apply Priority
                </>
              )}
            </Button>
          )}
        </ModalFooter>
      </Modal>
    </div>
  );
};

export default EmployeeAssignedComplaints;
