const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/listing-validation.js'), 'utf8');

function fixture() {
    const errors = { 'error-title': {}, 'error-area': {} };
    const summary = { hidden: true };
    const button = { disabled: false, textContent: 'Lưu tin' };
    let onSubmit, onPageShow;
    function field(id, label, value, blank, min, max) {
        return {
            id, value, min, max, dataset: { label }, attributes: {}, custom: '', focused: false,
            hasAttribute: (name) => name === 'data-notblank' && blank,
            setCustomValidity(message) { this.custom = message; },
            get validity() { return { customError: !!this.custom, valueMissing: !this.value,
                rangeUnderflow: min !== undefined && Number(this.value) < Number(min),
                rangeOverflow: max !== undefined && Number(this.value) > Number(max) }; },
            get validationMessage() { return this.custom; },
            getAttribute: () => `error-${id}`,
            setAttribute(name, val) { this.attributes[name] = val; },
            addEventListener() {},
            focus() { this.focused = true; },
        };
    }
    const title = field('title', 'Tiêu đề', '   ', true);
    const area = field('area', 'Diện tích', '0', false, '1', '100000');
    const form = {
        dataset: {}, querySelectorAll: () => [title, area], querySelector: () => button,
        addEventListener: (event, callback) => { if (event === 'submit') onSubmit = callback; },
    };
    const document = { getElementById(id) {
        if (id === 'listing-form') return form;
        if (id === 'listing-validation-summary') return summary;
        return errors[id];
    } };
    vm.runInNewContext(source, { document, window: { addEventListener: (_, cb) => { onPageShow = cb; } },
        setTimeout, clearTimeout });
    function submit() { let prevented = false; onSubmit({ preventDefault: () => { prevented = true; } }); return prevented; }
    return { form, title, area, summary, button, errors, submit, onPageShow };
}

test('invalid form is stopped with field feedback', () => {
    const f = fixture();
    assert.equal(f.form.noValidate, true);
    assert.equal(f.submit(), true);
    assert.equal(f.summary.hidden, false);
    assert.equal(f.title.focused, true);
    assert.match(f.errors['error-title'].textContent, /không được để trống/);
    assert.match(f.errors['error-area'].textContent, /từ 1 trở lên/);
    assert.equal(f.title.attributes['aria-invalid'], 'true');
});

test('valid form is sent once and reset after page restoration', () => {
    const f = fixture();
    f.title.value = 'Phòng gần trường'; f.area.value = '25';
    assert.equal(f.submit(), false);
    assert.equal(f.button.disabled, true);
    assert.equal(f.submit(), true);
    f.onPageShow();
    assert.equal(f.button.disabled, false);
    assert.equal(f.form.dataset.submitting, 'false');
});
