/* Evidenziazione del codice Java, condivisa dalle tre sezioni. */
(function () {
  'use strict';

  const PAROLE = new Set(['public', 'private', 'class', 'extends', 'void', 'return', 'super', 'this',
    'int', 'boolean', 'for', 'static', 'true', 'false', 'null']);
  const TOKEN = /\/\/.*$|"(?:[^"\\]|\\.)*"|@\w+|\b\w+\b|[^\w"@\/]+|[\s\S]/g;

  function esc(t) {
    return String(t)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function evidenzia(riga) {
    return String(riga).replace(TOKEN, function (t) {
      if (t.slice(0, 2) === '//') return '<span class="c-comm">' + esc(t) + '</span>';
      if (t[0] === '"' && t.length > 1) return '<span class="c-str">' + esc(t) + '</span>';
      if (t[0] === '@' && t.length > 1) return '<span class="c-ann">' + esc(t) + '</span>';
      if (t === 'new') return '<span class="c-new">new</span>';
      if (PAROLE.has(t)) return '<span class="c-kw">' + t + '</span>';
      return esc(t);
    });
  }

  /* Un blocco di righe: ogni riga è uno span con data-i (indice da 0) e, se numerate, data-n. */
  function blocco(righe, numerate) {
    return righe.map(function (r, i) {
      return '<span class="riga" data-i="' + i + '"' + (numerate ? ' data-n="' + (i + 1) + '"' : '') + '>' +
        (evidenzia(r) || ' ') + '</span>';
    }).join('');
  }

  window.Codice = { esc: esc, evidenzia: evidenzia, blocco: blocco };
})();
