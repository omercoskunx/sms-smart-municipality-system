export interface IRegion {
  id?: number;
  name?: string;
  city?: string;
  district?: string;
  complaintCount?: number | null;
}

export const defaultValue: Readonly<IRegion> = {};
