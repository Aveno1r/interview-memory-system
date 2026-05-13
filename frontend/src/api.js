const API_BASE = '/api'

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    },
    ...options
  })

  if (!response.ok) {
    const message = await response.text()
    throw new Error(message || `请求失败：${response.status}`)
  }

  return response.json()
}

export function listCards() {
  return request('/card/list')
}

export function createCard(payload) {
  return request('/card/create', {
    method: 'POST',
    body: JSON.stringify(payload)
  })
}

export function getTodayReviews() {
  return request('/review/today')
}

export function submitReview(cardId, known) {
  return request('/review/submit', {
    method: 'POST',
    body: JSON.stringify({ cardId, known })
  })
}
