const listingForm = document.getElementById('listing-form');
if (listingForm) {
    const fields = Array.from(listingForm.querySelectorAll('[data-validate]'));
    const summary = document.getElementById('listing-validation-summary');
    const submit = listingForm.querySelector('button[type="submit"], button:not([type])');
    listingForm.noValidate = true;

    function check(field) {
        if (field.hasAttribute('data-notblank')) {
            field.setCustomValidity(field.value.trim() ? '' : `${field.dataset.label} không được để trống.`);
        }
        const v = field.validity;
        let message = '';
        if (v.customError) message = field.validationMessage;
        else if (v.valueMissing) message = `Vui lòng nhập ${field.dataset.label.toLowerCase()}.`;
        else if (v.badInput || v.stepMismatch) message = `${field.dataset.label} phải là số nguyên hợp lệ.`;
        else if (v.rangeUnderflow) message = `${field.dataset.label} phải từ ${field.min} trở lên.`;
        else if (v.rangeOverflow) message = `${field.dataset.label} không được vượt quá ${field.max}.`;
        else if (v.tooLong) message = `${field.dataset.label} quá dài.`;
        const target = document.getElementById(field.getAttribute('aria-describedby'));
        target.textContent = message;
        target.hidden = !message;
        field.setAttribute('aria-invalid', message ? 'true' : 'false');
        return !message;
    }

    fields.forEach((field) => {
        let timer;
        field.addEventListener('input', () => {
            clearTimeout(timer);
            timer = setTimeout(() => check(field), 250);
        });
        field.addEventListener('blur', () => { clearTimeout(timer); check(field); });
    });
    listingForm.addEventListener('submit', (event) => {
        if (listingForm.dataset.submitting === 'true') { event.preventDefault(); return; }
        const invalid = fields.filter((field) => !check(field));
        if (invalid.length) {
            event.preventDefault();
            summary.textContent = `Vui lòng sửa ${invalid.length} mục được đánh dấu.`;
            summary.hidden = false;
            invalid[0].focus();
            return;
        }
        summary.hidden = true;
        listingForm.dataset.submitting = 'true';
        if (submit) { submit.disabled = true; submit.textContent = 'Đang lưu...'; }
    });
    window.addEventListener('pageshow', () => {
        listingForm.dataset.submitting = 'false';
        if (submit) { submit.disabled = false; submit.textContent = 'Lưu tin'; }
    });
}
