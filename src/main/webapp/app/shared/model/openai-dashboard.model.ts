export interface IOpenAIDashboard {
  overallSummary?: string | null;
  categoryDistribution?: { [key: string]: number } | null;
  priorityDistribution?: { [key: string]: number } | null;
  topIssues?: string[] | null;
  performanceMetrics?: { [key: string]: number } | null;
}

export class OpenAIDashboard implements IOpenAIDashboard {
  constructor(
    public overallSummary?: string | null,
    public categoryDistribution?: { [key: string]: number } | null,
    public priorityDistribution?: { [key: string]: number } | null,
    public topIssues?: string[] | null,
    public performanceMetrics?: { [key: string]: number } | null,
  ) {}
}
