(() => {
    const card = document.querySelector('[data-count-url]');
    const badge = card && card.querySelector('.notification-badge');
    if (!badge) return;

    let stopped = false;
    let pending = false;
    async function refresh() {
        if (stopped || pending || document.hidden) return;
        pending = true;
        try {
            const response = await fetch(card.dataset.countUrl, { cache: 'no-store', credentials: 'same-origin' });
            // Expired sessions redirect to login; do not repeatedly request login HTML.
            if (response.redirected || response.status === 401 || response.status === 403) {
                stopped = true;
                return;
            }
            if (!response.ok) return;
            const data = await response.json();
            if (!Number.isSafeInteger(data.count) || data.count < 0) return;
            badge.textContent = String(data.count);
            badge.hidden = data.count === 0;
            badge.setAttribute('aria-label', `${data.count} thông báo chưa đọc`);
        } catch (_) {
            // Keep the last value when the network is temporarily unavailable.
        } finally {
            pending = false;
        }
    }
    setInterval(refresh, 15000);
    document.addEventListener('visibilitychange', () => { if (!document.hidden) refresh(); });
})();
