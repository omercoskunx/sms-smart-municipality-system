import { Priority } from './enumerations/priority.model';

export interface IOpenAIAnalysis {
  categoryId?: number | null;
  categoryName?: string | null;
  priority?: Priority | null;
  analysis?: string | null;
  confidenceScore?: number | null;
}

export class OpenAIAnalysis implements IOpenAIAnalysis {
  constructor(
    public categoryId?: number | null,
    public categoryName?: string | null,
    public priority?: Priority | null,
    public analysis?: string | null,
    public confidenceScore?: number | null,
  ) {}
}
