import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Header from '../components/common/Header'
import { sessionService } from '../services/sessionService'
import { monitoringService } from '../services/monitoringService'
import { websocketService } from '../services/websocketService'
import { useAuth } from '../context/AuthContext'
import { Session } from '../types/session'

const Monitoring = () => {
  const [session, setSession] = useState<Session | null>(null)
  const [isMonitoring, setIsMonitoring] = useState(false)
  const [attentionScore, setAttentionScore] = useState<number>(0)
  const [faceDetected, setFaceDetected] = useState(false)
  const videoRef = useRef<HTMLVideoElement>(null)
  const streamRef = useRef<MediaStream | null>(null)
  const intervalRef = useRef<number | null>(null)
  const { user } = useAuth()
  const navigate = useNavigate()

  useEffect(() => {
    return () => {
      stopMonitoring()
    }
  }, [])

  const startCamera = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false })
      streamRef.current = stream
      if (videoRef.current) {
        videoRef.current.srcObject = stream
      }
    } catch (error) {
      console.error('Error accessing camera:', error)
      alert('Failed to access camera. Please check permissions.')
    }
  }

  const stopCamera = () => {
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop())
      streamRef.current = null
    }
    if (videoRef.current) {
      videoRef.current.srcObject = null
    }
  }

  const startMonitoring = async () => {
    try {
      await startCamera()
      const newSession = await sessionService.startSession()
      setSession(newSession)
      setIsMonitoring(true)

      // Connect WebSocket
      if (user) {
        websocketService.connectMonitoring(newSession.id, (data) => {
          if (data.attentionScore !== undefined) {
            setAttentionScore(data.attentionScore)
          }
        })
      }

      // Simulate monitoring data (in production, use actual face detection)
      intervalRef.current = window.setInterval(() => {
        sendMonitoringData(newSession.id)
      }, 1000) // Send data every second
    } catch (error) {
      console.error('Error starting monitoring:', error)
      alert('Failed to start monitoring session')
    }
  }

  const stopMonitoring = async () => {
    if (intervalRef.current) {
      clearInterval(intervalRef.current)
      intervalRef.current = null
    }

    stopCamera()
    websocketService.disconnect()

    if (session) {
      try {
        await monitoringService.finalizeSession(session.id)
        await sessionService.endSession(session.id)
      } catch (error) {
        console.error('Error ending session:', error)
      }
    }

    setIsMonitoring(false)
    setSession(null)
    setAttentionScore(0)
  }

  const sendMonitoringData = async (sessionId: number) => {
    // Simplified detection - in production, use TensorFlow.js or similar
    const faceDetected = Math.random() > 0.2 // Simulate face detection
    const eyesDetected = faceDetected && Math.random() > 0.3
    const headPose = faceDetected ? 'forward' : 'away'

    setFaceDetected(faceDetected)

    try {
      await monitoringService.sendMonitoringData({
        sessionId,
        attentionScore: faceDetected ? (eyesDetected ? 85 : 60) : 0,
        faceDetected,
        eyesDetected,
        headPose,
      })
    } catch (error) {
      console.error('Error sending monitoring data:', error)
    }
  }

  return (
    <div>
      <Header />
      <div style={{ padding: '20px', maxWidth: '1200px', margin: '0 auto' }}>
        <h2 style={{ marginBottom: '30px' }}>Monitoring</h2>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px' }}>
          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ marginBottom: '20px' }}>Camera View</h3>
            <video
              ref={videoRef}
              autoPlay
              playsInline
              style={{ width: '100%', maxWidth: '640px', borderRadius: '8px', background: '#000' }}
            />
            <div style={{ marginTop: '20px', display: 'flex', gap: '10px' }}>
              {!isMonitoring ? (
                <button
                  onClick={startMonitoring}
                  style={{ padding: '12px 24px', background: '#28a745', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '16px' }}
                >
                  Start Monitoring
                </button>
              ) : (
                <button
                  onClick={stopMonitoring}
                  style={{ padding: '12px 24px', background: '#dc3545', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer', fontSize: '16px' }}
                >
                  Stop Monitoring
                </button>
              )}
            </div>
          </div>

          <div style={{ background: 'white', padding: '20px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
            <h3 style={{ marginBottom: '20px' }}>Real-time Metrics</h3>
            <div style={{ marginBottom: '30px' }}>
              <h4>Attention Score</h4>
              <div style={{ width: '100%', height: '30px', background: '#f0f0f0', borderRadius: '15px', overflow: 'hidden', position: 'relative' }}>
                <div
                  style={{
                    width: `${attentionScore}%`,
                    height: '100%',
                    background: attentionScore > 70 ? '#28a745' : attentionScore > 40 ? '#ffc107' : '#dc3545',
                    transition: 'width 0.3s ease',
                  }}
                />
                <span style={{ position: 'absolute', top: '50%', left: '50%', transform: 'translate(-50%, -50%)', fontWeight: 'bold' }}>
                  {attentionScore.toFixed(0)}%
                </span>
              </div>
            </div>
            <div style={{ marginBottom: '20px' }}>
              <strong>Face Detected:</strong> {faceDetected ? 'Yes' : 'No'}
            </div>
            {session && (
              <div>
                <p><strong>Session ID:</strong> {session.id}</p>
                <p><strong>Start Time:</strong> {new Date(session.startTime).toLocaleString()}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}

export default Monitoring

