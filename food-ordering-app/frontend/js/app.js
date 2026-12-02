// Match the hostname used by VS Code Live Server (localhost or 127.0.0.1).
// Spring Boot runs separately on port 8080.
const API = `http://${window.location.hostname || 'localhost'}:8080/api`;
const app = document.getElementById('app');
const state = { user: null, products: [], cart: [], noticeTimer: null };
const money = n => `₹${Number(n || 0).toFixed(2)}`;
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const getCartQty = () => state.cart.reduce((sum, x) => sum + x.quantity, 0);
const cartTotal = () => state.cart.reduce((sum, x) => sum + x.price * x.quantity, 0);

async function request(path, options = {}) {
  const response = await fetch(`${API}${path}`, {
    credentials: 'include',
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || `Request failed (${response.status})`);
  return data;
}
function toast(message, bad = false) {
  const el = document.getElementById('notice'); el.textContent = message;
  el.className = bad ? 'notice error' : 'notice'; el.hidden = false;
  clearTimeout(state.noticeTimer); state.noticeTimer = setTimeout(() => el.hidden = true, 3200);
}
function syncNav() {
  document.getElementById('cartCount').textContent = getCartQty();
  document.querySelectorAll('[data-auth-only]').forEach(x => x.hidden = !state.user || state.user.role !== 'CUSTOMER');
  document.querySelectorAll('[data-admin-only]').forEach(x => x.hidden = !state.user || state.user.role !== 'ADMIN');
  document.querySelectorAll('[data-guest-only]').forEach(x => x.hidden = !!state.user);
  document.getElementById('logoutBtn').hidden = !state.user;
}
function go(hash) { location.hash = hash }
function heading(kicker, title, sub = '', action = '') { return `<div class="page-heading"><div><div class="eyebrow">${kicker}</div><h1>${title}</h1><p>${sub}</p></div>${action}</div>` }
function home() {
  app.innerHTML = `<section class="hero"><div class="hero-copy"><div class="eyebrow light">THE ART OF EVERYDAY DINING</div><h1>Exceptional taste.<br><em>Effortless</em> ordering.</h1><p>Discover thoughtfully prepared favourites and enjoy a little restaurant magic, wherever you are.</p><div class="hero-actions"><a class="button gold-button" href="#menu">Explore the menu →</a><a class="button ghost-button" href="${state.user ? '#menu' : '#register'}">${state.user ? 'Order now' : 'Become a guest'}</a></div><div class="hero-foot">✦ FRESHLY PREPARED　 ✦ MADE WITH CARE　 ✦ ALWAYS DELICIOUS</div></div></section>
 <section class="intro-section"><div><div class="eyebrow">THE MAISON EXPERIENCE</div><h2>A lovely meal is<br>never just a meal.</h2></div><p>From the first look at the menu to the last bite, we make every step simple, warm and memorable.</p></section>
 <section class="feature-grid"><article><b>✦</b><h3>Thoughtful selection</h3><p>Explore a handpicked menu of satisfying favourites.</p></article><article><b>♧</b><h3>Easy ordering</h3><p>Add multiple dishes to your cart and check out when you're ready.</p></article><article><b>⌁</b><h3>Your orders, in view</h3><p>Review order history, follow order status and print receipts.</p></article></section>`;
}
async function loadProducts() {
  try { state.products = await request('/products'); renderMenu() } catch (e) { app.innerHTML = `<div class="empty"><h2>Could not load menu</h2><p>${esc(e.message)}</p><p>Make sure the backend is running on port 8080.</p></div>` }
}
function renderMenu() {
  app.innerHTML = heading('FRESH FROM OUR KITCHEN', 'The menu', 'Choose your favourites. Add as many dishes as you like.', `<a class="button dark-button" href="#cart">View cart (${getCartQty()})</a>`) +
    (state.products.length ? `<div class="menu-grid">${state.products.map((p, i) => `<article class="dish-card"><div class="dish-visual dish-${i % 4}"><span>${['✦', '❋', '◈', '✧'][i % 4]}</span><small>${esc(p.type)}</small></div><div class="dish-info"><div class="dish-category">${esc(p.type)}</div><h3>${esc(p.name)}</h3><p>${esc(p.description || 'Prepared with care. A delicious choice for any time of day.')}</p><div class="dish-bottom"><strong>${money(p.cost)}</strong><button class="add-btn" data-add="${p.id}">＋ Add to cart</button></div></div></article>`).join('')}</div>` : `<div class="empty"><h2>Our menu is being refreshed</h2><p>Please check back soon.</p></div>`);
  app.querySelectorAll('[data-add]').forEach(btn => btn.addEventListener('click', () => addToCart(Number(btn.dataset.add))));
}
function addToCart(id) {
  const p = state.products.find(x => x.id === id); if (!p) return;
  const found = state.cart.find(x => x.productId === id);
  if (found) found.quantity += 1; else state.cart.push({ productId: p.id, name: p.name, price: Number(p.cost), quantity: 1 });
  syncNav(); toast(`${p.name} added to cart. You can keep shopping.`);
}
function updateQty(id, qty) {
  const item = state.cart.find(x => x.productId === id); if (!item) return;
  if (qty <= 0) state.cart = state.cart.filter(x => x.productId !== id); else item.quantity = Math.min(50, qty);
  syncNav(); renderCart();
}
function renderCart() {
  app.innerHTML = heading('YOUR SELECTION', 'Your cart', 'Review your items before placing your order.', `<a class="button dark-button" href="#menu">＋ Continue shopping</a>`);
  if (!state.cart.length) { app.innerHTML += `<div class="empty"><h2>Your cart is empty</h2><p>Explore the menu and add dishes. You will return here when you're ready.</p><a class="button gold-button" href="#menu">Browse menu</a></div>`; return }
  app.innerHTML += `<div class="cart-layout"><section class="table-card"><table><thead><tr><th>Item</th><th>Price</th><th>Quantity</th><th>Subtotal</th><th></th></tr></thead><tbody>${state.cart.map(x => `<tr><td><strong>${esc(x.name)}</strong></td><td>${money(x.price)}</td><td><div class="qty-control"><button data-dec="${x.productId}">−</button><span>${x.quantity}</span><button data-inc="${x.productId}">+</button></div></td><td>${money(x.price * x.quantity)}</td><td><button class="remove-btn" data-remove="${x.productId}">Remove</button></td></tr>`).join('')}</tbody></table></section><aside class="summary-card"><div class="eyebrow">ORDER SUMMARY</div><h2>Ready when you are</h2><div class="summary-line"><span>Items (${getCartQty()})</span><strong>${money(cartTotal())}</strong></div><div class="summary-line total"><span>Total</span><strong>${money(cartTotal())}</strong></div><button id="checkoutBtn" class="button gold-button full">Proceed to billing →</button><p class="small-note">Your order is created only after you confirm checkout.</p></aside></div>`;
  app.querySelectorAll('[data-inc]').forEach(b => b.onclick = () => { const x = state.cart.find(i => i.productId === Number(b.dataset.inc)); updateQty(x.productId, x.quantity + 1) });
  app.querySelectorAll('[data-dec]').forEach(b => b.onclick = () => { const x = state.cart.find(i => i.productId === Number(b.dataset.dec)); updateQty(x.productId, x.quantity - 1) });
  app.querySelectorAll('[data-remove]').forEach(b => b.onclick = () => updateQty(Number(b.dataset.remove), 0));
  document.getElementById('checkoutBtn').onclick = checkout;
}
async function checkout() {
  if (!state.user) { toast('Please sign in before checkout.', true); go('#login'); return }
  if (!state.cart.length) return;
  const btn = document.getElementById('checkoutBtn'); btn.disabled = true; btn.textContent = 'Placing order…';
  try {
    const order = await request('/orders', { method: 'POST', body: JSON.stringify({ items: state.cart.map(x => ({ productId: x.productId, quantity: x.quantity })) }) });
    state.cart = []; syncNav(); go(`#bill/${order.id}`);
  } catch (e) { toast(e.message, true); btn.disabled = false; btn.textContent = 'Proceed to billing →' }
}
function authForm(register = false) {
  app.innerHTML = `<section class="auth-card"><div class="auth-heading"><div class="eyebrow">${register ? 'BECOME A GUEST' : 'WELCOME BACK'}</div><h1>${register ? 'Create account' : 'Sign in'}</h1><p>${register ? 'A few details and you are ready to order.' : 'Your favourite table is just a moment away.'}</p></div><form id="authForm" class="form">${register ? `<label>Full name<input name="name" required maxlength="100"></label>` : ''}<label>Email address<input name="email" type="email" required></label>${register ? `<label>Phone number<input name="phone" type="tel"></label>` : ''}<label>Password<input name="password" type="password" minlength="${register ? 6 : 1}" required></label><button class="button gold-button full">${register ? 'Create my account' : 'Sign in'} →</button></form><p class="auth-foot">${register ? 'Already registered? <a href="#login">Sign in</a>' : 'New to Maison? <a href="#register">Create an account</a>'}</p></section>`;
  document.getElementById('authForm').onsubmit = async e => { e.preventDefault(); const body = Object.fromEntries(new FormData(e.target)); try { if (register) { await request('/auth/register', { method: 'POST', body: JSON.stringify(body) }); toast('Account created. Please sign in.'); go('#login') } else { state.user = await request('/auth/login', { method: 'POST', body: JSON.stringify(body) }); syncNav(); toast('Welcome back.'); go(state.user.role === 'ADMIN' ? '#admin' : '#menu') } } catch (x) { toast(x.message, true) } };
}
async function orders() {
  if (!state.user) { go('#login'); return }
  app.innerHTML = heading('YOUR DINING HISTORY', 'My orders', 'Every Maison order, together in one place.');
  try { const list = await request('/orders/mine'); app.innerHTML += list.length ? `<div class="table-card"><table><thead><tr><th>Order</th><th>Date</th><th>Total</th><th>Status</th><th>Receipt</th></tr></thead><tbody>${list.map(o => `<tr><td>#${o.id}</td><td>${new Date(o.orderedAt).toLocaleString()}</td><td>${money(o.total)}</td><td><span class="status">${esc(o.status)}</span></td><td><a class="text-link" href="#bill/${o.id}">View bill →</a></td></tr>`).join('')}</tbody></table></div>` : `<div class="empty"><h2>No orders yet</h2><a class="button gold-button" href="#menu">Explore menu</a></div>` } catch (e) { app.innerHTML += `<div class="alert">${esc(e.message)}</div>` }
}
async function bill(id) {
  try { const o = await request(`/orders/${id}`); app.innerHTML = `<section class="receipt"><div class="receipt-head"><div><div class="eyebrow">THANK YOU FOR DINING WITH US</div><h2>Maison <i>Dining</i></h2><p>Order receipt</p></div><div class="receipt-number"><small>ORDER NUMBER</small><strong>#${o.id}</strong><span class="status">${esc(o.status)}</span></div></div><div class="receipt-meta"><div><small>GUEST</small><strong>${esc(o.customer.name)}</strong></div><div><small>ORDER DATE</small><strong>${new Date(o.orderedAt).toLocaleString()}</strong></div></div><div class="table-card"><table><thead><tr><th>Item</th><th>Price</th><th>Qty</th><th>Amount</th></tr></thead><tbody>${o.items.map(i => `<tr><td>${esc(i.productName)}</td><td>${money(i.unitPrice)}</td><td>${i.quantity}</td><td>${money(i.lineTotal)}</td></tr>`).join('')}</tbody></table></div><div class="receipt-total"><span>Total</span><strong>${money(o.total)}</strong></div><div class="actions no-print"><button class="button gold-button" onclick="window.print()">Print receipt</button><a class="button dark-button" href="#orders">My orders</a><a class="button outline-button" href="#menu">Order more</a></div></section>` } catch (e) { app.innerHTML = `<div class="alert">${esc(e.message)}</div>` }
}
async function admin() {
  if (!state.user || state.user.role !== 'ADMIN') { toast('Admin access required.', true); go('#login'); return }
  app.innerHTML = heading('MAISON MANAGEMENT', 'Dashboard', 'Manage your menu, customers and incoming orders.', `<button class="button gold-button" id="newProduct">＋ Add food item</button>`);
  try {
    const d = await request('/admin/dashboard'); app.innerHTML += `<div class="stats-grid"><div class="stat-card"><span>Menu items</span><strong>${d.products.length}</strong></div><div class="stat-card"><span>Customers</span><strong>${d.users.length}</strong></div><div class="stat-card"><span>Orders received</span><strong>${d.orders.length}</strong></div></div><section class="admin-section"><h2>Food items</h2><div class="table-card"><table><thead><tr><th>Name</th><th>Category</th><th>Price</th><th>Actions</th></tr></thead><tbody>${d.products.map(p => `<tr><td>${esc(p.name)}</td><td>${esc(p.type)}</td><td>${money(p.cost)}</td><td><button class="small-button" data-edit="${p.id}">Edit</button> <button class="small-button danger" data-delete="${p.id}">Delete</button></td></tr>`).join('')}</tbody></table></div></section><section class="admin-section"><h2>Customers</h2><div class="table-card"><table><thead><tr><th>Name</th><th>Email</th><th>Phone</th></tr></thead><tbody>${d.users.map(u => `<tr><td>${esc(u.name)}</td><td>${esc(u.email)}</td><td>${esc(u.phone || '—')}</td></tr>`).join('')}</tbody></table></div></section><section class="admin-section"><h2>All orders</h2><div class="table-card"><table><thead><tr><th>Order</th><th>Customer</th><th>Total</th><th>Status</th><th>Update</th></tr></thead><tbody>${d.orders.map(o => `<tr><td>#${o.id}</td><td>${esc(o.customer.name)}</td><td>${money(o.total)}</td><td>${esc(o.status)}</td><td><select data-status="${o.id}"><option ${o.status === 'PLACED' ? 'selected' : ''}>PLACED</option><option ${o.status === 'PREPARING' ? 'selected' : ''}>PREPARING</option><option ${o.status === 'COMPLETED' ? 'selected' : ''}>COMPLETED</option><option ${o.status === 'CANCELLED' ? 'selected' : ''}>CANCELLED</option></select></td></tr>`).join('')}</tbody></table></div></section>`;
    document.getElementById('newProduct').onclick = () => productForm();
    app.querySelectorAll('[data-edit]').forEach(b => b.onclick = () => productForm(d.products.find(p => p.id === Number(b.dataset.edit))));
    app.querySelectorAll('[data-delete]').forEach(b => b.onclick = async () => { if (confirm('Delete this food item?')) { try { await request(`/admin/products/${b.dataset.delete}`, { method: 'DELETE' }); admin() } catch (e) { toast(e.message, true) } } });
    app.querySelectorAll('[data-status]').forEach(s => s.onchange = async () => { try { await request(`/admin/orders/${s.dataset.status}/status`, { method: 'PUT', body: JSON.stringify({ status: s.value }) }); toast('Order status updated.') } catch (e) { toast(e.message, true) } });
  } catch (e) { app.innerHTML += `<div class="alert">${esc(e.message)}</div>` }
}
function productForm(p = null) {
  const modal = document.createElement('div'); modal.className = 'modal-backdrop'; modal.innerHTML = `<form class="edit-modal"><button type="button" class="modal-close">×</button><div class="eyebrow">MENU MANAGEMENT</div><h2>${p ? 'Edit food item' : 'Add food item'}</h2><label>Food name<input name="name" required value="${esc(p?.name || '')}"></label><label>Category<input name="type" required value="${esc(p?.type || '')}"></label><label>Price<input name="cost" type="number" min="1" step=".01" required value="${esc(p?.cost || '')}"></label><label>Description<textarea name="description">${esc(p?.description || '')}</textarea></label><button class="button gold-button full">Save food item</button></form>`;
  document.body.appendChild(modal); modal.querySelector('.modal-close').onclick = () => modal.remove();
  modal.querySelector('form').onsubmit = async e => { e.preventDefault(); const body = Object.fromEntries(new FormData(e.target)); try { await request(p ? `/admin/products/${p.id}` : '/admin/products', { method: p ? 'PUT' : 'POST', body: JSON.stringify(body) }); modal.remove(); admin(); toast('Food item saved.') } catch (x) { toast(x.message, true) } };
}
function render() {
  syncNav(); const parts = location.hash.slice(1).split('/'); const route = parts[0] || 'home';
  if (route === 'home') home(); else if (route === 'menu') loadProducts(); else if (route === 'cart') renderCart(); else if (route === 'login') authForm(false); else if (route === 'register') authForm(true); else if (route === 'orders') orders(); else if (route === 'bill') bill(parts[1]); else if (route === 'admin') admin(); else home();
  document.getElementById('mainNav').classList.remove('open');
}
document.getElementById('logoutBtn').onclick = async () => { try { await request('/auth/logout', { method: 'POST' }) } finally { state.user = null; state.cart = []; syncNav(); go('#home') } };
document.getElementById('mobileToggle').onclick = () => document.getElementById('mainNav').classList.toggle('open');
window.addEventListener('hashchange', render);
document.getElementById('year').textContent = new Date().getFullYear();
(async () => { try { state.user = await request('/auth/me') } catch { } render() })();
