import { createAsyncThunk, createSlice, PayloadAction } from '@reduxjs/toolkit';
import axios from 'axios';

import { IComplaint } from 'app/shared/model/complaint.model';
import { serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { ICategory } from 'app/shared/model/category.model';

// Interface for dashboard state
export interface DashboardState {
  loading: boolean;
  errorMessage: string | null;
  totalComplaints: number;
  completedComplaints: number;
  inProgressComplaints: number;
  pendingComplaints: number;
  recentComplaints: IComplaint[];
  complaintsPerCategory: Record<string, number>;
  complaintsPerMonth: Record<string, number>;
  complaintsPerStatus: Record<string, number>;
  avgResolutionTime: number;
  satisfactionRate: number;
  completionRate: number;
  highPriorityRate: number;
}

// Initial state with mock data
const initialState: DashboardState = {
  loading: false,
  errorMessage: null,
  totalComplaints: 200,
  completedComplaints: 120,
  inProgressComplaints: 45,
  pendingComplaints: 35,
  recentComplaints: [],
  complaintsPerCategory: {
    Altyapı: 65,
    Temizlik: 42,
    Asfalt: 38,
    Park: 24,
    Güvenlik: 18,
    Diğer: 12,
  },
  complaintsPerMonth: {
    Ocak: 42,
    Şubat: 35,
    Mart: 58,
    Nisan: 63,
    Mayıs: 47,
    Haziran: 52,
  },
  complaintsPerStatus: {
    Beklemede: 35,
    'İşleme Alındı': 45,
    Çözüldü: 120,
  },
  avgResolutionTime: 3.2,
  satisfactionRate: 85,
  completionRate: 60,
  highPriorityRate: 25,
};

// Create async thunks for API calls
export const getDashboardStats = createAsyncThunk(
  'dashboard/fetch_stats',
  async () => {
    // This is a placeholder which will be updated when API endpoints are ready
    // Actual implementation will fetch data from backend
    return Promise.resolve(initialState);
  },
  { serializeError: serializeAxiosError },
);

export const getRecentComplaints = createAsyncThunk(
  'dashboard/fetch_recent_complaints',
  async () => {
    // Placeholder - will be replaced with actual API call
    return Promise.resolve([]);
  },
  { serializeError: serializeAxiosError },
);

// Slice
export const DashboardSlice = createSlice({
  name: 'dashboard',
  initialState,
  reducers: {
    // Reducers for manual updates if needed
    reset() {
      return initialState;
    },
  },
  extraReducers(builder) {
    builder
      .addCase(getDashboardStats.pending, state => {
        state.loading = true;
        state.errorMessage = null;
      })
      .addCase(getDashboardStats.fulfilled, (state, action) => {
        state.loading = false;
        // Update state with fetched data
        // For now using mock data, will be replaced with real data
        state.totalComplaints = action.payload.totalComplaints;
        state.completedComplaints = action.payload.completedComplaints;
        state.inProgressComplaints = action.payload.inProgressComplaints;
        state.pendingComplaints = action.payload.pendingComplaints;
        state.complaintsPerCategory = action.payload.complaintsPerCategory;
        state.complaintsPerMonth = action.payload.complaintsPerMonth;
        state.complaintsPerStatus = action.payload.complaintsPerStatus;
        state.avgResolutionTime = action.payload.avgResolutionTime;
        state.satisfactionRate = action.payload.satisfactionRate;
        state.completionRate = action.payload.completionRate;
        state.highPriorityRate = action.payload.highPriorityRate;
      })
      .addCase(getDashboardStats.rejected, (state, action) => {
        state.loading = false;
        state.errorMessage = action.error.message || 'Dashboard verileri yüklenirken bir hata oluştu';
      })
      .addCase(getRecentComplaints.fulfilled, (state, action) => {
        state.recentComplaints = action.payload;
      });
  },
});

export const { reset } = DashboardSlice.actions;

export default DashboardSlice.reducer;
