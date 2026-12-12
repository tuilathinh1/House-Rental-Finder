(() => {
    const forms = Array.from(document.querySelectorAll('form[data-prevent-repeat]'));
    for (const form of forms) {
        const status = document.createElement('p');
        status.setAttribute('role', 'status');
        status.hidden = true;
        status.textContent = 'Đang gửi, vui lòng chờ...';
        form.appendChild(status);
        form.addEventListener('submit', (event) => {
            if (event.defaultPrevented) return;
            if (form.dataset.submitting === 'true') {
                event.preventDefault();
                return;
            }
            form.dataset.submitting = 'true';
            form.setAttribute('aria-busy', 'true');
            status.hidden = false;
        });
        window.addEventListener('pageshow', () => {
            form.dataset.submitting = 'false';
            form.removeAttribute('aria-busy');
            status.hidden = true;
        });
    }
})();
