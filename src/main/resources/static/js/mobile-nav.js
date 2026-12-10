const toggle = document.querySelector('.mobile-nav-toggle');
const menu = document.getElementById('account-nav');
if (toggle && menu) {
    document.documentElement.classList.add('js-navigation');
    toggle.addEventListener('click', () => {
        const open = toggle.getAttribute('aria-expanded') !== 'true';
        toggle.setAttribute('aria-expanded', String(open));
        menu.dataset.open = String(open);
    });
}
