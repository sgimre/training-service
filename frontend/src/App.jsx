import { useState, useEffect } from 'react'

function App() {
  const [activities, setActivities] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)
  const [accessToken, setAccessToken] = useState(localStorage.getItem('strava_access_token'))
  const [clientId, setClientId] = useState('')
  const [filter, setFilter] = useState('all')

  useEffect(() => {
    // Get client ID from backend
    fetch('/api/auth/config')
      .then(res => res.json())
      .then(data => setClientId(data.clientId))
      .catch(err => console.error('Error fetching config:', err))

    // Handle OAuth callback
    const urlParams = new URLSearchParams(window.location.search)
    const code = urlParams.get('code')

    if (code) {
      exchangeToken(code)
    } else if (accessToken) {
      loadActivities()
    }
  }, [])

  const exchangeToken = async (code) => {
    try {
      const response = await fetch('/api/auth/exchange-token', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ code })
      })

      const data = await response.json()
      localStorage.setItem('strava_access_token', data.access_token)
      localStorage.setItem('strava_refresh_token', data.refresh_token)
      setAccessToken(data.access_token)

      // Clear URL parameters
      window.history.replaceState({}, document.title, window.location.pathname)

      // Sync activities
      syncActivities(data.access_token)
    } catch (err) {
      setError('Feil ved token utveksling: ' + err.message)
    }
  }

  const connectStrava = () => {
    const redirectUri = window.location.origin
    const scope = 'activity:read_all'
    const authUrl = `https://www.strava.com/oauth/authorize?client_id=${clientId}&redirect_uri=${redirectUri}&response_type=code&scope=${scope}`
    window.location.href = authUrl
  }

  const syncActivities = async (token = accessToken) => {
    setLoading(true)
    setError(null)

    try {
      const response = await fetch('/api/activities/sync', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ accessToken: token })
      })

      const data = await response.json()
      setActivities(data)
    } catch (err) {
      setError('Feil ved synkronisering: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  const loadActivities = async () => {
    setLoading(true)
    setError(null)

    try {
      const url = filter === 'all'
        ? '/api/activities'
        : `/api/activities/type/${filter}`

      const response = await fetch(url)
      const data = await response.json()
      setActivities(data)
    } catch (err) {
      setError('Feil ved lasting av aktiviteter: ' + err.message)
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    localStorage.removeItem('strava_access_token')
    localStorage.removeItem('strava_refresh_token')
    setAccessToken(null)
    setActivities([])
  }

  const formatDistance = (meters) => {
    return (meters / 1000).toFixed(2) + ' km'
  }

  const formatDuration = (seconds) => {
    const hours = Math.floor(seconds / 3600)
    const minutes = Math.floor((seconds % 3600) / 60)
    return hours > 0 ? `${hours}t ${minutes}m` : `${minutes}m`
  }

  const formatDate = (dateString) => {
    const date = new Date(dateString)
    return date.toLocaleDateString('no-NO', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  const formatPace = (speed) => {
    if (!speed || speed === 0) return 'N/A'
    const minPerKm = 1000 / (speed * 60)
    const mins = Math.floor(minPerKm)
    const secs = Math.round((minPerKm - mins) * 60)
    return `${mins}:${secs.toString().padStart(2, '0')} min/km`
  }

  useEffect(() => {
    if (accessToken) {
      loadActivities()
    }
  }, [filter])

  if (!accessToken) {
    return (
      <div className="container">
        <div className="header">
          <h1>Training Service</h1>
          <p>Hent og vis treningsdata fra Strava</p>
        </div>
        <div className="strava-login">
          <h2>Koble til Strava</h2>
          <p style={{ marginBottom: '20px', color: '#666' }}>
            Logg inn med Strava for å hente dine treningsdata
          </p>
          <button className="btn btn-primary" onClick={connectStrava}>
            Koble til Strava
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <div className="header">
        <h1>Mine Treningsøkter</h1>
        <p>Data fra Strava</p>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="sync-section">
        <button className="btn btn-primary" onClick={() => syncActivities()}>
          Synkroniser fra Strava
        </button>
        <button className="btn btn-secondary" onClick={logout}>
          Logg ut
        </button>
      </div>

      <div className="activities-container">
        <div className="filter-buttons">
          <button
            className={`btn ${filter === 'all' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setFilter('all')}
          >
            Alle
          </button>
          <button
            className={`btn ${filter === 'Run' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setFilter('Run')}
          >
            Løping
          </button>
          <button
            className={`btn ${filter === 'Ride' ? 'btn-primary' : 'btn-secondary'}`}
            onClick={() => setFilter('Ride')}
          >
            Sykling
          </button>
        </div>

        {loading ? (
          <div className="loading">Laster...</div>
        ) : (
          <div className="activities-grid">
            {activities.map(activity => (
              <div key={activity.id} className="activity-card">
                <div className="activity-header">
                  <div>
                    <div className="activity-name">{activity.name}</div>
                    <div className="activity-date">{formatDate(activity.startDate)}</div>
                  </div>
                  <span className="activity-type">{activity.type}</span>
                </div>

                <div className="activity-stats">
                  <div className="stat">
                    <div className="stat-label">Distanse</div>
                    <div className="stat-value">{formatDistance(activity.distance)}</div>
                  </div>
                  <div className="stat">
                    <div className="stat-label">Tid</div>
                    <div className="stat-value">{formatDuration(activity.movingTime)}</div>
                  </div>
                  <div className="stat">
                    <div className="stat-label">Tempo</div>
                    <div className="stat-value">{formatPace(activity.averageSpeed)}</div>
                  </div>
                  <div className="stat">
                    <div className="stat-label">Høydemeter</div>
                    <div className="stat-value">{Math.round(activity.totalElevationGain)} m</div>
                  </div>
                  {activity.averageHeartrate && (
                    <>
                      <div className="stat">
                        <div className="stat-label">Puls snitt</div>
                        <div className="stat-value">{activity.averageHeartrate} bpm</div>
                      </div>
                      <div className="stat">
                        <div className="stat-label">Puls maks</div>
                        <div className="stat-value">{activity.maxHeartrate} bpm</div>
                      </div>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}

        {!loading && activities.length === 0 && (
          <div className="loading">
            Ingen aktiviteter funnet. Klikk på "Synkroniser fra Strava" for å hente data.
          </div>
        )}
      </div>
    </div>
  )
}

export default App
