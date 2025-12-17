import axios from 'axios';
import { createAsyncThunk, isFulfilled, isPending } from '@reduxjs/toolkit';
import { cleanEntity } from 'app/shared/util/entity-utils';
import { EntityState, IQueryParams, createEntitySlice, serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { IComplaint, defaultValue } from 'app/shared/model/complaint.model';
import { IRootState } from 'app/config/store';
import dayjs from 'dayjs';

const initialState: EntityState<IComplaint> = {
  loading: false,
  errorMessage: null,
  entities: [],
  entity: defaultValue,
  updating: false,
  totalItems: 0,
  updateSuccess: false,
};

const apiUrl = 'api/complaints';

// Actions
export const getMyComplaints = createAsyncThunk(
  'complaint/fetch_my_complaints',
  async () => {
    const requestUrl = `${apiUrl}/my-complaints`;
    return axios.get<IComplaint[]>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const getAssignedComplaints = createAsyncThunk(
  'complaint/fetch_assigned_complaints',
  async (_, { getState }) => {
    // Endpoint URL'i
    const requestUrl = `${apiUrl}/employee/assigned`;
    console.warn('Rapid complaint load starting... (Endpoint: ' + requestUrl + ')');

    try {
      // 1. Query the endpoint directly - increase timeout
      console.warn('Querying API endpoint...');
      const response = await axios.get<IComplaint[]>(requestUrl, {
        timeout: 10000, // extend timeout to 10 seconds
      });
      console.warn(`API response received, total ${response.data.length} complaints found`);
      return response;
    } catch (error) {
      console.warn('API call failed, trying alternative approach.', error.message);

      // 2. Alternative: fetch all complaints and filter on the client
      try {
        const response = await axios.get<IComplaint[]>(apiUrl, {
          timeout: 10000, // 10 saniye timeout
        });
        console.warn(`All complaints fetched, total ${response.data.length} complaints exist`);

        // Authentication state'i al
        const state = getState() as IRootState;
        const account = state.authentication.account;

        if (account && account.employee && account.employee.id) {
          const employeeId = account.employee.id;

          // Filter complaints assigned to the employee
          const filteredData = response.data.filter(c => c.assignedEmployee && c.assignedEmployee.id === employeeId);

          console.warn(`After filtering ${filteredData.length} complaints remain`);

          // Inject filtered data into response shape
          return {
            ...response,
            data: filteredData,
          };
        }

        return response;
      } catch (fallbackError) {
        console.warn('Alternative approach also failed', fallbackError.message);

        // Return empty data and throw error
        return {
          data: [],
          headers: { 'x-total-count': '0' },
        };
      }
    }
  },
  { serializeError: serializeAxiosError },
);

export const getEntities = createAsyncThunk(
  'complaint/fetch_entity_list',
  async ({ page, size, sort }: IQueryParams) => {
    const requestUrl = `${apiUrl}?${sort ? `page=${page}&size=${size}&sort=${sort}&` : ''}cacheBuster=${new Date().getTime()}`;
    return axios.get<IComplaint[]>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const getEntity = createAsyncThunk(
  'complaint/fetch_entity',
  async (id: string | number) => {
    const requestUrl = `${apiUrl}/${id}`;
    return axios.get<IComplaint>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const createEntity = createAsyncThunk(
  'complaint/create_entity',
  async (entity: IComplaint, thunkAPI) => {
    console.warn('Submitting complaint creation request:', entity);

    // Ensure category, region, and assignedEmployee entities only include ids
    const updatedEntity = { ...entity };

    // Convert date fields to the backend friendly format
    if (updatedEntity.createdDate) {
      // Replace trailing Z with +0000 in ISO string
      const dateStr = typeof updatedEntity.createdDate === 'string' ? updatedEntity.createdDate : updatedEntity.createdDate.toISOString();
      const formattedDate = dateStr.replace('Z', '+0000');
      updatedEntity.createdDate = formattedDate as unknown as typeof updatedEntity.createdDate;
      console.warn('createdDate converted to formatted value:', formattedDate);
    } else {
      // Default to current time if missing
      const formattedDate = new Date().toISOString().replace('Z', '+0000');
      updatedEntity.createdDate = formattedDate as unknown as typeof updatedEntity.createdDate;
      console.warn('createdDate missing, auto-populated:', formattedDate);
    }

    if (updatedEntity.lastModifiedDate) {
      // Replace trailing Z with +0000 in ISO string
      const dateStr =
        typeof updatedEntity.lastModifiedDate === 'string' ? updatedEntity.lastModifiedDate : updatedEntity.lastModifiedDate.toISOString();
      const formattedDate = dateStr.replace('Z', '+0000');
      updatedEntity.lastModifiedDate = formattedDate as unknown as typeof updatedEntity.lastModifiedDate;
      console.warn('lastModifiedDate converted to formatted value:', formattedDate);
    } else {
      // Default to current time if missing
      const formattedDate = new Date().toISOString().replace('Z', '+0000');
      updatedEntity.lastModifiedDate = formattedDate as unknown as typeof updatedEntity.lastModifiedDate;
      console.warn('lastModifiedDate missing, auto-populated:', formattedDate);
    }

    // Ensure enum values use the expected casing
    updatedEntity.priority = updatedEntity.priority || 'MEDIUM';
    updatedEntity.status = updatedEntity.status || 'PENDING';

    // Simplify payload for category, region, and employee
    if (updatedEntity.category && updatedEntity.category.id) {
      updatedEntity.category = { id: updatedEntity.category.id };
    }

    if (updatedEntity.region && updatedEntity.region.id) {
      updatedEntity.region = { id: updatedEntity.region.id };
    }

    if (updatedEntity.assignedEmployee && updatedEntity.assignedEmployee.id) {
      updatedEntity.assignedEmployee = { id: updatedEntity.assignedEmployee.id };
    }

    console.warn('Normalized entity:', updatedEntity);

    const cleanedEntity = cleanEntity(updatedEntity);
    console.warn('After cleanEntity:', cleanedEntity);

    try {
      const result = await axios.post<IComplaint>(apiUrl, cleanedEntity);
      console.warn('Complaint creation response:', result.data);

      // Use endpoints depending on user role
      const state: any = thunkAPI.getState();
      const isAdmin = state.authentication.account.authorities?.includes('ROLE_ADMIN');

      if (isAdmin) {
        // For admins fetch all complaints
        thunkAPI.dispatch(getEntities({}));
      } else {
        // For regular users fetch only their complaints
        thunkAPI.dispatch(getMyComplaints());
      }

      return result;
    } catch (error) {
      console.error('Complaint creation error:', error);
      console.error('Error details:', error.response?.data);
      throw error;
    }
  },
  { serializeError: serializeAxiosError },
);

export const updateEntity = createAsyncThunk(
  'complaint/update_entity',
  async (entity: IComplaint, thunkAPI) => {
    console.warn('Complaint update request sent - raw payload:', JSON.stringify(entity));

    // Ensure category, region, and assignedEmployee entities only include ids
    const updatedEntity = { ...entity };

    // Convert date fields to the backend friendly format
    if (updatedEntity.createdDate) {
      // Replace trailing Z with +0000 in ISO string
      const dateStr = typeof updatedEntity.createdDate === 'string' ? updatedEntity.createdDate : updatedEntity.createdDate.toISOString();
      const formattedDate = dateStr.replace('Z', '+0000');
      updatedEntity.createdDate = formattedDate as unknown as typeof updatedEntity.createdDate;
      console.warn('createdDate converted to formatted value:', formattedDate);
    } else {
      // Default to current time if missing
      const formattedDate = new Date().toISOString().replace('Z', '+0000');
      updatedEntity.createdDate = formattedDate as unknown as typeof updatedEntity.createdDate;
      console.warn('createdDate missing, auto-populated:', formattedDate);
    }

    if (updatedEntity.lastModifiedDate) {
      // Replace trailing Z with +0000 in ISO string
      const dateStr =
        typeof updatedEntity.lastModifiedDate === 'string' ? updatedEntity.lastModifiedDate : updatedEntity.lastModifiedDate.toISOString();
      const formattedDate = dateStr.replace('Z', '+0000');
      updatedEntity.lastModifiedDate = formattedDate as unknown as typeof updatedEntity.lastModifiedDate;
      console.warn('lastModifiedDate converted to formatted value:', formattedDate);
    } else {
      // Default to current time if missing
      const formattedDate = new Date().toISOString().replace('Z', '+0000');
      updatedEntity.lastModifiedDate = formattedDate as unknown as typeof updatedEntity.lastModifiedDate;
      console.warn('lastModifiedDate missing, auto-populated:', formattedDate);
    }

    // Simplify payload for category, region, and employee
    if (updatedEntity.category && updatedEntity.category.id) {
      updatedEntity.category = { id: updatedEntity.category.id };
    }

    if (updatedEntity.region && updatedEntity.region.id) {
      updatedEntity.region = { id: updatedEntity.region.id };
    }

    if (updatedEntity.assignedEmployee && updatedEntity.assignedEmployee.id) {
      updatedEntity.assignedEmployee = { id: updatedEntity.assignedEmployee.id };
    }

    console.warn('Normalized entity:', JSON.stringify(updatedEntity));

    try {
      const cleanedEntity = cleanEntity(updatedEntity);
      console.warn('Payload after cleanEntity (data sent to PUT endpoint):', JSON.stringify(cleanedEntity));

      const result = await axios.put<IComplaint>(`${apiUrl}/${entity.id}`, cleanedEntity);
      console.warn('Update response:', result.data);

      // Invoke proper endpoint based on user role
      const state = thunkAPI.getState() as IRootState;
      const isAdmin = state.authentication.account.authorities?.includes('ROLE_ADMIN');

      if (isAdmin) {
        thunkAPI.dispatch(getEntities({}));
      } else {
        thunkAPI.dispatch(getMyComplaints());
      }

      return result;
    } catch (error) {
      console.error('Update error:', error);
      console.error('Error details:', error.response?.data);
      throw error;
    }
  },
  { serializeError: serializeAxiosError },
);

export const partialUpdateEntity = createAsyncThunk(
  'complaint/partial_update_entity',
  async (entity: IComplaint, thunkAPI) => {
    const result = await axios.patch<IComplaint>(`${apiUrl}/${entity.id}`, cleanEntity(entity));
    thunkAPI.dispatch(getEntities({}));
    return result;
  },
  { serializeError: serializeAxiosError },
);

export const deleteEntity = createAsyncThunk(
  'complaint/delete_entity',
  async (id: string | number, thunkAPI) => {
    try {
      console.warn('Submitting delete request for complaint ID:', id);
      const requestUrl = `${apiUrl}/${id}`;
      const result = await axios.delete<IComplaint>(requestUrl);
      console.warn('Complaint deletion succeeded:', id);

      // Use endpoints depending on user role
      const state = thunkAPI.getState() as IRootState;
      const isAdmin = state.authentication.account.authorities?.includes('ROLE_ADMIN');

      if (isAdmin) {
        // For admins fetch all complaints
        thunkAPI.dispatch(getEntities({}));
      } else {
        // For regular users fetch only their complaints
        thunkAPI.dispatch(getMyComplaints());
      }

      return result;
    } catch (error) {
      console.error('Complaint deletion error:', error);
      if (error.response) {
        console.error('Error response summary:', error.response.status, error.response.statusText);
        console.error('Error payload:', error.response.data);
      }
      throw error;
    }
  },
  { serializeError: serializeAxiosError },
);

// slice

export const ComplaintSlice = createEntitySlice({
  name: 'complaint',
  initialState,
  extraReducers(builder) {
    builder
      .addCase(getEntity.fulfilled, (state, action) => {
        state.loading = false;
        state.entity = action.payload.data;
      })
      .addCase(deleteEntity.fulfilled, state => {
        state.updating = false;
        state.updateSuccess = true;
        state.entity = {};
      })
      .addMatcher(isFulfilled(getEntities, getMyComplaints, getAssignedComplaints), (state, action) => {
        const { data, headers } = action.payload;

        return {
          ...state,
          loading: false,
          entities: data,
          totalItems: parseInt(headers['x-total-count'] || '0', 10),
        };
      })
      .addMatcher(isFulfilled(createEntity, updateEntity, partialUpdateEntity), (state, action) => {
        state.updating = false;
        state.loading = false;
        state.updateSuccess = true;
        state.entity = action.payload.data;
      })
      .addMatcher(isPending(getEntities, getEntity, getMyComplaints, getAssignedComplaints), state => {
        state.errorMessage = null;
        state.updateSuccess = false;
        state.loading = true;
      })
      .addMatcher(isPending(createEntity, updateEntity, partialUpdateEntity, deleteEntity), state => {
        state.errorMessage = null;
        state.updateSuccess = false;
        state.updating = true;
      });
  },
});

export const { reset } = ComplaintSlice.actions;

// Reducer
export default ComplaintSlice.reducer;
