// Thin fetch wrapper around the Library REST API.
const BASE = import.meta.env.VITE_API_BASE || '/api';

async function request(path, options = {}) {
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.message || `Request failed (${res.status})`);
  }
  return data;
}

export const api = {
  // Books
  listBooks: (q) => request(`/books${q ? `?q=${encodeURIComponent(q)}` : ''}`),
  addBook: (body) => request('/books', { method: 'POST', body: JSON.stringify(body) }),
  updateBook: (isbn, body) => request(`/books/${isbn}`, { method: 'PUT', body: JSON.stringify(body) }),
  deleteBook: (isbn) => request(`/books/${isbn}`, { method: 'DELETE' }),

  // Patrons
  listPatrons: () => request('/patrons'),
  addPatron: (body) => request('/patrons', { method: 'POST', body: JSON.stringify(body) }),
  updatePatron: (id, body) => request(`/patrons/${id}`, { method: 'PUT', body: JSON.stringify(body) }),
  patronHistory: (id) => request(`/patrons/${id}/history`),

  // Loans
  listLoans: () => request('/loans'),
  checkout: (isbn, patronId) =>
    request('/loans/checkout', { method: 'POST', body: JSON.stringify({ isbn, patronId }) }),
  returnLoan: (loanId) => request(`/loans/${loanId}/return`, { method: 'POST' }),
};
