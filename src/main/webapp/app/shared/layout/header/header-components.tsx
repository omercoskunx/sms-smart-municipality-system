import React from 'react';
import { Translate } from 'react-jhipster';

import { NavItem, NavLink, NavbarBrand } from 'reactstrap';
import { NavLink as Link } from 'react-router-dom';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

export const BrandIcon = props => (
  <div {...props} className="brand-icon d-flex align-items-center justify-content-center">
    <img src="content/images/sms-logo.svg" alt="Smart Municipality System Logo" style={{ height: '32px', width: 'auto' }} />
  </div>
);

export const Brand = () => (
  <NavbarBrand tag={Link} to="/" className="brand-logo d-flex align-items-center">
    <BrandIcon />
    <div className="ms-1">
      <span className="brand-title" style={{ color: '#fff', lineHeight: '1' }}>
        SMS
      </span>
      <span className="d-block" style={{ fontSize: '0.65rem', color: '#fff', lineHeight: '1' }}>
        Smart Municipality System
      </span>
    </div>
  </NavbarBrand>
);

export const Home = () => (
  <NavItem>
    <NavLink tag={Link} to="/" className="d-flex align-items-center">
      <FontAwesomeIcon icon="home" />
      <span className="ms-1 d-none d-lg-inline">Home</span>
    </NavLink>
  </NavItem>
);
