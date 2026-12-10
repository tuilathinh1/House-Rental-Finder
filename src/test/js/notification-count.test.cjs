const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/notification-count.js'), 'utf8');

function setup(fetch) {
    let tick, visibility;
    const badge = { hidden: false, textContent: '1', setAttribute(name, value) { this[name] = value; } };
    const card = { dataset: { countUrl: '/notifications/unread-count' }, querySelector: () => badge };
    const document = { hidden: false, querySelector: () => card, addEventListener: (_, fn) => visibility = fn };
    vm.runInNewContext(source, { document, fetch, setInterval: (fn, ms) => { assert.equal(ms, 15000); tick = fn; }, Number });
    return { badge, document, tick: () => tick(), visibility: () => visibility() };
}

test('updates count, hides zero, and refreshes when returning to the tab', async () => {
    let count = 3, requests = 0;
    const ui = setup(async () => { requests++; return { ok: true, redirected: false, json: async () => ({count}) }; });
    await ui.tick();
    assert.equal(ui.badge.textContent, '3'); assert.equal(ui.badge.hidden, false);
    assert.equal(ui.badge['aria-label'], '3 thông báo chưa đọc');
    ui.document.hidden = true; await ui.tick(); assert.equal(requests, 1);
    ui.document.hidden = false; count = 0; ui.visibility();
    await new Promise(setImmediate);
    assert.equal(ui.badge.hidden, true); assert.equal(requests, 2);
});

test('stops after session redirect and preserves value on network errors', async () => {
    let requests = 0;
    const ui = setup(async () => { requests++; if (requests === 1) throw Error('offline'); return { redirected: true }; });
    await ui.tick(); assert.equal(ui.badge.textContent, '1');
    await ui.tick(); await ui.tick(); assert.equal(requests, 2);
});
