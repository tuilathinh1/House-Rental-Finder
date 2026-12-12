const { test } = require('node:test');
const assert = require('node:assert/strict');
const { partsForHighlight } = require('../../main/resources/static/js/search-highlight.js');

test('highlights multiple case-insensitive matches while preserving text', () => {
    assert.deepEqual(partsForHighlight('Nhà đẹp, NHÀ sáng', 'nhà'), [
        { text: 'Nhà', match: true }, { text: ' đẹp, ', match: false },
        { text: 'NHÀ', match: true }, { text: ' sáng', match: false },
    ]);
});
test('treats regular expression and HTML characters as literal text', () => {
    assert.deepEqual(partsForHighlight('<b>A+B</b> AAB', 'A+B'), [
        { text: '<b>', match: false }, { text: 'A+B', match: true },
        { text: '</b> AAB', match: false },
    ]);
});
test('leaves empty and absent terms unchanged', () => {
    assert.deepEqual(partsForHighlight('Nhà đẹp', ''), [{ text: 'Nhà đẹp', match: false }]);
    assert.deepEqual(partsForHighlight('Nhà đẹp', 'phòng'), [{ text: 'Nhà đẹp', match: false }]);
});

test('renders matches as text nodes and mark elements without interpreting HTML', () => {
    const fs = require('node:fs');
    const vm = require('node:vm');
    const path = require('node:path');
    const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/search-highlight.js'), 'utf8');
    const element = { textContent: '<img> Nhà', replaceChildren(fragment) { this.children = fragment.children; } };
    const doc = {
        querySelectorAll(selector) { return selector === '[data-highlight="keyword"]' ? [element] : []; },
        createDocumentFragment() { return { children: [], appendChild(child) { this.children.push(child); } }; },
        createElement(name) { assert.equal(name, 'mark'); return { name, textContent: '' }; },
        createTextNode(textContent) { return { name: '#text', textContent }; },
    };
    vm.runInNewContext(source, { document: doc, window: { location: { search: '?keyword=%3Cimg%3E' } }, URLSearchParams });
    assert.equal(element.children.length, 2);
    assert.equal(element.children[0].name, 'mark');
    assert.equal(element.children[0].textContent, '<img>');
    assert.equal(element.children[1].name, '#text');
    assert.equal(element.children[1].textContent, ' Nhà');
});
