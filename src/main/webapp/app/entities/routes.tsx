import React from 'react';
import { Route } from 'react-router-dom';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Employee from './employee';
import Category from './category';
import Complaint from './complaint';
import Region from './region';
import Notification from './notification';
import ComplaintLog from './complaint-log';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="employee/*" element={<Employee />} />
        <Route path="category/*" element={<Category />} />
        <Route path="complaint/*" element={<Complaint />} />
        <Route path="region/*" element={<Region />} />
        <Route path="notification/*" element={<Notification />} />
        <Route path="complaint-log/*" element={<ComplaintLog />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
