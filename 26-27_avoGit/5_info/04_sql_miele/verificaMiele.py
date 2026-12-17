"""Esegue su MAMP (miele_prova) le query di 02_SOL e 03_SOL e le varianti sbagliate,
e confronta le righe con quelle attese del riepilogo."""
import os, re, subprocess, sys

MYSQL = "/Applications/MAMP/Library/bin/mysql80/bin/mysql"
if len(sys.argv) != 2:
    sys.exit("Uso: python3 verificaMiele.py <cartella con 02_SOL e 03_SOL>")
BASE = os.path.join(sys.argv[1], "")
ENV = dict(os.environ, MYSQL_PWD="root")


def blocchi(nome):
    testo = open(BASE + nome, encoding="utf-8").read()
    return re.findall(r"```sql\n(.*?)```", testo, re.S)


def q(sql):
    r = subprocess.run([MYSQL, "-uroot", "-h127.0.0.1", "-P8889", "miele_prova", "-B", "-N", "-e", sql],
                       capture_output=True, text=True, env=ENV)
    if r.returncode:
        return "ERRORE: " + r.stderr.strip()
    return [riga.split("\t") for riga in r.stdout.splitlines()]


esiti = []


def check(nome, sql, atteso, extra=None):
    righe = q(sql)
    if isinstance(righe, str):
        esiti.append((nome, atteso, righe, False))
        return righe
    ok = len(righe) == atteso
    nota = ""
    if extra:
        ok2, nota = extra(righe)
        ok = ok and ok2
    esiti.append((nome, atteso, f"{len(righe)} {nota}".strip(), ok))
    return righe


S2 = blocchi("02_SOL_queryMiele.md")
S3 = blocchi("03_SOL_queryMieleJoinAggregate.md")

# ---------- 02_SOL ----------
check("4a (02_SOL)", S2[0], 4,
      lambda r: (sum(1 for x in r if x[1:] == ["Rossi", "Mario"]) == 2, "Rossi Mario x2"))
check("4a senza DISTINCT", S2[0].replace("SELECT DISTINCT", "SELECT"), 5)
check("4a DISTINCT senza CF", S2[0].replace("APICOLTORE.codice_fiscale, ", "", 1), 3)
check("4a con JOIN PRODUZIONE",
      S2[0].replace("WHERE MIELE", "JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice\nWHERE MIELE"), 3)
check("4a con INTERSECT", """
SELECT APICOLTORE.codice_fiscale, APICOLTORE.cognome, APICOLTORE.nome
FROM APICOLTORE JOIN APIARIO ON APIARIO.codice_fiscale = APICOLTORE.codice_fiscale
JOIN MIELE ON MIELE.denominazione = APIARIO.denominazione_miele
WHERE MIELE.nome_tipologia = 'DOP'
INTERSECT
SELECT APICOLTORE.codice_fiscale, APICOLTORE.cognome, APICOLTORE.nome
FROM APICOLTORE JOIN APIARIO ON APIARIO.codice_fiscale = APICOLTORE.codice_fiscale
JOIN COMUNE ON COMUNE.codice = APIARIO.codice_comune
JOIN PROVINCIA ON PROVINCIA.sigla = COMUNE.sigla_provincia
WHERE PROVINCIA.nome_regione = 'Veneto'""", 5)

check("4b solo regioni con apiari (02_SOL)", S2[1], 16)
check("4b tutte le regioni (02_SOL)", S2[2], 20,
      lambda r: (sorted(x[0] for x in r if x[1] == "0") ==
                 ["Basilicata", "Calabria", "Molise", "Valle d'Aosta"], "4 a zero: Bas, Cal, Mol, VdA"))
attesi_star = {"Abruzzo": 10, "Basilicata": 1, "Calabria": 5, "Campania": 8, "Emilia-Romagna": 20,
               "Friuli-Venezia Giulia": 16, "Lazio": 7, "Liguria": 11, "Lombardia": 13, "Marche": 8,
               "Molise": 1, "Piemonte": 13, "Puglia": 8, "Sardegna": 12, "Sicilia": 19, "Toscana": 21,
               "Trentino-Alto Adige": 5, "Umbria": 2, "Valle d'Aosta": 3, "Veneto": 24}
