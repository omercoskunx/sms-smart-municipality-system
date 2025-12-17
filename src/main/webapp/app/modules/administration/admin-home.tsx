import './admin-home.scss';

import React from 'react';
import { Link } from 'react-router-dom';
import { Container, Row, Col } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

const ADMIN_CARDS = [
  {
    icon: 'clipboard-list',
    title: 'Complaints Console',
    description: 'Review, prioritize, and resolve every request.',
    to: '/complaint',
  },
  {
    icon: 'chart-line',
    title: 'Executive Dashboard',
    description: 'Track KPIs, SMS analysis, and trend alerts.',
    to: '/dashboard',
  },
  {
    icon: 'map-marked-alt',
    title: 'Complaint Map',
    description: 'Explore hotspots and neighborhood density.',
    to: '/map',
  },
  {
    icon: 'map-marker-alt',
    title: 'Regions',
    description: 'Adjust neighborhoods and service coverage.',
    to: '/region',
  },
  {
    icon: 'list',
    title: 'Categories',
    description: 'Maintain service categories and SLAs.',
    to: '/category',
  },
  {
    icon: 'users',
    title: 'Employees',
    description: 'Manage field teams and assignments.',
    to: '/employee',
  },
  {
    icon: 'user-cog',
    title: 'User Management',
    description: 'Control admin access and roles.',
    to: '/admin/user-management',
  },
  {
    icon: 'tachometer-alt',
    title: 'Metrics',
    description: 'Audit platform performance and APIs.',
    to: '/admin/metrics',
  },
  {
    icon: 'heart',
    title: 'Health',
    description: 'Monitor runtime services and alerts.',
    to: '/admin/health',
  },
  {
    icon: 'cogs',
    title: 'Configuration',
    description: 'Tune platform settings and integrations.',
    to: '/admin/configuration',
  },
  {
    icon: 'tasks',
    title: 'Logs',
    description: 'Inspect system events and audit trails.',
    to: '/admin/logs',
  },
];

const AdminHome: React.FC = () => {
  return (
    <div className="admin-grid">
      <Container fluid>
        <Row className="g-4">
          {ADMIN_CARDS.map(card => (
            <Col key={card.title} xl={3} lg={4} md={6} className="d-flex">
              <Link to={card.to} className="admin-grid-card flex-fill text-decoration-none">
                <div className="admin-grid-icon">
                  <FontAwesomeIcon icon={card.icon as any} />
                </div>
                <h3>{card.title}</h3>
                <p>{card.description}</p>
              </Link>
            </Col>
          ))}
        </Row>
      </Container>
    </div>
  );
};

export default AdminHome;
