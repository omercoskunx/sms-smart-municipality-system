import React from 'react';
import { translate } from 'react-jhipster';
import { NavDropdown } from './menu-components';
import { DropdownItem } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { NavLink as Link } from 'react-router-dom';
import { useAppSelector } from 'app/config/store';
import { AUTHORITIES } from 'app/config/constants';
import EntitiesMenuItems from 'app/entities/menu';

// Menu items for entities
export const EntitiesMenu = () => {
  const isAdmin = useAppSelector(state => state.authentication.account?.authorities?.includes(AUTHORITIES.ADMIN));

  return (
    <NavDropdown icon="th-list" name="Modules" id="entity-menu" data-cy="entity" style={{ maxHeight: '80vh', overflow: 'auto' }}>
      <DropdownItem tag={Link} to="/dashboard" data-cy="dashboard">
        <FontAwesomeIcon icon="tachometer-alt" fixedWidth /> Dashboard
      </DropdownItem>
      <DropdownItem tag={Link} to="/map" data-cy="map">
        <FontAwesomeIcon icon="map-marker-alt" fixedWidth /> Complaint Map
      </DropdownItem>
      <DropdownItem tag={Link} to="/complaint" data-cy="entityComplaint">
        <FontAwesomeIcon icon="clipboard-list" fixedWidth /> Complaints
      </DropdownItem>
      {isAdmin && (
        <>
          <DropdownItem tag={Link} to="/category" data-cy="entityCategory">
            <FontAwesomeIcon icon="list" fixedWidth /> Categories
          </DropdownItem>
          <DropdownItem tag={Link} to="/region" data-cy="entityRegion">
            <FontAwesomeIcon icon="map-marker-alt" fixedWidth /> Regions
          </DropdownItem>
          <DropdownItem tag={Link} to="/employee" data-cy="entityEmployee">
            <FontAwesomeIcon icon="users" fixedWidth /> Employees
          </DropdownItem>
          <DropdownItem tag={Link} to="/notification" data-cy="entityNotification">
            <FontAwesomeIcon icon="bell" fixedWidth /> Notifications
          </DropdownItem>
          <DropdownItem tag={Link} to="/complaint-log" data-cy="entityComplaintLog">
            <FontAwesomeIcon icon="history" fixedWidth /> Complaint Logs
          </DropdownItem>
        </>
      )}
      <EntitiesMenuItems />
    </NavDropdown>
  );
};
