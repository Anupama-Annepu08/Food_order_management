// ============================================
// FOODORDER - Global JavaScript
// ============================================

// ── SCROLL ANIMATIONS ──
function initScrollAnimations() {
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(el => {
      if (el.isIntersecting) el.target.classList.add('visible');
    });
  }, { threshold: 0.1 });

  document.querySelectorAll('.fade-up').forEach(el => observer.observe(el));
}

// ── TOAST NOTIFICATIONS ──
function showToast(message, type = 'default') {
  let toast = document.getElementById('global-toast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'global-toast';
    toast.className = 'toast';
    document.body.appendChild(toast);
  }
  toast.className = `toast ${type}`;
  toast.textContent = message;
  toast.classList.add('show');
  setTimeout(() => toast.classList.remove('show'), 3000);
}

// ── NAVBAR SCROLL EFFECT ──
function initNavbar() {
  const nav = document.querySelector('.navbar');
  if (!nav) return;
  window.addEventListener('scroll', () => {
    if (window.scrollY > 20) {
      nav.style.background = 'rgba(26, 15, 21, 0.85)';
    } else {
      nav.style.background = 'rgba(26, 15, 21, 0.6)';
    }
  });
}

// ── CART COUNTER (localStorage) ──
function updateCartBadge() {
  const cart = JSON.parse(localStorage.getItem('foodorder_cart') || '[]');
  const total = cart.reduce((sum, item) => sum + (item.qty || 1), 0);
  document.querySelectorAll('.cart-badge').forEach(el => {
    el.textContent = total;
    el.style.display = total > 0 ? 'flex' : 'none';
  });
}

function addToCart(id, name, price, category) {
  const cart = JSON.parse(localStorage.getItem('foodorder_cart') || '[]');
  const existing = cart.find(i => i.id === id);
  if (existing) {
    existing.qty = (existing.qty || 1) + 1;
  } else {
    cart.push({ id, name, price, category, qty: 1 });
  }
  localStorage.setItem('foodorder_cart', JSON.stringify(cart));
  updateCartBadge();
  showToast(`${name} added to cart!`, 'success');
}

function removeFromCart(id) {
  let cart = JSON.parse(localStorage.getItem('foodorder_cart') || '[]');
  cart = cart.filter(i => i.id !== id);
  localStorage.setItem('foodorder_cart', JSON.stringify(cart));
  updateCartBadge();
}

function clearCart() {
  localStorage.removeItem('foodorder_cart');
  updateCartBadge();
}

// ── FORM VALIDATION ──
function validateForm(formEl) {
  let valid = true;
  formEl.querySelectorAll('[required]').forEach(field => {
    if (!field.value.trim()) {
      field.style.borderColor = 'rgba(220,80,80,0.7)';
      valid = false;
    } else {
      field.style.borderColor = '';
    }
  });
  return valid;
}

// ── RIPPLE EFFECT ON BUTTONS ──
function initRipple() {
  document.querySelectorAll('.btn').forEach(btn => {
    btn.addEventListener('click', function(e) {
      const ripple = document.createElement('span');
      const rect = btn.getBoundingClientRect();
      ripple.style.cssText = `
        position:absolute; border-radius:50%;
        background:rgba(255,255,255,0.25);
        width:4px; height:4px;
        top:${e.clientY - rect.top}px;
        left:${e.clientX - rect.left}px;
        animation: rippleAnim 0.6s ease-out forwards;
        pointer-events:none;
      `;
      btn.style.position = 'relative';
      btn.appendChild(ripple);
      setTimeout(() => ripple.remove(), 600);
    });
  });
}

// Inject ripple keyframe
const rippleStyle = document.createElement('style');
rippleStyle.textContent = `
  @keyframes rippleAnim {
    to { transform: scale(60); opacity: 0; }
  }
`;
document.head.appendChild(rippleStyle);

// ── INIT ──
document.addEventListener('DOMContentLoaded', () => {
  initScrollAnimations();
  initNavbar();
  initRipple();
  updateCartBadge();
});