check("4b con COUNT(*)", S2[2].replace("COUNT(APIARIO.codice)", "COUNT(*)"), 20,
      lambda r: ({x[0]: int(x[1]) for x in r} == attesi_star, "VdA 3, Calabria 5, come da tabella"))

check("4c (02_SOL, 2025)", S2[3], 4,
      lambda r: (sorted(map(tuple, r)) == [("DOP", "891.15"), ("nazionale", "59880.77"), ("regionale", "4948.52"),
                                           ("territoriale", "0.00")], "kg uguali al riepilogo, territoriale 0.00"))
check("4c anno nel WHERE", S2[3].replace("\n                    AND PRODUZIONE.anno = 2025", "")
      .replace("GROUP BY", "WHERE PRODUZIONE.anno = 2025\nGROUP BY"), 3)
check("4c con JOIN", S2[3].replace("LEFT JOIN", "JOIN"), 3)
check("4c senza COALESCE", S2[3].replace("COALESCE(SUM(PRODUZIONE.quantita), 0)", "SUM(PRODUZIONE.quantita)"), 4,
      lambda r: (["territoriale", "NULL"] in r, "territoriale NULL"))
check("4c nel 2026", S2[3].replace("anno = 2025", "anno = 2026"), 4,
      lambda r: (["territoriale", "1150.50"] in r, "territoriale 1150.50"))

# ---------- 03_SOL ----------
check("L1 (03_SOL)", S3[0], 6)
check("L1 con JOIN", S3[0].replace("LEFT JOIN", "JOIN"), 0)
check("L2 (03_SOL)", S3[1], 6)
check("L3 (03_SOL)", S3[2], 29)
check("L3 anno nel WHERE", """SELECT APIARIO.codice FROM APIARIO
LEFT JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice
WHERE PRODUZIONE.anno = 2025 AND PRODUZIONE.codice_apiario IS NULL""", 0)
check("L3 senza anno", """SELECT APIARIO.codice FROM APIARIO
LEFT JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice
WHERE PRODUZIONE.codice_apiario IS NULL""", 4)
check("L4 (03_SOL)", S3[3], 163,
      lambda r: ((sum(1 for x in r if "NULL" not in x), sum(1 for x in r if x[2] == "NULL"),
                  sum(1 for x in r if x[1] == "NULL")) == (132, 12, 19), "132 entrambi, 12 solo 2024, 19 solo 2025"))
check("L4 con UNION ALL", S3[3].replace("UNION", "UNION ALL"), 295)
check("L4 solo prima SELECT", S3[3].split("UNION")[0], 144)

check("A1 (03_SOL)", S3[4], 1,
      lambda r: (r[0] == ["65720.44", "435.2", "0.00", "1850.00", "151"], " ".join(r[0])))
check("A2 (03_SOL)", S3[5], 6, lambda r: (r[0][0] == "2021", "parte dal 2021"))
check("A3 (03_SOL)", S3[6], 55, lambda r: (any(x[1] == "Lombardi" and x[3] == "0.00" for x in r), "Lombardi 0.00"))
check("A3 GROUP BY solo cognome, nome", """SELECT APICOLTORE.cognome, APICOLTORE.nome, SUM(PRODUZIONE.quantita)
FROM APICOLTORE JOIN APIARIO ON APIARIO.codice_fiscale = APICOLTORE.codice_fiscale
JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice
WHERE PRODUZIONE.anno = 2025 GROUP BY APICOLTORE.cognome, APICOLTORE.nome""", 54)
check("A4 (03_SOL)", S3[7], 65, lambda r: (sum(1 for x in r if x[3] in ("0", "0.00")) == 11, "11 a zero"))
check("A4 senza COALESCE", S3[7].replace("COALESCE(SUM(PRODUZIONE.quantita), 0)", "SUM(PRODUZIONE.quantita)"), 65,
      lambda r: (sum(1 for x in r if x[3] == "NULL") == 10, "10 NULL"))
check("A4 anno nel WHERE", S3[7].replace("\n                    AND PRODUZIONE.anno = 2025", "")
      .replace("GROUP BY", "WHERE PRODUZIONE.anno = 2025\nGROUP BY"), 55)
