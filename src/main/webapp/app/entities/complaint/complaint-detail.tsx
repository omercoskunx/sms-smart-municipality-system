import './complaint-detail.scss';

import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  Button,
  Col,
  Row,
  Card,
  CardHeader,
  CardBody,
  Badge,
  Table,
  Spinner,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
  ListGroup,
  ListGroupItem,
} from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import axios from 'axios';
import dayjs from 'dayjs';

import { APP_DATE_FORMAT, AUTHORITIES } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity, getAssignedComplaints } from './complaint.reducer';
import { getEntities as getNotifications } from 'app/entities/notification/notification.reducer';
import { Status } from 'app/shared/model/enumerations/status.model';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { getEntities as getLogs } from 'app/entities/complaint-log/complaint-log.reducer';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';

// DATE_TIME_FORMAT tanımlama
const DATE_TIME_FORMAT = 'DD.MM.YYYY HH:mm';

export const ComplaintDetail = () => {
  const dispatch = useAppDispatch();
  const account = useAppSelector(state => state.authentication.account);
  const notifications = useAppSelector(state => state.notification.entities);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showAISolutionsModal, setShowAISolutionsModal] = useState(false);

  const { id } = useParams<'id'>();

  const [rating, setRating] = useState<number>(5);
  const [comment, setComment] = useState<string>('');
  const [submitted, setSubmitted] = useState<boolean>(false);
  const [submitting, setSubmitting] = useState<boolean>(false);
  const [existingFeedback, setExistingFeedback] = useState<any>(null);
  const [loadingFeedback, setLoadingFeedback] = useState<boolean>(false);
  const [loadLogs, setLoadLogs] = useState(false);

  useEffect(() => {
    dispatch(getEntity(id));
    dispatch(getNotifications({}));
    dispatch(getLogs({}));

    if (id) {
      const checkExistingFeedback = async () => {
        try {
          setLoadingFeedback(true);
          const response = await axios.get(`/api/satisfactions/complaint/${id}`);
          if (response.data && response.data.length > 0) {
            setExistingFeedback(response.data[0]);
            setRating(response.data[0].rating);
            setComment(response.data[0].comments || '');
            setSubmitted(true);
          }
        } catch (error) {
          console.error('Değerlendirme verisi alınamadı:', error);
        } finally {
          setLoadingFeedback(false);
        }
      };

      checkExistingFeedback();
    }
  }, [id]);

  const complaintEntity = useAppSelector(state => state.complaint.entity);
  const loading = useAppSelector(state => state.complaint.loading);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.ADMIN]));
  const isEmployee = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.EMPLOYEE]));

  const complainLogs = useAppSelector(state => state.complaintLog.entities);
  const relatedLogs = complainLogs.filter(log => log.complaint?.id === parseInt(id, 10));

  const statusColors = {
    PENDING: 'warning',
    IN_PROGRESS: 'info',
    COMPLETED: 'success',
  };

  const priorityColors = {
    LOW: 'success',
    MEDIUM: 'info',
    HIGH: 'warning',
    URGENT: 'danger',
  };

  const statusLabels = {
    PENDING: 'Pending',
    IN_PROGRESS: 'In Progress',
    COMPLETED: 'Completed',
  };

  const priorityLabels = {
    LOW: 'Low',
    MEDIUM: 'Medium',
    HIGH: 'High',
    URGENT: 'Urgent',
  };

  const submitFeedback = async () => {
    if (!complaintEntity.id) return;

    setSubmitting(true);
    try {
      const feedbackData = {
        rating,
        comments: comment,
        complaintId: complaintEntity.id,
      };

      if (existingFeedback) {
        await axios.put(`/api/satisfactions/${existingFeedback.id}`, {
          ...feedbackData,
          id: existingFeedback.id,
        });
      } else {
        await axios.post('/api/satisfactions', feedbackData);
      }

      setSubmitted(true);
    } catch (error) {
      console.error('Değerlendirme gönderilirken hata oluştu:', error);
    } finally {
      setSubmitting(false);
    }
  };

  const toggleNotifications = () => {
    setShowNotifications(!showNotifications);
  };

  const toggleAISolutionsModal = () => {
    setShowAISolutionsModal(!showAISolutionsModal);
  };

  const toggleLogs = () => {
    setLoadLogs(!loadLogs);
  };

  const complaintNotifications = notifications.filter(notification => notification.complaint && notification.complaint.id === Number(id));

  // Kullanıcının rolüne göre geri dönüş URL'sini belirle
  const getBackUrl = () => {
    if (isEmployee) {
      return '/complaint/assigned'; // Çalışanlar için atanan şikayetler
    } else {
      return '/complaint?page=1&sort=id,asc'; // Admin ve User için tüm şikayetler
    }
  };

  const formattedCreatedDate = complaintEntity.createdDate ? dayjs(complaintEntity.createdDate).format('DD MMM YYYY HH:mm') : '-';
  const formattedUpdatedDate = complaintEntity.lastModifiedDate ? dayjs(complaintEntity.lastModifiedDate).format('DD MMM YYYY HH:mm') : '-';
  const assignedEmployeeName =
    complaintEntity.assignedEmployee && complaintEntity.assignedEmployee.id
      ? `${complaintEntity.assignedEmployee.firstName || ''} ${complaintEntity.assignedEmployee.lastName || ''}`.trim()
      : null;

  if (loading) {
    return (
      <div className="complaint-detail-page">
        <div className="detail-loading card-panel text-center">
          <Spinner color="light" />
          <p className="mt-3 text-muted">Loading complaint details...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="complaint-detail-page">
      <div className="detail-hero card-panel">
        <div>
          <p className="hero-eyebrow">Complaint #{complaintEntity.id || '—'}</p>
          <h1>{complaintEntity.title || 'Untitled Complaint'}</h1>
          <p className="hero-meta">
            {complaintEntity.neighborhood ? `${complaintEntity.neighborhood} • ` : ''}
            {complaintEntity.region?.name || 'Region pending'} • {formattedCreatedDate}
          </p>
        </div>
        <div className="detail-summary card-panel">
          <div className="summary-item">
            <p>Status</p>
            <Badge color={statusColors[complaintEntity.status]} pill>
              {statusLabels[complaintEntity.status]}
            </Badge>
            <small>Updated {formattedUpdatedDate}</small>
          </div>
          <div className="summary-item">
            <p>Priority</p>
            <Badge color={priorityColors[complaintEntity.priority]} pill>
              {priorityLabels[complaintEntity.priority]}
            </Badge>
            <small>SMS-assisted routing</small>
          </div>
          <div className="summary-item">
            <p>Category</p>
            <h4>{complaintEntity.category?.name || 'Unassigned'}</h4>
            <small>{complaintEntity.region?.name || 'Region pending'}</small>
          </div>
          <div className="summary-item">
            <p>Assignment</p>
            <h4>{assignedEmployeeName || 'Unassigned'}</h4>
            <small>Owner: {complaintEntity.user?.login || 'Citizen'}</small>
          </div>
        </div>
        <div className="detail-actions">
          <Button tag={Link} to={getBackUrl()} replace color="light" className="me-2" data-cy="entityDetailsBackButton">
            <FontAwesomeIcon icon="arrow-left" /> Back to List
          </Button>
          <Button tag={Link} to={`/complaint/${complaintEntity.id}/edit`} replace color="info">
            <FontAwesomeIcon icon="pencil-alt" /> Edit Complaint
          </Button>
        </div>
      </div>

      <div className="detail-layout">
        <div className="detail-column">
          <Card className="detail-section-card primary">
            <CardHeader className="detail-section-header">
              <h4>
                <FontAwesomeIcon icon="info-circle" className="me-2" />
                Complaint Snapshot
              </h4>
            </CardHeader>
            <CardBody>
              <Table bordered responsive>
                <tbody>
                  <tr>
                    <th style={{ width: '40%' }} className="bg-light">
                      Complaint ID
                    </th>
                    <td>
                      <Badge color="primary" pill className="me-1">
                        #{complaintEntity.id}
                      </Badge>
                    </td>
                  </tr>
                  <tr>
                    <th className="bg-light">Title</th>
                    <td className="fw-bold">{complaintEntity.title}</td>
                  </tr>
                  <tr>
                    <th className="bg-light">Status</th>
                    <td>
                      <Badge color={statusColors[complaintEntity.status]} pill>
                        {statusLabels[complaintEntity.status]}
                      </Badge>
                    </td>
                  </tr>
                  <tr>
                    <th className="bg-light">Priority</th>
                    <td>
                      <Badge color={priorityColors[complaintEntity.priority]} pill>
                        {priorityLabels[complaintEntity.priority]}
                      </Badge>
                    </td>
                  </tr>
                  <tr>
                    <th className="bg-light">Category</th>
                    <td>{complaintEntity.category?.name || <Badge color="warning">Unassigned</Badge>}</td>
                  </tr>
                  <tr>
                    <th className="bg-light">Region</th>
                    <td>{complaintEntity.region?.name || <Badge color="warning">Unassigned</Badge>}</td>
                  </tr>
                  <tr>
                    <th className="bg-light">Neighborhood</th>
                    <td>{complaintEntity.neighborhood || '-'}</td>
                  </tr>
                </tbody>
              </Table>
            </CardBody>
          </Card>

          <Card className="detail-section-card">
            <CardHeader className="detail-section-subheader">
              <h4>
                <FontAwesomeIcon icon="comment-alt" className="me-2 text-primary" />
                Complaint Description
              </h4>
            </CardHeader>
            <CardBody>
              <p className="bg-light p-4 rounded border" style={{ whiteSpace: 'pre-wrap' }}>
                {complaintEntity.description}
              </p>
            </CardBody>
          </Card>
        </div>

        <div className="detail-column">
          <Card className="detail-section-card">
            <CardHeader className="detail-section-subheader">
              <h4>
                <FontAwesomeIcon icon="clock" className="me-2 text-primary" />
                Timeline & Location
              </h4>
            </CardHeader>
            <CardBody>
              <Table bordered responsive>
                <tbody>
                  <tr>
                    <th style={{ width: '40%' }} className="bg-light">
                      Created Date
                    </th>
                    <td>
                      {complaintEntity.createdDate ? (
                        <TextFormat value={complaintEntity.createdDate} type="date" format={DATE_TIME_FORMAT} />
                      ) : (
                        '-'
                      )}
                    </td>
                  </tr>
                  <tr>
                    <th className="bg-light">Last Updated</th>
                    <td>
                      {complaintEntity.lastModifiedDate ? (
                        <TextFormat value={complaintEntity.lastModifiedDate} type="date" format={DATE_TIME_FORMAT} />
                      ) : (
                        '-'
                      )}
                    </td>
                  </tr>
                  {complaintEntity.latitude && complaintEntity.longitude && (
                    <>
                      <tr>
                        <th className="bg-light">Latitude</th>
                        <td>{complaintEntity.latitude}</td>
                      </tr>
                      <tr>
                        <th className="bg-light">Longitude</th>
                        <td>{complaintEntity.longitude}</td>
                      </tr>
                      <tr>
                        <th className="bg-light">Location</th>
                        <td>
                          <a
                            href={`https://maps.google.com/?q=${complaintEntity.latitude},${complaintEntity.longitude}`}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="btn btn-sm btn-outline-primary"
                          >
                            <FontAwesomeIcon icon="map-marker-alt" /> View on Map
                          </a>
                        </td>
                      </tr>
                    </>
                  )}
                </tbody>
              </Table>
            </CardBody>
          </Card>

          {isAdmin && (
            <Card className="detail-section-card">
              <CardHeader className="detail-section-subheader">
                <h4>
                  <FontAwesomeIcon icon="user-shield" className="me-2 text-primary" />
                  Administrative Details
                </h4>
              </CardHeader>
              <CardBody>
                <Table bordered responsive>
                  <tbody>
                    <tr>
                      <th style={{ width: '40%' }} className="bg-light">
                        Complaint Owner
                      </th>
                      <td>{complaintEntity.user ? complaintEntity.user.login : '-'}</td>
                    </tr>
                    <tr>
                      <th className="bg-light">Assigned Employee</th>
                      <td>{assignedEmployeeName || <Badge color="warning">Not Assigned</Badge>}</td>
                    </tr>
                  </tbody>
                </Table>
              </CardBody>
            </Card>
          )}
        </div>
      </div>

      <div className="detail-footer-actions">
        <Button onClick={toggleNotifications} color="primary">
          <FontAwesomeIcon icon="bell" /> <span className="d-none d-md-inline">Notifications</span>
          {complaintNotifications.length > 0 && (
            <Badge color="light" className="ms-1">
              {complaintNotifications.length}
            </Badge>
          )}
        </Button>
      </div>

      {/* Notifications Modal */}
      <Modal isOpen={showNotifications} toggle={toggleNotifications}>
        <ModalHeader toggle={toggleNotifications}>
          <FontAwesomeIcon icon="bell" className="me-2" /> Complaint Notifications
        </ModalHeader>
        <ModalBody>
          {complaintNotifications.length > 0 ? (
            <div className="notification-list">
              {complaintNotifications.map(notification => (
                <Card key={notification.id} className="mb-2">
                  <CardBody>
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
                        <div className="fw-bold">{notification.message}</div>
                        <small className="text-muted">{dayjs(notification.createdDate).format('DD/MM/YYYY HH:mm')}</small>
                      </div>
                    </div>
                  </CardBody>
                </Card>
              ))}
            </div>
          ) : (
            <p className="text-center my-3">No notifications were generated for this complaint.</p>
          )}
        </ModalBody>
      </Modal>

      {/* Complaint Logs */}
      <Card className="mt-4">
        <CardHeader className="bg-light">
          <h4 className="mb-0">
            <FontAwesomeIcon icon="file-alt" className="me-2 text-primary" />
            Complaint Logs
          </h4>
        </CardHeader>
        <CardBody>
          {loadLogs ? (
            <div className="log-list">
              {relatedLogs.map(log => (
                <Card key={log.id} className="mb-2">
                  <CardBody>
                    <div className="d-flex align-items-center">
                      <div className="me-2">
                        {log.type === 'NEW_COMPLAINT' ? (
                          <FontAwesomeIcon icon="file-alt" className="text-primary" />
                        ) : log.type === 'STATUS_UPDATE' ? (
                          <FontAwesomeIcon icon="sync-alt" className="text-success" />
                        ) : log.type === 'ASSIGNMENT' ? (
                          <FontAwesomeIcon icon="user-check" className="text-info" />
                        ) : (
                          <FontAwesomeIcon icon="bell" className="text-secondary" />
                        )}
                      </div>
                      <div>
                        <div className="fw-bold">{log.message}</div>
                        <small className="text-muted">{dayjs(log.createdDate).format('DD/MM/YYYY HH:mm')}</small>
                      </div>
                    </div>
                  </CardBody>
                </Card>
              ))}
            </div>
          ) : (
            <div className="text-center p-4">
              <p>Complaint logs could not be loaded. Please try again.</p>
              <Button color="primary" onClick={toggleLogs}>
                <FontAwesomeIcon icon="sync" className="me-2" />
                Reload Logs
              </Button>
            </div>
          )}
        </CardBody>
      </Card>
    </div>
  );
};

export default ComplaintDetail;
