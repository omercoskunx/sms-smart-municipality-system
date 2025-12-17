import './footer.scss';

import React from 'react';
import { Col, Row, Container } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

const Footer = () => (
  <div className="footer">
    <Container fluid>
      <div className="footer-content">
        <Row>
          <Col lg="4" md="6" className="footer-section mb-4 mb-lg-0">
            <h5 className="footer-heading">Smart Municipality System</h5>
            <p className="footer-text">
              A modern complaint and service management platform that keeps every interaction transparent, measurable, and citizen-focused.
            </p>
            <div className="footer-social">
              <a href="#" className="social-icon">
                <FontAwesomeIcon icon={['fab', 'facebook']} />
              </a>
              <a href="#" className="social-icon">
                <FontAwesomeIcon icon={['fab', 'twitter']} />
              </a>
              <a href="#" className="social-icon">
                <FontAwesomeIcon icon={['fab', 'instagram']} />
              </a>
              <a href="#" className="social-icon">
                <FontAwesomeIcon icon={['fab', 'youtube']} />
              </a>
            </div>
          </Col>

          <Col lg="4" md="6" className="footer-section mb-4 mb-lg-0">
            <h5 className="footer-heading">Quick Links</h5>
            <ul className="footer-links">
              <li>
                <FontAwesomeIcon icon="angle-right" className="me-2" />
                <a href="#">Home</a>
              </li>
              <li>
                <FontAwesomeIcon icon="angle-right" className="me-2" />
                <a href="#">Complaints</a>
              </li>
              <li>
                <FontAwesomeIcon icon="angle-right" className="me-2" />
                <a href="#">Create Complaint</a>
              </li>
              <li>
                <FontAwesomeIcon icon="angle-right" className="me-2" />
                <a href="#">About</a>
              </li>
              <li>
                <FontAwesomeIcon icon="angle-right" className="me-2" />
                <a href="#">Contact</a>
              </li>
            </ul>
          </Col>

          <Col lg="4" md="12" className="footer-section">
            <h5 className="footer-heading">Contact</h5>
            <ul className="footer-contact">
              <li>
                <FontAwesomeIcon icon="map-marker-alt" className="me-2" />
                <span>Innovation Avenue 42, Metro City 10000</span>
              </li>
              <li>
                <FontAwesomeIcon icon="phone-alt" className="me-2" />
                <span>+1 (234) 567-890</span>
              </li>
              <li>
                <FontAwesomeIcon icon="envelope" className="me-2" />
                <span>support@smartmunicipality.example</span>
              </li>
              <li>
                <FontAwesomeIcon icon="clock" className="me-2" />
                <span>Mon - Fri: 08:30 - 17:30</span>
              </li>
            </ul>
          </Col>
        </Row>
      </div>

      <div className="footer-bottom">
        <Row>
          <Col md="6">
            <p className="copyright">© {new Date().getFullYear()} Smart Municipality System. All rights reserved.</p>
          </Col>
          <Col md="6" className="text-md-end">
            <p className="powered-by">
              <FontAwesomeIcon icon="code" className="me-1" /> Built with{' '}
              <span className="heart-icon">
                <FontAwesomeIcon icon="heart" />
              </span>{' '}
              for connected cities
            </p>
          </Col>
        </Row>
      </div>
    </Container>
  </div>
);

export default Footer;
