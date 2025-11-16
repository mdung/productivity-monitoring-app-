import { useState, useEffect } from 'react'
import Header from '../components/common/Header'
import { settingsService, Settings } from '../services/settingsService'

const Settings = () => {
  const [detectionSensitivity, setDetectionSensitivity] = useState(50)
  const [alertThreshold, setAlertThreshold] = useState(30)
  const [privacyMode, setPrivacyMode] = useState(false)
  const [notificationsEnabled, setNotificationsEnabled] = useState(true)
  const [saved, setSaved] = useState(false)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadSettings()
  }, [])

  const loadSettings = async () => {
    try {
      const settings = await settingsService.getSettings()
      setDetectionSensitivity(settings.detectionSensitivity)
      setAlertThreshold(settings.alertThreshold)
      setPrivacyMode(settings.privacyMode)
      setNotificationsEnabled(settings.notificationsEnabled)
    } catch (error) {
      console.error('Error loading settings:', error)
    } finally {
      setLoading(false)
    }
  }

  const handleSave = async () => {
    try {
      await settingsService.updateSettings({
        detectionSensitivity,
        alertThreshold,
        privacyMode,
        notificationsEnabled,
      })
      setSaved(true)
      setTimeout(() => setSaved(false), 3000)
    } catch (error) {
      console.error('Error saving settings:', error)
      alert('Failed to save settings')
    }
  }

  if (loading) {
    return <div>Loading...</div>
  }

  return (
    <div>
      <Header />
      <div style={{ padding: '20px', maxWidth: '800px', margin: '0 auto' }}>
        <h2 style={{ marginBottom: '30px' }}>Settings</h2>

        <div style={{ background: 'white', padding: '30px', borderRadius: '8px', boxShadow: '0 2px 4px rgba(0,0,0,0.1)' }}>
          <div style={{ marginBottom: '30px' }}>
            <label style={{ display: 'block', marginBottom: '10px', fontWeight: 'bold' }}>
              Detection Sensitivity: {detectionSensitivity}%
            </label>
            <input
              type="range"
              min="0"
              max="100"
              value={detectionSensitivity}
              onChange={(e) => setDetectionSensitivity(Number(e.target.value))}
              style={{ width: '100%' }}
            />
            <p style={{ fontSize: '14px', color: '#666', marginTop: '5px' }}>
              Adjust how sensitive the distraction detection is
            </p>
          </div>

          <div style={{ marginBottom: '30px' }}>
            <label style={{ display: 'block', marginBottom: '10px', fontWeight: 'bold' }}>
              Alert Threshold: {alertThreshold}%
            </label>
            <input
              type="range"
              min="0"
              max="100"
              value={alertThreshold}
              onChange={(e) => setAlertThreshold(Number(e.target.value))}
              style={{ width: '100%' }}
            />
            <p style={{ fontSize: '14px', color: '#666', marginTop: '5px' }}>
              Attention score below this will trigger alerts
            </p>
          </div>

          <div style={{ marginBottom: '30px' }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: '10px', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={privacyMode}
                onChange={(e) => setPrivacyMode(e.target.checked)}
              />
              <span style={{ fontWeight: 'bold' }}>Privacy Mode</span>
            </label>
            <p style={{ fontSize: '14px', color: '#666', marginTop: '5px', marginLeft: '30px' }}>
              Process data locally without sending to server
            </p>
          </div>

          <div style={{ marginBottom: '30px' }}>
            <label style={{ display: 'flex', alignItems: 'center', gap: '10px', cursor: 'pointer' }}>
              <input
                type="checkbox"
                checked={notificationsEnabled}
                onChange={(e) => setNotificationsEnabled(e.target.checked)}
              />
              <span style={{ fontWeight: 'bold' }}>Enable Notifications</span>
            </label>
            <p style={{ fontSize: '14px', color: '#666', marginTop: '5px', marginLeft: '30px' }}>
              Receive alerts when distracted
            </p>
          </div>

          <button
            onClick={handleSave}
            style={{
              padding: '12px 24px',
              background: '#007bff',
              color: 'white',
              border: 'none',
              borderRadius: '4px',
              cursor: 'pointer',
              fontSize: '16px',
            }}
          >
            {saved ? 'Saved!' : 'Save Settings'}
          </button>
        </div>
      </div>
    </div>
  )
}

export default Settings

