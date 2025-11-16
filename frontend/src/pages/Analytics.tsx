import { useEffect, useState } from 'react'
import Header from '../components/common/Header'
import { analyticsService } from '../services/analyticsService'
import { DailyStats, WeeklyStats } from '../types/api'
import { LineChart, Line, BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts'

const Analytics = () => {
  const [dailyStats, setDailyStats] = useState<DailyStats | null>(null)
  const [weeklyStats, setWeeklyStats] = useState<WeeklyStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadAnalytics()
  }, [])

  const loadAnalytics = async () => {
    try {
      const [daily, weekly] = await Promise.all([
        analyticsService.getDailyStats(),
        analyticsService.getWeeklyStats(),
      ])
      setDailyStats(daily)
      setWeeklyStats(weekly)
    } catch (error) {
      console.error('Error loading analytics:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return <div>Loading...</div>
  }

  const distractionData = weeklyStats?.distractionBreakdown
    ? Object.entries(weeklyStats.distractionBreakdown).map(([type, count]) => ({
        type: type.replace('_', ' '),
        count,
      }))
    : []

  return (
    <div>
      <Header />
      <div style={{ padding: '20px', maxWidth: '1200px', margin: '0 auto' }}>
        <h2 style={{ marginBottom: '30px' }}>Analytics</h2>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '20px', marginBottom: '40px' }}>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3>Today's Summary</h3>
            <p><strong>Sessions:</strong> {dailyStats?.totalSessions || 0}</p>
            <p><strong>Focus Time:</strong> {dailyStats?.totalDuration ? Math.floor(dailyStats.totalDuration / 60) : 0} minutes</p>
            <p><strong>Avg Attention:</strong> {dailyStats?.averageAttentionScore?.toFixed(1) || '0'}%</p>
            <p><strong>Distractions:</strong> {dailyStats?.totalDistractions || 0}</p>
          </div>

          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3>Weekly Summary</h3>
            <p><strong>Total Sessions:</strong> {weeklyStats?.totalSessions || 0}</p>
            <p><strong>Total Focus Time:</strong> {weeklyStats?.totalDuration ? Math.floor(weeklyStats.totalDuration / 60) : 0} minutes</p>
            <p><strong>Avg Attention:</strong> {weeklyStats?.averageAttentionScore?.toFixed(1) || '0'}%</p>
          </div>
        </div>

        {distractionData.length > 0 && (
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)', marginBottom: '40px' }}>
            <h3 style={{ marginBottom: '20px' }}>Distraction Breakdown (Weekly)</h3>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={distractionData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="type" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Bar dataKey="count" fill="#8884d8" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>
    </div>
  )
}

export default Analytics

