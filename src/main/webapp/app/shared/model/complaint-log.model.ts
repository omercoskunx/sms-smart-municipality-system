import dayjs from 'dayjs';
import { Status } from 'app/shared/model/enumerations/status.model';

export interface IComplaintLog {
  id?: number;
  oldStatus?: keyof typeof Status;
  newStatus?: keyof typeof Status;
  oldAssignedEmployee?: string | null;
  newAssignedEmployee?: string | null;
  comment?: string | null;
  changeDate?: dayjs.Dayjs | null;
  changedBy?: string;
}

export const defaultValue: Readonly<IComplaintLog> = {};
