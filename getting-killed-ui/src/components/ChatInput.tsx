import type { KeyboardEvent } from 'react'

interface Props {
  value: string
  loading: boolean
  onChange: (value: string) => void
  onSubmit: () => void
}

export function ChatInput({ value, loading, onChange, onSubmit }: Props) {
  function handleKeyDown(event: KeyboardEvent<HTMLTextAreaElement>) {
    if (event.key === 'Enter' && !event.shiftKey) {
      event.preventDefault()
      onSubmit()
    }
  }

  return (
    <div className="chat-input">
      <textarea
        rows={2}
        placeholder="Ask about sales, e.g. total revenue by category"
        value={value}
        disabled={loading}
        onChange={(event) => onChange(event.target.value)}
        onKeyDown={handleKeyDown}
      />
      <button type="button" disabled={loading || !value.trim()} onClick={onSubmit}>
        {loading ? 'Thinking…' : 'Ask'}
      </button>
    </div>
  )
}
