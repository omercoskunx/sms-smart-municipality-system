import React from 'react';
import { Route } from 'react-router-dom';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';
import EmployeePanel from './employee-panel';

const EmployeePanelRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<EmployeePanel />} />
  </ErrorBoundaryRoutes>
);

export default EmployeePanelRoutes;
