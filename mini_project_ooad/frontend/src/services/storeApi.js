const BASE = 'http://localhost:8080/api'

async function call(path, method = 'GET', body = null) {
  const options = { method, headers: {} }
  if (body) {
    options.headers['Content-Type'] = 'application/x-www-form-urlencoded'
    options.body = new URLSearchParams(body).toString()
  }

  const res = await fetch(`${BASE}${path}`, options)
  const data = await res.json().catch(() => ({}))
  if (!res.ok) {
    throw new Error(data.error || 'Request failed')
  }
  return data
}

const storeApi = {
  register(name, email, password) {
    return call('/auth/register', 'POST', { name, email, password })
  },

  login(email, password, role) {
    return call('/auth/login', 'POST', { email, password, role })
  },

  listMovies() {
    return call('/movies')
  },

  listShows() {
    return call('/shows')
  },

  listSeats(showId) {
    return call(`/seats?showId=${encodeURIComponent(showId)}`)
  },

  createBooking({ userId, showId, seatIds, cardNumber, cvv, promoCode }) {
    return call('/bookings/create', 'POST', {
      userId,
      showId,
      seatIds: seatIds.join(','),
      cardNumber,
      cvv,
      promoCode
    })
  },

  listBookings(userId) {
    return call(`/bookings?userId=${encodeURIComponent(userId)}`)
  },

  cancelBooking(userId, bookingId) {
    return call('/bookings/cancel', 'POST', { userId, bookingId })
  },

  adminAddMovie(movie) {
    return call('/admin/movies/add', 'POST', {
      id: movie.id,
      title: movie.title,
      durationInMinutes: String(movie.durationInMinutes)
    })
  },

  adminRemoveMovie(movieId) {
    return call('/admin/movies/remove', 'POST', { movieId })
  },

  adminAddShow(show) {
    return call('/admin/shows/add', 'POST', {
      id: show.id,
      movieId: show.movieId,
      screen: show.screen,
      startTime: show.startTime,
      pricingType: show.pricingType
    })
  },

  adminRemoveShow(showId) {
    return call('/admin/shows/remove', 'POST', { showId })
  },

  adminCustomers() {
    return call('/admin/customers')
  },

  adminSetBlock(email, blocked) {
    return call('/admin/customers/block', 'POST', { email, blocked: String(blocked) })
  }
}

export default storeApi
