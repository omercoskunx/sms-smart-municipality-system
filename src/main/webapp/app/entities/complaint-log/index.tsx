import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import ComplaintLog from './complaint-log';
import ComplaintLogDetail from './complaint-log-detail';
import ComplaintLogUpdate from './complaint-log-update';
import ComplaintLogDeleteDialog from './complaint-log-delete-dialog';

const ComplaintLogRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<ComplaintLog />} />
    <Route path="new" element={<ComplaintLogUpdate />} />
    <Route path=":id">
      <Route index element={<ComplaintLogDetail />} />
      <Route path="edit" element={<ComplaintLogUpdate />} />
      <Route path="delete" element={<ComplaintLogDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ComplaintLogRoutes;
