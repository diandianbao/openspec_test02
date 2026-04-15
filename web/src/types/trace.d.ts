export interface Trace {
  id: number;
  traceId: string;
  appName: string;
  input: string;
  output: string;
  tokenInput: number;
  tokenOutput: number;
  totalLatencyMs: number;
  status: string;
  errorMessage: string;
  metadata: Record<string, unknown>;
  startedAt: string;
  endedAt: string;
}

export interface Span {
  id: number;
  traceId: string;
  spanId: string;
  parentSpanId: string | null;
  type: string;
  name: string;
  input: string;
  output: string;
  tokenInput: number;
  tokenOutput: number;
  latencyMs: number;
  status: string;
  errorMessage: string;
  metadata: Record<string, unknown>;
  startedAt: string;
  endedAt: string;
  children?: Span[];
}

export interface PageResult<T> {
  records: T[];
  total: number;
  pageNum: number;
  pageSize: number;
  pages: number;
}

export interface Result<T> {
  code: number;
  message: string;
  data: T;
  timestamp: number;
}

export interface TraceFilter {
  pageNum: number;
  pageSize: number;
  appName?: string;
  status?: string;
  startTime?: string;
  endTime?: string;
}

export type SpanType = 
  | 'LLM' 
  | 'EMBEDDING' 
  | 'RETRIEVAL' 
  | 'RERANK' 
  | 'RAG' 
  | 'TOOL' 
  | 'AGENT' 
  | 'MEMORY' 
  | 'GUARDRAIL' 
  | 'ROUTER' 
  | 'PLANNER' 
  | 'CHAIN' 
  | 'CUSTOM';
