const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/mobile-nav.js'), 'utf8');

test('menu toggles its visibility state and accessibility attribute', () => {
    let click;
    let expanded = 'false';
    let enhanced = false;
    const toggle = {
        getAttribute: () => expanded,
        setAttribute: (name, value) => { assert.equal(name, 'aria-expanded'); expanded = value; },
        addEventListener: (event, callback) => { assert.equal(event, 'click'); click = callback; },
    };
    const menu = { dataset: { open: 'false' } };
    const document = {
        querySelector: () => toggle,
        getElementById: () => menu,
        documentElement: { classList: { add: (value) => { enhanced = value === 'js-navigation'; } } },
    };
    vm.runInNewContext(source, { document });
    assert.equal(enhanced, true);
    click();
    assert.equal(expanded, 'true'); assert.equal(menu.dataset.open, 'true');
    click();
    assert.equal(expanded, 'false'); assert.equal(menu.dataset.open, 'false');
});

test('script tolerates pages without the mobile menu', () => {
    const document = { querySelector: () => null, getElementById: () => null };
    assert.doesNotThrow(() => vm.runInNewContext(source, { document }));
});
