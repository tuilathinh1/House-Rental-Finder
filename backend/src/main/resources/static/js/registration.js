(() => {
    const form = document.getElementById('registration-form');
    if (!form) return;
    const personal = document.getElementById('registration-personal');
    const passwordStep = document.getElementById('registration-password');
    const progress = document.getElementById('registration-progress');
    const next = document.getElementById('registration-next');
    const back = document.getElementById('registration-back');
    const submit = document.getElementById('registration-submit');
    const password = document.getElementById('password');
    const confirm = document.getElementById('confirmPassword');
    if (![personal, passwordStep, progress, next, back, submit, password, confirm].every(Boolean)) return;

    function showPasswordStep(show, focus) {
        personal.hidden = show;
        passwordStep.hidden = !show;
        next.hidden = show;
        back.hidden = !show;
        submit.hidden = !show;
        progress.hidden = false;
        progress.textContent = show ? 'Bước 2 / 2: Thiết lập mật khẩu' : 'Bước 1 / 2: Thông tin cá nhân';
        if (focus) (show ? password : personal.querySelector('input')).focus();
    }
    function checkMatch() {
        confirm.setCustomValidity(confirm.value && password.value !== confirm.value ? 'Mật khẩu xác nhận không khớp' : '');
    }
    next.addEventListener('click', () => {
        for (const field of personal.querySelectorAll('input, select')) {
            if (!field.reportValidity()) return;
        }
        showPasswordStep(true, true);
    });
    back.addEventListener('click', () => showPasswordStep(false, true));
    password.addEventListener('input', checkMatch);
    confirm.addEventListener('input', checkMatch);
    // When the server returns an error, show the step that contains it.
    showPasswordStep(!personal.querySelector('[role="alert"]') && !!passwordStep.querySelector('[role="alert"]'), false);
})();