check("A4 GROUP BY senza CF", """SELECT APICOLTORE.cognome, APICOLTORE.nome, COALESCE(SUM(PRODUZIONE.quantita), 0)
FROM APICOLTORE LEFT JOIN APIARIO ON APIARIO.codice_fiscale = APICOLTORE.codice_fiscale
LEFT JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice AND PRODUZIONE.anno = 2025
GROUP BY APICOLTORE.cognome, APICOLTORE.nome""", 63)
check("A5 (03_SOL)", S3[8], 33, lambda r: (sum(1 for x in r if int(x[3]) > 3) == 16 and
                                           max(int(x[3]) for x in r) == 12, "16 con >3, max 12"))
check("A5 GROUP BY solo cognome, nome", """SELECT APICOLTORE.cognome, APICOLTORE.nome, COUNT(*)
FROM APICOLTORE JOIN APIARIO ON APIARIO.codice_fiscale = APICOLTORE.codice_fiscale
GROUP BY APICOLTORE.cognome, APICOLTORE.nome HAVING COUNT(*) >= 3""", 34)
check("A5 con JOIN PRODUZIONE", S3[8].replace("GROUP BY",
      "JOIN PRODUZIONE ON PRODUZIONE.codice_apiario = APIARIO.codice\nGROUP BY"), 55)
check("A6 (03_SOL)", S3[9], 2)
check("A6 senza WHERE sull'anno", S3[9].replace("WHERE PRODUZIONE.anno = 2025\n", ""), 4)
check("A7 sbagliata (03_SOL)", S3[10], 27, lambda r: (len({x[0] for x in r}) == 19, "19 regioni diverse"))
check("A7 giusta (03_SOL)", S3[11], 4)
check("N1 (03_SOL)", S3[12], 2, lambda r: (sorted(x[0] for x in r) == ["AP004", "AP018"], "AP004, AP018"))
check("N1 LIMIT 1", "SELECT codice_apiario, quantita FROM PRODUZIONE WHERE anno = 2025 ORDER BY quantita DESC LIMIT 1", 1)
check("N1 senza anno fuori", S3[12].replace("WHERE PRODUZIONE.anno = 2025\n  AND", "WHERE"), 3)
check("N1 senza anno dentro", S3[12].replace("FROM PRODUZIONE\n                             WHERE PRODUZIONE.anno = 2025)",
                                             "FROM PRODUZIONE)"), 0)
check("N2 (03_SOL)", S3[13], 61)
check("N2 media di tutti gli anni", S3[13].replace("FROM PRODUZIONE\n                             WHERE PRODUZIONE.anno = 2025)",
                                                   "FROM PRODUZIONE)"), 66)

# ---------- altri casi del riepilogo ----------
check("Apiari per comune, GROUP BY codice", """SELECT COMUNE.codice, COUNT(*) FROM APIARIO
JOIN COMUNE ON COMUNE.codice = APIARIO.codice_comune GROUP BY COMUNE.codice""", 109)
check("Apiari per comune, GROUP BY nome", """SELECT COMUNE.nome, COUNT(*) FROM APIARIO
JOIN COMUNE ON COMUNE.codice = APIARIO.codice_comune GROUP BY COMUNE.nome""", 106)
check("Mieli senza apiari", """SELECT MIELE.denominazione FROM MIELE
LEFT JOIN APIARIO ON APIARIO.denominazione_miele = MIELE.denominazione WHERE APIARIO.codice IS NULL""", 4)
check("Apicoltori senza sito", "SELECT codice_fiscale FROM APICOLTORE WHERE sito_web IS NULL", 35)
check("Apicoltori con esattamente 3 apiari", """SELECT codice_fiscale FROM APIARIO
GROUP BY codice_fiscale HAVING COUNT(*) = 3""", 17)

larg = max(len(e[0]) for e in esiti)
for nome, atteso, ottenuto, ok in esiti:
    print(f"{'OK ' if ok else 'NO '} {nome:<{larg}}  atteso {atteso:<4} ottenuto {ottenuto}")
print(f"\n{sum(e[3] for e in esiti)}/{len(esiti)} OK")
sys.exit(0 if all(e[3] for e in esiti) else 1)
