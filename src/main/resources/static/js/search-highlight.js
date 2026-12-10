(function () {
    'use strict';

    function partsForHighlight(text, term) {
        if (!term) return [{ text, match: false }];
        const escaped = term.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        const pattern = new RegExp(escaped, 'giu');
        const parts = [];
        let start = 0;
        for (const match of text.matchAll(pattern)) {
            if (match.index > start) parts.push({ text: text.slice(start, match.index), match: false });
            parts.push({ text: match[0], match: true });
            start = match.index + match[0].length;
        }
        if (!parts.length) return [{ text, match: false }];
        if (start < text.length) parts.push({ text: text.slice(start), match: false });
        return parts;
    }

    if (typeof module !== 'undefined' && module.exports) module.exports = { partsForHighlight };
    if (typeof document === 'undefined') return;
    const params = new URLSearchParams(window.location.search);
    for (const field of ['keyword', 'district']) {
        const term = (params.get(field) || '').trim();
        if (!term) continue;
        for (const element of document.querySelectorAll(`[data-highlight="${field}"]`)) {
            const parts = partsForHighlight(element.textContent, term);
            if (!parts.some(part => part.match)) continue;
            const fragment = document.createDocumentFragment();
            for (const part of parts) {
                if (part.match) {
                    const mark = document.createElement('mark');
                    mark.textContent = part.text;
                    fragment.appendChild(mark);
                } else {
                    fragment.appendChild(document.createTextNode(part.text));
                }
            }
            element.replaceChildren(fragment);
        }
    }
}());
