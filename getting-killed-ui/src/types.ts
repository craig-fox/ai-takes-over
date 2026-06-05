export interface QueryIntent {
  queryType: string
  groupBy: string | null
  filterField: string | null
  filterValue: string | null
  limit: number | null
  visualization: string | null
}

export interface QueryResponse {
  question: string
  intent: QueryIntent
  columns: string[]
  rows: Record<string, unknown>[]
  visualization: string
  summary: string
}

export interface ChatMessage {
  id: string
  role: 'user' | 'assistant'
  text: string
  response?: QueryResponse
}
