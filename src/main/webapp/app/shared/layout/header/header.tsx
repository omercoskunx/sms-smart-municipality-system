import './header.scss';

import React, { useState } from 'react';
import { Storage, Translate } from 'react-jhipster';
import { Collapse, Nav, Navbar, NavbarToggler, NavItem, NavLink } from 'reactstrap';
import LoadingBar from 'react-redux-loading-bar';
import { NavLink as Link } from 'react-router-dom';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch } from 'app/config/store';
import { setLocale } from 'app/shared/reducers/locale';
import { AccountMenu, LocaleMenu } from '../menus';
import { Brand, Home } from './header-components';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { AUTHORITIES } from 'app/config/constants';

export interface IHeaderProps {
  isAuthenticated: boolean;
  isAdmin: boolean;
  ribbonEnv: string;
  isInProduction: boolean;
  isOpenAPIEnabled: boolean;
  currentLocale: string;
  account: any;
}

const Header = (props: IHeaderProps) => {
  const [menuOpen, setMenuOpen] = useState(false);

  const dispatch = useAppDispatch();

  const handleLocaleChange = event => {
    const langKey = event.target.value;
    Storage.session.set('locale', langKey);
    dispatch(setLocale(langKey));
  };

  const renderDevRibbon = () =>
    props.isInProduction === false ? (
      <div className="ribbon dev">
        <a href="">
          <Translate contentKey={`global.ribbon.${props.ribbonEnv}`} />
        </a>
      </div>
    ) : null;

  const toggleMenu = () => setMenuOpen(!menuOpen);

  const hasEmployeeRole = props.account && props.account.authorities && props.account.authorities.includes('ROLE_EMPLOYEE');

  /* jhipster-needle-add-element-to-menu - JHipster will add new menu items here */

  return (
    <div id="app-header">
      {renderDevRibbon()}
      <LoadingBar className="loading-bar" />
      <Navbar data-cy="navbar" dark expand="md" fixed="top" className="bg-primary">
        <NavbarToggler aria-label="Menu" onClick={toggleMenu} />
        <Brand />
        <Collapse isOpen={menuOpen} navbar>
          <Nav id="header-tabs" className="ms-auto" navbar>
            <Home />
            <NavItem>
              <NavLink tag={Link} to={hasEmployeeRole ? '/complaint/assigned' : '/complaint'} className="d-flex align-items-center">
                <FontAwesomeIcon icon="exclamation-circle" />
                <span className="ms-1 d-none d-lg-inline">Complaints</span>
              </NavLink>
            </NavItem>
            {props.isAdmin && (
              <NavItem>
                <NavLink tag={Link} to="/dashboard" className="d-flex align-items-center">
                  <FontAwesomeIcon icon="chart-line" />
                  <span className="ms-1 d-none d-lg-inline">Dashboard</span>
                </NavLink>
              </NavItem>
            )}
            {props.isAdmin && (
              <NavItem>
                <NavLink tag={Link} to="/map" className="d-flex align-items-center">
                  <FontAwesomeIcon icon="map-marked-alt" />
                  <span className="ms-1 d-none d-lg-inline">Complaint Map</span>
                </NavLink>
              </NavItem>
            )}
            {props.isAuthenticated && !hasEmployeeRole && !props.isAdmin && (
              <NavItem>
                <NavLink tag={Link} to="/complaint/new" className="d-flex align-items-center">
                  <FontAwesomeIcon icon="plus-circle" />
                  <span className="ms-1 d-none d-lg-inline">New Complaint</span>
                </NavLink>
              </NavItem>
            )}
            {props.isAuthenticated && hasEmployeeRole && (
              <NavItem>
                <NavLink tag={Link} to="/complaint/active-tasks" className="d-flex align-items-center">
                  <FontAwesomeIcon icon="tasks" />
                  <span className="ms-1 d-none d-lg-inline">My Active Tasks</span>
                </NavLink>
              </NavItem>
            )}
            {props.isAuthenticated && hasEmployeeRole && (
              <NavItem>
                <NavLink tag={Link} to="/complaint/performance" className="d-flex align-items-center">
                  <FontAwesomeIcon icon="chart-line" />
                  <span className="ms-1 d-none d-lg-inline">Performance Overview</span>
                </NavLink>
              </NavItem>
            )}
            <LocaleMenu currentLocale={props.currentLocale} onClick={handleLocaleChange} />
            <AccountMenu isAuthenticated={props.isAuthenticated} isAdmin={props.isAdmin} showOpenAPI={props.isOpenAPIEnabled} />
          </Nav>
        </Collapse>
      </Navbar>
    </div>
  );
};

export default Header;
