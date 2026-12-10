const { test } = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const source = fs.readFileSync(path.join(__dirname, '../../main/resources/static/js/form-submission.js'), 'utf8');
function setup() {
    let submit, pageshow;
    const form = { dataset: {}, attributes: {}, setAttribute(k,v) { this.attributes[k]=v; },
        removeAttribute(k) { delete this.attributes[k]; }, appendChild(c) { this.status=c; },
        addEventListener(type, cb) { assert.equal(type, 'submit'); submit=cb; } };
    const document = { querySelectorAll() { return [form]; }, createElement() { return {setAttribute() {}}; } };
    vm.runInNewContext(source, { document, window: { addEventListener(type, cb) { assert.equal(type,'pageshow'); pageshow=cb; } } });
    return {form, submit, pageshow};
}
test('submits once and shows status until returning to page', () => {
    const {form,submit,pageshow}=setup();
    let blocked = false;
    submit({ defaultPrevented: false, preventDefault() { blocked=true; } });
    assert.equal(blocked,false); assert.equal(form.status.hidden,false); assert.equal(form.attributes['aria-busy'],'true');
    submit({ defaultPrevented: false, preventDefault() { blocked=true; } });
    assert.equal(blocked,true);
    pageshow(); assert.equal(form.status.hidden,true); assert.equal(form.dataset.submitting,'false');
    blocked=false; submit({ defaultPrevented: false, preventDefault() { blocked=true; } });
    assert.equal(blocked,false);
});
test('does not lock a form when an earlier validation prevented submission', () => {
    const {form,submit}=setup();
    submit({defaultPrevented:true, preventDefault() { throw new Error('unexpected'); }});
    assert.equal(form.dataset.submitting, undefined); assert.equal(form.status.hidden,true);
});
