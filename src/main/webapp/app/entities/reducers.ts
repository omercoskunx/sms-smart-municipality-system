import employee from 'app/entities/employee/employee.reducer';
import category from 'app/entities/category/category.reducer';
import complaint from 'app/entities/complaint/complaint.reducer';
import region from 'app/entities/region/region.reducer';
import notification from 'app/entities/notification/notification.reducer';
import complaintLog from 'app/entities/complaint-log/complaint-log.reducer';
/* jhipster-needle-add-reducer-import - JHipster will add reducer here */

const entitiesReducers = {
  employee,
  category,
  complaint,
  region,
  notification,
  complaintLog,
  /* jhipster-needle-add-reducer-combine - JHipster will add reducer here */
};

export default entitiesReducers;
