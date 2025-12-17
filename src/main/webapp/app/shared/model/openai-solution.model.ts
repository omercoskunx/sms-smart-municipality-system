export interface IOpenAISolution {
  summary?: string | null;
  suggestedActions?: string[] | null;
  additionalResources?: string[] | null;
  estimatedTimeToResolve?: string | null;
  customerResponseSuggestion?: string | null;
}

export class OpenAISolution implements IOpenAISolution {
  constructor(
    public summary?: string | null,
    public suggestedActions?: string[] | null,
    public additionalResources?: string[] | null,
    public estimatedTimeToResolve?: string | null,
    public customerResponseSuggestion?: string | null,
  ) {}
}
