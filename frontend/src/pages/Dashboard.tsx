import { useEffect, useState } from 'react'
import Header from '../components/common/Header'
import { analyticsService } from '../services/analyticsService'
import { sessionService } from '../services/sessionService'
import { DailyStats } from '../types/api'
import { Session } from '../types/session'

const Dashboard = () => {
  const [dailyStats, setDailyStats] = useState<DailyStats | null>(null)
  const [recentSessions, setRecentSessions] = useState<Session[]>([])
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadData()
  }, [])

  const loadData = async () => {
    try {
      const [stats, sessions] = await Promise.all([
        analyticsService.getDailyStats(),
        sessionService.getSessions(),
      ])
      setDailyStats(stats)
      setRecentSessions(sessions.slice(0, 5))
    } catch (error) {
      console.error('Error loading dashboard data:', error)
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
        <h2 style={{ marginBottom: '30px' }}>Dashboard</h2>
        
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '20px', marginBottom: '40px' }}>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ margin: '0 0 10px 0', color: '#666' }}>Today's Sessions</h3>
            <p style={{ fontSize: '32px', margin: 0, fontWeight: 'bold' }}>{dailyStats?.totalSessions || 0}</p>
          </div>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ margin: '0 0 10px 0', color: '#666' }}>Focus Time</h3>
            <p style={{ fontSize: '32px', margin: 0, fontWeight: 'bold' }}>
              {dailyStats?.totalDuration ? Math.floor(dailyStats.totalDuration / 60) : 0} min
            </p>
          </div>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ margin: '0 0 10px 0', color: '#666' }}>Avg Attention</h3>
            <p style={{ fontSize: '32px', margin: 0, fontWeight: 'bold' }}>
              {dailyStats?.averageAttentionScore?.toFixed(1) || '0'}%
            </p>
          </div>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ margin: '0 0 10px 0', color: '#666' }}>Distractions</h3>
            <p style={{ fontSize: '32px', margin: 0, fontWeight: 'bold' }}>{dailyStats?.totalDistractions || 0}</p>
          </div>
        </div>

        <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
          <h3 style={{ marginBottom: '20px' }}>Recent Sessions</h3>
          {recentSessions.length === 0 ? (
            <p>No sessions yet</p>
          ) : (
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid #ddd' }}>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Start Time</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Duration</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Attention Score</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Distractions</th>
                  <th style={{ padding: '10px', textAlign: 'left' }}>Status</th>
                </tr>
              </thead>
              <tbody>
                {recentSessions.map((session) => (
                  <tr key={session.id} style={{ borderBottom: '1px solid #eee' }}>
                    <td style={{ padding: '10px' }}>{new Date(session.startTime).toLocaleString()}</td>
                    <td style={{ padding: '10px' }}>
                      {session.durationSeconds ? Math.floor(session.durationSeconds / 60) : '-'} min
                    </td>
                    <td style={{ padding: '10px' }}>
                      {session.averageAttentionScore?.toFixed(1) || '-'}%
                    </td>
                    <td style={{ padding: '10px' }}>{session.totalDistractions || 0}</td>
                    <td style={{ padding: '10px' }}>{session.status}</td>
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

export default Dashboard

