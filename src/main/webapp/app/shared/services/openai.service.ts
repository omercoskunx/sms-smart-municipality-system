import axios from 'axios';
import { createAsyncThunk, createSlice, isFulfilled, isPending, isRejected } from '@reduxjs/toolkit';

import { IOpenAIAnalysis } from '../model/openai-analysis.model';
import { IOpenAISolution } from '../model/openai-solution.model';
import { IOpenAIDashboard } from '../model/openai-dashboard.model';
import { serializeAxiosError } from 'app/shared/reducers/reducer.utils';
import { Priority } from 'app/shared/model/enumerations/priority.model';

const initialState = {
  loading: false,
  errorMessage: null,
  analysisEntity: null as IOpenAIAnalysis | null,
  solutionEntity: null as IOpenAISolution | null,
  dashboardEntity: null as IOpenAIDashboard | null,
  updating: false,
  updateSuccess: false,
};

const apiUrl = 'api/openai';

// Thunks
export const analyzeComplaint = createAsyncThunk(
  'openai/analyze_complaint',
  async (complaintText: string) => {
    const requestUrl = `${apiUrl}/analyze-complaint`;
    console.warn('OpenAI analiz isteği gönderiliyor:', complaintText);

    const response = await axios.post<IOpenAIAnalysis>(requestUrl, JSON.stringify({ text: complaintText }), {
      headers: {
        'Content-Type': 'application/json',
      },
    });

    console.warn('OpenAI API yanıtı alındı:', response.data);

    // Yanıt geldiğinde priority değerini düzenle
    if (response.data) {
      const responseData = { ...response.data };

      // Öncelik değerini kontrol et ve gerekirse düzelt
      if (responseData.priority) {
        console.warn('Priority değeri (ham):', responseData.priority);

        // Değerin string formatı olabileceğini varsay
        const priorityStr = String(responseData.priority).toUpperCase();

        // HIGH, MEDIUM, LOW değerlerinden biri değilse düzelt
        if (priorityStr === 'HIGH') {
          responseData.priority = Priority.HIGH;
        } else if (priorityStr === 'LOW') {
          responseData.priority = Priority.LOW;
        } else {
          responseData.priority = Priority.MEDIUM;
        }

        console.warn('Priority değeri (düzeltilmiş):', responseData.priority);
      }

      return { ...response, data: responseData };
    }

    return response;
  },
  { serializeError: serializeAxiosError },
);

export const provideSolutions = createAsyncThunk(
  'openai/provide_solutions',
  async (complaintId: string | number) => {
    const requestUrl = `${apiUrl}/provide-solutions/${complaintId}`;
    return axios.get<IOpenAISolution>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const analyzeDashboard = createAsyncThunk(
  'openai/analyze_dashboard',
  async () => {
    const requestUrl = `${apiUrl}/analyze-dashboard`;
    return axios.get<IOpenAIDashboard>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const analyzeMap = createAsyncThunk(
  'openai/analyze_map',
  async () => {
    const requestUrl = `${apiUrl}/analyze-map`;
    return axios.get<IOpenAIDashboard>(requestUrl);
  },
  { serializeError: serializeAxiosError },
);

export const OpenAISlice = createSlice({
  name: 'openai',
  initialState,
  reducers: {
    reset() {
      return initialState;
    },
  },
  extraReducers(builder) {
    builder
      .addCase(analyzeComplaint.fulfilled, (state, action) => {
        state.loading = false;

        // API yanıtını logla
        console.warn('OpenAI API Response:', action.payload.data);
        state.analysisEntity = action.payload.data;
      })
      .addCase(provideSolutions.fulfilled, (state, action) => {
        state.loading = false;
        state.solutionEntity = action.payload.data;
      })
      .addCase(analyzeDashboard.fulfilled, (state, action) => {
        state.loading = false;
        state.dashboardEntity = action.payload.data;
      })
      .addCase(analyzeMap.fulfilled, (state, action) => {
        state.loading = false;
        state.dashboardEntity = action.payload.data;
      })
      .addMatcher(isPending(analyzeComplaint, provideSolutions, analyzeDashboard, analyzeMap), state => {
        state.errorMessage = null;
        state.loading = true;
        state.updateSuccess = false;
        state.updating = true;
      })
      .addMatcher(isRejected(analyzeComplaint, provideSolutions, analyzeDashboard, analyzeMap), (state, action) => {
        state.loading = false;
        state.updating = false;
        state.updateSuccess = false;
        state.errorMessage = action.error.message;
      })
      .addMatcher(isFulfilled(analyzeComplaint, provideSolutions, analyzeDashboard, analyzeMap), state => {
        state.updating = false;
        state.updateSuccess = true;
      });
  },
});

export const { reset } = OpenAISlice.actions;

// Reducer
export default OpenAISlice.reducer;
