import 'app/modules/employee-panel/employee-panel.scss';

import React, { useEffect } from 'react';
import { Row, Col, Progress, Spinner } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getAssignedComplaints } from './complaint.reducer';
import dayjs from 'dayjs';
import { APP_DATE_FORMAT } from 'app/config/constants';

export const EmployeePerformance = () => {
  const dispatch = useAppDispatch();
  const complaints = useAppSelector(state => state.complaint.entities);
  const loading = useAppSelector(state => state.complaint.loading);

  // Fetch complaints assigned to the employee
  useEffect(() => {
    dispatch(getAssignedComplaints());
  }, []);

  // Filter complaints by status
  const completedComplaints = complaints.filter(complaint => complaint.status === 'COMPLETED');
  const inProgressComplaints = complaints.filter(complaint => complaint.status === 'IN_PROGRESS');
  const pendingComplaints = complaints.filter(complaint => complaint.status === 'PENDING');

  // Filter completed complaints by priority
  const highPriorityCompleted = completedComplaints.filter(c => c.priority === 'HIGH').length;
  const mediumPriorityCompleted = completedComplaints.filter(c => c.priority === 'MEDIUM').length;
  const lowPriorityCompleted = completedComplaints.filter(c => c.priority === 'LOW').length;

  // Calculate completion percentage
  const totalAssigned = complaints.length;
  const completionRate = totalAssigned > 0 ? (completedComplaints.length / totalAssigned) * 100 : 0;

  // Calculate average resolution time in hours
  let totalResolutionHours = 0;
  completedComplaints.forEach(complaint => {
    if (complaint.lastModifiedDate && complaint.createdDate) {
      const created = dayjs(complaint.createdDate);
      const completed = dayjs(complaint.lastModifiedDate);
      const diffHours = completed.diff(created, 'hour');
      totalResolutionHours += diffHours;
    }
  });
  const averageResolutionHours = completedComplaints.length > 0 ? totalResolutionHours / completedComplaints.length : 0;

  // Average resolution time per priority
  const highPriorityHours = calculateAverageResolutionByPriority(completedComplaints, 'HIGH');
  const mediumPriorityHours = calculateAverageResolutionByPriority(completedComplaints, 'MEDIUM');
  const lowPriorityHours = calculateAverageResolutionByPriority(completedComplaints, 'LOW');

  // Format helper for hours to days/hours
  const formatHours = hours => {
    if (hours === 0) return '0 hours';
    if (hours < 1) return '< 1 hour';

    const days = Math.floor(hours / 24);
    const remainingHours = Math.round(hours % 24);

    if (days > 0) {
      return `${days} day${days !== 1 ? 's' : ''}${remainingHours > 0 ? `, ${remainingHours} hour${remainingHours !== 1 ? 's' : ''}` : ''}`;
    }

    return `${Math.round(hours)} hour${Math.round(hours) !== 1 ? 's' : ''}`;
  };

  // Compute averages grouped by priority
  function calculateAverageResolutionByPriority(complaintsToFilter, priority) {
    const filtered = complaintsToFilter.filter(c => c.priority === priority);
    if (filtered.length === 0) return 0;

    let totalHours = 0;
    filtered.forEach(complaint => {
      if (complaint.lastModifiedDate && complaint.createdDate) {
        const created = dayjs(complaint.createdDate);
        const completed = dayjs(complaint.lastModifiedDate);
        totalHours += completed.diff(created, 'hour');
      }
    });

    return totalHours / filtered.length;
  }

  return (
    <div className="employee-hub">
      <div className="hub-heading">
        <div>
          <p className="hub-eyebrow">Performance</p>
          <h1>Resolution Metrics</h1>
          <p>Track completion rate, resolution speed, and recent wins in a single glance.</p>
        </div>
      </div>

      {loading && (
        <div className="hub-loading card-panel text-center">
          <Spinner color="primary" />
          <p className="mt-3">Loading metrics...</p>
        </div>
      )}

      {!loading && totalAssigned === 0 && (
        <div className="hub-alert info">
          <FontAwesomeIcon icon="info-circle" className="me-2" />
          No complaints are assigned to you yet. Metrics will appear once you receive tasks.
        </div>
      )}

      {!loading && totalAssigned > 0 && (
        <>
          <div className="summary-bar card-panel">
            <div className="summary-item">
              <p>Total assigned</p>
              <h3>{totalAssigned}</h3>
              <span>All complaints routed to you</span>
            </div>
            <div className="summary-item">
              <p>Completed</p>
              <h3>{completedComplaints.length}</h3>
              <span>Closed successfully</span>
            </div>
            <div className="summary-item">
              <p>In progress</p>
              <h3>{inProgressComplaints.length}</h3>
              <span>Currently being worked</span>
            </div>
            <div className="summary-item">
              <p>Pending</p>
              <h3>{pendingComplaints.length}</h3>
              <span>Waiting to start</span>
            </div>
          </div>

          <div className="card-panel mb-4">
            <h4 className="mb-3">Completion Rate</h4>
            <div className="mb-2 h2">{Math.round(completionRate)}%</div>
            <Progress
              value={completionRate}
              color={completionRate > 75 ? 'success' : completionRate > 50 ? 'info' : completionRate > 25 ? 'warning' : 'danger'}
            />
          </div>

          <Row className="mb-4 g-3">
            <Col md={6}>
              <div className="card-panel h-100">
                <p className="hub-eyebrow mb-2">Average Time</p>
                <h3>{formatHours(averageResolutionHours)}</h3>
                <p className="mb-0">Overall resolution duration</p>
              </div>
            </Col>
            <Col md={6}>
              <div className="card-panel h-100">
                <p className="hub-eyebrow mb-2">By Priority</p>
                <div className="priority-times">
                  <div>
                    <span className="chip chip-muted me-2">Low</span>
                    {formatHours(lowPriorityHours)}
                  </div>
                  <div>
                    <span className="chip chip-muted me-2">Medium</span>
                    {formatHours(mediumPriorityHours)}
                  </div>
                  <div>
                    <span className="chip chip-muted me-2">High</span>
                    {formatHours(highPriorityHours)}
                  </div>
                </div>
              </div>
            </Col>
          </Row>

          {completedComplaints.length > 0 && (
            <div className="card-panel mb-4">
              <h4 className="mb-3">Completed by Priority</h4>
              <div className="status-grid">
                <div className="status-pill">
                  <span>Low</span>
                  <strong>{lowPriorityCompleted}</strong>
                </div>
                <div className="status-pill">
                  <span>Medium</span>
                  <strong>{mediumPriorityCompleted}</strong>
                </div>
                <div className="status-pill">
                  <span>High</span>
                  <strong>{highPriorityCompleted}</strong>
                </div>
              </div>
            </div>
          )}

          {completedComplaints.length > 0 && (
            <div className="card-panel">
              <h4 className="mb-3">Recently Completed</h4>
              <div className="recent-completions">
                {completedComplaints
                  .sort((a, b) => new Date(b.lastModifiedDate).getTime() - new Date(a.lastModifiedDate).getTime())
                  .slice(0, 5)
                  .map((complaint, index) => (
                    <div key={index} className="recent-row">
                      <div>
                        <p className="mb-1 fw-semibold">{complaint.title}</p>
                        <small className="text-muted">
                          {complaint.category ? complaint.category.name : 'No category'} · {complaint.priority}
                        </small>
                      </div>
                      <div className="text-end">
                        {complaint.lastModifiedDate && (
                          <div className="small">{dayjs(complaint.lastModifiedDate).format('DD/MM/YYYY')}</div>
                        )}
                        {complaint.lastModifiedDate && complaint.createdDate && (
                          <div className="text-muted small">
                            {formatHours(dayjs(complaint.lastModifiedDate).diff(dayjs(complaint.createdDate), 'hour'))}
                          </div>
                        )}
                      </div>
                    </div>
                  ))}
              </div>
            </div>
          )}
        </>
      )}
    </div>
  );
};

export default EmployeePerformance;
