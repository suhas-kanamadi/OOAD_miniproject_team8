import { useEffect, useState } from 'react'
import storeApi from './services/storeApi'

const ROLES = { CUSTOMER: 'CUSTOMER', ADMIN: 'ADMIN' }

function App() {
  const [user, setUser] = useState(null)

  if (!user) return <AuthScreen onLogin={setUser} />
  if (user.role === ROLES.ADMIN) return <AdminScreen user={user} onLogout={() => setUser(null)} />
  return <CustomerScreen user={user} onLogout={() => setUser(null)} />
}

function AuthScreen({ onLogin }) {
  const [register, setRegister] = useState({ name: '', email: '', password: '' })
  const [login, setLogin] = useState({ email: '', password: '', role: ROLES.CUSTOMER })

  return (
    <div className="page auth-bg">
      <div className="auth-shell glass">
        <div className="hero"><h1>CineVerse</h1><p>React + Java API booking platform</p></div>
        <div className="auth-grid">
          <div className="panel">
            <h3>Create Account</h3>
            <input placeholder="Name" value={register.name} onChange={e => setRegister({ ...register, name: e.target.value })} />
            <input placeholder="Email" value={register.email} onChange={e => setRegister({ ...register, email: e.target.value })} />
            <input type="password" placeholder="Password" value={register.password} onChange={e => setRegister({ ...register, password: e.target.value })} />
            <button className="btn primary" onClick={async () => {
              try {
                const u = await storeApi.register(register.name, register.email, register.password)
                alert(`Registered: ${u.id}`)
                setRegister({ name: '', email: '', password: '' })
              } catch (err) {
                alert(err.message)
              }
            }}>Register</button>
          </div>
          <div className="panel">
            <h3>Login</h3>
            <input placeholder="Email" value={login.email} onChange={e => setLogin({ ...login, email: e.target.value })} />
            <input type="password" placeholder="Password" value={login.password} onChange={e => setLogin({ ...login, password: e.target.value })} />
            <select value={login.role} onChange={e => setLogin({ ...login, role: e.target.value })}>
              <option value={ROLES.CUSTOMER}>Customer</option>
              <option value={ROLES.ADMIN}>Admin</option>
            </select>
            <button className="btn accent" onClick={async () => {
              try {
                const u = await storeApi.login(login.email, login.password, login.role)
                onLogin(u)
              } catch (err) {
                alert(err.message)
              }
            }}>Enter Dashboard</button>
            <small>Admin: admin@movie.com / admin123</small>
          </div>
        </div>
      </div>
    </div>
  )
}

