import { apiFetch } from './client'

export function getPlayers() {
  return apiFetch('/players')
}

export function getPlayer(id) {
  return apiFetch(`/players/${id}`)
}

export function getMyPlayers() {
  return apiFetch('/players/mine')
}

export function getPlayerGuardians(playerId) {
  return apiFetch(`/players/${playerId}/guardians`)
}

export function createPlayer(data) {
  return apiFetch('/players', { method: 'POST', body: data })
}

export function updatePlayer(id, data) {
  return apiFetch(`/players/${id}`, { method: 'PUT', body: data })
}

export function deletePlayer(id) {
  return apiFetch(`/players/${id}`, { method: 'DELETE' })
}
