const {test} = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/registration.js'), 'utf8');

function fixture({personalError = false, passwordError = false} = {}) {
    const make = () => ({hidden: false, callbacks: {}, focused: false,
        addEventListener(name, cb) { this.callbacks[name] = cb; }, focus() { this.focused = true; }});
    const first = {...make(), valid: true, reportValidity() { return this.valid; }};
    const personal = {...make(), querySelector(q) { return q === 'input' ? first : personalError ? {} : null; },
        querySelectorAll() { return [first]; }};
    const passwordStep = {...make(), querySelector() { return passwordError ? {} : null; }};
    const password = {...make(), value: ''};
    const confirm = {...make(), value: '', setCustomValidity(value) { this.error = value; }};
    const progress = make(), next = make(), back = make(), submit = make();
    const elements = {'registration-form': {}, 'registration-personal': personal, 'registration-password': passwordStep,
        'registration-progress': progress, 'registration-next': next, 'registration-back': back,
        'registration-submit': submit, password, confirmPassword: confirm};
    vm.runInNewContext(source, {document: {getElementById: id => elements[id]}});
    return {first, personal, passwordStep, progress, next, back, submit, password, confirm};
}

test('moves between two steps only after validating personal details', () => {
    const f = fixture();
    assert.equal(f.personal.hidden, false);
    assert.equal(f.passwordStep.hidden, true);
    f.first.valid = false; f.next.callbacks.click();
    assert.equal(f.passwordStep.hidden, true);
    f.first.valid = true; f.next.callbacks.click();
    assert.equal(f.passwordStep.hidden, false);
    assert.equal(f.password.focused, true);
    assert.equal(f.submit.hidden, false);
    f.back.callbacks.click();
    assert.equal(f.personal.hidden, false);
    assert.equal(f.first.focused, true);
});

test('gives feedback for mismatched passwords and clears it after correction', () => {
    const f = fixture();
    f.password.value = 'password1'; f.confirm.value = 'password2';
    f.confirm.callbacks.input(); assert.match(f.confirm.error, /không khớp/);
    f.confirm.value = 'password1'; f.confirm.callbacks.input(); assert.equal(f.confirm.error, '');
});

test('shows the step containing a server validation error', () => {
    assert.equal(fixture({passwordError: true}).passwordStep.hidden, false);
    assert.equal(fixture({personalError: true, passwordError: true}).personal.hidden, false);
});
