import dayjs from 'dayjs';
import { ICategory } from 'app/shared/model/category.model';
import { IRegion } from 'app/shared/model/region.model';
import { IUser } from 'app/shared/model/user.model';
import { IEmployee } from 'app/shared/model/employee.model';
import { Status } from 'app/shared/model/enumerations/status.model';
import { Priority } from 'app/shared/model/enumerations/priority.model';

export interface IComplaint {
  id?: number;
  title?: string;
  description?: string;
  status?: keyof typeof Status;
  priority?: keyof typeof Priority;
  createdDate?: dayjs.Dayjs;
  lastModifiedDate?: dayjs.Dayjs;
  neighborhood?: string;
  latitude?: number | null;
  longitude?: number | null;
  category?: ICategory | null;
  region?: IRegion | null;
  user?: IUser | null;
  assignedEmployee?: IEmployee | null;
}

export const defaultValue: Readonly<IComplaint> = {};
