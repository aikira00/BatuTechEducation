{
  // Dati del database cinema (02_insert_cinema.sql)
  const REGISTI = [
    { id: 1, nome: 'Christopher', cognome: 'Nolan' },
    { id: 2, nome: 'Roberto', cognome: 'Benigni' },
    { id: 3, nome: 'Lee', cognome: 'Unkrich' },
    { id: 4, nome: 'Pete', cognome: 'Docter' },
    { id: 5, nome: 'Paolo', cognome: 'Genovese' },
    { id: 6, nome: 'Paola', cognome: 'Cortellesi' }
  ];
  const FILM = [
    { cod: 'F01', titolo: 'Inception', reg: 1 },
    { cod: 'F02', titolo: 'Interstellar', reg: 1 },
    { cod: 'F03', titolo: 'La vita è bella', reg: 2 },
    { cod: 'F04', titolo: 'Coco', reg: 3 },
    { cod: 'F05', titolo: 'Inside Out', reg: 4 },
    { cod: 'F06', titolo: 'Up', reg: 4 },
    { cod: 'F07', titolo: 'Perfetti sconosciuti', reg: 5 },
    { cod: 'F08', titolo: 'Oppenheimer', reg: 1 }
  ];
  const UGUALE = '=', DIVERSO = '≠';

  const esc = s => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  const haFilm = r => FILM.some(f => f.reg === r.id);
  const haRegista = f => REGISTI.some(r => r.id === f.reg);
  const chiave = (r, f) => (r ? r.id : 'n') + '-' + (f ? f.cod : 'n');

  // Aspetto di una casella: coppia regista-film, colonna NULL (LEFT) o riga NULL (RIGHT)
  function cella(mode, r, f) {
    if (r && f) {
      const uguali = r.id === f.reg;
      return { cls: mode === 'cross' || uguali ? 'hit' : 'off', txt: uguali ? UGUALE : DIVERSO };
    }
    const aggiunta = r ? !haFilm(r) : !haRegista(f);
    return aggiunta ? { cls: 'non', txt: 'NULL' } : { cls: 'noff', txt: '' };
  }

  function messaggio(mode, r, f) {
    if (r && f) {
      const uguali = r.id === f.reg;
      const coppia = `${r.nome} ${r.cognome} (R.id_regista ${r.id}) con ${f.titolo} (F.id_regista ${f.reg})`;
      if (mode === 'cross') {
        return `${coppia}: è una delle 48 righe.` + (uguali ? ' Gli id sono uguali: resta anche nella INNER JOIN.' : '');
      }
      return uguali
        ? `${coppia}: ${r.id} ${UGUALE} ${f.reg}, la riga resta.`
        : `${coppia}: ${r.id} ${DIVERSO} ${f.reg}, la coppia è scartata.`;
    }
    if (r) {
      return haFilm(r)
        ? `${r.nome} ${r.cognome} ha almeno un film: nessuna riga con NULL.`
        : `${r.nome} ${r.cognome} non ha film: la LEFT JOIN aggiunge la sua riga, con NULL nelle colonne di FILM.`;
    }
    return haRegista(f)
      ? `${f.titolo} ha il regista ${f.reg}: nessuna riga con NULL.`
      : `${f.titolo} non ha regista: la RIGHT JOIN aggiunge la sua riga, con NULL nelle colonne di REGISTA.`;
  }

  function matrice(tab) {
    const mode = tab.dataset.mode;
    const colonne = mode === 'left' ? [...FILM, null] : FILM;
    const righe = mode === 'right' ? [...REGISTI, null] : REGISTI;

    let h = '<thead><tr><th class="corner" scope="col">FILM →</th>';
    for (const f of colonne) {
      h += f
        ? `<th class="fh" scope="col"><span class="tit">${esc(f.titolo)}</span><span class="cod">${f.cod}</span></th>`
        : '<th class="fh nul" scope="col"><span class="tit">NULL</span></th>';
    }
    h += '</tr><tr><th class="corner2" scope="row">F.id_regista</th>';
    for (const f of colonne) h += `<th class="fk">${f ? f.reg : ''}</th>`;
    h += '</tr></thead><tbody>';

    for (const r of righe) {
      h += '<tr>' + (r
        ? `<th class="rh" scope="row"><span class="rid">${r.id}</span> ${esc(r.cognome)}</th>`
        : '<th class="rh nul" scope="row">NULL</th>');
      for (const f of colonne) {
        const c = cella(mode, r, f);
        h += `<td class="${c.cls}" data-r="${r ? r.id : ''}" data-f="${f ? f.cod : ''}">${c.txt}</td>`;
      }
      h += '</tr>';
    }
    tab.innerHTML = h + '</tbody>';
  }

  // Righe del risultato, nell'ordine in cui le mostriamo
  function righeRisultato(mode) {
    const out = [];
    if (mode === 'cross') {
      for (const r of REGISTI) for (const f of FILM) out.push([r, f]);
    } else if (mode === 'right') {
      for (const f of FILM) out.push([REGISTI.find(r => r.id === f.reg) || null, f]);
    } else {
      for (const r of REGISTI) {
        const suoi = FILM.filter(f => f.reg === r.id);
        for (const f of suoi) out.push([r, f]);
        if (mode === 'left' && suoi.length === 0) out.push([r, null]);
      }
    }
    return out;
  }

  function risultato(tab) {
    const mode = tab.dataset.res;
    const nul = '<td class="nul">NULL</td>';
    let h = '<thead><tr><th scope="col">R.id_regista</th><th scope="col">R.cognome</th>'
      + '<th scope="col">F.codice</th><th scope="col">F.titolo</th><th scope="col">F.id_regista</th></tr></thead><tbody>';
    for (const [r, f] of righeRisultato(mode)) {
      const eq = mode === 'cross' && r.id === f.reg;
      h += `<tr data-k="${chiave(r, f)}"${eq ? ' class="eq"' : ''}>`
        + (r ? `<td>${r.id}</td><td>${esc(r.cognome)}</td>` : nul + nul)
        + (f ? `<td>${f.cod}</td><td>${esc(f.titolo)}</td><td>${f.reg}</td>` : nul + nul + nul)
        + '</tr>';
    }
    tab.innerHTML = h + '</tbody>';
  }

  document.querySelectorAll('table.mx').forEach(matrice);
  document.querySelectorAll('table.res').forEach(risultato);

  // Casella sotto il puntatore (o toccata): messaggio e riga corrispondente nel risultato
  for (const fig of document.querySelectorAll('figure.pic')) {
    const tab = fig.querySelector('.mx');
    const stato = fig.querySelector('.status');
    const mode = tab.dataset.mode;
    let attiva = null;

    const mostra = td => {
      if (!td || td === attiva || !td.hasAttribute('data-r')) return;
      if (attiva) attiva.classList.remove('on');
      fig.querySelectorAll('.res tr.on').forEach(tr => tr.classList.remove('on'));
      attiva = td;
      td.classList.add('on');
      const r = REGISTI.find(x => String(x.id) === td.dataset.r) || null;
      const f = FILM.find(x => x.cod === td.dataset.f) || null;
      stato.textContent = messaggio(mode, r, f);
      const tr = fig.querySelector(`.res tr[data-k="${chiave(r, f)}"]`);
      if (tr) tr.classList.add('on');
    };
    tab.addEventListener('pointerover', e => mostra(e.target.closest('td')));
    tab.addEventListener('click', e => mostra(e.target.closest('td')));
  }

  // Parole chiave SQL in evidenza
  const KW = /\b(SELECT|FROM|WHERE|INNER|LEFT|RIGHT|OUTER|CROSS|NATURAL|JOIN|ON|USING|AND)\b/g;
  for (const c of document.querySelectorAll('pre code')) {
    c.innerHTML = esc(c.textContent).replace(KW, '<span class="kw">$1</span>');
  }

  // Tabelle che sul telefono diventano schede: etichetta di colonna su ogni cella
  for (const t of document.querySelectorAll('table.stack')) {
    const nomi = [...t.querySelectorAll('thead th')].map(th => th.textContent);
    for (const tr of t.querySelectorAll('tbody tr')) {
      [...tr.cells].forEach((td, i) => { td.dataset.label = nomi[i]; });
    }
  }
}
