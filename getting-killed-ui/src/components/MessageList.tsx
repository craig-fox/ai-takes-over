import { ResultChart } from './ResultChart'
import { ResultTable } from './ResultTable'
import type { ChatMessage } from '../types'

interface Props {
  messages: ChatMessage[]
}

export function MessageList({ messages }: Props) {
  if (messages.length === 0) {
    return (
      <div className="empty-state">
        <p>Try: &quot;Show total sales by category&quot; or &quot;Top 5 sales in the North region&quot;</p>
      </div>
    )
  }

  return (
    <div className="messages">
      {messages.map((message) => (
        <article key={message.id} className={`message message-${message.role}`}>
          <header>{message.role === 'user' ? 'You' : 'Assistant'}</header>
          <p>{message.text}</p>
          {message.response && (
            <div className="result">
              <p className="summary">{message.response.summary}</p>
              {message.response.visualization === 'table' ? (
                <ResultTable response={message.response} />
              ) : (
                <>
                  <ResultChart response={message.response} />
                  <ResultTable response={message.response} />
                </>
              )}
            </div>
          )}
        </article>
      ))}
    </div>
  )
}
