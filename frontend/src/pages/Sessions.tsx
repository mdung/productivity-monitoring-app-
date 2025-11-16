import { useEffect, useState } from 'react'
import Header from '../components/common/Header'
import { sessionService } from '../services/sessionService'
import { Session } from '../types/session'

const Sessions = () => {
  const [sessions, setSessions] = useState<Session[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadSessions()
  }, [])

  const loadSessions = async () => {
    try {
      const data = await sessionService.getSessions()
      setSessions(data)
    } catch (error) {
      console.error('Error loading sessions:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return <div>Loading...</div>
  }

  return (
    <div>
      <Header />
      <div style={{ padding: '20px', maxWidth: '1200px', margin: '0 auto' }}>
        <h2 style={{ marginBottom: '30px' }}>Session History</h2>

        <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
          {sessions.length === 0 ? (
            <p>No sessions found</p>
          ) : (
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd' }}>
                  <th style={{ padding: '10px', textAlign: 'left' }}>ID</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Start Time</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>End Time</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Duration</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Attention Score</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Distractions</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Status</th>
                </tr>
              </thead>
              <tbody>
                {sessions.map((session) => (
                  <tr key={session.id} style={{ borderBottom: '1px solid #eee' }}>
                    <td style={{ padding: '10px' }}>{session.id}</td>
                    <td style={{ padding: '10px' }}>{new Date(session.startTime).toLocaleString()}</td>
                    <td style={{ padding: '10px' }}>
                      {session.endTime ? new Date(session.endTime).toLocaleString() : '-'}
                    </td>
                    <td style={{ padding: '10px' }}>
                      {session.durationSeconds ? `${Math.floor(session.durationSeconds / 60)} min` : '-'}
                    </td>
                    <td style={{ padding: '10px' }}>
                      {session.averageAttentionScore?.toFixed(1) || '-'}%
                    </td>
                    <td style={{ padding: '10px' }}>{session.totalDistractions || 0}</td>
                    <td style={{ padding: '10px' }}>
                      <span
                        style={{
                          padding: '4px 8px',
                          borderRadius: '4px',
                          background:
                            session.status === 'ACTIVE'
                              ? '#28a745'
                              : session.status === 'COMPLETED'
                              ? '#007bff'
                              : '#ffc107',
                          color: 'white',
                          fontSize: '12px',
                        }}
                      >
                        {session.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      </div>
    </div>
  )
}

export default Sessions

