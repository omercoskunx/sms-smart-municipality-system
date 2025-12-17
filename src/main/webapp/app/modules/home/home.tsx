import './home.scss';

import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Translate } from 'react-jhipster';
import {
  Row,
  Col,
  Button,
  Card,
  CardBody,
  CardHeader,
  Carousel,
  CarouselItem,
  CarouselControl,
  CarouselIndicators,
  Container,
  Modal,
  ModalHeader,
  ModalBody,
  ListGroup,
  ListGroupItem,
  Spinner,
  Badge,
} from 'reactstrap';

import { useAppSelector, useAppDispatch } from 'app/config/store';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { AUTHORITIES } from 'app/config/constants';
import { getMyEntities as getNotifications, updateEntity as updateNotification } from 'app/entities/notification/notification.reducer';
import { getEntities as getComplaints } from 'app/entities/complaint/complaint.reducer';
import dayjs from 'dayjs';
import relativeTime from 'dayjs/plugin/relativeTime';
dayjs.extend(relativeTime);

// Slider visuals for the landing page
const items = [
  {
    src: 'content/images/sms-hero-a.svg',
    altText: 'Smart city skyline',
    caption: 'Data Driven Decisions',
    description: 'Monitor service quality and citizen feedback in real time across the entire city.',
    key: '1',
  },
  {
    src: 'content/images/sms-hero-b.svg',
    altText: 'Digital operations center',
    caption: 'Unified Service Desk',
    description: 'All municipal services converge under a single smart management experience.',
    key: '2',
  },
  {
    src: 'content/images/sms-hero-c.svg',
    altText: 'Green smart district',
    caption: 'Citizen Focused Innovation',
    description: 'Empower residents with transparent processes and fast resolutions.',
    key: '3',
  },
];

