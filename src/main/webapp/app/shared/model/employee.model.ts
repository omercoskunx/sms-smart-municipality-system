import dayjs from 'dayjs';
import { IUser } from 'app/shared/model/user.model';
import { ICategory } from 'app/shared/model/category.model';

export interface IEmployee {
  id?: number;
  firstName?: string;
  lastName?: string;
  email?: string;
  phoneNumber?: string | null;
  hireDate?: dayjs.Dayjs | null;
  user?: IUser | null;
  categories?: ICategory[] | null;
}

export const defaultValue: Readonly<IEmployee> = {};
