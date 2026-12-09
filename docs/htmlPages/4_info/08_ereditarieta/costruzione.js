/* Sezione 2: in che ordine si costruisce un oggetto, un passo alla volta. */
(function () {
  'use strict';

  const C = window.Codice;
  const $ = function (id) { return document.getElementById(id); };

  const MEDICO = [
    'public class Medico {',
    '    private String nome;',
    '    private boolean lavoraInOspedale;',
    '',
    '    public Medico(String nome, boolean lavoraInOspedale) {',
    '        // super();   lo aggiunge il compilatore',
    '        this.nome = nome;',
    '        this.lavoraInOspedale = lavoraInOspedale;',
    '        System.out.println("Medico pronto");',
    '        presentati();',
    '    }',
    '',
    '    public void presentati() {',
    '        System.out.println("Dott. " + nome);',
    '    }',
    '}'
  ];

  const CHIRURGO = [
    'public class Chirurgo extends Medico {',
    '    private String specialita;',
    '',
    '    public Chirurgo(String nome, String specialita) {',
    '        super(nome, true);',
    '        this.specialita = specialita;',
    '        System.out.println("Chirurgo pronto");',
    '    }',
    '',
    '    @Override',
    '    public void presentati() {',
    '        System.out.println("Specialità: " + specialita);',
    '    }',
    '}'
  ];

  const FAMIGLIA = [
    'public class MedicoDiFamiglia extends Medico {',
    '    private boolean visitaACasa;',
    '',
    '    public MedicoDiFamiglia(String nome, boolean visitaACasa) {',
    '        super(nome, false);',
    '        this.visitaACasa = visitaACasa;',
    '        System.out.println("Medico di famiglia pronto");',
    '    }',
    '}'
  ];

  const FILE = { main: 'file-main', medico: 'file-medico', sotto: 'file-sotto' };
  const ETICHETTE = { attesa: 'in attesa', costruzione: 'in costruzione', pronta: 'pronta' };

  /* Ogni passo: riga evidenziata [file, indice], e solo quello che cambia.
     pila = la pila intera; una voce è una stringa oppure [testo, nota]. */
  const C_SOTTO = 'Chirurgo("Bianchi", "cardiochirurgia")';
  const C_MED = 'Medico("Bianchi", true)';
  const F_SOTTO = 'MedicoDiFamiglia("Verdi", true)';
  const F_MED = 'Medico("Verdi", false)';

  const SCENARI = {
    chirurgo: {
      main: ['// nel main', 'Chirurgo c = new Chirurgo("Bianchi", "cardiochirurgia");'],
      sorgente: CHIRURGO,
      file: 'Chirurgo.java',
      oggetto: 'Un oggetto Chirurgo',
      variabile: 'c',
      etichetta: 'parte di Chirurgo',
      campiMedico: ['nome', 'lavoraInOspedale'],
      campiSotto: ['specialita'],
      passi: [
        { riga: ['main', 1], campi: { nome: 'null', lavoraInOspedale: 'false', specialita: 'null' },
          testo: '<code>new</code> riserva nello heap lo spazio per <strong>tutto</strong> l\'oggetto: i campi di Medico e quello di Chirurgo. Anche i campi <code>private</code> di Medico stanno qui dentro: Chirurgo non li può toccare, ma ci sono. Ogni campo parte dal suo valore di default: <code>null</code> per una <code>String</code>, <code>false</code> per un <code>boolean</code>. Nessun costruttore è ancora partito.' },
        { riga: ['sotto', 3], pila: ['main', C_SOTTO],
          testo: 'Parte il costruttore di Chirurgo, con <code>nome = "Bianchi"</code> e <code>specialita = "cardiochirurgia"</code>. Va in cima alla pila: il main aspetta.' },
        { riga: ['sotto', 4],
          testo: 'La prima istruzione è <code>super(nome, true)</code>: prima di fare qualsiasi altra cosa, Chirurgo chiede a Medico di costruire la sua parte. Il <code>true</code> lo sceglie Chirurgo: un chirurgo lavora in ospedale.' },
        { riga: ['medico', 4], pila: ['main', C_SOTTO, C_MED],
          testo: 'Parte il costruttore di Medico, con <code>nome = "Bianchi"</code> e <code>lavoraInOspedale = true</code>. Il costruttore di Chirurgo resta sotto, fermo a metà.' },
        { riga: ['medico', 5], pila: ['main', C_SOTTO, C_MED, 'Object()'], parti: { object: 'pronta' },
          testo: 'Medico non scrive <code>super(...)</code>, e allora il compilatore aggiunge <code>super()</code>, come dice il commento. Parte il costruttore di Object, che non ha campi da riempire e finisce subito: la parte di Object è pronta.' },
        { riga: ['medico', 6], pila: ['main', C_SOTTO, C_MED], parti: { medico: 'costruzione' }, campi: { nome: '"Bianchi"' },
          testo: 'Si torna in Medico, alla riga dopo il <code>super()</code>. <code>this.nome = nome</code> mette <code>"Bianchi"</code> nel campo <code>nome</code>.' },
        { riga: ['medico', 7], campi: { lavoraInOspedale: 'true' },
          testo: '<code>lavoraInOspedale</code> diventa <code>true</code>.' },
        { riga: ['medico', 8], stampa: 'Medico pronto',
          testo: 'Medico stampa la sua riga.' },
        { riga: ['medico', 9],
          testo: 'Ora Medico chiama <code>presentati()</code>, cioè <code>this.presentati()</code>. Prima di andare avanti, rispondi: parte quella di Medico o quella di Chirurgo? E che cosa stampa?' },
        { riga: ['sotto', 11], pila: ['main', C_SOTTO, C_MED, ['presentati()', 'quella di Chirurgo']],
          stampa: 'Specialità: null', allarme: 'specialita',
          testo: 'Parte quella di Chirurgo: <code>this</code> è un oggetto Chirurgo, e la JVM parte dalla classe dell\'oggetto anche dentro un costruttore di Medico. Ma il costruttore di Chirurgo non ha ancora assegnato <code>specialita</code>: il campo vale ancora <code>null</code>.' },
        { riga: ['medico', 10], pila: ['main', C_SOTTO, C_MED], parti: { medico: 'pronta' },
          testo: '<code>presentati()</code> è finito: si torna in Medico, che arriva alla fine del costruttore. La parte di Medico è pronta.' },
        { riga: ['sotto', 5], pila: ['main', C_SOTTO], parti: { sotto: 'costruzione' }, campi: { specialita: '"cardiochirurgia"' },
          testo: '<code>super(nome, true)</code> è finito: si torna nel costruttore di Chirurgo, alla riga dopo. Solo adesso <code>specialita</code> riceve il suo valore.' },
        { riga: ['sotto', 6], stampa: 'Chirurgo pronto',
          testo: 'Chirurgo stampa la sua riga.' },
        { riga: ['sotto', 7], parti: { sotto: 'pronta' },
          testo: 'Il costruttore di Chirurgo arriva alla fine: anche l\'ultima parte è pronta.' },
        { riga: ['main', 1], pila: ['main'], rif: true,
          testo: '<code>new</code> restituisce il riferimento all\'oggetto, che finisce in <code>c</code>. In console prima Medico, poi Chirurgo: si costruisce dall\'alto. In mezzo, <code>Specialità: null</code>: il metodo ridefinito, chiamato dal costruttore di Medico, ha trovato vuoto un campo di Chirurgo. Per questo in un costruttore conviene non chiamare metodi che una sottoclasse può ridefinire.' }
      ]
    },

    famiglia: {
      main: ['// nel main', 'MedicoDiFamiglia f = new MedicoDiFamiglia("Verdi", true);'],
      sorgente: FAMIGLIA,
      file: 'MedicoDiFamiglia.java',
      oggetto: 'Un oggetto MedicoDiFamiglia',
      variabile: 'f',
      etichetta: 'parte di MedicoDiFamiglia',
      campiMedico: ['nome', 'lavoraInOspedale'],
      campiSotto: ['visitaACasa'],
      passi: [
        { riga: ['main', 1], campi: { nome: 'null', lavoraInOspedale: 'false', visitaACasa: 'false' },
          testo: '<code>new</code> riserva nello heap lo spazio per <strong>tutto</strong> l\'oggetto: i campi di Medico e quello di MedicoDiFamiglia. Ogni campo parte dal suo valore di default: <code>null</code> per una <code>String</code>, <code>false</code> per un <code>boolean</code>. Nessun costruttore è ancora partito.' },
        { riga: ['sotto', 3], pila: ['main', F_SOTTO],
          testo: 'Parte il costruttore di MedicoDiFamiglia, con <code>nome = "Verdi"</code> e <code>visitaACasa = true</code>. Va in cima alla pila: il main aspetta.' },
        { riga: ['sotto', 4],
          testo: 'La prima istruzione è <code>super(nome, false)</code>: prima di tutto si costruisce la parte di Medico. Il <code>false</code> lo sceglie MedicoDiFamiglia: un medico di famiglia non lavora in ospedale.' },
        { riga: ['medico', 4], pila: ['main', F_SOTTO, F_MED],
          testo: 'Parte il costruttore di Medico, con <code>nome = "Verdi"</code> e <code>lavoraInOspedale = false</code>. Il costruttore di MedicoDiFamiglia resta sotto, fermo a metà.' },
        { riga: ['medico', 5], pila: ['main', F_SOTTO, F_MED, 'Object()'], parti: { object: 'pronta' },
          testo: 'Il compilatore ha aggiunto <code>super()</code>: parte il costruttore di Object, che finisce subito. La parte di Object è pronta.' },
        { riga: ['medico', 6], pila: ['main', F_SOTTO, F_MED], parti: { medico: 'costruzione' }, campi: { nome: '"Verdi"' },
          testo: 'Si torna in Medico: <code>nome</code> diventa <code>"Verdi"</code>.' },
        { riga: ['medico', 7], campi: { lavoraInOspedale: 'false' },
          testo: '<code>lavoraInOspedale</code> resta <code>false</code>, ma adesso è un valore scelto, non più quello di default.' },
        { riga: ['medico', 8], stampa: 'Medico pronto',
          testo: 'Medico stampa la sua riga.' },
        { riga: ['medico', 9],
          testo: 'Ora Medico chiama <code>presentati()</code>. Prima di andare avanti, rispondi: quale versione parte, e che cosa stampa?' },
        { riga: ['medico', 13], pila: ['main', F_SOTTO, F_MED, ['presentati()', 'quella di Medico']],
          stampa: 'Dott. Verdi',
          testo: 'La JVM parte da MedicoDiFamiglia, non trova <code>presentati()</code> e sale a Medico. Quella versione usa <code>nome</code>, che è già assegnato.' },
        { riga: ['medico', 10], pila: ['main', F_SOTTO, F_MED], parti: { medico: 'pronta' },
          testo: '<code>presentati()</code> è finito: Medico arriva alla fine del costruttore. La parte di Medico è pronta.' },
        { riga: ['sotto', 5], pila: ['main', F_SOTTO], parti: { sotto: 'costruzione' }, campi: { visitaACasa: 'true' },
          testo: '<code>super(nome, false)</code> è finito: si torna in MedicoDiFamiglia, e <code>visitaACasa</code> diventa <code>true</code>.' },
        { riga: ['sotto', 6], stampa: 'Medico di famiglia pronto',
          testo: 'MedicoDiFamiglia stampa la sua riga.' },
        { riga: ['sotto', 7], parti: { sotto: 'pronta' },
          testo: 'Il costruttore di MedicoDiFamiglia arriva alla fine: anche l\'ultima parte è pronta.' },
        { riga: ['main', 1], pila: ['main'], rif: true,
          testo: 'Il riferimento finisce in <code>f</code>. MedicoDiFamiglia non ridefinisce <code>presentati()</code>, e la versione di Medico usa solo campi già assegnati: niente <code>null</code>. Stesso costruttore di Medico del Chirurgo, seconda riga diversa: la differenza la fa l\'oggetto.' }
      ]
    }
  };

  let scelto = 'chirurgo';
  let passo = 0;

  function scenario() { return SCENARI[scelto]; }

  /* Lo stato dopo il passo n: si parte dall'inizio e si applicano i cambiamenti in ordine. */
  function statoAl(n) {
    const s = scenario();
    const st = {
      campi: {},
      parti: { object: 'attesa', medico: 'attesa', sotto: 'attesa' },
      pila: ['main'],
      console: [],
      rif: false
    };
    for (let i = 0; i <= n; i++) {
      const p = s.passi[i];
      if (p.campi) Object.assign(st.campi, p.campi);
      if (p.parti) Object.assign(st.parti, p.parti);
      if (p.pila) st.pila = p.pila;
      if (p.stampa) st.console.push(p.stampa);
      if (p.rif) st.rif = true;
    }
    const ora = s.passi[n];
    st.nuovi = ora.campi ? Object.keys(ora.campi) : [];
    st.allarme = ora.allarme || null;
    st.stampaNuova = Boolean(ora.stampa);
    return st;
  }

  function parte(chiave, titolo, campi, st) {
    const stato = st.parti[chiave];
    const righe = campi.map(function (f) {
      let cls = 'campo';
      if (st.nuovi.indexOf(f) >= 0) cls += ' nuovo';
      if (st.allarme === f) cls += ' allarme';
      return '<li class="' + cls + '">' + f + ' = ' + C.esc(st.campi[f]) + '</li>';
    }).join('');
    return '<div class="parte parte-' + chiave + '" data-stato="' + stato + '">' +
      '<div class="parte-testa"><span>' + titolo + '</span>' +
      '<span class="stato stato-' + stato + '">' + ETICHETTE[stato] + '</span></div>' +
      '<ul class="campi">' + righe + '</ul></div>';
  }

  function voce(v, st, s) {
    if (v === 'main') {
      const nota = st.rif ? s.variabile + ' → l\'oggetto nello heap' : s.variabile + ': non ancora assegnata';
      return 'main<span class="var">' + nota + '</span>';
    }
    if (Array.isArray(v)) return C.esc(v[0]) + '<span class="var">' + C.esc(v[1]) + '</span>';
    return C.esc(v);
  }

  function mostra() {
    const s = scenario();
    const p = s.passi[passo];
    const st = statoAl(passo);

    Object.keys(FILE).forEach(function (k) {
      $(FILE[k]).querySelectorAll('.riga.attiva').forEach(function (r) { r.classList.remove('attiva'); });
    });
    const riga = $(FILE[p.riga[0]]).querySelector('.riga[data-i="' + p.riga[1] + '"]');
    if (riga) riga.classList.add('attiva');

    $('spiegazione').innerHTML = p.testo;
    $('contatore').textContent = 'Passo ' + (passo + 1) + ' di ' + s.passi.length;
    $('indietro').disabled = passo === 0;
    $('avanti').disabled = passo === s.passi.length - 1;

    $('titolo-oggetto').textContent = s.oggetto;
    $('parti').innerHTML =
      parte('object', 'parte di Object', [], st) +
      parte('medico', 'parte di Medico', s.campiMedico, st) +
      parte('sotto', s.etichetta, s.campiSotto, st);

    $('pila').innerHTML = st.pila.slice().reverse().map(function (v, i) {
      return '<li' + (i === 0 ? ' class="in-cima"' : '') + '>' + voce(v, st, s) + '</li>';
    }).join('');

    $('console-costruzione').innerHTML = st.console.map(function (t, i) {
      const nuova = st.stampaNuova && i === st.console.length - 1;
      return '<span class="r-out' + (nuova ? ' nuova' : '') + '">' + C.esc(t) + '</span>';
    }).join('');
  }

  function disegnaFile() {
    const s = scenario();
    $('file-main').innerHTML = C.blocco(s.main, false);
    $('file-medico').innerHTML = C.blocco(MEDICO, true);
    $('titolo-sotto').textContent = s.file;
    $('file-sotto').innerHTML = C.blocco(s.sorgente, true);
  }

  function vai(n) {
    passo = Math.max(0, Math.min(n, scenario().passi.length - 1));
    mostra();
  }

  $('avanti').addEventListener('click', function () {
    vai(passo + 1);
    if ($('avanti').disabled) $('ricomincia').focus();
  });
  $('indietro').addEventListener('click', function () {
    vai(passo - 1);
    if ($('indietro').disabled) $('avanti').focus();
  });
  $('ricomincia').addEventListener('click', function () { vai(0); });

  document.querySelectorAll('#costruzione .scelta[data-scenario]').forEach(function (b) {
    b.addEventListener('click', function () {
      scelto = b.dataset.scenario;
      document.querySelectorAll('#costruzione .scelta[data-scenario]').forEach(function (x) {
        x.setAttribute('aria-pressed', String(x === b));
      });
      disegnaFile();
      vai(0);
    });
  });

  disegnaFile();
  mostra();
})();
