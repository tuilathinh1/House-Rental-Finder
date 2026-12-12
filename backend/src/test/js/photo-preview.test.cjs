const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/photo-preview.js'), 'utf8');

function fixture() {
    let change, pagehide, next = 0;
    const revoked = [];
    const input = { files: [], message: '', setCustomValidity(value) { this.message = value; },
        addEventListener(event, callback) { if (event === 'change') change = callback; } };
    const image = { hidden: true, src: '', removeAttribute() { this.src = ''; } };
    const error = { hidden: true, textContent: '' };
    const document = { getElementById(id) { return { 'photo-file': input, 'photo-preview': image, 'photo-error': error }[id]; } };
    const URL = { createObjectURL: () => `blob:test-${++next}`, revokeObjectURL: (url) => revoked.push(url) };
    const window = { addEventListener(event, callback) { if (event === 'pagehide') pagehide = callback; } };
    vm.runInNewContext(source, { document, URL, window });
    return { input, image, error, revoked, change, pagehide };
}

test('preview updates and releases object URLs', () => {
    const f = fixture();
    f.input.files = [{ size: 100, type: 'image/png' }]; f.change();
    assert.equal(f.image.hidden, false); assert.equal(f.image.src, 'blob:test-1');
    f.input.files = [{ size: 100, type: 'image/jpeg' }]; f.change();
    assert.deepEqual(f.revoked, ['blob:test-1']); assert.equal(f.image.src, 'blob:test-2');
    f.pagehide(); assert.deepEqual(f.revoked, ['blob:test-1', 'blob:test-2']);
    assert.equal(f.image.hidden, true);
});

test('invalid type and size show feedback and block submission', () => {
    const f = fixture();
    f.input.files = [{ size: 2 * 1024 * 1024 + 1, type: 'image/png' }]; f.change();
    assert.match(f.input.message, /2 MB/); assert.equal(f.error.hidden, false); assert.equal(f.image.hidden, true);
    f.input.files = [{ size: 100, type: 'application/pdf' }]; f.change();
    assert.match(f.input.message, /JPEG hoặc PNG/);
    f.input.files = [{ size: 100, type: '' }]; f.change();
    assert.equal(f.input.message, ''); assert.equal(f.image.hidden, false);
});
