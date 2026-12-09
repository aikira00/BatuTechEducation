/* Sezione 3: dieci previsioni, con la risposta subito. */
(function () {
  'use strict';

  const C = window.Codice;
  const $ = function (id) { return document.getElementById(id); };

  function spazi(n) { return new Array(n + 1).join(' '); }

  /* Messaggio di javac: file e riga, errore, la riga, freccia sotto il punto indicato, dettagli. */
  function errore(dove, msg, riga, punto, dettagli) {
    return [dove + ': error: ' + msg, riga, spazi(riga.indexOf(punto)) + '^']
      .concat(dettagli || [])
      .concat(['1 error']);
  }

  const STRUMENTO = [
    '// Strumento.java',
    'public class Strumento {',
    '    public void suona() {',
    '        System.out.println("Un suono qualsiasi");',
    '    }',
    '}'
  ];

  const DOMANDE = [
    {
      codice: STRUMENTO.concat([
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    @Override',
        '    public void suona() {',
        '        System.out.println("Dlen dlen");',
        '    }',
        '}',
        '',
        '// nel main',
        'Strumento s = new Chitarra();',
        's.suona();'
      ]),
      domanda: 'Che cosa stampa?',
      opzioni: [
        { out: ['Dlen dlen'] },
        { out: ['Un suono qualsiasi'] },
        { out: ['Un suono qualsiasi', 'Dlen dlen'] },
        { t: 'Non compila: <code>s</code> è uno Strumento, non una Chitarra' }
      ],
      giusta: 0,
      uscita: { righe: ['Dlen dlen'] },
      spiegazione: 'Il tipo del riferimento, <code>Strumento</code>, dice soltanto che <code>suona()</code> si può chiamare. Quale versione parte lo decide l\'oggetto: è una Chitarra, e Chitarra ridefinisce <code>suona()</code>.'
    },
    {
      codice: [
        '// Strumento come nella prima',
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    @Override',
        '    public void suona() {',
        '        System.out.println("Dlen dlen");',
        '    }',
        '',
        '    public void assolo() {',
        '        System.out.println("Iiiiih");',
        '    }',
        '}',
        '',
        '// Prova.java',
        'public class Prova {',
        '    public static void main(String[] args) {',
        '        Strumento s = new Chitarra();',
        '        s.assolo();',
        '    }',
        '}'
      ],
      domanda: 'Che cosa succede?',
      opzioni: [
        { out: ['Iiiiih'] },
        { t: 'Non compila' },
        { t: 'Compila, ma si ferma con un errore quando arriva a <code>s.assolo()</code>' },
        { out: ['Un suono qualsiasi'] }
      ],
      giusta: 1,
      uscita: {
        err: true,
        righe: errore('Prova.java:4', 'cannot find symbol', '        s.assolo();', '.', [
          '  symbol:   method assolo()',
          '  location: variable s of type Strumento'
        ])
      },
      spiegazione: 'Il compilatore guarda solo il tipo del riferimento: <code>s</code> è uno Strumento, e Strumento non ha <code>assolo()</code>. Che l\'oggetto sia una Chitarra si vedrebbe solo con il programma in esecuzione, e qui non si arriva nemmeno a eseguirlo.'
    },
    {
      codice: [
        '// Strumento.java',
        'public class Strumento {',
        '    public void accorda() {',
        '        System.out.println("Accordo");',
        '    }',
        '}',
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    @Override',
        '    public void accorda() {',
        '        System.out.println("Sei corde");',
        '        super.accorda();',
        '    }',
        '}',
        '',
        '// nel main',
        'Chitarra c = new Chitarra();',
        'c.accorda();'
      ],
      domanda: 'Che cosa stampa?',
      opzioni: [
        { out: ['Accordo', 'Sei corde'] },
        { out: ['Sei corde', 'Accordo'] },
        { out: ['Sei corde'] },
        { t: 'Non compila: <code>super</code> deve stare nella prima riga' }
      ],
      giusta: 1,
      uscita: { righe: ['Sei corde', 'Accordo'] },
      spiegazione: '<code>super.accorda()</code> è una chiamata di metodo come le altre: si scrive dove serve e fa partire la versione di Strumento. Qui viene dopo la stampa di Chitarra, quindi <code>Accordo</code> esce per secondo.'
    },
    {
      codice: [
        '// Strumento e Chitarra come nella prima',
        '',
        '// Batteria.java',
        'public class Batteria extends Strumento {',
        '    @Override',
        '    public void suona() {',
        '        System.out.println("Tum tum");',
        '    }',
        '}',
        '',
        '// Flauto.java',
        'public class Flauto extends Strumento {',
        '}',
        '',
        '// nel main',
        'Strumento[] banda = { new Chitarra(), new Batteria(), new Flauto() };',
        'for (Strumento s : banda) {',
        '    s.suona();',
        '}'
      ],
      domanda: 'Che cosa stampa?',
      opzioni: [
        { out: ['Un suono qualsiasi', 'Un suono qualsiasi', 'Un suono qualsiasi'] },
        { t: 'Non compila: Flauto non ha <code>suona()</code>' },
        { out: ['Dlen dlen', 'Tum tum', 'Un suono qualsiasi'] },
        { out: ['Dlen dlen', 'Tum tum'] }
      ],
      giusta: 2,
      uscita: { righe: ['Dlen dlen', 'Tum tum', 'Un suono qualsiasi'] },
      spiegazione: 'Stesso riferimento <code>s</code>, tre oggetti diversi: ogni volta la JVM parte dalla classe dell\'oggetto. Flauto non ridefinisce <code>suona()</code>, ma lo eredita: la JVM sale a Strumento.'
    },
    {
      codice: STRUMENTO.concat([
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    @Override',
        '    public void suona(int volte) {',
        '        for (int i = 0; i < volte; i++) {',
        '            System.out.println("Dlen dlen");',
        '        }',
        '    }',
        '}'
      ]),
      domanda: 'Compila?',
      opzioni: [
        { t: 'Sì: Chitarra ridefinisce <code>suona()</code>' },
        { t: 'No' },
        { t: 'Sì, e Chitarra ha due metodi <code>suona</code>' }
      ],
      giusta: 1,
      uscita: {
        err: true,
        righe: errore('Chitarra.java:2', 'method does not override or implement a method from a supertype', '    @Override', '@')
      },
      spiegazione: '<code>suona(int volte)</code> ha parametri diversi da <code>suona()</code>: non è un override ma un overload, cioè un metodo nuovo. <code>@Override</code> chiede al compilatore di controllare che il metodo ne ridefinisca uno della superclasse, e qui il controllo fallisce. Senza <code>@Override</code> compilerebbe, e Chitarra avrebbe due metodi <code>suona</code>.'
    },
    {
      codice: [
        '// Strumento.java',
        'public class Strumento {',
        '    private String marca;',
        '',
        '    public String getMarca() {',
        '        return marca;',
        '    }',
        '}',
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    public void etichetta() {',
        '        System.out.println("Chitarra " + marca);',
        '    }',
        '}'
      ],
      domanda: 'Compila?',
      opzioni: [
        { t: 'No' },
        { t: 'Sì: Chitarra eredita <code>marca</code>, quindi la può usare' },
        { t: 'Sì, ma stampa sempre <code>Chitarra null</code>' }
      ],
      giusta: 0,
      uscita: {
        err: true,
        righe: errore('Chitarra.java:3', 'marca has private access in Strumento', '        System.out.println("Chitarra " + marca);', 'marca')
      },
      spiegazione: 'Il campo <code>marca</code> c\'è, dentro ogni oggetto Chitarra, ma è <code>private</code>: lo può nominare solo il codice scritto in Strumento. Chitarra ci arriva con il metodo pubblico <code>getMarca()</code>.',
      correzione: {
        titolo: 'Così compila:',
        righe: ['System.out.println("Chitarra " + getMarca());']
      }
    },
    {
      codice: [
        '// Strumento.java',
        'public class Strumento {',
        '    public Strumento() {',
        '        System.out.println("Strumento");',
        '    }',
        '}',
        '',
        '// Chitarra.java',
        'public class Chitarra extends Strumento {',
        '    public Chitarra() {',
        '        System.out.println("Chitarra");',
        '    }',
        '}',
        '',
        '// Elettrica.java',
        'public class Elettrica extends Chitarra {',
        '    public Elettrica() {',
        '        System.out.println("Elettrica");',
        '    }',
        '}',
        '',
        '// nel main',
        'new Elettrica();'
      ],
      domanda: 'Che cosa stampa?',
      opzioni: [
        { out: ['Elettrica', 'Chitarra', 'Strumento'] },
        { out: ['Elettrica'] },
        { out: ['Strumento', 'Chitarra', 'Elettrica'] }
      ],
      giusta: 2,
      uscita: { righe: ['Strumento', 'Chitarra', 'Elettrica'] },
      spiegazione: 'Ogni costruttore comincia con un <code>super()</code> aggiunto dal compilatore: Elettrica chiama Chitarra, Chitarra chiama Strumento, Strumento chiama Object. Ogni stampa viene dopo il suo <code>super()</code>, quindi escono dall\'alto verso il basso.'
    },
    {
      codice: [
        '// Strumento.java',
        'public class Strumento {',
        '    private String marca;',
        '',
        '    public Strumento(String marca) {',
        '        this.marca = marca;',
        '    }',
        '}',
        '',
        '// Batteria.java',
        'public class Batteria extends Strumento {',
        '    private int pezzi;',
        '',
        '    public Batteria(int pezzi) {',
        '        this.pezzi = pezzi;',
        '    }',
        '}'
      ],
      domanda: 'Compila?',
      opzioni: [
        { t: 'Sì: <code>marca</code> resta <code>null</code>' },
        { t: 'No' },
        { t: 'Sì, perché Batteria non usa <code>marca</code>' }
      ],
      giusta: 1,
      uscita: {
        err: true,
        righe: errore('Batteria.java:4', 'constructor Strumento in class Strumento cannot be applied to given types;', '    public Batteria(int pezzi) {', '{', [
          '  required: String',
          '  found:    no arguments',
          '  reason: actual and formal argument lists differ in length'
        ])
      },
      spiegazione: 'Batteria non scrive <code>super(...)</code>, quindi il compilatore aggiunge <code>super()</code>, senza argomenti. Ma Strumento ha solo il costruttore che vuole una <code>String</code>: una classe che scrive un suo costruttore non riceve più quello senza parametri. Batteria deve chiamare quello che c\'è.',
      correzione: {
        titolo: 'Così compila:',
        righe: [
          'public Batteria(String marca, int pezzi) {',
          '    super(marca);',
          '    this.pezzi = pezzi;',
          '}'
        ]
      }
    },
    {
      codice: [
        '// Batteria.java',
        'public class Batteria {',
        '    private int pezzi = 5;',
        '}',
        '',
        '// nel main',
        'Batteria b = new Batteria();',
        'System.out.println(b);'
      ],
      domanda: 'Che cosa stampa?',
      opzioni: [
        { out: ['5'] },
        { out: ['pezzi = 5'] },
        { t: 'Non compila: Batteria non ha <code>toString()</code>' },
        { out: ['Batteria@5ca881b5'] }
      ],
      giusta: 3,
      uscita: { righe: ['Batteria@5ca881b5'] },
      spiegazione: '<code>println(b)</code> chiama <code>b.toString()</code>. Batteria non ha <code>extends</code>, quindi estende Object, e parte la versione di Object: nome della classe, <code>@</code> e un codice esadecimale, che cambia da un\'esecuzione all\'altra. Per stampare qualcosa di utile, Batteria deve ridefinire <code>toString()</code>.',
      correzione: {
        titolo: 'Per esempio:',
        righe: [
          '@Override',
          'public String toString() {',
          '    return "Batteria con " + pezzi + " pezzi";',
          '}'
        ]
      }
    },
    {
      codice: null,
      domanda: 'Un\'orchestra ha tanti strumenti. Quale classe scriveresti?',
      opzioni: [
        { codice: ['public class Orchestra extends Strumento {', '}'] },
        { codice: ['public class Strumento extends Orchestra {', '}'] },
        { codice: ['public class Orchestra {', '    private Strumento[] strumenti;', '}'] }
      ],
      giusta: 2,
      spiegazione: 'Prova la frase: «un\'orchestra è uno strumento» è falsa, e anche «uno strumento è un\'orchestra». Vale «un\'orchestra ha degli strumenti»: gli strumenti diventano un campo, e <code>extends</code> non c\'entra.'
    }
  ];

  const risposte = [];

  function opzione(o) {
    if (o.out) {
      return '<span class="stampa-et">Stampa:</span><span class="mono">' + C.esc(o.out.join('\n')) + '</span>';
    }
    if (o.codice) return '<span class="mono">' + C.esc(o.codice.join('\n')) + '</span>';
    return o.t;
  }

  function scheda(d, i) {
    return '<article class="previsione" data-i="' + i + '">' +
      '<p class="previsione-num" id="num-' + i + '">Previsione ' + (i + 1) + ' di ' + DOMANDE.length + '</p>' +
      '<p class="domanda" id="domanda-' + i + '">' + d.domanda + '</p>' +
      (d.codice ? '<pre class="codice">' + C.blocco(d.codice, false) + '</pre>' : '') +
      '<div class="opzioni" role="group" aria-labelledby="num-' + i + ' domanda-' + i + '">' +
      d.opzioni.map(function (o, j) {
        return '<button type="button" class="opzione" data-j="' + j + '">' + opzione(o) + '</button>';
      }).join('') +
      '</div>' +
      '<div class="esito" tabindex="-1"></div>' +
      '</article>';
  }

  function esito(d, ok) {
    let h = '<p class="verdetto ' + (ok ? 'si' : 'no') + '">' + (ok ? 'Giusto.' : 'Non è così.') + '</p>';
    if (d.uscita) {
      const cls = d.uscita.err ? 'r-err' : 'r-out';
      h += '<pre class="console">' + d.uscita.righe.map(function (t) {
        return '<span class="' + cls + '">' + C.esc(t) + '</span>';
      }).join('') + '</pre>';
    }
    h += '<p class="motivo">' + d.spiegazione + '</p>';
    if (d.correzione) {
      h += '<p class="motivo">' + d.correzione.titolo + '</p>' +
        '<pre class="codice">' + C.blocco(d.correzione.righe, false) + '</pre>';
    }
    return h;
  }

  function punteggio() {
    const date = risposte.filter(function (r) { return r !== undefined; }).length;
    const giuste = risposte.filter(function (r) { return r === true; }).length;
    const mancano = DOMANDE.length - date;
    $('punteggio').textContent = 'Previsioni giuste: ' + giuste + ' su ' + DOMANDE.length +
      (mancano ? ' · ne mancano ' + mancano : '');
  }

  function rispondi(art, j) {
    const i = Number(art.dataset.i);
    if (risposte[i] !== undefined) return;
    const d = DOMANDE[i];
    const ok = j === d.giusta;
    risposte[i] = ok;
    art.querySelectorAll('.opzione').forEach(function (b) {
      const k = Number(b.dataset.j);
      b.disabled = true;
      if (k === d.giusta) {
        b.classList.add('giusta');
        b.insertAdjacentHTML('beforeend', '<span class="nascosto"> (risposta giusta)</span>');
      } else if (k === j) {
        b.classList.add('sbagliata');
        b.insertAdjacentHTML('beforeend', '<span class="nascosto"> (la tua risposta)</span>');
      }
    });
    const e = art.querySelector('.esito');
    e.innerHTML = esito(d, ok);
    e.focus();
    punteggio();
  }

  function disegna() {
    risposte.length = 0;
    $('previsioni').innerHTML = DOMANDE.map(scheda).join('');
    punteggio();
  }

  $('previsioni').addEventListener('click', function (ev) {
    const b = ev.target.closest('.opzione');
    if (!b || b.disabled) return;
    rispondi(b.closest('.previsione'), Number(b.dataset.j));
  });

  $('ricomincia-prova').addEventListener('click', function () {
    disegna();
    const primo = $('previsioni').querySelector('.opzione');
    if (primo) primo.focus();
  });

  disegna();
})();
