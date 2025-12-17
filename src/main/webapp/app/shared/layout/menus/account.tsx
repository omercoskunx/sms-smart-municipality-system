import React from 'react';
import MenuItem from 'app/shared/layout/menus/menu-item';
import { Translate, translate } from 'react-jhipster';
import { DropdownItem } from 'reactstrap';
import { NavDropdown } from './menu-components';
import { useAppSelector } from 'app/config/store';

const SectionHeader = ({ children }) => (
  <DropdownItem header className="text-uppercase text-muted small fw-semibold">
    {children}
  </DropdownItem>
);

const accountMenuItemsAuthenticated = () => (
  <>
    <MenuItem icon="wrench" to="/account/settings" data-cy="settings">
      <Translate contentKey="global.menu.account.settings">Settings</Translate>
    </MenuItem>
    <MenuItem icon="lock" to="/account/password" data-cy="passwordItem">
      <Translate contentKey="global.menu.account.password">Password</Translate>
    </MenuItem>
    <MenuItem icon="sign-out-alt" to="/logout" data-cy="logout">
      <span style={{ fontWeight: 'bold', color: '#dc3545' }}>
        <Translate contentKey="global.menu.account.logout">Sign out</Translate>
      </span>
    </MenuItem>
  </>
);

const accountMenuItems = () => (
  <>
    <MenuItem id="login-item" icon="sign-in-alt" to="/login" data-cy="login">
      <span style={{ fontWeight: 'bold', color: '#28a745' }}>
        <Translate contentKey="global.menu.account.login">Sign in</Translate>
      </span>
    </MenuItem>
    <MenuItem icon="user-plus" to="/account/register" data-cy="register">
      <Translate contentKey="global.menu.account.register">Register</Translate>
    </MenuItem>
  </>
);

const adminMenuItems = (showOpenAPI: boolean) => (
  <>
    <SectionHeader>City Data &amp; Teams</SectionHeader>
    <MenuItem icon="users" to="/employee">
      Employees
    </MenuItem>
    <MenuItem icon="list" to="/category">
      Categories
    </MenuItem>
    <MenuItem icon="map-marker-alt" to="/region">
      Regions
    </MenuItem>
    <MenuItem icon="bell" to="/notification">
      Notifications
    </MenuItem>
    <MenuItem icon="history" to="/complaint-log">
      Complaint Logs
    </MenuItem>

    <DropdownItem divider />
    <SectionHeader>System</SectionHeader>
    <MenuItem icon="users-cog" to="/admin/user-management">
      <Translate contentKey="global.menu.admin.userManagement">User management</Translate>
    </MenuItem>
    <MenuItem icon="tachometer-alt" to="/admin/metrics">
      <Translate contentKey="global.menu.admin.metrics">Metrics</Translate>
    </MenuItem>
    <MenuItem icon="heart" to="/admin/health">
      <Translate contentKey="global.menu.admin.health">Health</Translate>
    </MenuItem>
    <MenuItem icon="cogs" to="/admin/configuration">
      <Translate contentKey="global.menu.admin.configuration">Configuration</Translate>
    </MenuItem>
    <MenuItem icon="tasks" to="/admin/logs">
      <Translate contentKey="global.menu.admin.logs">Logs</Translate>
    </MenuItem>

    {showOpenAPI && (
      <>
        <DropdownItem divider />
        <MenuItem icon="book" to="/admin/docs">
          <Translate contentKey="global.menu.admin.apidocs">API</Translate>
        </MenuItem>
      </>
    )}
  </>
);

interface AccountMenuProps {
  isAuthenticated?: boolean;
  isAdmin?: boolean;
  showOpenAPI?: boolean;
}

export const AccountMenu = ({ isAuthenticated = false, isAdmin = false, showOpenAPI = false }: AccountMenuProps) => {
  const account = useAppSelector(state => state.authentication.account);

  // Kullanıcı giriş yaptıysa kullanıcı adını göster, yapmadıysa 'Account' göster
  const getDisplayName = () => {
    if (isAuthenticated && account?.firstName) {
      return `${account.firstName} ${account.lastName || ''}`;
    }
    return translate('global.menu.account.main');
  };

  return (
    <NavDropdown
      icon="user"
      name={getDisplayName()}
      id="account-menu"
      data-cy="accountMenu"
      style={{ maxHeight: '70vh', overflowY: 'auto' }}
    >
      {!isAuthenticated && accountMenuItems()}
      {isAuthenticated && isAdmin && (
        <>
          <DropdownItem divider className="my-2" />
          {adminMenuItems(showOpenAPI)}
        </>
      )}
      {isAuthenticated && (
        <>
          <DropdownItem divider className="my-2" />
          <SectionHeader>
            <Translate contentKey="global.menu.account.profile">Profile</Translate>
          </SectionHeader>
          {accountMenuItemsAuthenticated()}
        </>
      )}
    </NavDropdown>
  );
};

export default AccountMenu;
