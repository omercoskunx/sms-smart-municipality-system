import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Complaint from './complaint';
import ComplaintDetail from './complaint-detail';
import ComplaintUpdate from './complaint-update';
import ComplaintDeleteDialog from './complaint-delete-dialog';
import EmployeeAssignedComplaints from './employee-assigned-complaints';
import EmployeeActiveTasks from './employee-active-tasks';
import EmployeePerformance from './employee-performance';

const ComplaintRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<Complaint />} />
    <Route path="new" element={<ComplaintUpdate />} />
    <Route path="assigned" element={<EmployeeAssignedComplaints />} />
    <Route path="active-tasks" element={<EmployeeActiveTasks />} />
    <Route path="performance" element={<EmployeePerformance />} />
    <Route path=":id">
      <Route index element={<ComplaintDetail />} />
      <Route path="edit" element={<ComplaintUpdate />} />
      <Route path="delete" element={<ComplaintDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default ComplaintRoutes;
