import type { QueryResponse } from '../types'

interface Props {
  response: QueryResponse
}

export function ResultTable({ response }: Props) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {response.columns.map((column) => (
              <th key={column}>{column}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {response.rows.map((row, index) => (
            <tr key={index}>
              {response.columns.map((column) => (
                <td key={column}>{String(row[column] ?? '')}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