export const Home = () => {
  const account = useAppSelector(state => state.authentication.account);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.ADMIN]));
  const isEmployee = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.EMPLOYEE]));
  const [isVisible, setIsVisible] = useState(false);
  const dispatch = useAppDispatch();
  const notifications = useAppSelector(state => state.notification.entities);
  const notificationsLoading = useAppSelector(state => state.notification.loading);
  const [notificationsModalOpen, setNotificationsModalOpen] = useState(false);
  const complaints = useAppSelector(state => state.complaint.entities);
  const complaintsLoading = useAppSelector(state => state.complaint.loading);

  // Carousel durumu
  const [activeIndex, setActiveIndex] = useState(0);
  const [animating, setAnimating] = useState(false);

  useEffect(() => {
    setIsVisible(true);

    // Automatically rotate hero slider
    const interval = setInterval(() => {
      next();
    }, 5000);

    return () => clearInterval(interval);
  }, []);

  // Redirect admins to the admin console
  useEffect(() => {
    if (account?.login) {
      dispatch(getComplaints({}));
    }
  }, [account, dispatch]);

  const next = () => {
    if (animating) return;
    const nextIndex = activeIndex === items.length - 1 ? 0 : activeIndex + 1;
    setActiveIndex(nextIndex);
  };

  const previous = () => {
    if (animating) return;
    const nextIndex = activeIndex === 0 ? items.length - 1 : activeIndex - 1;
    setActiveIndex(nextIndex);
  };

  const goToIndex = newIndex => {
    if (animating) return;
    setActiveIndex(newIndex);
  };

  const slides = items.map(item => {
    return (
      <CarouselItem onExiting={() => setAnimating(true)} onExited={() => setAnimating(false)} key={item.key}>
        <div className="carousel-image-container">
          <div className="carousel-overlay"></div>
          <img src={item.src} alt={item.altText} className="carousel-image" />
          <div className="carousel-content">
            <h2 className="carousel-title">{item.caption}</h2>
            <p className="carousel-description">{item.description}</p>
          </div>
        </div>
      </CarouselItem>
    );
  });

  // Toggle notification modal
  const toggleNotificationsModal = () => setNotificationsModalOpen(!notificationsModalOpen);

  // Filter unread notifications
  const unreadNotifications = notifications.filter(n => !n.isRead);

  // Mark notifications as read
  const markNotificationAsRead = notification => {
    const updatedNotification = { ...notification, isRead: true };
    dispatch(updateNotification(updatedNotification));
  };
  const markAllNotificationsAsRead = () => {
    unreadNotifications.forEach(notification => {
      const updatedNotification = { ...notification, isRead: true };
      dispatch(updateNotification(updatedNotification));
    });
  };

  useEffect(() => {
    if (account?.login && !isAdmin && !isEmployee) {
      dispatch(getNotifications());
    }
  }, [account, isAdmin, isEmployee, dispatch]);

  const todayComplaints = complaints.filter(c => (c.createdDate ? dayjs(c.createdDate).isSame(dayjs(), 'day') : false)).length;
  const highPriorityComplaints = complaints.filter(c => c.priority === 'HIGH' && c.status !== 'COMPLETED').length;
  const hotspotCount = new Set(complaints.filter(c => c.priority === 'HIGH' && c.neighborhood).map(c => c.neighborhood)).size;
  const openComplaints = complaints.filter(c => c.status !== 'COMPLETED').length;
  const assignedEmployees = new Set(complaints.filter(c => c.assignedEmployee).map(c => c.assignedEmployee?.id)).size;

  const navigationCards = [
    {
      title: 'Complaints',
      icon: 'clipboard-list',
      metric: complaintsLoading ? 'Loading...' : `${openComplaints} open`,
      description: 'Central work queue for every report',
      to: '/complaint',
    },
    {
      title: 'Complaint Map',
      icon: 'map-marked-alt',
      metric: complaintsLoading ? 'Loading...' : `${hotspotCount} hotspots`,
      description: 'Spatial density and field planning',
      to: '/map',
    },
    {
      title: 'Employees',
      icon: 'users',
      metric: complaintsLoading ? 'Loading...' : `${assignedEmployees} active`,
      description: 'Assignments and performance',
      to: '/employee',
    },
    {
      title: 'Settings',
      icon: 'cogs',
      metric: 'System stable',
      description: 'Platform configuration & access',
      to: '/admin/user-management',
    },
  ];

  const quickActions = [
    {
      label: 'Review urgent complaints',
      icon: 'exclamation-triangle',
      to: '/complaint?priority=HIGH',
    },
    {
      label: 'View hotspot map',
      icon: 'map',
      to: '/map?layer=hotspots',
    },
    {
      label: 'Check SMS alerts',
      icon: 'robot',
      to: '/dashboard#ai-analysis',
    },
  ];

  const isCitizen = !!account?.login && !isAdmin && !isEmployee;

  const myComplaints = complaints.filter(complaint => {
    if (!account?.id) return false;
    return complaint.user && String(complaint.user.id) === String(account.id);
  });

  const myOpenComplaints = myComplaints.filter(c => c.status !== 'COMPLETED').length;
  const myResolvedComplaints = myComplaints.filter(c => c.status === 'COMPLETED').length;
  const myHighPriority = myComplaints.filter(c => c.priority === 'HIGH' && c.status !== 'COMPLETED').length;
  const myLatestComplaints = [...myComplaints].sort((a, b) => dayjs(b.createdDate).valueOf() - dayjs(a.createdDate).valueOf()).slice(0, 3);

  const averageResolutionHours = (() => {
    const resolved = myComplaints.filter(c => c.status === 'COMPLETED' && c.createdDate && c.lastModifiedDate);
    if (!resolved.length) {
      return null;
    }
    const totalHours = resolved.reduce((acc, complaint) => {
      return acc + dayjs(complaint.lastModifiedDate).diff(dayjs(complaint.createdDate), 'hour');
    }, 0);
    return Math.round(totalHours / resolved.length);
  })();

  const citizenActions = [
    {
      label: 'Create complaint',
      icon: 'plus-circle',
      to: '/complaint/new',
      variant: 'primary',
    },
    {
      label: 'Track my submissions',
      icon: 'list',
      to: '/complaint',
      variant: 'outline',
    },
    {
      label: 'Ask SMS for help',
      icon: 'robot',
      to: '/chatbot',
      variant: 'ghost',
    },
  ];

  const citizenSupportLinks = [
    { label: 'Help center', icon: 'question-circle', to: '/support' },
    { label: 'Contact hotline 153', icon: 'phone', to: '/contact' },
    { label: 'Update profile', icon: 'user-cog', to: '/account/settings' },
  ];

  const renderOverviewHub = () => (
    <div className="overview-hub">
      <div className="summary-bar card-panel">
        <div className="summary-item">
          <p>Today</p>
          <h3>{complaintsLoading ? '-' : todayComplaints}</h3>
          <span>New complaints</span>
        </div>
        <div className="summary-item">
          <p>High Priority</p>
          <h3>{complaintsLoading ? '-' : highPriorityComplaints}</h3>
          <span>Awaiting action</span>
        </div>
        <div className="summary-item">
          <p>Hotspots</p>
          <h3>{complaintsLoading ? '-' : hotspotCount}</h3>
          <span>Active zones</span>
        </div>
      </div>

      <Row className="g-4 mb-4">
        {navigationCards.map(card => (
          <Col xl={3} md={6} key={card.title}>
            <Link to={card.to} className="hub-card text-decoration-none">
              <div className="hub-card-icon">
                <FontAwesomeIcon icon={card.icon as any} />
              </div>
              <div className="hub-card-metric">{card.metric}</div>
              <h3>{card.title}</h3>
              <p>{card.description}</p>
            </Link>
          </Col>
        ))}
      </Row>

      <div className="quick-actions card-panel mb-5">
        {quickActions.map(action => (
          <Link key={action.label} to={action.to} className="quick-action-btn">
            <FontAwesomeIcon icon={action.icon as any} className="me-2" />
            {action.label}
          </Link>
        ))}
      </div>
    </div>
  );

  const renderCitizenHub = () => (
    <div className="citizen-hub">
      <div className="citizen-hero card-panel">
        <div>
          <p className="citizen-eyebrow">Resident workspace</p>
          <h1>
            Welcome back, {account?.firstName} {account?.lastName}
          </h1>
          <p className="citizen-subtitle">Submit, track, and follow up on every request in a single personalized hub.</p>
          <div className="citizen-tags">
            <span className="citizen-tag">
              <FontAwesomeIcon icon="user" className="me-2" />
              {account?.login}
            </span>
            <span className="citizen-tag">
              <FontAwesomeIcon icon="folder-open" className="me-2" />
              {myComplaints.length} submissions
            </span>
          </div>
        </div>
        <div className="citizen-action-buttons">
          {citizenActions.map(action => (
            <Link key={action.label} to={action.to} className={`citizen-action-btn ${action.variant}`}>
              <FontAwesomeIcon icon={action.icon as any} className="me-2" />
              {action.label}
            </Link>
          ))}
        </div>
      </div>

      <div className="citizen-summary card-panel">
        <div className="summary-item">
          <p>Open requests</p>
          <h3>{myOpenComplaints}</h3>
          <span>Awaiting municipal action</span>
        </div>
        <div className="summary-item">
          <p>Resolved</p>
          <h3>{myResolvedComplaints}</h3>
          <span>Closed by teams</span>
        </div>
        <div className="summary-item">
          <p>High priority</p>
          <h3>{myHighPriority}</h3>
          <span>Flagged cases</span>
        </div>
        <div className="summary-item">
          <p>Avg resolution</p>
          <h3>{averageResolutionHours !== null ? `${averageResolutionHours}h` : '--'}</h3>
          <span>From report to closure</span>
        </div>
      </div>

      <div className="citizen-grid">
        <div className="citizen-panel">
          <div className="panel-heading">
            <div>
              <p>My timeline</p>
              <h3>Latest updates</h3>
            </div>
            <Link to="/complaint" className="panel-link">
              View all
            </Link>
          </div>
          <div className="citizen-timeline">
            {myLatestComplaints.length === 0 && <p className="text-muted mb-0">No submissions yet.</p>}
            {myLatestComplaints.map(complaint => (
              <div key={complaint.id} className="timeline-row">
                <div className="timeline-icon">
                  <FontAwesomeIcon icon="clipboard-list" />
                </div>
                <div>
                  <p className="timeline-title">{complaint.title}</p>
                  <span className={`timeline-chip status-${(complaint.status || '').toLowerCase()}`}>{complaint.status}</span>
                  <small className="d-block text-muted">
                    {complaint.createdDate ? dayjs(complaint.createdDate).format('DD MMM YYYY HH:mm') : 'No date'}
                  </small>
                </div>
                <Link to={`/complaint/${complaint.id}`} className="timeline-link">
                  Manage
                </Link>
              </div>
            ))}
          </div>
        </div>

        <div className="citizen-panel">
          <div className="panel-heading">
            <div>
              <p>Quick help</p>
              <h3>Need assistance?</h3>
            </div>
          </div>
          <ul className="support-links">
            {citizenSupportLinks.map(link => (
              <li key={link.label}>
                <Link to={link.to}>
                  <FontAwesomeIcon icon={link.icon as any} className="me-2" />
                  {link.label}
                </Link>
              </li>
            ))}
          </ul>
          <div className="citizen-support-card">
            <h4>Track a specific case</h4>
            <p>Use your complaint ID to check progress or provide additional information.</p>
            <Link to="/complaint" className="btn btn-light btn-sm">
              Track my complaints
            </Link>
          </div>
        </div>
      </div>

      <div className="citizen-panel notifications-panel card-panel">
        <div className="panel-heading">
          <div>
            <p>Notifications</p>
            <h3>Latest messages</h3>
          </div>
          <div>
            <Button color="info" size="sm" className="me-2" onClick={() => dispatch(getNotifications())}>
              <FontAwesomeIcon icon="sync" className="me-1" /> Refresh
            </Button>
            <Button color="primary" size="sm" onClick={markAllNotificationsAsRead} disabled={unreadNotifications.length === 0}>
              <FontAwesomeIcon icon="check-double" className="me-1" /> Mark all as read
            </Button>
          </div>
        </div>
        <div className="citizen-notifications">
          {notificationsLoading && (
            <div className="text-center py-4">
              <Spinner color="primary" />
              <p className="mt-2 mb-0">Loading notifications...</p>
            </div>
          )}
          {!notificationsLoading && notifications.length === 0 && <p className="text-muted mb-0">No notifications yet.</p>}
          {!notificationsLoading &&
            notifications.length > 0 &&
            notifications.slice(0, 5).map(notification => (
              <div key={notification.id} className={`notification-row ${notification.isRead ? '' : 'unread'}`}>
                <div>
                  <p className="mb-1">{notification.message}</p>
                  <small className="text-muted">{dayjs(notification.createdDate).fromNow()}</small>
                </div>
                {!notification.isRead && (
                  <Button color="light" size="sm" onClick={() => markNotificationAsRead(notification)}>
                    <FontAwesomeIcon icon="check" />
                  </Button>
                )}
              </div>
            ))}
        </div>
      </div>
    </div>
  );

  if (account?.login) {
    if (isCitizen) {
      return renderCitizenHub();
    }
    return renderOverviewHub();
  }

  return (
    <>
      {/* Bildirim Butonu */}
      {account?.login && !isAdmin && !isEmployee && (
        <div style={{ position: 'fixed', top: 24, right: 24, zIndex: 1050 }}>
          <Button color="primary" onClick={toggleNotificationsModal}>
            <FontAwesomeIcon icon="bell" />
            {unreadNotifications.length > 0 && (
              <Badge color="danger" className="ms-1">
                {unreadNotifications.length}
              </Badge>
            )}
          </Button>
        </div>
      )}
      {/* Notifications modal */}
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
          ) : notifications && notifications.length > 0 ? (
            <>
              <div className="d-flex justify-content-between mb-3">
                <Button color="info" size="sm" onClick={() => dispatch(getNotifications())}>
                  <FontAwesomeIcon icon="sync" className="me-1" /> Refresh
                </Button>
                <Button color="primary" size="sm" onClick={markAllNotificationsAsRead}>
                  <FontAwesomeIcon icon="check-double" className="me-1" /> Mark All As Read
                </Button>
              </div>
              <ListGroup>
                {notifications.map(notification => (
                  <ListGroupItem
                    key={notification.id}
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
                    <Button color="light" size="sm" onClick={() => markNotificationAsRead(notification)} disabled={notification.isRead}>
                      <FontAwesomeIcon icon="check" />
                    </Button>
                  </ListGroupItem>
                ))}
              </ListGroup>
            </>
          ) : (
            <div className="text-center py-4">You have no notifications.</div>
          )}
        </ModalBody>
      </Modal>
      {/* Hero carousel */}
      <div className="hero-carousel-section">
        <Carousel activeIndex={activeIndex} next={next} previous={previous} className="hero-carousel">
          <CarouselIndicators items={items} activeIndex={activeIndex} onClickHandler={goToIndex} />
          {slides}
          <CarouselControl direction="prev" directionText="Previous" onClickHandler={previous} />
          <CarouselControl direction="next" directionText="Next" onClickHandler={next} />
        </Carousel>

        <div className="hero-content-overlay">
          <Container>
            <div className={`hero-card ${isVisible ? 'fade-in-up' : ''}`}>
              <div className="hero-card-body">
                <h1 className="hero-title">Smart Municipality System</h1>
                <p className="hero-description">
                  Report issues, monitor progress, and collaborate with municipal teams through a single intelligent experience.
                </p>

                <div className="hero-buttons">
                  {!account?.login ? (
                    <>
                      <Link to="/login" className="btn btn-gradient-primary btn-lg me-3">
                        <FontAwesomeIcon icon="sign-in-alt" className="me-2" /> Sign In
                      </Link>
                      <Link to="/account/register" className="btn btn-light btn-lg">
                        <FontAwesomeIcon icon="user-plus" className="me-2" /> Create Account
                      </Link>
                    </>
                  ) : (
                    <>
                      {!isEmployee && !isAdmin && (
                        <Link to="/complaint/new" className="btn btn-gradient-primary btn-lg me-3">
                          <FontAwesomeIcon icon="plus-circle" className="me-2" /> Create Complaint
                        </Link>
                      )}
                      <Link to="/complaint" className="btn btn-light btn-lg">
                        <FontAwesomeIcon icon="list" className="me-2" /> View My Complaints
                      </Link>
                    </>
                  )}
                </div>
              </div>
              <div className="hero-card-image">
                <div className="hero-logo-placeholder">
                  <FontAwesomeIcon icon="city" size="3x" />
                  <p className="mt-2 mb-0 text-uppercase small text-muted">Smart City</p>
                </div>
              </div>
            </div>
          </Container>
        </div>
      </div>

      <Container>
        {/* How it works */}
        <div className="section-title-container">
          <h2 className="section-title">How Does the Complaint Workflow Operate?</h2>
          <p className="section-subtitle">Submit and follow up on any request in just a few guided steps.</p>
          <div className="section-divider"></div>
        </div>

        <Row className="features-section mb-5">
          <Col lg="3" md="6" className="mb-4">
            <div className="feature-card">
              <div className="feature-icon bg-gradient-primary">
                <div className="step-number">1</div>
                <FontAwesomeIcon icon="user-plus" />
              </div>
              <h4 className="feature-title">Create an Account</h4>
              <p className="feature-text">Register quickly to unlock every digital municipal service.</p>
            </div>
          </Col>
          <Col lg="3" md="6" className="mb-4">
            <div className="feature-card">
              <div className="feature-icon bg-gradient-info">
                <div className="step-number">2</div>
                <FontAwesomeIcon icon="edit" />
              </div>
              <h4 className="feature-title">Describe the Issue</h4>
              <p className="feature-text">Provide details, attach media, and choose a relevant service category.</p>
            </div>
          </Col>
          <Col lg="3" md="6" className="mb-4">
            <div className="feature-card">
              <div className="feature-icon bg-gradient-warning">
                <div className="step-number">3</div>
                <FontAwesomeIcon icon="tasks" />
              </div>
              <h4 className="feature-title">Track Progress</h4>
              <p className="feature-text">Monitor assignments and live updates through dashboards and alerts.</p>
            </div>
          </Col>
          <Col lg="3" md="6" className="mb-4">
            <div className="feature-card">
              <div className="feature-icon bg-gradient-success">
                <div className="step-number">4</div>
                <FontAwesomeIcon icon="check-circle" />
              </div>
              <h4 className="feature-title">Confirm Resolution</h4>
              <p className="feature-text">Receive completion notifications and rate the outcome for continuous improvement.</p>
            </div>
          </Col>
        </Row>

        {/* Promo section */}
        <div className="section-title-container">
          <h2 className="section-title">Future-Ready Neighborhoods</h2>
          <p className="section-subtitle">Explore how smarter infrastructure elevates every corner of the city.</p>
          <div className="section-divider"></div>
        </div>

        <Row className="promo-section mb-5">
          <Col lg="6" className="mb-4">
            <div className="promo-card">
              <div className="promo-card-image">
                <img src="content/images/sms-hero-b.svg" alt="Connected district" />
                <div className="image-overlay"></div>
              </div>
              <div className="promo-card-content">
                <h3>Connected Public Services</h3>
                <p>IoT sensors, crowdsourced complaints, and proactive inspections keep every district responsive.</p>
                <Link to="/map" className="btn btn-light btn-sm">
                  <FontAwesomeIcon icon="info-circle" className="me-1" /> Explore Live Map
                </Link>
              </div>
            </div>
          </Col>
          <Col lg="6" className="mb-4">
            <div className="promo-card">
              <div className="promo-card-image">
                <img src="content/images/sms-hero-c.svg" alt="Operations center" />
                <div className="image-overlay"></div>
              </div>
              <div className="promo-card-content">
                <h3>Operations Excellence</h3>
                <p>Command centers give every team—from field crews to call agents—a shared, real-time workspace.</p>
                <Link to="/dashboard" className="btn btn-light btn-sm">
                  <FontAwesomeIcon icon="chart-line" className="me-1" /> View Dashboard
                </Link>
              </div>
            </div>
          </Col>
        </Row>

        {/* About the platform */}
        <Row className="municipality-section mb-5 align-items-center">
          <Col lg="5" className="mb-4 mb-lg-0">
            <div className="municipality-image-wrapper">
              <img src="content/images/sms-logo.svg" alt="Smart Municipality System Logo" className="municipality-logo" />
            </div>
          </Col>
          <Col lg="7">
            <div className="municipality-content">
              <h2>Smart Municipality System</h2>
              <p className="lead mb-4">
                A modern, modular platform that powers proactive maintenance, transparent governance, and meaningful citizen engagement.
              </p>
              <p>
                Residents can report any issue in seconds, managers can prioritize work through SMS-powered recommendations, and field teams
                receive live assignments on every device. Every interaction feeds into analytics that help the city continuously improve.
              </p>
              <div className="municipality-links">
                <a
                  href="https://smart-municipality.example.com"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-gradient-primary me-3"
                >
                  <FontAwesomeIcon icon="external-link-alt" className="me-2" /> Visit Platform Site
                </a>
                <Link to="/complaint/new" className="btn btn-outline-primary">
                  <FontAwesomeIcon icon="phone" className="me-2" /> Submit a Request
                </Link>
              </div>
            </div>
          </Col>
        </Row>

        {/* Contact card */}
        <Row className="mb-5">
          <Col md="12">
            <Card className="contact-card">
              <CardHeader className="contact-card-header">
                <h3 className="mb-0">
                  <FontAwesomeIcon icon="headset" className="me-2" /> Contact Support
                </h3>
              </CardHeader>
              <CardBody className="contact-card-body">
                <Row>
                  <Col md="4" className="contact-info">
                    <div className="contact-icon">
                      <FontAwesomeIcon icon="map-marker-alt" />
                    </div>
                    <h4>Address</h4>
                    <p>
                      Smart Municipality System HQ
                      <br />
                      Innovation Avenue 42
                      <br />
                      Technology District
                      <br />
                      10000 Metro City
                    </p>
                  </Col>
                  <Col md="4" className="contact-info">
                    <div className="contact-icon">
                      <FontAwesomeIcon icon="phone-alt" />
                    </div>
                    <h4>Phone & E-mail</h4>
                    <p>
                      <strong>Phone:</strong> <a href="tel:+1234567890">+1 (234) 567-890</a>
                      <br />
                      <strong>Email:</strong> <a href="mailto:support@smartmunicipality.example">support@smartmunicipality.example</a>
                      <br />
                      <strong>Hotline:</strong> +1 (234) 000-2470
                    </p>
                  </Col>
                  <Col md="4" className="contact-info">
                    <div className="contact-icon">
                      <FontAwesomeIcon icon="clock" />
                    </div>
                    <h4>Hours</h4>
                    <p>
                      <strong>Monday - Friday:</strong> 08:30 - 17:30
                      <br />
                      <strong>Weekends & Holidays:</strong> Closed
                      <br />
                      <strong>Online Portal:</strong> Available 24/7
                    </p>
                  </Col>
                </Row>
              </CardBody>
            </Card>
          </Col>
        </Row>
      </Container>
    </>
  );
};

export default Home;
