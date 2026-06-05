import type { QueryResponse } from '../types'

const API_BASE = import.meta.env.VITE_API_BASE ?? ''

export async function askQuestion(question: string): Promise<QueryResponse> {
  const response = await fetch(`${API_BASE}/api/query`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question }),
  })

  if (!response.ok) {
    throw new Error(`Request failed (${response.status})`)
  }

  return response.json() as Promise<QueryResponse>
}
