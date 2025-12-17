import React, { useEffect, useState } from 'react';
import { Navigate, useLocation, useNavigate } from 'react-router-dom';

import { useAppDispatch, useAppSelector } from 'app/config/store';
import { login } from 'app/shared/reducers/authentication';
import LoginModal from './login-modal';
import { AUTHORITIES } from 'app/config/constants';
import { hasAnyAuthority } from 'app/shared/auth/private-route';

export const Login = () => {
  const dispatch = useAppDispatch();
  const isAuthenticated = useAppSelector(state => state.authentication.isAuthenticated);
  const account = useAppSelector(state => state.authentication.account);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.ADMIN]));
  const isEmployee = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.EMPLOYEE]));
  const loginError = useAppSelector(state => state.authentication.loginError);
  const showModalLogin = useAppSelector(state => state.authentication.showModalLogin);
  const [showModal, setShowModal] = useState(showModalLogin);
  const navigate = useNavigate();
  const pageLocation = useLocation();

  useEffect(() => {
    setShowModal(true);
  }, []);

  useEffect(() => {
    // Admin kullanıcısıyla giriş yapıldığında doğrudan admin sayfasına yönlendir
    if (isAuthenticated && isAdmin) {
      navigate('/admin');
    }
    // Çalışan kullanıcısıyla giriş yapıldığında doğrudan employee-panel sayfasına yönlendir
    else if (isAuthenticated && isEmployee) {
      navigate('/employee-panel');
    }
  }, [isAuthenticated, isAdmin, isEmployee, navigate]);

  const handleLogin = (username, password, rememberMe = false) => dispatch(login(username, password, rememberMe));

  const handleClose = () => {
    setShowModal(false);
    navigate('/');
  };

  const { from } = pageLocation.state || { from: { pathname: '/', search: pageLocation.search } };

  if (isAuthenticated) {
    // Admin kullanıcılar için /admin sayfasına yönlendir
    if (isAdmin) {
      return <Navigate to="/admin" replace />;
    }
    // Çalışan kullanıcılar için employee-panel sayfasına yönlendir
    else if (isEmployee) {
      return <Navigate to="/employee-panel" replace />;
    }
    // Normal kullanıcılar için geldikleri sayfaya veya ana sayfaya yönlendir
    return <Navigate to={from} replace />;
  }

  return <LoginModal showModal={showModal} handleLogin={handleLogin} handleClose={handleClose} loginError={loginError} />;
};

export default Login;
