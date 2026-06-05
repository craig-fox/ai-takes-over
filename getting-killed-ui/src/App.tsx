import { useState } from 'react'
import { askQuestion } from './api/query'
import { ChatInput } from './components/ChatInput'
import { MessageList } from './components/MessageList'
import type { ChatMessage } from './types'
import './App.css'

function App() {
  const [input, setInput] = useState('')
  const [loading, setLoading] = useState(false)
  const [messages, setMessages] = useState<ChatMessage[]>([])

  async function handleSubmit() {
    const question = input.trim()
    if (!question || loading) return

    const userMessage: ChatMessage = {
      id: crypto.randomUUID(),
      role: 'user',
      text: question,
    }

    setMessages((current) => [...current, userMessage])
    setInput('')
    setLoading(true)

    try {
      const response = await askQuestion(question)
      const assistantMessage: ChatMessage = {
        id: crypto.randomUUID(),
        role: 'assistant',
        text: response.summary,
        response,
      }
      setMessages((current) => [...current, assistantMessage])
    } catch (error) {
      const assistantMessage: ChatMessage = {
        id: crypto.randomUUID(),
        role: 'assistant',
        text: error instanceof Error ? error.message : 'Something went wrong',
      }
      setMessages((current) => [...current, assistantMessage])
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="app">
      <header className="app-header">
        <h1>Sales Query Chat</h1>
        <p>Natural language questions over sales data</p>
      </header>
      <MessageList messages={messages} />
      <ChatInput
        value={input}
        loading={loading}
        onChange={setInput}
        onSubmit={handleSubmit}
      />
    </main>
  )
}

export default App
