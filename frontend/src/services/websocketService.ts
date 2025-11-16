// WebSocket service using native WebSocket
// Note: For production, consider using Socket.IO or STOMP client

let monitoringSocket: WebSocket | null = null
let alertsSocket: WebSocket | null = null

export const websocketService = {
  connectMonitoring: (sessionId: number, onMessage: (data: any) => void): WebSocket => {
    if (monitoringSocket) {
      monitoringSocket.close()
    }

    const ws = new WebSocket(`ws://localhost:8080/ws/monitoring`)
    
    ws.onopen = () => {
      console.log('Monitoring WebSocket connected')
      // Subscribe to session topic
      ws.send(JSON.stringify({ type: 'subscribe', destination: `/topic/monitoring/${sessionId}` }))
    }
    
    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        onMessage(data)
      } catch (e) {
        console.error('Error parsing WebSocket message:', e)
      }
    }
    
    ws.onerror = (error) => {
      console.error('WebSocket error:', error)
    }
    
    ws.onclose = () => {
      console.log('Monitoring WebSocket closed')
    }

    monitoringSocket = ws
    return ws
  },

  connectAlerts: (userId: number, onAlert: (alert: any) => void): WebSocket => {
    if (alertsSocket) {
      alertsSocket.close()
    }

    const ws = new WebSocket(`ws://localhost:8080/ws/alerts`)
    
    ws.onopen = () => {
      console.log('Alerts WebSocket connected')
      // Subscribe to user alerts
      ws.send(JSON.stringify({ type: 'subscribe', destination: `/topic/alerts/${userId}` }))
    }
    
    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        onAlert(data)
      } catch (e) {
        console.error('Error parsing WebSocket message:', e)
      }
    }
    
    ws.onerror = (error) => {
      console.error('WebSocket error:', error)
    }
    
    ws.onclose = () => {
      console.log('Alerts WebSocket closed')
    }

    alertsSocket = ws
    return ws
  },

  disconnect: () => {
    if (monitoringSocket) {
      monitoringSocket.close()
      monitoringSocket = null
    }
    if (alertsSocket) {
      alertsSocket.close()
      alertsSocket = null
    }
  },
}

