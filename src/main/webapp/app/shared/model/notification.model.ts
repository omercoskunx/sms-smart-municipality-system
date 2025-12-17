import dayjs from 'dayjs';
import { IComplaint } from 'app/shared/model/complaint.model';
import { IUser } from 'app/shared/model/user.model';
import { NotificationType } from 'app/shared/model/enumerations/notification-type.model';

export interface INotification {
  id?: number;
  message?: string;
  createdDate?: dayjs.Dayjs;
  isRead?: boolean | null;
  type?: keyof typeof NotificationType;
  complaint?: IComplaint | null;
  user?: IUser | null;
}

export const defaultValue: Readonly<INotification> = {
  isRead: false,
};
