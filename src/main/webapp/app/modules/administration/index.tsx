import React, { Suspense } from 'react';

import { Route } from 'react-router';
import { Navigate } from 'react-router-dom';
import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import UserManagement from './user-management';
import Logs from './logs/logs';
import Health from './health/health';
import Metrics from './metrics/metrics';
import Configuration from './configuration/configuration';
import Docs from './docs/docs';
import AdminHome from './admin-home';

const AdministrationRoutes = () => (
  <div>
    <ErrorBoundaryRoutes>
      <Route
        index
        element={
          <Suspense fallback={<div className="text-center p-5">Yükleniyor...</div>}>
            <AdminHome />
          </Suspense>
        }
      />
      <Route path="user-management/*" element={<UserManagement />} />
      <Route path="health" element={<Health />} />
      <Route path="metrics" element={<Metrics />} />
      <Route path="configuration" element={<Configuration />} />
      <Route path="logs" element={<Logs />} />
      <Route path="docs" element={<Docs />} />
    </ErrorBoundaryRoutes>
  </div>
);

export default AdministrationRoutes;