function CustomerScreen({ user, onLogout }) {
  const [view, setView] = useState('movies')
  const [movies, setMovies] = useState([])
  const [shows, setShows] = useState([])
  const [seats, setSeats] = useState([])
  const [bookings, setBookings] = useState([])
  const [selectedShow, setSelectedShow] = useState('')
  const [selectedSeats, setSelectedSeats] = useState([])
  const [payment, setPayment] = useState({ cardNumber: '', cvv: '', promoCode: '' })

  const loadAll = async () => {
    const [m, s, b] = await Promise.all([
      storeApi.listMovies(),
      storeApi.listShows(),
      storeApi.listBookings(user.id)
    ])
    setMovies(m)
    setShows(s)
    setBookings(b)
  }

  useEffect(() => {
    loadAll().catch(err => alert(err.message))
  }, [])

  useEffect(() => {
    if (!selectedShow) {
      setSeats([])
      return
    }
    storeApi.listSeats(selectedShow).then(setSeats).catch(err => alert(err.message))
  }, [selectedShow])

  return (
    <div className="page customer-bg">
      <DashboardLayout
        title="Customer Dashboard"
        subtitle={user.email}
        nav={[{ key: 'movies', label: 'Movies' }, { key: 'book', label: 'Book Tickets' }, { key: 'bookings', label: 'My Bookings' }]}
        active={view}
        onSelect={setView}
        onLogout={onLogout}
      >
        {view === 'movies' && <section className="panel"><h3>Now Showing</h3><DataTable headers={['Movie ID', 'Title', 'Duration']} rows={movies.map(m => [m.id, m.title, `${m.durationInMinutes} min`])} /></section>}

        {view === 'book' && (
          <section className="panel">
            <h3>Create Booking</h3>
            <div className="form-grid-3">
              <select value={selectedShow} onChange={e => { setSelectedShow(e.target.value); setSelectedSeats([]) }}>
                <option value="">Select Show</option>
                {shows.map(show => <option key={show.id} value={show.id}>{show.id} | {show.movieTitle} | {show.city} | {new Date(show.startTime).toLocaleString()}</option>)}
              </select>
              <input placeholder="Card Number" value={payment.cardNumber} onChange={e => setPayment({ ...payment, cardNumber: e.target.value })} />
              <input placeholder="CVV" value={payment.cvv} onChange={e => setPayment({ ...payment, cvv: e.target.value })} />
            </div>
            <div className="form-grid-2">
              <input placeholder="Promo (DISC10 / FLAT50)" value={payment.promoCode} onChange={e => setPayment({ ...payment, promoCode: e.target.value })} />
              <button className="btn accent" onClick={async () => {
                try {
                  const booking = await storeApi.createBooking({ userId: user.id, showId: selectedShow, seatIds: selectedSeats, ...payment })
                  alert(`Booked ${booking.id} | Rs ${booking.totalAmount}`)
                  setSelectedSeats([])
                  await loadAll()
                  const refreshedSeats = await storeApi.listSeats(selectedShow)
                  setSeats(refreshedSeats)
                } catch (err) {
                  alert(err.message)
                }
              }}>Confirm Booking</button>
            </div>
            <div className="seat-grid">
              {seats.map(seat => (
                <label key={seat.id} className={`seat-chip ${selectedSeats.includes(seat.id) ? 'selected' : ''}`}>
                  <input type="checkbox" checked={selectedSeats.includes(seat.id)} onChange={e => e.target.checked ? setSelectedSeats([...selectedSeats, seat.id]) : setSelectedSeats(selectedSeats.filter(s => s !== seat.id))} />
                  {seat.id.split('-').slice(-2).join('-')} ({seat.type})
                </label>
              ))}
            </div>
          </section>
        )}

        {view === 'bookings' && (
          <section className="panel">
            <h3>My Bookings</h3>
            <DataTable
              headers={['Booking ID', 'Movie', 'Seats', 'Amount', 'State', 'Action']}
              rows={bookings.map(b => [
                b.id,
                b.movieTitle,
                (b.seats || []).join(', '),
                `Rs ${b.totalAmount}`,
                b.state,
                <button className="btn small" disabled={b.state === 'CANCELLED'} onClick={async () => {
                  try {
                    await storeApi.cancelBooking(user.id, b.id)
                    await loadAll()
                    if (selectedShow) setSeats(await storeApi.listSeats(selectedShow))
                  } catch (err) {
                    alert(err.message)
                  }
                }}>Cancel</button>
              ])}
            />
          </section>
        )}
      </DashboardLayout>
    </div>
  )
}

