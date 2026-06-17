// src/services/api.js
const BASE = '/api';

export async function getRecommendations({ category, query, previous, top = 6 }) {
  const params = new URLSearchParams();
  if (category) params.append('category', category);
  if (query)    params.append('query', query);
  if (previous) params.append('previous', previous);
  params.append('top', top);
  const res = await fetch(`${BASE}/recommend?${params}`);
  if (!res.ok) throw new Error('Falha ao buscar recomendações');
  return res.json();
}

export async function getAllPictograms() {
  const res = await fetch(`${BASE}/pictograms`);
  if (!res.ok) throw new Error('Falha ao carregar pictogramas');
  return res.json();
}

export async function registerUsage(selected, previous) {
  await fetch(`${BASE}/usage`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ selected, previous }),
  });
}

export async function getTopUsed() {
  const res = await fetch(`${BASE}/history/top`);
  if (!res.ok) throw new Error('Falha ao buscar histórico');
  return res.json();
}

export async function getContext() {
  const res = await fetch(`${BASE}/context`);
  if (!res.ok) throw new Error('Falha ao buscar contexto');
  return res.json();
}

export async function createPictogram(data) {
  const res = await fetch(`${BASE}/pictograms`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Falha ao criar pictograma');
  return res.json();
}

export async function deletePictogram(id) {
  await fetch(`${BASE}/pictograms/${id}`, { method: 'DELETE' });
}
