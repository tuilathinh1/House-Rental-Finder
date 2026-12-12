const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');
const path = require('node:path');

const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/confirm-actions.js'), 'utf8');

function run(answer, message) {
    let handler;
    let prompt;
    class Form { constructor() { this.dataset = message ? { confirm: message } : {}; } }
    const sandbox = {
        HTMLFormElement: Form,
        document: { addEventListener: (type, callback) => { assert.equal(type, 'submit'); handler = callback; } },
        window: { confirm: (text) => { prompt = text; return answer; } },
    };
    vm.runInNewContext(source, sandbox);
    let blocked = false;
    handler({ target: new Form(), preventDefault: () => { blocked = true; } });
    return { blocked, prompt };
}

test('declining prevents submission', () => {
    assert.deepEqual(run(false, 'Xóa ảnh này?'), { blocked: true, prompt: 'Xóa ảnh này?' });
});
test('accepting allows submission', () => {
    assert.deepEqual(run(true, 'Hủy lịch xem này?'), { blocked: false, prompt: 'Hủy lịch xem này?' });
});
test('ordinary forms do not request confirmation', () => {
    assert.deepEqual(run(false, ''), { blocked: false, prompt: undefined });
});