function AdminScreen({ user, onLogout }) {
  const [view, setView] = useState('movies')
  const [movies, setMovies] = useState([])
  const [shows, setShows] = useState([])
  const [customers, setCustomers] = useState([])

  const [newMovie, setNewMovie] = useState({ id: '', title: '', durationInMinutes: 120 })
  const [newShow, setNewShow] = useState({ id: '', movieId: 'MOV-1', screen: 'SCR-1', startTime: new Date(Date.now() + 2 * 3600000).toISOString().slice(0, 16), pricingType: 'WEEKDAY' })

  const loadAll = async () => {
    const [m, s, c] = await Promise.all([storeApi.listMovies(), storeApi.listShows(), storeApi.adminCustomers()])
    setMovies(m)
    setShows(s)
    setCustomers(c)
    if (m.length && !m.some(mm => mm.id === newShow.movieId)) {
      setNewShow(prev => ({ ...prev, movieId: m[0].id }))
    }
  }

  useEffect(() => {
    loadAll().catch(err => alert(err.message))
  }, [])

  return (
    <div className="page admin-bg">
      <DashboardLayout
        title="Admin Control Room"
        subtitle={user.email}
        nav={[{ key: 'movies', label: 'Manage Movies' }, { key: 'shows', label: 'Manage Shows' }, { key: 'customers', label: 'Customers' }]}
        active={view}
        onSelect={setView}
        onLogout={onLogout}
      >
        {view === 'movies' && (
          <section className="panel">
            <h3>Movie Management</h3>
            <div className="form-grid-4">
              <input placeholder="Movie ID" value={newMovie.id} onChange={e => setNewMovie({ ...newMovie, id: e.target.value })} />
              <input placeholder="Title" value={newMovie.title} onChange={e => setNewMovie({ ...newMovie, title: e.target.value })} />
              <input type="number" placeholder="Duration" value={newMovie.durationInMinutes} onChange={e => setNewMovie({ ...newMovie, durationInMinutes: Number(e.target.value) })} />
              <button className="btn accent" onClick={async () => {
                try {
                  await storeApi.adminAddMovie(newMovie)
                  setNewMovie({ id: '', title: '', durationInMinutes: 120 })
                  await loadAll()
                } catch (err) {
                  alert(err.message)
                }
              }}>Add Movie</button>
            </div>
            <DataTable headers={['Movie ID', 'Title', 'Duration', 'Action']} rows={movies.map(m => [m.id, m.title, `${m.durationInMinutes} min`, <button className="btn small" onClick={async () => { await storeApi.adminRemoveMovie(m.id); await loadAll() }}>Remove</button>])} />
          </section>
        )}

        {view === 'shows' && (
          <section className="panel">
            <h3>Show Management</h3>
            <div className="form-grid-4">
              <input placeholder="Show ID" value={newShow.id} onChange={e => setNewShow({ ...newShow, id: e.target.value })} />
              <select value={newShow.movieId} onChange={e => setNewShow({ ...newShow, movieId: e.target.value })}>{movies.map(m => <option key={m.id} value={m.id}>{m.id}</option>)}</select>
              <input placeholder="Screen" value={newShow.screen} onChange={e => setNewShow({ ...newShow, screen: e.target.value })} />
              <input type="datetime-local" value={newShow.startTime} onChange={e => setNewShow({ ...newShow, startTime: e.target.value })} />
            </div>
            <div className="form-grid-2">
              <select value={newShow.pricingType} onChange={e => setNewShow({ ...newShow, pricingType: e.target.value })}>
                <option value="WEEKDAY">WEEKDAY</option>
                <option value="WEEKEND">WEEKEND</option>
              </select>
              <button className="btn accent" onClick={async () => {
                try {
                  await storeApi.adminAddShow({ ...newShow, startTime: new Date(newShow.startTime).toISOString() })
                  setNewShow(prev => ({ ...prev, id: '' }))
                  await loadAll()
                } catch (err) {
                  alert(err.message)
                }
              }}>Add Show</button>
            </div>
            <DataTable headers={['Show ID', 'Movie', 'Cinema', 'City', 'Start', 'Action']} rows={shows.map(s => [s.id, s.movieTitle, s.cinema, s.city, new Date(s.startTime).toLocaleString(), <button className="btn small" onClick={async () => { await storeApi.adminRemoveShow(s.id); await loadAll() }}>Remove</button>])} />
          </section>
        )}

        {view === 'customers' && (
          <section className="panel">
            <h3>Customer Controls</h3>
            <DataTable headers={['User ID', 'Email', 'Blocked', 'Actions']} rows={customers.map(c => [c.id, c.email, c.blocked ? 'YES' : 'NO', <div className="inline-actions"><button className="btn small" onClick={async () => { await storeApi.adminSetBlock(c.email, true); await loadAll() }}>Block</button><button className="btn small" onClick={async () => { await storeApi.adminSetBlock(c.email, false); await loadAll() }}>Unblock</button></div>])} />
          </section>
        )}
      </DashboardLayout>
    </div>
  )
}

function DashboardLayout({ title, subtitle, nav, active, onSelect, onLogout, children }) {
  return (
    <div className="layout-shell">
      <header className="topbar glass">
        <div><h2>{title}</h2><p>{subtitle}</p></div>
        <button className="btn" onClick={onLogout}>Logout</button>
      </header>
      <div className="layout-body">
        <aside className="sidebar glass">{nav.map(item => <button key={item.key} className={`nav-btn ${active === item.key ? 'active' : ''}`} onClick={() => onSelect(item.key)}>{item.label}</button>)}</aside>
        <main className="content glass">{children}</main>
      </div>
    </div>
  )
}

function DataTable({ headers, rows }) {
  return (
    <div className="table-wrap">
      <table>
        <thead><tr>{headers.map(h => <th key={h}>{h}</th>)}</tr></thead>
        <tbody>{rows.map((row, idx) => <tr key={idx}>{row.map((cell, cidx) => <td key={`${idx}-${cidx}`}>{cell}</td>)}</tr>)}</tbody>
      </table>
    </div>
  )
}

export default App
