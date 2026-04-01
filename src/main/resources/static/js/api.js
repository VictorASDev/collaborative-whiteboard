import { API_BASE } from './config.js';
import { safeJson } from './utils.js';

export async function apiGetIdeas() {
  const res = await fetch(API_BASE, { method: 'GET' });
  if (!res.ok) throw new Error(`GET /ideas failed (${res.status})`);
  return await res.json();
}

export async function apiCreateIdea(payload) {
  const res = await fetch(API_BASE, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const body = await safeJson(res);
    throw new Error(body?.message ?? `POST /ideas failed (${res.status})`);
  }
  return await res.json();
}

export async function apiUpdateIdea(id, payload) {
  const res = await fetch(`${API_BASE}/${encodeURIComponent(id)}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const body = await safeJson(res);
    throw new Error(body?.message ?? `PUT /ideas/${id} failed (${res.status})`);
  }
  return await res.json();
}

export async function apiDeleteIdea(id) {
  const res = await fetch(`${API_BASE}/${encodeURIComponent(id)}`, { method: 'DELETE' });
  if (!res.ok) {
    const body = await safeJson(res);
    throw new Error(body?.message ?? `DELETE /ideas/${id} failed (${res.status})`);
  }
}
