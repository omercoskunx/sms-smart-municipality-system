import { IEmployee } from 'app/shared/model/employee.model';

export interface ICategory {
  id?: number;
  name?: string;
  description?: string | null;
  employees?: IEmployee[] | null;
}

export const defaultValue: Readonly<ICategory> = {};
