// Shared frontend utilities used by every standalone HTML page.
export const API = `http://${window.location.hostname || 'localhost'}:8080/api`;
export const state = { user: null, cart: loadCart(), products: [], noticeTimer: null };
export const money = n => `₹${Number(n || 0).toFixed(2)}`;
export const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
export function pageHref(page) {
  const nested = window.location.pathname.includes('/pages/');
  if (page === 'index.html') return nested ? '../index.html' : 'index.html';
  return nested ? page : `pages/${page}`;
}
export const getCartQty = () => state.cart.reduce((sum, item) => sum + item.quantity, 0);
export const cartTotal = () => state.cart.reduce((sum, item) => sum + item.price * item.quantity, 0);
function loadCart() { try { return JSON.parse(localStorage.getItem('maisonCart') || '[]'); } catch { return []; } }
export function saveCart() { localStorage.setItem('maisonCart', JSON.stringify(state.cart)); }
export async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, { credentials: 'include', headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }, ...options });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || `Request failed (${response.status})`);
  return data;
}
export function toast(message, bad = false) {
  const el = document.getElementById('notice'); if (!el) return;
  el.textContent = message; el.className = bad ? 'notice error' : 'notice'; el.hidden = false;
  clearTimeout(state.noticeTimer); state.noticeTimer = setTimeout(() => el.hidden = true, 3200);
}
export function syncNav() {
  const count = document.getElementById('cartCount'); if (count) count.textContent = getCartQty();
  document.querySelectorAll('[data-auth-only]').forEach(x => x.hidden = !state.user || state.user.role !== 'CUSTOMER');
  document.querySelectorAll('[data-admin-only]').forEach(x => x.hidden = !state.user || state.user.role !== 'ADMIN');
  document.querySelectorAll('[data-guest-only]').forEach(x => x.hidden = !!state.user);
  const logout = document.getElementById('logoutBtn'); if (logout) logout.hidden = !state.user;
}
export function heading(kicker, title, sub = '', action = '') { return `<div class="page-heading"><div><div class="eyebrow">${kicker}</div><h1>${title}</h1><p>${sub}</p></div>${action}</div>`; }
export async function initializePage() {
  const year = document.getElementById('year'); if (year) year.textContent = new Date().getFullYear();
  const toggle = document.getElementById('mobileToggle');
  if (toggle) toggle.onclick = () => document.getElementById('mainNav').classList.toggle('open');
  const logout = document.getElementById('logoutBtn');
  if (logout) logout.onclick = async () => { try { await request('/auth/logout', { method: 'POST' }); } catch (e) { toast(e.message, true); } finally { state.user = null; state.cart = []; saveCart(); syncNav(); window.location.href = pageHref('index.html'); } };
  try { state.user = await request('/auth/me'); } catch { state.user = null; }
  syncNav();
}
export function requireCustomer() { if (!state.user) { toast('Please sign in first.', true); window.location.href = pageHref('login.html'); return false; } return true; }
export function requireAdmin() { if (!state.user || state.user.role !== 'ADMIN') { toast('Admin access required.', true); window.location.href = pageHref('login.html'); return false; } return true; }
