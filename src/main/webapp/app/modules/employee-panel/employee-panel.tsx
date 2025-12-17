import './employee-panel.scss';

import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Modal, ModalHeader, ModalBody, Badge, Button, ListGroup, ListGroupItem, Spinner } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { getEntities as getComplaints } from 'app/entities/complaint/complaint.reducer';
import { getMyEntities as getNotifications } from 'app/entities/notification/notification.reducer';
import { updateEntity as updateNotification } from 'app/entities/notification/notification.reducer';
import { getAssignedComplaints } from 'app/entities/complaint/complaint.reducer';
import axios from 'axios';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';

dayjs.extend(relativeTime);

export const EmployeePanel = () => {
  const dispatch = useAppDispatch();
  const account = useAppSelector(state => state.authentication.account);
  const complaints = useAppSelector(state => state.complaint.entities);
  const notifications = useAppSelector(state => state.notification.entities);
  const notificationsLoading = useAppSelector(state => state.notification.loading);
  const [notificationsModalOpen, setNotificationsModalOpen] = useState(false);
  const [assignedComplaints, setAssignedComplaints] = useState([]);
  const [loading, setLoading] = useState(true);
  const [loadingError, setLoadingError] = useState(null);

  const manualLoadComplaints = async () => {
    setLoading(true);
    setLoadingError(null);

    try {
      // Hit assignment endpoint directly instead of relying on Redux cache
      const response = await axios.get('/api/complaints/employee/assigned', {
        timeout: 10000, // 10 second timeout
      });

      console.warn('Direct API response:', response.data);

      if (response.data && Array.isArray(response.data)) {
        setAssignedComplaints(response.data);
        if (response.data.length === 0) {
          console.warn('API returned 200 but no assignments were found');
        }
      } else {
        console.warn('API returned an unexpected format:', response.data);
        setLoadingError('Unexpected data format received.');
      }
    } catch (error) {
      console.error('Unable to load complaints directly:', error);
      setLoadingError('An error occurred while loading assignments: ' + error.message);

      // Fallback: fetch complaints and employees, then match the logged-in user
      try {
        // Fetch all complaints
        const complaintsResponse = await axios.get('/api/complaints');

        // Fetch every employee
        const employeesResponse = await axios.get('/api/employees');

        if (
          complaintsResponse.data &&
          Array.isArray(complaintsResponse.data) &&
          employeesResponse.data &&
          Array.isArray(employeesResponse.data)
        ) {
          // Capture the current login value
          const userLogin = account?.login;

          // Find the employee entry that matches the login
          const currentEmployee = employeesResponse.data.find(emp => emp.user && emp.user.login === userLogin);

          if (currentEmployee && currentEmployee.id) {
            console.warn(`Employee ID ${currentEmployee.id} resolved for '${userLogin}'`);

            // Filter complaints assigned to this employee
            const filtered = complaintsResponse.data.filter(c => c.assignedEmployee && c.assignedEmployee.id === currentEmployee.id);

            if (filtered.length > 0) {
              console.warn(`Resolved ${filtered.length} assigned complaints through fallback`);
              setAssignedComplaints(filtered);
            } else {
              console.warn('Fallback succeeded but there are still zero assignments');
            }
          } else {
            console.warn(`No employee record linked to login '${userLogin}'`);
          }
        }
      } catch (backupError) {
        console.error('Fallback strategy failed as well:', backupError);
      }
    } finally {
      setLoading(false);
    }
  };

  // Load assignments directly from the API and keep Redux in sync
  useEffect(() => {
    // Trigger standard Redux hydration
    dispatch(getComplaints({}));
    dispatch(getNotifications());
    dispatch(getAssignedComplaints());

    // Start manual fetch (primary data source for the hub)
    manualLoadComplaints();

    // Ensure loading spinner does not persist more than 10 seconds
    const timer = setTimeout(() => {
      if (loading) {
        console.warn('10 seconds elapsed, forcing loading state off');
        setLoading(false);
      }
    }, 10000);

    // Refresh notifications every 30 seconds
    const notificationInterval = setInterval(() => {
      console.warn('Refreshing notifications...');
      dispatch(getNotifications());
    }, 30000);

    return () => {
      clearTimeout(timer);
      clearInterval(notificationInterval);
    };
  }, []);

  // Legacy Redux sync approach kept for reference while direct fetch matures
  /* useEffect(() => {
    if (complaints && complaints.length > 0 && account?.employee?.id) {
      const filtered = complaints.filter(c => c.assignedEmployee && c.assignedEmployee.id === account.employee.id);

      if (filtered.length > 0) {
        console.warn(`Loaded ${filtered.length} complaints via Redux fallback`);
        setAssignedComplaints(filtered);
        setLoading(false);
      }
    }
  }, [complaints, account]);*/

  // Manual retry action
  const handleRetry = () => {
    dispatch(getAssignedComplaints());
    manualLoadComplaints();
  };

  // Filter notifications belonging to the logged-in user
  const userNotifications = notifications.filter(notification => String(notification.user?.id) === String(account.id));
  console.warn('notifications:', notifications);
  console.warn('userNotifications:', userNotifications);

  // Capture unread notifications
  const unreadNotifications = userNotifications.filter(notification => !notification.isRead);

  // Partition assignments by status
  const pendingComplaints = assignedComplaints.filter(complaint => complaint.status === 'PENDING');
  const inProgressComplaints = assignedComplaints.filter(complaint => complaint.status === 'IN_PROGRESS');
  const resolvedComplaints = assignedComplaints.filter(complaint => complaint.status === 'COMPLETED');

  // Mark a single notification as read
  const markNotificationAsRead = notification => {
    const updatedNotification = {
      ...notification,
      isRead: true,
    };
    dispatch(updateNotification(updatedNotification));
  };

  // Mark every unread notification as read
  const markAllNotificationsAsRead = () => {
    unreadNotifications.forEach(notification => {
      const updatedNotification = {
        ...notification,
        isRead: true,
      };
      dispatch(updateNotification(updatedNotification));
    });
  };

  // Toggle notifications modal visibility
  const toggleNotificationsModal = () => setNotificationsModalOpen(!notificationsModalOpen);

  // Determine whether the logged-in user is also an admin
  const isAdmin = account?.authorities?.includes('ROLE_ADMIN');

  return (
    <div className="employee-hub">
      <div className="hub-heading">
        <div>
          <p className="hub-eyebrow">Smart Workforce</p>
          <h1>My Assignment Hub</h1>
          <p>Glance at your workload, navigate to critical tools, and act on alerts faster.</p>
        </div>
        <div className="quick-actions card-panel">
          <Link to="/complaint?priority=HIGH" className="quick-action-btn">
            <FontAwesomeIcon icon="exclamation-triangle" className="me-2" /> Review urgent complaints
          </Link>
          <Link to="/complaint/assigned" className="quick-action-btn">
            <FontAwesomeIcon icon="tasks" className="me-2" /> Assigned queue
          </Link>
          <Link to="/map?layer=hotspots" className="quick-action-btn">
            <FontAwesomeIcon icon="map" className="me-2" /> Hotspot map
          </Link>
        </div>
      </div>

      {isAdmin && (
        <div className="hub-alert info">
          <FontAwesomeIcon icon="info-circle" className="me-2" />
          You are signed in with an admin account. Assignments may be empty unless this user is linked to an employee profile.
        </div>
      )}

      {loading && (
        <div className="hub-loading card-panel text-center">
          <Spinner color="primary" style={{ width: '3rem', height: '3rem' }} />
          <p className="mt-3 fw-bold">Loading assignments...</p>
          <p className="text-muted mb-0">This may take a few seconds.</p>
        </div>
      )}

      {!loading && loadingError && (
        <div className="hub-alert danger">
          <FontAwesomeIcon icon="exclamation-triangle" className="me-2" />
          <span className="fw-bold me-1">An error occurred while loading data:</span> {loadingError}
          <div className="mt-3">
            <Button color="primary" onClick={handleRetry}>
              <FontAwesomeIcon icon="sync" className="me-2" />
              Retry
            </Button>
          </div>
        </div>
      )}

      {!loading && !loadingError && assignedComplaints.length === 0 && (
        <div className="hub-alert warning">
          <FontAwesomeIcon icon="exclamation-circle" className="me-2" />
          <div>
            <p className="fw-bold mb-1">No complaints are currently assigned to you.</p>
            <p className="mb-3">Assignments will appear here once a dispatcher routes a complaint to your team.</p>
            <Button color="primary" onClick={handleRetry}>
              <FontAwesomeIcon icon="sync" className="me-2" />
              Refresh assignments
            </Button>
          </div>
        </div>
      )}

      <div className="summary-bar card-panel">
        <div className="summary-item">
          <p>Assigned</p>
          <h3>{loading ? '--' : assignedComplaints.length}</h3>
          <span>Total active complaints</span>
        </div>
        <div className="summary-item">
          <p>Pending</p>
          <h3>{loading ? '--' : pendingComplaints.length}</h3>
          <span>Waiting for action</span>
        </div>
        <div className="summary-item">
          <p>In Progress</p>
          <h3>{loading ? '--' : inProgressComplaints.length}</h3>
          <span>Currently being handled</span>
        </div>
        <div className="summary-item">
          <p>Resolved</p>
          <h3>{loading ? '--' : resolvedComplaints.length}</h3>
          <span>Completed this cycle</span>
        </div>
      </div>

      <div className="hub-grid">
        <button className="hub-card" onClick={toggleNotificationsModal}>
          <div className="hub-card-icon">
            <FontAwesomeIcon icon="bell" />
            {unreadNotifications.length > 0 && (
              <Badge pill color="danger">
                {unreadNotifications.length}
              </Badge>
            )}
          </div>
          <h3>Notifications</h3>
          <p>{unreadNotifications.length > 0 ? `You have ${unreadNotifications.length} unread items` : 'Inbox is clear'}</p>
        </button>

        <Link to="/complaint/assigned" className="hub-card text-decoration-none">
          <div className="hub-card-icon">
            <FontAwesomeIcon icon="tasks" />
          </div>
          <h3>Assigned Complaints</h3>
          <p>Manage {assignedComplaints.length} current assignments</p>
        </Link>

        <Link to="/complaint/active-tasks" className="hub-card text-decoration-none">
          <div className="hub-card-icon">
            <FontAwesomeIcon icon="clipboard-check" />
          </div>
          <h3>Active Tasks</h3>
          <p>Track fieldwork and upcoming deadlines</p>
        </Link>

        <Link to="/complaint/performance" className="hub-card text-decoration-none">
          <div className="hub-card-icon">
            <FontAwesomeIcon icon="chart-line" />
          </div>
          <h3>Performance</h3>
          <p>View resolution speed and completion trends</p>
        </Link>
      </div>

      {!loading && assignedComplaints.length > 0 && (
        <div className="status-card card-panel">
          <h4>Complaints by Status</h4>
          <div className="status-grid">
            <Link to="/complaint?filter=status&status=PENDING" className="status-pill">
              <span>Pending</span>
              <strong>{pendingComplaints.length}</strong>
            </Link>
            <Link to="/complaint?filter=status&status=IN_PROGRESS" className="status-pill">
              <span>In Progress</span>
              <strong>{inProgressComplaints.length}</strong>
            </Link>
            <Link to="/complaint?filter=status&status=COMPLETED" className="status-pill">
              <span>Completed</span>
              <strong>{resolvedComplaints.length}</strong>
            </Link>
          </div>
        </div>
      )}

      <div className="profile-card card-panel">
        <div>
          <p className="hub-eyebrow mb-2">Profile & Access</p>
          <h3>Account Settings</h3>
          <p>Update your contact info, preferred regions, and notification preferences.</p>
        </div>
        <Link to="/account/settings" className="btn btn-dashboard-outline">
          <FontAwesomeIcon icon="user" className="me-2" /> Edit Profile
        </Link>
      </div>

      <Modal isOpen={notificationsModalOpen} toggle={toggleNotificationsModal} size="lg">
        <ModalHeader toggle={toggleNotificationsModal}>
          <FontAwesomeIcon icon="bell" className="me-2" /> Notifications
        </ModalHeader>
        <ModalBody>
          {notificationsLoading ? (
            <div className="text-center py-4">
              <Spinner color="primary" />
              <p className="mt-2">Loading notifications...</p>
            </div>
          ) : userNotifications && userNotifications.length > 0 ? (
            <>
              <div className="d-flex justify-content-between mb-3">
                <Button color="info" size="sm" onClick={() => dispatch(getNotifications())}>
                  <FontAwesomeIcon icon="sync" className="me-1" /> Refresh
                </Button>
                <Button color="primary" size="sm" onClick={markAllNotificationsAsRead}>
                  <FontAwesomeIcon icon="check-double" className="me-1" /> Mark all as read
                </Button>
              </div>
              <ListGroup>
                {userNotifications.map(notification => {
                  const notificationId = `notification-${notification.id || Math.random().toString(36).substring(2, 9)}`;
                  return (
                    <ListGroupItem
                      key={notificationId}
                      className={`d-flex justify-content-between align-items-center ${notification.isRead ? '' : 'unread-notification'}`}
                    >
                      <div>
                        <div className="d-flex align-items-center">
                          <div className="me-2">
                            {notification.type === 'NEW_COMPLAINT' ? (
                              <FontAwesomeIcon icon="file-alt" className="text-primary" />
                            ) : notification.type === 'STATUS_UPDATE' ? (
                              <FontAwesomeIcon icon="sync-alt" className="text-success" />
                            ) : notification.type === 'ASSIGNMENT' ? (
                              <FontAwesomeIcon icon="user-check" className="text-info" />
                            ) : (
                              <FontAwesomeIcon icon="bell" className="text-secondary" />
                            )}
                          </div>
                          <div>
                            <div className="notification-message">{notification.message}</div>
                            <small className="text-muted">
                              {dayjs(notification.createdDate).fromNow()} ({dayjs(notification.createdDate).format('DD/MM/YYYY HH:mm')})
                            </small>
                          </div>
                        </div>
                      </div>
                      {!notification.isRead && (
                        <Button color="light" size="sm" onClick={() => markNotificationAsRead(notification)}>
                          <FontAwesomeIcon icon="check" /> Mark as read
                        </Button>
                      )}
                    </ListGroupItem>
                  );
                })}
              </ListGroup>
            </>
          ) : (
            <div className="text-center">
              <div className="mb-3">
                <Button color="info" size="sm" onClick={() => dispatch(getNotifications())}>
                  <FontAwesomeIcon icon="sync" className="me-1" /> Refresh
                </Button>
              </div>
              <div className="hub-alert info mb-0">There are no notifications at the moment.</div>
            </div>
          )}
        </ModalBody>
      </Modal>
    </div>
  );
};

export default EmployeePanel;
