/* Sezione 1: quale metodo parte? Compilatore e JVM sull'albero delle classi. */
(function () {
  'use strict';

  const C = window.Codice;
  const LENTO = !(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
  const RITMO = LENTO ? 650 : 60;
  const RIGA_NOME = 30, RIGA = 18, PAD = 8;

  /* ---------- le due gerarchie ---------- */

  function stampa(t) { return 'System.out.println("' + t + '");'; }
  function metodo(nome, corpo) { return { nome: nome, corpo: corpo }; }

  function object(x, y) {
    return {
      nome: 'Object', padre: null, x: x, y: y, w: 250, libreria: true, attributi: [],
      metodi: [
        { nome: 'toString', uml: '+toString() : String', stringa: true, corpo: [] },
        { nome: 'equals', uml: '+equals(o : Object) : boolean', nascosto: true, corpo: [] }
      ]
    };
  }

  function foglia(nome, padre, x, verso, cibo) {
    return {
      nome: nome, padre: padre, x: x, y: 486, w: 112, attributi: [],
      metodi: [metodo('faiVerso', [stampa(verso)]), metodo('mangia', [stampa(cibo)])]
    };
  }

  const ALBERI = {
    animali: {
      variabile: 'a',
      vista: [800, 580],
      iniziale: { tipo: 'Animale', ogg: 'Lupo', metodo: 'vaga' },
      classi: [
        object(275, 10),
        {
          nome: 'Animale', padre: 'Object', x: 300, y: 136, w: 200,
          attributi: ['-immagine : String', '-cibo : String', '-fame : int'],
          metodi: [
            metodo('faiVerso', [stampa('Un verso qualsiasi')]),
            metodo('mangia', [stampa('Mangia qualcosa')]),
            metodo('dormi', [stampa('Zzz')]),
            metodo('vaga', [stampa('Gira nella zona')])
          ]
        },
        {
          nome: 'Canino', padre: 'Animale', x: 69, y: 356, w: 120, attributi: [],
          metodi: [metodo('vaga', ['super.vaga();', stampa('...insieme al branco')])]
        },
        {
          nome: 'Felino', padre: 'Animale', x: 394, y: 356, w: 120, attributi: [],
          metodi: [metodo('vaga', [stampa('Gira da solo')])]
        },
        {
          nome: 'Ippopotamo', padre: 'Animale', x: 660, y: 356, w: 124, attributi: [],
          metodi: [metodo('faiVerso', [stampa('Muggito dal fiume')]), metodo('mangia', [stampa('Mangia erba')])]
        },
        foglia('Lupo', 'Canino', 10, 'Auuuu', 'Mangia una lepre'),
        foglia('Cane', 'Canino', 136, 'Bau', 'Mangia crocchette'),
        foglia('Gatto', 'Felino', 272, 'Miao', 'Mangia croccantini'),
        foglia('Leone', 'Felino', 398, 'Roar', 'Mangia una zebra'),
        foglia('Tigre', 'Felino', 524, 'Grrr', 'Mangia un cinghiale')
      ]
    },
    medici: {
      variabile: 'm',
      vista: [560, 360],
      iniziale: { tipo: 'Medico', ogg: 'Chirurgo', metodo: 'cura' },
      classi: [
        object(155, 10),
        {
          nome: 'Medico', padre: 'Object', x: 160, y: 136, w: 240,
          attributi: ['-lavoraInOspedale : boolean'],
          metodi: [metodo('cura', [stampa('Visita di controllo')])]
        },
        {
          nome: 'MedicoDiFamiglia', padre: 'Medico', x: 20, y: 266, w: 210,
          attributi: ['-visitaACasa : boolean'],
          metodi: [metodo('consiglia', [stampa('Più frutta e verdura')])]
        },
        {
          nome: 'Chirurgo', padre: 'Medico', x: 330, y: 266, w: 210, attributi: [],
          metodi: [metodo('cura', [stampa('Operazione')]), metodo('incide', [stampa('Bisturi pronto')])]
        }
      ]
    }
  };

  const ESEMPI = {
    animali: [
      ['Animale', 'Lupo', 'vaga'],
      ['Animale', 'Gatto', 'vaga'],
      ['Canino', 'Gatto', 'vaga'],
      ['Object', 'Ippopotamo', 'mangia'],
      ['Animale', 'Cane', 'toString']
    ],
    medici: [
      ['Medico', 'Chirurgo', 'cura'],
      ['Medico', 'MedicoDiFamiglia', 'cura'],
      ['Medico', 'Chirurgo', 'incide'],
      ['Chirurgo', 'Medico', 'cura']
    ]
  };

  /* ---------- struttura dell'albero ---------- */

  function catena(al, nome) {
    const r = [];
    let c = al.mappa[nome];
    while (c) {
      r.push(c.nome);
      c = c.padre ? al.mappa[c.padre] : null;
    }
    return r;
  }

  function trova(c, nome) {
    for (let i = 0; i < c.metodi.length; i++) if (c.metodi[i].nome === nome) return c.metodi[i];
    return null;
  }

  function prepara(al) {
    al.mappa = {};
    al.classi.forEach(function (c) { al.mappa[c.nome] = c; });
    al.classi.forEach(function (c) {
      c.hAttr = c.attributi.length * RIGA + PAD;
      c.hMet = c.metodi.length * RIGA + PAD;
      c.h = RIGA_NOME + c.hAttr + c.hMet;
      const antenati = catena(al, c.nome).slice(1);
      c.metodi.forEach(function (m) {
        m.uml = m.uml || '+' + m.nome + '()';
        m.over = antenati.some(function (a) { return trova(al.mappa[a], m.nome); });
      });
    });
  }

  /* ---------- disegno ---------- */

  const svg = document.getElementById('albero');
  const selTipo = document.getElementById('sel-tipo');
  const selOgg = document.getElementById('sel-ogg');
  const selMetodo = document.getElementById('sel-metodo');
  const codiceProva = document.getElementById('codice-prova');
  const rag = document.getElementById('ragionamento');
  const con = document.getElementById('console-metodo');
  const btnCompila = document.getElementById('btn-compila');
  const btnEsegui = document.getElementById('btn-esegui');
  const listaEsempi = document.getElementById('esempi');
  const codiceClassi = document.getElementById('codice-classi');

  const stato = { albero: 'animali', corsa: 0, compilatoPer: null };

  function albero() { return ALBERI[stato.albero]; }

  function linea(x, y, w) {
    return '<line class="sep" x1="' + x + '" y1="' + y + '" x2="' + (x + w) + '" y2="' + y + '"/>';
  }

  function box(c) {
    const x = c.x, y = c.y, w = c.w;
    const yA = y + RIGA_NOME, yM = yA + c.hAttr;
    let s = '<g class="box' + (c.libreria ? ' libreria' : '') + '" id="box-' + c.nome + '">';
    s += '<rect class="cornice" x="' + x + '" y="' + y + '" width="' + w + '" height="' + c.h + '" rx="3"/>';
    s += '<rect class="fondo-nome" data-classe="' + c.nome + '" x="' + (x + 1.5) + '" y="' + (y + 1.5) +
      '" width="' + (w - 3) + '" height="' + (RIGA_NOME - 1.5) + '"/>';
    s += '<text class="nome" x="' + (x + w / 2) + '" y="' + (y + 19) + '" text-anchor="middle">' + C.esc(c.nome) + '</text>';
    s += linea(x, yA, w) + linea(x, yM, w);
    c.attributi.forEach(function (a, i) {
      s += '<text class="membro" x="' + (x + 8) + '" y="' + (yA + PAD / 2 + i * RIGA + 13) + '">' + C.esc(a) + '</text>';
    });
    c.metodi.forEach(function (m, i) {
      const top = yM + PAD / 2 + i * RIGA;
      s += '<rect class="fondo-metodo" id="fm-' + c.nome + '-' + m.nome + '" x="' + (x + 1.5) + '" y="' + top +
        '" width="' + (w - 3) + '" height="' + RIGA + '"/>';
      s += '<text class="membro' + (m.over ? ' over' : '') + '" x="' + (x + 8) + '" y="' + (top + 13) + '">' + C.esc(m.uml) + '</text>';
    });
    return s + '</g>';
  }

  function disegnaAlbero() {
    const al = albero();
    const W = al.vista[0], H = al.vista[1];
    svg.setAttribute('viewBox', '0 0 ' + W + ' ' + H);
    svg.setAttribute('width', W);
    svg.setAttribute('height', H);
    svg.setAttribute('aria-label', 'Diagramma delle classi. ' + al.classi
      .filter(function (c) { return c.padre; })
      .map(function (c) { return c.nome + ' estende ' + c.padre; })
      .join('; ') + '.');

    let s = '<defs><linearGradient id="entrambi" x1="0" y1="0" x2="1" y2="0">' +
      '<stop offset="0.5" stop-color="#d6e9fb"/><stop offset="0.5" stop-color="#cfead2"/>' +
      '</linearGradient></defs>';

    al.classi.forEach(function (p) {
      const figli = al.classi.filter(function (c) { return c.padre === p.nome; });
      if (!figli.length) return;
      const cx = p.x + p.w / 2, pb = p.y + p.h;
      const centri = figli.map(function (f) { return f.x + f.w / 2; });
      const bus = Math.round((pb + 12 + Math.min.apply(null, figli.map(function (f) { return f.y; }))) / 2);
      let d = 'M' + cx + ' ' + (pb + 12) + 'V' + bus +
        'M' + Math.min.apply(null, centri.concat(cx)) + ' ' + bus + 'H' + Math.max.apply(null, centri.concat(cx));
      figli.forEach(function (f, i) { d += 'M' + centri[i] + ' ' + bus + 'V' + f.y; });
      s += '<path class="freccia" d="' + d + '"/>';
      s += '<polygon class="triangolo" points="' + cx + ',' + pb + ' ' + (cx - 8) + ',' + (pb + 12) + ' ' +
        (cx + 8) + ',' + (pb + 12) + '"/>';
    });

    al.classi.forEach(function (c) { s += box(c); });
    svg.innerHTML = s;
  }

  function segnaRuoli(p) {
    svg.querySelectorAll('.fondo-nome').forEach(function (r) {
      const n = r.getAttribute('data-classe');
      if (n === p.tipo && n === p.ogg) r.setAttribute('data-ruolo', 'entrambi');
      else if (n === p.tipo) r.setAttribute('data-ruolo', 'rif');
      else if (n === p.ogg) r.setAttribute('data-ruolo', 'ogg');
      else r.removeAttribute('data-ruolo');
    });
  }

  function pulisciAlbero() {
    svg.querySelectorAll('.box, .fondo-metodo').forEach(function (el) {
      el.classList.remove('comp', 'jvm', 'trovata-comp', 'trovata-jvm');
    });
  }

  /* ---------- il programma di prova ---------- */

  function scelta() {
    return { tipo: selTipo.value, ogg: selOgg.value, metodo: selMetodo.value };
  }

  function chiave(p) {
    return [stato.albero, p.tipo, p.ogg, p.metodo].join('|');
  }

  function righeProva(p) {
    const v = albero().variabile;
    return [
      'public class Prova {',
      '    public static void main(String[] args) {',
      '        ' + p.tipo + ' ' + v + ' = new ' + p.ogg + '();',
      '        ' + (p.metodo === 'toString'
        ? 'System.out.println(' + v + '.toString());'
        : v + '.' + p.metodo + '();'),
      '    }',
      '}'
    ];
  }

  function spazi(n) { return new Array(n + 1).join(' '); }

  function erroreTipi(p) {
    const r = righeProva(p)[2];
    return [
      'Prova.java:3: error: incompatible types: ' + p.ogg + ' cannot be converted to ' + p.tipo,
      r,
      spazi(r.indexOf('new')) + '^'
    ];
  }

  function erroreSimbolo(p) {
    const v = albero().variabile;
    const r = righeProva(p)[3];
    return [
      'Prova.java:4: error: cannot find symbol',
      r,
      spazi(r.indexOf(v + '.') + 1) + '^',
      '  symbol:   method ' + p.metodo + '()',
      '  location: variable ' + v + ' of type ' + p.tipo
    ];
  }

  function cod(t) { return '<code>' + C.esc(t) + '</code>'; }

  function eventiCompila(p) {
    const al = albero();
    const v = al.variabile;
    const ev = [];
    const errori = [];

    ev.push({
      fase: 'Compilazione',
      console: [{ t: '$ javac Prova.java', cls: 'r-cmd' }],
      testo: 'Il compilatore legge ' + cod('Prova.java') + ' senza eseguire niente.'
    });

    const suOgg = catena(al, p.ogg);
    let t3 = 'Riga 3: ' + cod(p.tipo + ' ' + v + ' = new ' + p.ogg + '()') + ': ';
    if (p.tipo === p.ogg) {
      t3 += 'stesso tipo, <span class="si">va bene</span>.';
    } else {
      const k = suOgg.indexOf(p.tipo);
      t3 += 'un ' + p.ogg + ' è un ' + p.tipo + '? Da ' + p.ogg + ' si sale: ';
      if (k >= 0) {
        t3 += suOgg.slice(0, k + 1).join(' → ') + '. <span class="si">Sì, va bene.</span>';
      } else {
        t3 += suOgg.join(' → ') + ', e ' + p.tipo + ' non c\'è. <span class="no">Errore.</span>';
        errori.push(erroreTipi(p));
      }
    }
    ev.push({ riga: 2, testo: t3 });

    ev.push({
      riga: 3,
      testo: 'Riga 4: il compilatore conosce solo il tipo di ' + cod(v) + ', cioè ' + p.tipo +
        ', e cerca ' + cod(p.metodo + '()') + ' da ' + p.tipo + ' in su.'
    });

    const suTipo = catena(al, p.tipo);
    let trovata = false;
    for (let i = 0; i < suTipo.length; i++) {
      const c = al.mappa[suTipo[i]];
      if (trova(c, p.metodo)) {
        ev.push({
          box: c.nome, classe: 'trovata-comp', metodo: [c.nome, p.metodo, 'comp'],
          testo: c.nome + ' ha ' + cod(p.metodo + '()') + ': <span class="si">la chiamata si può fare.</span>'
        });
        trovata = true;
        break;
      }
      const dopo = suTipo[i + 1];
      let t;
      if (dopo) t = c.nome + ' non ha ' + cod(p.metodo + '()') + ': sale a ' + dopo + '.';
      else if (i > 0) t = 'Nemmeno ' + c.nome + ' ha ' + cod(p.metodo + '()') + ': <span class="no">errore.</span>';
      else t = c.nome + ' non ha ' + cod(p.metodo + '()') + ' e sopra non c\'è nessuno: <span class="no">errore.</span>';
      ev.push({ box: c.nome, classe: 'comp', testo: t });
    }
    if (!trovata) errori.push(erroreSimbolo(p));

    if (errori.length) {
      const righe = [];
      errori.forEach(function (e) { e.forEach(function (t) { righe.push({ t: t, cls: 'r-err' }); }); });
      righe.push({ t: errori.length === 1 ? '1 error' : errori.length + ' errors', cls: 'r-err' });
      ev.push({
        console: righe,
        testo: '<span class="no">Non compila</span>: niente ' + cod('Prova.class') + ', quindi niente da eseguire.'
      });
      return { ok: false, eventi: ev };
    }

    ev.push({
      testo: '<span class="si">Compila.</span> <strong>Quale</strong> ' + cod(p.metodo + '()') +
        ' parte lo decide l\'oggetto, quando si esegue.'
    });
    return { ok: true, eventi: ev };
  }

  function codiceHash() {
    return (0x10000000 + Math.floor(Math.random() * 0x6fffffff)).toString(16);
  }

  function chiama(ev, p, partenza, nome, dalOggetto) {
    const al = albero();
    const su = catena(al, partenza);
    for (let i = 0; i < su.length; i++) {
      const c = al.mappa[su[i]];
      const m = trova(c, nome);
      if (!m) {
        ev.push({ box: c.nome, classe: 'jvm', testo: c.nome + ' non ha ' + cod(nome + '()') + ': sale a ' + su[i + 1] + '.' });
        continue;
      }
      let t = c.nome + ' ha ' + cod(nome + '()') + ': <span class="si">parte questa.</span>';
      if (dalOggetto) t += i > 0 ? ' È la prima che si incontra salendo da ' + p.ogg + ': vince il più basso.' : ' Vince il più basso.';
      ev.push({ box: c.nome, classe: 'trovata-jvm', metodo: [c.nome, nome, 'jvm'], testo: t });

      if (m.stringa) {
        ev.push({
          console: [{ t: p.ogg + '@' + codiceHash(), cls: 'r-out' }],
          testo: cod('toString()') + ' di Object restituisce il nome della classe dell\'oggetto, ' + cod('@') +
            ' e un codice esadecimale, e ' + cod('println') + ' lo stampa. Il codice cambia da un\'esecuzione all\'altra.'
        });
        return;
      }

      m.corpo.forEach(function (r) {
        let k = r.match(/^super\.(\w+)\(\);$/);
        if (k) {
          ev.push({
            testo: 'Dentro ' + c.nome + ': ' + cod('super.' + k[1] + '()') + ' chiede la versione della superclasse, quindi la JVM cerca da ' +
              c.padre + ' in su.'
          });
          chiama(ev, p, c.padre, k[1], false);
          ev.push({ testo: 'Finito ' + cod('super.' + k[1] + '()') + ', si torna dentro ' + cod(nome + '()') + ' di ' + c.nome + '.' });
          return;
        }
        k = r.match(/^System\.out\.println\("(.*)"\);$/);
        if (k) ev.push({ console: [{ t: k[1], cls: 'r-out' }] });
      });
      return;
    }
  }

  function eventiEsegui(p) {
    const v = albero().variabile;
    const ev = [];
    ev.push({
      pulisci: true,
      fase: 'Esecuzione',
      console: [{ t: '$ java Prova', cls: 'r-cmd' }],
      riga: 2,
      testo: 'Riga 3: ' + cod('new ' + p.ogg + '()') + ' crea un oggetto ' + p.ogg + ' e ' + cod(v) + ' lo indica.'
    });
    ev.push({
      riga: 3,
      testo: 'Riga 4: l\'oggetto è un ' + p.ogg + ': la JVM cerca ' + cod(p.metodo + '()') + ' partendo da ' + p.ogg + '.'
    });
    chiama(ev, p, p.ogg, p.metodo, true);
    return ev;
  }

  /* ---------- riproduzione degli eventi ---------- */

  function occupato(si) {
    btnCompila.disabled = si;
    btnEsegui.disabled = si;
  }

  function annulla() {
    stato.corsa++;
    occupato(false);
  }

  function evidenziaRiga(i) {
    codiceProva.querySelectorAll('.riga').forEach(function (r) {
      r.classList.toggle('attiva', Number(r.getAttribute('data-i')) === i);
    });
  }

  function aggiungi(html, cls) {
    const li = document.createElement('li');
    if (cls) li.className = cls;
    li.innerHTML = html;
    rag.appendChild(li);
    rag.scrollTop = rag.scrollHeight;
  }

  function scrivi(t, cls) {
    const s = document.createElement('span');
    s.className = cls;
    s.textContent = t;
    con.appendChild(s);
    con.scrollTop = con.scrollHeight;
  }

  function applica(ev) {
    if (ev.pulisci) pulisciAlbero();
    if (ev.fase) aggiungi(C.esc(ev.fase), 'fase');
    if (ev.riga !== undefined) evidenziaRiga(ev.riga);
    if (ev.box) {
      const b = document.getElementById('box-' + ev.box);
      if (b) b.classList.add(ev.classe);
    }
    if (ev.metodo) {
      const r = document.getElementById('fm-' + ev.metodo[0] + '-' + ev.metodo[1]);
      if (r) r.classList.add(ev.metodo[2]);
    }
    if (ev.testo) aggiungi(ev.testo);
    if (ev.console) ev.console.forEach(function (r) { scrivi(r.t, r.cls); });
  }

  function suona(eventi, fine) {
    const mia = ++stato.corsa;
    occupato(true);
    let i = 0;
    (function passo() {
      if (mia !== stato.corsa) return;
      applica(eventi[i++]);
      if (i < eventi.length) { setTimeout(passo, RITMO); return; }
      setTimeout(function () {
        if (mia !== stato.corsa) return;
        occupato(false);
        if (fine) fine();
      }, RITMO);
    })();
  }

  function pulisciTutto() {
    pulisciAlbero();
    evidenziaRiga(-1);
    rag.innerHTML = '';
    con.innerHTML = '';
  }

  function aggiorna() {
    annulla();
    stato.compilatoPer = null;
    const p = scelta();
    codiceProva.innerHTML = C.blocco(righeProva(p), true);
    segnaRuoli(p);
    pulisciTutto();
  }

  btnCompila.addEventListener('click', function () {
    const p = scelta();
    annulla();
    pulisciTutto();
    const r = eventiCompila(p);
    suona(r.eventi, function () { stato.compilatoPer = r.ok ? chiave(p) : null; });
  });

  btnEsegui.addEventListener('click', function () {
    const p = scelta();
    annulla();
    if (stato.compilatoPer === chiave(p)) {
      rag.innerHTML = '';
      evidenziaRiga(-1);
      suona(eventiEsegui(p));
      return;
    }
    pulisciTutto();
    const r = eventiCompila(p);
    suona(r.eventi, function () {
      stato.compilatoPer = r.ok ? chiave(p) : null;
      if (r.ok) suona(eventiEsegui(p));
    });
  });

  [selTipo, selOgg, selMetodo].forEach(function (s) { s.addEventListener('change', aggiorna); });

  /* ---------- codice delle classi, menu ed esempi ---------- */

  function righeClassi(al) {
    const r = ['// Object fa già parte di Java: una classe senza extends estende Object.'];
    al.classi.forEach(function (c) {
      if (c.libreria) return;
      r.push('', '// ' + c.nome + '.java');
      r.push('public class ' + c.nome + (c.padre && c.padre !== 'Object' ? ' extends ' + c.padre : '') + ' {');
      c.attributi.forEach(function (a) {
        const k = a.match(/^-(\w+) : (\w+)$/);
        r.push('    private ' + k[2] + ' ' + k[1] + ';');
      });
      c.metodi.forEach(function (m, i) {
        if (i > 0 || c.attributi.length) r.push('');
        if (m.over) r.push('    @Override');
        r.push('    public void ' + m.nome + '() {');
        m.corpo.forEach(function (riga) { r.push('        ' + riga); });
        r.push('    }');
      });
      r.push('}');
    });
    return r;
  }

  function riempi(sel, valori, etichetta) {
    sel.innerHTML = valori.map(function (v) {
      return '<option value="' + C.esc(v) + '">' + C.esc(etichetta ? etichetta(v) : v) + '</option>';
    }).join('');
  }

  function nomiMetodi(al) {
    const nomi = [];
    al.classi.forEach(function (c) {
      c.metodi.forEach(function (m) {
        if (!m.nascosto && m.nome !== 'toString' && nomi.indexOf(m.nome) < 0) nomi.push(m.nome);
      });
    });
    nomi.push('toString');
    return nomi;
  }

  function disegnaEsempi() {
    listaEsempi.innerHTML = '';
    ESEMPI[stato.albero].forEach(function (e) {
      const p = { tipo: e[0], ogg: e[1], metodo: e[2] };
      const r = righeProva(p);
      const li = document.createElement('li');
      const b = document.createElement('button');
      b.type = 'button';
      b.className = 'esempio';
      b.textContent = r[2].trim() + ' ' + r[3].trim();
      b.addEventListener('click', function () {
        selTipo.value = p.tipo;
        selOgg.value = p.ogg;
        selMetodo.value = p.metodo;
        aggiorna();
        btnCompila.focus();
      });
      li.appendChild(b);
      listaEsempi.appendChild(li);
    });
  }

  function caricaAlbero(nome) {
    stato.albero = nome;
    const al = albero();
    if (!al.mappa) prepara(al);
    document.querySelectorAll('#metodo .scelta[data-albero]').forEach(function (b) {
      b.setAttribute('aria-pressed', String(b.getAttribute('data-albero') === nome));
    });
    disegnaAlbero();
    riempi(selTipo, al.classi.map(function (c) { return c.nome; }));
    riempi(selOgg, al.classi.filter(function (c) { return !c.libreria; }).map(function (c) { return c.nome; }));
    riempi(selMetodo, nomiMetodi(al), function (n) { return n + '()'; });
    selTipo.value = al.iniziale.tipo;
    selOgg.value = al.iniziale.ogg;
    selMetodo.value = al.iniziale.metodo;
    codiceClassi.innerHTML = C.blocco(righeClassi(al), false);
    disegnaEsempi();
    aggiorna();
  }

  document.querySelectorAll('#metodo .scelta[data-albero]').forEach(function (b) {
    b.addEventListener('click', function () { caricaAlbero(b.getAttribute('data-albero')); });
  });

  caricaAlbero('animali');
})();
