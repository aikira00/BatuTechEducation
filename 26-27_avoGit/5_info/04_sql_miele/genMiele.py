#!/usr/bin/env python3
"""Dati di prova per lo schema miele (01_SOL_miele.md).

Uso: python3 genMiele.py <out.sql> <out.md>
Scrive lo script SQL e il riepilogo con le righe attese delle query
(calcolate qui in Python, senza eseguire SQL). Seed fisso: stessi dati
a ogni lancio, tranne gli hash delle password (sale bcrypt).
"""
import random
import subprocess
import sys
import unicodedata
from collections import Counter, defaultdict
from decimal import Decimal, ROUND_HALF_UP

random.seed(2023)
PASSWORD = "Miele2026"
ANNI = list(range(2020, 2027))
RIF = 2025  # YEAR(CURDATE()) - 1 nel 2026
D2 = Decimal("0.01")

CREATE = """CREATE TABLE REGIONE (
    nome VARCHAR(30) PRIMARY KEY
);

CREATE TABLE PROVINCIA (
    sigla CHAR(2) PRIMARY KEY,
    nome VARCHAR(40) NOT NULL UNIQUE,
    nome_regione VARCHAR(30) NOT NULL,
    FOREIGN KEY (nome_regione) REFERENCES REGIONE(nome)
);

CREATE TABLE COMUNE (
    codice CHAR(6) PRIMARY KEY,
    nome VARCHAR(60) NOT NULL,
    sigla_provincia CHAR(2) NOT NULL,
    FOREIGN KEY (sigla_provincia) REFERENCES PROVINCIA(sigla)
);

CREATE TABLE TIPOLOGIA (
    nome VARCHAR(20) PRIMARY KEY,
    descrizione VARCHAR(200) NOT NULL
);

CREATE TABLE MIELE (
    denominazione VARCHAR(60) PRIMARY KEY,
    nome_tipologia VARCHAR(20) NOT NULL,
    FOREIGN KEY (nome_tipologia) REFERENCES TIPOLOGIA(nome)
);

CREATE TABLE APICOLTORE (
    codice_fiscale CHAR(16) PRIMARY KEY CHECK (CHAR_LENGTH(codice_fiscale) = 16),
    nome VARCHAR(40) NOT NULL,
    cognome VARCHAR(40) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    sito_web VARCHAR(200),
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE APIARIO (
    codice VARCHAR(10) PRIMARY KEY,
    num_arnie SMALLINT UNSIGNED NOT NULL CHECK (num_arnie >= 1),
    localita VARCHAR(60) NOT NULL,
    codice_fiscale CHAR(16) NOT NULL,
    denominazione_miele VARCHAR(60) NOT NULL,
    codice_comune CHAR(6) NOT NULL,
    FOREIGN KEY (codice_fiscale) REFERENCES APICOLTORE(codice_fiscale),
    FOREIGN KEY (denominazione_miele) REFERENCES MIELE(denominazione)
        ON UPDATE CASCADE,
    FOREIGN KEY (codice_comune) REFERENCES COMUNE(codice)
        ON UPDATE CASCADE
);

CREATE TABLE PRODUZIONE (
    codice_apiario VARCHAR(10),
    anno SMALLINT UNSIGNED,
    quantita DECIMAL(8,2) NOT NULL CHECK (quantita >= 0),
    PRIMARY KEY (codice_apiario, anno),
    FOREIGN KEY (codice_apiario) REFERENCES APIARIO(codice)
);"""

# ---------------------------------------------------------------- territorio
REGIONI = ["Abruzzo", "Basilicata", "Calabria", "Campania", "Emilia-Romagna",
           "Friuli-Venezia Giulia", "Lazio", "Liguria", "Lombardia", "Marche",
           "Molise", "Piemonte", "Puglia", "Sardegna", "Sicilia", "Toscana",
           "Trentino-Alto Adige", "Umbria", "Valle d'Aosta", "Veneto"]
CENTRO = {"Toscana", "Umbria", "Marche", "Lazio"}
SUD = {"Abruzzo", "Molise", "Campania", "Puglia", "Basilicata", "Calabria",
       "Sicilia", "Sardegna"}

PROVINCE = [  # sigla, nome, regione, prefisso ISTAT
    ("AQ", "L'Aquila", "Abruzzo", "066"), ("TE", "Teramo", "Abruzzo", "067"),
    ("PE", "Pescara", "Abruzzo", "068"),
    ("PZ", "Potenza", "Basilicata", "076"),
    ("CS", "Cosenza", "Calabria", "078"), ("RC", "Reggio Calabria", "Calabria", "080"),
    ("NA", "Napoli", "Campania", "063"), ("SA", "Salerno", "Campania", "065"),
    ("AV", "Avellino", "Campania", "064"),
    ("BO", "Bologna", "Emilia-Romagna", "037"), ("FC", "Forlì-Cesena", "Emilia-Romagna", "040"),
    ("PR", "Parma", "Emilia-Romagna", "034"), ("MO", "Modena", "Emilia-Romagna", "036"),
    ("UD", "Udine", "Friuli-Venezia Giulia", "030"), ("PN", "Pordenone", "Friuli-Venezia Giulia", "093"),
    ("RM", "Roma", "Lazio", "058"), ("VT", "Viterbo", "Lazio", "056"), ("RI", "Rieti", "Lazio", "057"),
    ("GE", "Genova", "Liguria", "010"), ("SV", "Savona", "Liguria", "009"),
    ("IM", "Imperia", "Liguria", "008"),
    ("MI", "Milano", "Lombardia", "015"), ("VA", "Varese", "Lombardia", "012"),
    ("BG", "Bergamo", "Lombardia", "016"), ("CO", "Como", "Lombardia", "013"),
    ("LC", "Lecco", "Lombardia", "097"),
    ("AN", "Ancona", "Marche", "042"), ("MC", "Macerata", "Marche", "043"),
    ("PU", "Pesaro e Urbino", "Marche", "041"),
    ("TO", "Torino", "Piemonte", "001"), ("CN", "Cuneo", "Piemonte", "004"),
    ("AT", "Asti", "Piemonte", "005"),
    ("BA", "Bari", "Puglia", "072"), ("LE", "Lecce", "Puglia", "075"), ("FG", "Foggia", "Puglia", "071"),
    ("SS", "Sassari", "Sardegna", "090"), ("NU", "Nuoro", "Sardegna", "091"),
    ("CA", "Cagliari", "Sardegna", "092"),
    ("PA", "Palermo", "Sicilia", "082"), ("CT", "Catania", "Sicilia", "087"),
    ("ME", "Messina", "Sicilia", "083"),
    ("FI", "Firenze", "Toscana", "048"), ("SI", "Siena", "Toscana", "052"),
    ("MS", "Massa-Carrara", "Toscana", "045"), ("GR", "Grosseto", "Toscana", "053"),
    ("LU", "Lucca", "Toscana", "046"),
    ("TN", "Trento", "Trentino-Alto Adige", "022"), ("BZ", "Bolzano", "Trentino-Alto Adige", "021"),
    ("PG", "Perugia", "Umbria", "054"), ("TR", "Terni", "Umbria", "055"),
    ("AO", "Aosta", "Valle d'Aosta", "007"),
    ("VE", "Venezia", "Veneto", "027"), ("VR", "Verona", "Veneto", "023"),
    ("VI", "Vicenza", "Veneto", "024"), ("BL", "Belluno", "Veneto", "025"),
    ("TV", "Treviso", "Veneto", "026"), ("PD", "Padova", "Veneto", "028"),
]

COMUNI = {
    "AQ": ["L'Aquila", "Sulmona", "Avezzano", "Castel di Sangro"],
    "TE": ["Teramo", "Atri"], "PE": ["Pescara", "Penne"],
    "CS": ["Cosenza", "San Giovanni in Fiore", "Corigliano-Rossano"],
    "RC": ["Reggio di Calabria", "Gerace"],
    "NA": ["Napoli", "Agerola"], "SA": ["Salerno", "Sant'Arsenio", "Castellabate"],
    "AV": ["Avellino", "Montella"],
    "BO": ["Bologna", "Imola", "Monghidoro"], "FC": ["Forlì", "Cesena", "Bagno di Romagna"],
    "PR": ["Parma", "Berceto"], "MO": ["Modena", "Pavullo nel Frignano"],
    "UD": ["Udine", "Tarvisio", "Cividale del Friuli"], "PN": ["Pordenone", "Maniago"],
    "RM": ["Roma", "Subiaco"], "VT": ["Viterbo", "Bagnoregio"], "RI": ["Rieti", "Amatrice"],
    "GE": ["Genova", "Sant'Olcese"], "SV": ["Savona", "Finale Ligure"],
    "IM": ["Imperia", "Dolceacqua"],
    "MI": ["Milano"], "VA": ["Varese", "Gavirate", "Luino"],
    "BG": ["Bergamo", "Castro", "Clusone"], "CO": ["Como", "Cantù"],
    "AN": ["Ancona", "Fabriano"], "MC": ["Macerata", "Camerino"], "PU": ["Pesaro", "Urbino"],
    "TO": ["Torino", "Pinerolo", "Susa"], "CN": ["Cuneo", "Alba", "Mondovì"],
    "AT": ["Asti", "Calliano"],
    "BA": ["Bari", "Alberobello"], "LE": ["Lecce", "Castro", "Otranto"],
    "FG": ["Foggia", "Monte Sant'Angelo"],
    "SS": ["Sassari", "Alghero", "San Teodoro"], "NU": ["Nuoro", "Orgosolo"],
    "CA": ["Cagliari"],
    "PA": ["Palermo", "Cefalù"], "CT": ["Catania", "Zafferana Etnea", "Bronte", "Caltagirone"],
    "ME": ["Messina", "San Teodoro", "Taormina"],
    "FI": ["Firenze", "Borgo San Lorenzo"], "SI": ["Siena", "Montalcino", "Pienza"],
    "MS": ["Aulla", "Pontremoli", "Fivizzano", "Villafranca in Lunigiana"],
    "GR": ["Grosseto", "Scansano"], "LU": ["Lucca", "Castelnuovo di Garfagnana"],
    "TN": ["Trento", "Calliano", "Riva del Garda"], "BZ": ["Bolzano", "Bressanone"],
    "PG": ["Città di Castello"], "TR": ["Narni"],
    "AO": ["Aosta", "Courmayeur", "Saint-Vincent"],
    "VE": ["Venezia", "Chioggia"], "VR": ["Verona", "Sant'Anna d'Alfaedo", "Bardolino"],
    "VI": ["Vicenza", "Bassano del Grappa", "Asiago"],
    "BL": ["Belluno", "Feltre", "Cortina d'Ampezzo", "Agordo", "Pieve di Cadore"],
    "TV": ["Treviso", "Possagno", "Valdobbiadene"], "PD": ["Padova", "Teolo"],
}

VUOTI = {("PE", "Pescara"), ("BO", "Bologna"), ("PN", "Pordenone"), ("RM", "Roma"),
         ("GE", "Genova"), ("MI", "Milano"), ("AN", "Ancona"), ("TO", "Torino"),
         ("BA", "Bari"), ("CA", "Cagliari"), ("PA", "Palermo"), ("FI", "Firenze"),
         ("BZ", "Bolzano"), ("VE", "Venezia"), ("PD", "Padova"), ("NA", "Napoli")}
for s in ("CS", "RC", "AO"):
    VUOTI |= {(s, n) for n in COMUNI[s]}

# ---------------------------------------------------------------- mieli
TIPOLOGIE = [
    ("nazionale", "Miele prodotto in tutto il territorio italiano"),
    ("regionale", "Miele legato al territorio di una regione"),
    ("territoriale", "Miele legato a una zona più piccola di una regione"),
    ("DOP", "Miele a Denominazione di Origine Protetta, con disciplinare di produzione"),
]
MIELI = [
    ("Millefiori", "nazionale"), ("Acacia", "nazionale"), ("Castagno", "nazionale"),
    ("Tiglio", "nazionale"), ("Girasole", "nazionale"), ("Melata di bosco", "nazionale"),
    ("Eucalipto", "nazionale"), ("Ailanto", "nazionale"),
    ("Agrumi di Sicilia", "regionale"), ("Corbezzolo di Sardegna", "regionale"),
    ("Asfodelo di Sardegna", "regionale"), ("Rododendro del Trentino", "regionale"),
    ("Sulla d'Abruzzo", "regionale"), ("Coriandolo delle Marche", "regionale"),
    ("Erica di Liguria", "regionale"),
    ("Miele del Monte Grappa", "territoriale"), ("Timo degli Iblei", "territoriale"),
    ("Miele della Val d'Orcia", "territoriale"), ("Miele delle Langhe", "territoriale"),
    ("Miele della Lunigiana", "DOP"), ("Miele delle Dolomiti Bellunesi", "DOP"),
    ("Miele Varesino", "DOP"),
]
TIP = dict(MIELI)
MIELI_VUOTI = {"Ailanto", "Erica di Liguria", "Miele della Val d'Orcia", "Miele delle Langhe"}
NAZ_PESI = [("Millefiori", 30), ("Acacia", 18), ("Castagno", 18), ("Tiglio", 10),
            ("Melata di bosco", 8), ("Girasole", 8), ("Eucalipto", 10)]
REG_MIELE = {"Sicilia": ["Agrumi di Sicilia"],
             "Sardegna": ["Corbezzolo di Sardegna", "Asfodelo di Sardegna"],
             "Trentino-Alto Adige": ["Rododendro del Trentino"],
             "Abruzzo": ["Sulla d'Abruzzo"], "Marche": ["Coriandolo delle Marche"]}
DOL, LUN, VAR = "Miele delle Dolomiti Bellunesi", "Miele della Lunigiana", "Miele Varesino"

LOCALITA = ["Ca' di Sopra", "Costa d'Oro", "Piano dell'Acqua", "Poggio Alto",
            "Valle Fiorita", "Colle San Marco", "Fontanelle", "Le Querce",
            "Pian dei Castagni", "Prato Grande", "Bosco Nero", "Case Sparse",
            "La Fornace", "Il Mulino", "Sant'Antonio", "Cascina Vecchia",
            "Masseria Bianca", "Contrada Lupo", "Borgo Vecchio", "I Ronchi",
            "Pra' di Mezzo", "Valletta", "Serra Alta", "Monte Croce", "Cerreto",
            "Le Coste", "Ronco Basso", "Malga Fiorita", "Podere Sole", "Uliveto",
            "Castagneto", "Tre Fontane", "Pietralunga", "Fonte dell'Orso",
            "Campo d'Api", "Vigna Vecchia", "Rio Secco", "Belvedere", "La Pineta",
            "Crocevia"]

RESA = {2021: 9, 2022: 17, 2023: 24, 2024: 16, 2025: 19, 2026: 18}

# ---------------------------------------------------------------- persone
DESIGNED = [  # id, cognome, nome, sesso, anno nascita, apiari
    ("rossi1", "Rossi", "Mario", "M", 1971, [
        ("rossi1_feltre", "BL", "Feltre", DOL, 6, 2021, {2025: "180.50"}),
        ("rossi1_treviso", "TV", "Treviso", "Millefiori", 15, 2022, None)]),
    ("rossi2", "Rossi", "Mario", "M", 1985, [
        ("rossi2_agordo", "BL", "Agordo", DOL, 5, 2021, {2025: "95.00"}),
        ("rossi2_bardolino", "VR", "Bardolino", "Acacia", 20, 2023, None)]),
    ("zanella", "Zanella", "Paola", "F", None, [
        ("zanella_belluno", "BL", "Belluno", DOL, 8, 2021, {2025: "210.00"}),
        ("zanella_cortina", "BL", "Cortina d'Ampezzo", DOL, 4, 2022, {2024: "r", 2025: None, 2026: "r"}),
        ("zanella_pieve", "BL", "Pieve di Cadore", "Castagno", 12, 2021, None)]),
    ("bertolini", "Bertolini", "Sara", "F", None, [
        ("bertolini_aulla", "MS", "Aulla", LUN, 7, 2021, {2025: "132.40"}),
        ("bertolini_pieve", "BL", "Pieve di Cadore", DOL, 4, 2026, "never")]),
    ("ferrari", "Ferrari", "Giorgio", "M", None, [
        ("ferrari_pontremoli", "MS", "Pontremoli", LUN, 5, 2022, {2025: "88.00"}),
        ("ferrari_valdobbiadene", "TV", "Valdobbiadene", "Millefiori", 18, 2021, None)]),
    ("galeotti", "Galeotti", "Elena", "F", None, [
        ("galeotti_fivizzano", "MS", "Fivizzano", LUN, 4, 2021, {2025: "64.50"}),
        ("galeotti_villafranca", "MS", "Villafranca in Lunigiana", "Castagno", 10, 2021, None),
        ("galeotti_castelnuovo", "LU", "Castelnuovo di Garfagnana", "Castagno", 14, 2023, None)]),
    ("brambilla", "Brambilla", "Luca", "M", None, [
        ("brambilla_gavirate", "VA", "Gavirate", VAR, 6, 2021, {2025: "120.75"}),
        ("brambilla_luino", "VA", "Luino", VAR, 5, 2021, {2024: "r", 2025: None}),
        ("brambilla_varese", "VA", "Varese", "Acacia", 22, 2022, None)]),
    ("martini", "Martini", "Franco", "M", None, [
        ("martini_monghidoro", "BO", "Monghidoro", "Castagno", 80, 2021,
         {2023: "2400.00", 2025: "1850.00"})]),
    ("sanna", "Sanna", "Antonio", "M", None, [
        ("sanna_orgosolo", "NU", "Orgosolo", "Corbezzolo di Sardegna", 75, 2021, {2025: "1850.00"}),
        ("sanna_alghero", "SS", "Alghero", "Eucalipto", 20, 2022, None)]),
    ("conti", "Conti", "Roberto", "M", None, [
        ("conti_alba", "CN", "Alba", "Acacia", 70, 2021, {2024: "1850.00", 2025: "1610.00"})]),
    ("lombardi", "Lombardi", "Ivo", "M", None, [
        ("lombardi_pinerolo", "TO", "Pinerolo", "Millefiori", 9, 2023,
         {2024: "210.00", 2025: "0.00", 2026: None})]),
    ("pellegrini", "Pellegrini", "Carlo", "M", None, [
        ("pellegrini_camerino", "MC", "Camerino", "Coriandolo delle Marche", 10, 2022, "never")]),
    ("dangelo", "D'Angelo", "Niccolò", "M", None, [
        ("dangelo_aquila", "AQ", "L'Aquila", "Sulla d'Abruzzo", 12, 2021, None),
        ("dangelo_sulmona", "AQ", "Sulmona", "Sulla d'Abruzzo", 18, 2022, None),
        ("dangelo_atri", "TE", "Atri", "Millefiori", 9, 2024, None)]),
    ("dellacqua", "Dell'Acqua", "Marta", "F", None, [
        ("dellacqua_santolcese", "GE", "Sant'Olcese", "Millefiori", 8, 2021, None),
        ("dellacqua_finale", "SV", "Finale Ligure", "Castagno", 11, 2021, None),
        ("dellacqua_dolceacqua", "IM", "Dolceacqua", "Millefiori", 6, 2023, None)]),
    ("fae", "Faè", "Gioele", "M", None, [
        ("fae_possagno", "TV", "Possagno", "Miele del Monte Grappa", 30, 2026, {2026: "610.00"}),
        ("fae_bassano", "VI", "Bassano del Grappa", "Miele del Monte Grappa", 25, 2026, "never")]),
    ("russo", "Russo", "Salvatore", "M", None, [
        ("russo_caltagirone", "CT", "Caltagirone", "Timo degli Iblei", 28, 2026, {2026: "540.50"}),
        ("russo_bronte", "CT", "Bronte", "Agrumi di Sicilia", 16, 2021, None)]),
    ("moretti", "Moretti", "Anna", "F", None, [
        ("moretti_otranto", "LE", "Otranto", "Millefiori", 12, 2025, {2025: "245.00", 2026: None})]),
    ("greco", "Greco", "Pietro", "M", None, [
        ("greco_alberobello", "BA", "Alberobello", "Millefiori", 1, 2022, None)]),
    ("bianchi1", "Bianchi", "Giulia", "F", None, [
        ("bianchi1_amatrice", "RI", "Amatrice", "Millefiori", 10, 2021, None),
        ("bianchi1_bagnoregio", "VT", "Bagnoregio", "Girasole", 14, 2022, None)]),
    ("bianchi2", "Bianchi", "Giulia", "F", None, []),
    ("costa", "Costa", "Elisa", "F", None, []),
    ("barbieri", "Barbieri", "Ugo", "M", None, []),
    ("dellorto", "Dell'Orto", "Simone", "M", None, []),
    ("villa", "Villa", "Nadia", "F", None, []),
    ("gentile", "Gentile", "Bruno", "M", None, []),
]

COGNOMI = {
    "Veneto": ["Zanon", "Bortolin", "Dal Molin", "Pavan", "Toffolo", "Zago", "Marcon", "Visentin"],
    "Friuli-Venezia Giulia": ["Furlan", "Del Fabbro", "Tomasin", "Zanier"],
    "Trentino-Alto Adige": ["Gruber", "Moser", "Pichler", "Oberhofer", "Dallapiccola"],
    "Lombardia": ["Colombo", "Fumagalli", "Galli", "Mauri", "Sala", "Cattaneo"],
    "Piemonte": ["Gallo", "Bertola", "Ferrero", "Giordano", "Rinaudo"],
    "Liguria": ["Parodi", "Ferrando", "Repetto", "Canepa"],
    "Emilia-Romagna": ["Bassi", "Righi", "Montanari", "Guidi", "Casadei"],
    "Toscana": ["Bini", "Mazzoni", "Lenzi", "Cecchi", "Innocenti", "Baldi"],
    "Umbria": ["Tittarelli", "Ceccarelli", "Brunetti"],
    "Marche": ["Cingolani", "Pierini", "Santarelli", "Mancinelli"],
    "Lazio": ["Proietti", "De Marco", "Ciani", "Mariani"],
    "Abruzzo": ["Di Felice", "Di Stefano", "D'Alessandro", "Ricciuti"],
    "Campania": ["Esposito", "Ruggiero", "De Luca", "Capasso"],
    "Puglia": ["Lorusso", "Caputo", "Lacatena", "Strippoli"],
    "Sicilia": ["La Rosa", "Lo Presti", "Catalano", "Scuderi", "Pappalardo"],
    "Sardegna": ["Pinna", "Piras", "Deiana", "Murgia", "Porcu"],
}
NOMI_M = ["Marco", "Luca", "Andrea", "Paolo", "Stefano", "Davide", "Matteo", "Alessandro",
          "Giuseppe", "Francesco", "Lorenzo", "Nicola", "Fabio", "Enrico", "Massimo",
          "Claudio", "Walter", "Diego", "Tommaso", "Giacomo"]
NOMI_F = ["Chiara", "Francesca", "Laura", "Silvia", "Valentina", "Martina", "Federica",
          "Alessia", "Sofia", "Irene", "Lucia", "Daniela", "Monica", "Giorgia",
          "Roberta", "Ilaria", "Beatrice", "Teresa"]
PESI_REG = {"Veneto": 3, "Toscana": 3, "Piemonte": 2, "Lombardia": 2, "Emilia-Romagna": 2,
            "Sicilia": 2, "Sardegna": 2, "Trentino-Alto Adige": 2, "Marche": 1, "Abruzzo": 1,
            "Lazio": 1, "Puglia": 1, "Campania": 1, "Liguria": 1,
            "Friuli-Venezia Giulia": 1, "Umbria": 1}
N_CASUALI = 40


def ascii_(s):
    return unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode()


def slug(s):
    return "".join(c for c in ascii_(s).lower() if c.isalnum())


# ---------------------------------------------------------------- codice fiscale
MESI = "ABCDEHLMPRST"
DISPARI = dict(zip("0123456789", [1, 0, 5, 7, 9, 13, 15, 17, 19, 21]))
DISPARI.update(dict(zip("ABCDEFGHIJKLMNOPQRSTUVWXYZ",
                        [1, 0, 5, 7, 9, 13, 15, 17, 19, 21, 2, 4, 18, 20, 11, 3, 6, 8,
                         12, 14, 16, 10, 22, 25, 24, 23])))


def _cv(s):
    lettere = [c for c in ascii_(s).upper() if c.isalpha()]
    cons = [c for c in lettere if c not in "AEIOU"]
    voc = [c for c in lettere if c in "AEIOU"]
    return cons, voc


def cod_cognome(s):
    cons, voc = _cv(s)
    return "".join((cons + voc + ["X"] * 3)[:3])


def cod_nome(s):
    cons, voc = _cv(s)
    if len(cons) >= 4:
        return cons[0] + cons[2] + cons[3]
    return "".join((cons + voc + ["X"] * 3)[:3])


def controllo(cf15):
    tot = 0
    for i, c in enumerate(cf15):
        if i % 2 == 0:
            tot += DISPARI[c]
        else:
            tot += int(c) if c.isdigit() else ord(c) - 65
    return chr(65 + tot % 26)


CF_USATI = set()


def codice_fiscale(p):
    while True:
        giorno = p["giorno"] + (40 if p["sesso"] == "F" else 0)
        belfiore = "Z9" + f"{random.randint(1, 99):02d}"  # codice estero inesistente
        cf15 = (cod_cognome(p["cognome"]) + cod_nome(p["nome"]) + f"{p['anno'] % 100:02d}"
                + MESI[p["mese"] - 1] + f"{giorno:02d}" + belfiore)
        cf = cf15 + controllo(cf15)
        if cf not in CF_USATI:
            CF_USATI.add(cf)
            return cf


# ---------------------------------------------------------------- territorio: righe
prov = {s: dict(sigla=s, nome=n, regione=r, pref=p) for s, n, r, p in PROVINCE}
assert len(prov) == 57 and set(COMUNI) <= set(prov)
comuni = []
for s, _, r, pref in PROVINCE:
    n = random.randint(1, 8)
    for nome in sorted(COMUNI.get(s, []), key=lambda x: ascii_(x).lower()):
        comuni.append(dict(codice=f"{pref}{n:03d}", nome=nome, sigla=s, regione=r))
        n += random.randint(2, 15)
assert len(comuni) == 133 and len({c["codice"] for c in comuni}) == 133
com_by = {(c["sigla"], c["nome"]): c for c in comuni}
assert VUOTI <= set(com_by)
consentiti = [c for c in comuni if (c["sigla"], c["nome"]) not in VUOTI]
cons_reg = defaultdict(list)
for c in consentiti:
    cons_reg[c["regione"]].append(c)
REG_CON_APIARI = sorted(cons_reg)
assert len(REG_CON_APIARI) == 16


def miele_casuale(reg):
    if reg in REG_MIELE and random.random() < 0.35:
        return random.choice(REG_MIELE[reg])
    scelte = [(m, w) for m, w in NAZ_PESI
              if not (m == "Eucalipto" and reg not in SUD)
              and not (m == "Girasole" and reg not in CENTRO)]
    return random.choices([m for m, _ in scelte], [w for _, w in scelte])[0]


def arnie_casuali(a=2, b=60, moda=12):
    return max(1, int(round(random.triangular(a, b, moda))))


def anno_inizio():
    return random.choices(range(2021, 2027), [45, 15, 15, 10, 8, 7])[0]


# ---------------------------------------------------------------- persone e apiari
persone = []
apiari = []
nomi_usati = set()
cognomi_designed = {d[1] for d in DESIGNED}
assert not cognomi_designed & {c for l in COGNOMI.values() for c in l}


def nuova_persona(pid, cognome, nome, sesso, anno, designed, home=None):
    p = dict(id=pid, cognome=cognome, nome=nome, sesso=sesso,
             anno=anno or random.randint(1955, 2000), mese=random.randint(1, 12),
             giorno=random.randint(1, 28), designed=designed, home=home)
    persone.append(p)
    return p


def nuovo_apiario(p, label, comune, miele, arnie, start, spec):
    a = dict(label=label, persona=p, comune=comune, miele=miele, arnie=arnie,
             start=start, spec=spec, localita=random.choice(LOCALITA))
    apiari.append(a)
    return a


for pid, cog, nom, sx, anno, lista in DESIGNED:
    p = nuova_persona(pid, cog, nom, sx, anno, True)
    nomi_usati.add((cog, nom))
    for label, s, cnome, m, arnie, start, spec in lista:
        c = com_by[(s, cnome)]
        assert (s, cnome) not in VUOTI
        nuovo_apiario(p, label, c, m, arnie, start, spec)
    if pid == "martini":
        er = [c for c in cons_reg["Emilia-Romagna"]]
        for i in range(1, 12):
            c = random.choice(er)
            nuovo_apiario(p, f"martini_{i:02d}", c, miele_casuale(c["regione"]),
                          arnie_casuali(10, 60, 30), random.randint(2021, 2024), None)
# omonimi con anni di nascita diversi
b1, b2 = [p for p in persone if p["id"] in ("bianchi1", "bianchi2")]
while b2["anno"] % 100 == b1["anno"] % 100:
    b2["anno"] = random.randint(1955, 2000)

homes = list(REG_CON_APIARI)
homes += random.choices(list(PESI_REG), list(PESI_REG.values()), k=N_CASUALI - len(homes))
random.shuffle(homes)
casuali = []
for i, reg in enumerate(homes):
    sx = "F" if random.random() < 0.45 else "M"
    while True:
        cog = random.choice(COGNOMI[reg])
        nom = random.choice(NOMI_F if sx == "F" else NOMI_M)
        if (cog, nom) not in nomi_usati:
            break
    nomi_usati.add((cog, nom))
    p = nuova_persona(f"cas{i + 1:02d}", cog, nom, sx, None, False, reg)
    casuali.append(p)
    n_ap = random.choices(range(1, 9), [30, 25, 15, 12, 8, 5, 3, 2])[0]
    for _ in range(n_ap):
        if random.random() < 0.10:
            c = random.choice([c for c in consentiti if c["regione"] != reg])
        else:
            c = random.choice(cons_reg[reg])
        nuovo_apiario(p, None, c, miele_casuale(c["regione"]), arnie_casuali(),
                      anno_inizio(), None)

# copertura: ogni comune consentito ha almeno un apiario
usati = {id(a["comune"]) for a in apiari}
for c in consentiti:
    if id(c) not in usati:
        cand = [p for p in casuali if p["home"] == c["regione"]] or casuali
        p = random.choice(cand)
        nuovo_apiario(p, None, c, miele_casuale(c["regione"]), arnie_casuali(),
                      anno_inizio(), None)
        usati.add(id(c))

# copertura dei mieli: tutti usati tranne i 4 previsti
for m, t in MIELI:
    if m in MIELI_VUOTI or any(a["miele"] == m for a in apiari):
        continue
    if t == "regionale":
        ok = lambda reg: m in REG_MIELE.get(reg, [])
    elif m == "Eucalipto":
        ok = lambda reg: reg in SUD
    elif m == "Girasole":
        ok = lambda reg: reg in CENTRO
    else:
        ok = lambda reg: True
    cnt = Counter(a["miele"] for a in apiari)
    cand = [a for a in apiari if not a["persona"]["designed"] and ok(a["comune"]["regione"])
            and TIP[a["miele"]] == "nazionale" and cnt[a["miele"]] >= 3]
    random.choice(cand)["miele"] = m

# codici apiario: per anno di inizio, poi a caso
random.shuffle(apiari)
apiari.sort(key=lambda a: a["start"])
for i, a in enumerate(apiari, 1):
    a["codice"] = f"AP{i:03d}"
ap_label = {a["label"]: a for a in apiari if a["label"]}


# ---------------------------------------------------------------- produzione
def quantita_casuale(arnie, anno):
    q = arnie * RESA[anno] * random.uniform(0.55, 1.45)
    lim = 2390 if anno == 2023 else 1840
    if q >= lim:
        q = lim - random.uniform(10, 200)
    r = random.random()
    if r < 0.5:
        d = Decimal(round(q))
    elif r < 0.8:
        d = Decimal(round(q * 2)) / 2
    else:
        d = Decimal(str(round(q, 2)))
    d = max(d, Decimal(1)).quantize(D2)
    assert d < lim
    return d


prod = {}  # (codice, anno) -> Decimal
for a in sorted(apiari, key=lambda a: a["codice"]):
    if a["spec"] == "never":
        continue
    spec = a["spec"] or {}
    for y in range(max(a["start"], 2021), 2027):
        if y in spec:
            v = spec[y]
            if v is None:
                continue
            q = quantita_casuale(a["arnie"], y) if v == "r" else Decimal(v).quantize(D2)
        else:
            if random.random() >= (0.7 if y == 2026 else 0.9):
                continue
            q = quantita_casuale(a["arnie"], y)
        prod[(a["codice"], y)] = q

# ---------------------------------------------------------------- email, username, siti, hash
gruppi = Counter((p["nome"], p["cognome"]) for p in persone)
DOMINI = ["example.com", "example.org", "example.net"]
for p in persone:
    p["cf"] = codice_fiscale(p)
    local = f"{slug(p['nome'])}.{slug(p['cognome'])}"
    if gruppi[(p["nome"], p["cognome"])] > 1:
        local += f"{p['anno'] % 100:02d}"
    p["email"] = f"{local}@{random.choice(DOMINI)}"
    p["user0"] = slug(p["nome"])[0] + slug(p["cognome"])
    if random.random() < 0.4:
        modello = random.choice(["miele{c}", "apicoltura{c}", "{n}{c}miele", "api{c}"])
        p["sito"] = "https://www." + modello.format(c=slug(p["cognome"]), n=slug(p["nome"])) + ".example"
    else:
        p["sito"] = None
basi = Counter(p["user0"] for p in persone)
for p in persone:
    p["username"] = p["user0"] + (f"{p['anno'] % 100:02d}" if basi[p["user0"]] > 1 else "")
for campo in ("cf", "email", "username"):
    vals = [p[campo].lower() for p in persone]
    assert len(vals) == len(set(vals)), campo


def bcrypt(pw):
    out = subprocess.run(["/usr/sbin/htpasswd", "-nbBC", "10", "x", pw],
                         capture_output=True, text=True, check=True).stdout.strip()
    h = out.split(":", 1)[1]
    assert h.startswith("$2y$10$") and len(h) == 60
    return h


for p in persone:
    p["hash"] = bcrypt(PASSWORD)

# ---------------------------------------------------------------- SQL
def q(v):
    if v is None:
        return "NULL"
    if isinstance(v, int):
        return str(v)
    if isinstance(v, Decimal):
        return f"{v:.2f}"
    return "'" + str(v).replace("'", "''") + "'"


def insert(f, tab, colonne, righe, blocco=100):
    f.write(f"-- {tab}\n")
    for i in range(0, len(righe), blocco):
        f.write(f"INSERT INTO {tab} ({', '.join(colonne)}) VALUES\n")
        f.write(",\n".join("(" + ", ".join(q(v) for v in r) + ")" for r in righe[i:i + blocco]))
        f.write(";\n\n")


persone_out = list(persone)
random.shuffle(persone_out)
with open(sys.argv[1], "w", encoding="utf-8") as f:
    f.write("-- Miele: dati di prova per lo schema di 01_SOL_miele.md\n"
            "-- Crea il database miele_prova (se esiste lo cancella e lo ricrea).\n"
            "-- Persone, codici fiscali, email e siti inventati.\n"
            "-- Codici dei comuni: prefisso ISTAT della provincia, numero inventato.\n"
            f"-- Password di prova di tutti gli apicoltori: {PASSWORD} "
            "(hash bcrypt, per password_verify in PHP).\n\n"
            "SET NAMES utf8mb4;\n"
            "DROP DATABASE IF EXISTS miele_prova;\n"
            "CREATE DATABASE miele_prova CHARACTER SET utf8mb4;\n"
            "USE miele_prova;\n\n")
    f.write(CREATE + "\n\n")
    insert(f, "REGIONE", ["nome"], [(r,) for r in REGIONI])
    insert(f, "PROVINCIA", ["sigla", "nome", "nome_regione"],
           [(s, n, r) for s, n, r, _ in PROVINCE])
    insert(f, "COMUNE", ["codice", "nome", "sigla_provincia"],
           [(c["codice"], c["nome"], c["sigla"]) for c in comuni])
    insert(f, "TIPOLOGIA", ["nome", "descrizione"], TIPOLOGIE)
    insert(f, "MIELE", ["denominazione", "nome_tipologia"], MIELI)
    insert(f, "APICOLTORE", ["codice_fiscale", "nome", "cognome", "email", "sito_web",
                             "username", "password_hash"],
           [(p["cf"], p["nome"], p["cognome"], p["email"], p["sito"], p["username"], p["hash"])
            for p in persone_out])
    insert(f, "APIARIO", ["codice", "num_arnie", "localita", "codice_fiscale",
                          "denominazione_miele", "codice_comune"],
           [(a["codice"], a["arnie"], a["localita"], a["persona"]["cf"], a["miele"],
             a["comune"]["codice"]) for a in sorted(apiari, key=lambda a: a["codice"])])
    insert(f, "PRODUZIONE", ["codice_apiario", "anno", "quantita"],
           [(c, y, v) for (c, y), v in sorted(prod.items(), key=lambda kv: (kv[0][1], kv[0][0]))])

# ---------------------------------------------------------------- righe attese
reg_of = lambda a: a["comune"]["regione"]
P = lambda pid: next(p for p in persone if p["id"] == pid)
ap_di = defaultdict(list)
for a in apiari:
    ap_di[a["persona"]["cf"]].append(a)
prod_rif = {c: v for (c, y), v in prod.items() if y == RIF}

# 4a
r4a = [a for a in apiari if TIP[a["miele"]] == "DOP" and reg_of(a) == "Veneto"]
s4a = {a["persona"]["cf"] for a in r4a}
s4a_nocf = {(a["persona"]["cognome"], a["persona"]["nome"]) for a in r4a}
s4a_prod = {a["persona"]["cf"] for a in r4a if any((a["codice"], y) in prod for y in ANNI)}
s4a_int = ({a["persona"]["cf"] for a in apiari if TIP[a["miele"]] == "DOP"}
           & {a["persona"]["cf"] for a in apiari if reg_of(a) == "Veneto"})
assert (len(s4a), len(r4a), len(s4a_nocf), len(s4a_prod), len(s4a_int)) == (4, 5, 3, 3, 5)

# 4b
ap_reg = Counter(reg_of(a) for a in apiari)
ap_com = Counter(a["comune"]["codice"] for a in apiari)
star = {}
for r in REGIONI:
    pr = [p for p in prov.values() if p["regione"] == r]
    tot = 0
    for p in pr:
        cc = [c for c in comuni if c["sigla"] == p["sigla"]]
        tot += sum(max(1, ap_com[c["codice"]]) for c in cc) if cc else 1
    star[r] = tot if pr else 1
assert len(ap_reg) == 16

# 4c / A6
kg_tip_rif = defaultdict(Decimal)
kg_tip_tutti = defaultdict(Decimal)
cod2ap = {a["codice"]: a for a in apiari}
for (c, y), v in prod.items():
    kg_tip_tutti[TIP[cod2ap[c]["miele"]]] += v
    if y == RIF:
        kg_tip_rif[TIP[cod2ap[c]["miele"]]] += v
assert set(kg_tip_rif) == {"nazionale", "regionale", "DOP"}
assert kg_tip_rif["DOP"] == Decimal("891.15")
assert kg_tip_tutti["territoriale"] == Decimal("1150.50")
a6 = [t for t, v in kg_tip_rif.items() if v > 1000]
a6_tutti = [t for t, v in kg_tip_tutti.items() if v > 1000]
assert sorted(a6) == ["nazionale", "regionale"] and len(a6_tutti) == 4

# L1, L3, L4
senza_ap = [p for p in persone if not ap_di[p["cf"]]]
assert len(senza_ap) == 6
l3 = [a for a in apiari if a["codice"] not in prod_rif]
mai = [a for a in apiari if not any((a["codice"], y) in prod for y in ANNI)]
c24 = {c for (c, y) in prod if y == 2024}
c25 = {c for (c, y) in prod if y == 2025}
entrambi, solo24, solo25 = len(c24 & c25), len(c24 - c25), len(c25 - c24)

# A1, A2
vals = list(prod_rif.values())
somma = sum(vals)
media6 = (somma / len(vals)).quantize(Decimal("0.000001"), ROUND_HALF_UP)
media1 = media6.quantize(Decimal("0.1"), ROUND_HALF_UP)
assert min(vals) == 0 and max(vals) == Decimal("1850.00")
per_anno = {y: (sum(v for (c, yy), v in prod.items() if yy == y),
                sum(1 for (c, yy) in prod if yy == y)) for y in ANNI}
anni_vuoti = [y for y in ANNI if per_anno[y][1] == 0]
assert anni_vuoti == [2020]

# A3, A4
kg_pers = {}
for p in persone:
    righe = [prod_rif[a["codice"]] for a in ap_di[p["cf"]] if a["codice"] in prod_rif]
    kg_pers[p["cf"]] = sum(righe) if righe else None
a3 = [p for p in persone if kg_pers[p["cf"]] is not None]
a3_nomi = {(p["cognome"], p["nome"]) for p in a3}
a4_null = [p for p in persone if kg_pers[p["cf"]] is None]
a4_zero = [p for p in persone if kg_pers[p["cf"]] == 0]
a4_nomi = {(p["cognome"], p["nome"]) for p in persone}

# A5
n_ap = {p["cf"]: len(ap_di[p["cf"]]) for p in persone}
a5 = [p for p in persone if n_ap[p["cf"]] >= 3]
a5_piu = [p for p in persone if n_ap[p["cf"]] > 3]
per_nome = Counter()
for p in persone:
    per_nome[(p["cognome"], p["nome"])] += n_ap[p["cf"]]
a5_nomi = [k for k, v in per_nome.items() if v >= 3]
n_prod = {p["cf"]: sum(1 for a in ap_di[p["cf"]] for y in ANNI if (a["codice"], y) in prod)
          for p in persone}
a5_fan = [p for p in persone if n_prod[p["cf"]] >= 3]
for pid in ("zanella", "galeotti", "brambilla", "dangelo", "dellacqua"):
    assert n_ap[P(pid)["cf"]] == 3
assert n_ap[P("martini")["cf"]] == 12 and per_nome[("Rossi", "Mario")] == 4

# A7
reg_vuote = [r for r in REGIONI if ap_reg[r] == 0]
sbagliata = 0
reg_sbagliata = set()
for r in REGIONI:
    pr = [p for p in prov.values() if p["regione"] == r]
    if not pr:
        sbagliata += 1; reg_sbagliata.add(r); continue
    for p in pr:
        cc = [c for c in comuni if c["sigla"] == p["sigla"]]
        if not cc:
            sbagliata += 1; reg_sbagliata.add(r); continue
        for c in cc:
            if ap_com[c["codice"]] == 0:
                sbagliata += 1; reg_sbagliata.add(r)
assert len(reg_vuote) == 4 and sbagliata == 27 and len(reg_sbagliata) == 19

# N1, N2
mx = max(vals)
n1 = [c for c, v in prod_rif.items() if v == mx]
n1_tutti_anni = [k for k, v in prod.items() if v == mx]
mx_tutti = max(prod.values())
n1_sub = [c for c, v in prod_rif.items() if v == mx_tutti]
assert len(n1) == 2 and len(n1_tutti_anni) == 3 and mx_tutti == Decimal("2400.00") and not n1_sub
assert list(prod.values()).count(Decimal("2400.00")) == 1
n2 = [c for c, v in prod_rif.items() if v > media6]
media_tutti = (sum(prod.values()) / len(prod)).quantize(Decimal("0.000001"), ROUND_HALF_UP)
n2_tutti = [c for c, v in prod_rif.items() if v > media_tutti]

# extra
mieli_vuoti = sorted(m for m, _ in MIELI if not any(a["miele"] == m for a in apiari))
assert set(mieli_vuoti) == MIELI_VUOTI
com_usati = {a["comune"]["codice"] for a in apiari}
assert len(com_usati) == 109
nomi_com_usati = {cod: c["nome"] for c in comuni for cod in [c["codice"]] if cod in com_usati}
gruppi_nome_com = len(set(nomi_com_usati.values()))
pers_ap = lambda p: f"{p['cognome']} {p['nome']}"


# ---------------------------------------------------------------- riepilogo
def cod(label):
    return ap_label[label]["codice"]


def kg(v):
    return f"{v:.2f}"


L = []
w = L.append
w("# Miele: dati di prova\n")
w("- Script: `datiProvaMiele.sql`, nel repo in `26-27_avoGit/5_info/04_sql_miele/` con `genMiele.py` e `verificaMiele.py`. Crea il database `miele_prova` (se esiste lo cancella e "
  "lo ricrea) con le tabelle di `01_SOL_miele.md`.")
w("- Generato da `genMiele.py` (seed 2023). Password di prova nel commento in testa allo script.")
w(f"- Righe attese calcolate dal generatore e verificate su MAMP (MySQL 8.0.46) il 2026-12-16 con "
  f"`verificaMiele.py`. Anno {RIF} (`YEAR(CURDATE()) - 1` nel 2026).")
w("- Da terminale il client di MAMP si collega in latin1 e mostra gli accenti come `�`: i dati sono giusti "
  "(lo script usa `SET NAMES utf8mb4`). In PHP serve `mysqli_set_charset($conn, 'utf8mb4')`.\n")

w("## Tabelle\n")
w("| Tabella | Righe |\n|---|---|")
for t, n in [("REGIONE", len(REGIONI)), ("PROVINCIA", len(PROVINCE)), ("COMUNE", len(comuni)),
             ("TIPOLOGIA", len(TIPOLOGIE)), ("MIELE", len(MIELI)),
             ("APICOLTORE", len(persone)), ("APIARIO", len(apiari)),
             ("PRODUZIONE", len(prod))]:
    w(f"| {t} | {n} |")
w("")

w("## Casi messi apposta\n")
w("| Caso | Dati | Query |\n|---|---|---|")
casi = [
    ("Omonimi", f"Due Rossi Mario (2 apiari ciascuno); due Bianchi Giulia, una senza apiari",
     "4a, A3, A4, A5 senza codice fiscale"),
    ("DOP e Veneto su apiari diversi", f"Ferrari Giorgio: Lunigiana a Pontremoli ({cod('ferrari_pontremoli')}), "
     f"Millefiori a Valdobbiadene ({cod('ferrari_valdobbiadene')})", "4a con INTERSECT o due JOIN separati"),
    ("Due DOP in Veneto", f"Zanella Paola: Belluno e Cortina d'Ampezzo", "4a senza DISTINCT"),
    ("DOP in Veneto mai dichiarato", f"Bertolini Sara: Pieve di Cadore ({cod('bertolini_pieve')}), aperto nel 2026",
     "4a con JOIN PRODUZIONE"),
    ("Regioni senza apiari", "Molise senza province; Basilicata: Potenza senza comuni; "
     "Calabria e Valle d'Aosta: comuni senza apiari", "4b, A7"),
    ("Comuni vuoti in regioni con apiari", "16 comuni (es. Milano, Roma, Napoli); provincia di Lecco senza comuni",
     "A7 sbagliata"),
    ("Regione tutta coperta", "Umbria: ogni comune ha almeno un apiario", "A7 sbagliata (l'unica che manca)"),
    ("Comuni omonimi", "Castro (BG, LE), Calliano (AT, TN), San Teodoro (SS, ME)",
     "GROUP BY COMUNE.nome invece del codice (I4)"),
    ("Territoriale solo dal 2026", f"Faè Gioele e Russo Salvatore: 610.00 + 540.50 = 1150.50 nel 2026",
     "4c (0 kg nel 2025), A6 senza WHERE"),
    ("DOP sotto soglia", "DOP 2025 = 891.15", "A6"),
    ("Pari merito al massimo", f"1850.00 nel 2025: {cod('martini_monghidoro')} (Martini) e "
     f"{cod('sanna_orgosolo')} (Sanna); 1850.00 nel 2024: {cod('conti_alba')} (Conti); "
     f"massimo assoluto 2400.00 nel 2023 ({cod('martini_monghidoro')})", "N1"),
    ("Produzione zero", f"Lombardi Ivo: 0.00 nel 2025 ({cod('lombardi_pinerolo')})",
     "A1 (MIN), A4 (0 dichiarato o nessuna dichiarazione)"),
    ("2024 sì, 2025 no", f"Zanella, Cortina ({cod('zanella_cortina')}); Brambilla, Luino ({cod('brambilla_luino')})",
     "L3, L4"),
    ("Mai dichiarato", f"Pellegrini ({cod('pellegrini_camerino')}), Faè a Bassano ({cod('fae_bassano')}), "
     f"Bertolini a Pieve ({cod('bertolini_pieve')})", "L3 senza anno, A4"),
    ("Solo 2025", f"Moretti Anna, Otranto ({cod('moretti_otranto')}): aperto nel 2025, niente nel 2026", "L4"),
    ("Apicoltori senza apiari", ", ".join(pers_ap(p) for p in senza_ap), "L1, L2, A4"),
    ("Molti apiari", f"Martini Franco: 12 apiari in Emilia-Romagna, più d'uno nello stesso comune", "A5"),
    ("Esattamente 3 apiari", f"{len(a5) - len(a5_piu)} apicoltori, tra cui Zanella, Galeotti, Brambilla, "
     "D'Angelo, Dell'Acqua", "A5 (>= 3 o > 3)"),
    ("Mieli senza apiari", ", ".join(mieli_vuoti), "LEFT JOIN da MIELE"),
    ("Apostrofi e accenti", "D'Angelo Niccolò, Dell'Acqua, Faè, Forlì-Cesena, Cefalù, località Ca' di Sopra",
     "stringhe in SQL e in PHP"),
    ("Una sola arnia", f"Greco Pietro ({cod('greco_alberobello')})", "CHECK num_arnie >= 1, MIN"),
    ("Sito web vuoto", f"{sum(1 for p in persone if p['sito'] is None)} apicoltori su {len(persone)} senza sito",
     "IS NULL, COUNT(sito_web)"),
]
for c in casi:
    w("| " + " | ".join(c) + " |")
w("")

w("## Righe attese\n")
w("| Query | Righe | Da guardare | Se sbagliata |\n|---|---|---|---|")
righe = [
    ("4a", str(len(s4a)), "i due Rossi Mario distinti",
     f"senza DISTINCT {len(r4a)}; DISTINCT senza CF {len(s4a_nocf)}; con JOIN PRODUZIONE {len(s4a_prod)}; "
     f"INTERSECT «ha un DOP» e «ha un apiario in Veneto» {len(s4a_int)}"),
    ("4b solo regioni con apiari", str(len(ap_reg)), "mancano 4 regioni", "—"),
    ("4b tutte le regioni", str(len(REGIONI)), "4 regioni a 0", "COUNT(*): vedi tabella sotto"),
    ("4c", str(len(TIPOLOGIE)), "territoriale a 0", "anno nel WHERE: 3; JOIN invece di LEFT JOIN: 3; "
     "senza COALESCE: territoriale NULL; anno 2026: territoriale 1150.50"),
    ("L1, L2", str(len(senza_ap)), "", "JOIN invece di LEFT JOIN: 0"),
    ("L3", str(len(l3)), "", f"anno nel WHERE: 0; senza anno: {len(mai)} (mai dichiarato)"),
    ("L4", str(entrambi + solo24 + solo25),
     f"{entrambi} con tutti e due gli anni, {solo24} solo 2024, {solo25} solo 2025",
     f"UNION ALL: {2 * entrambi + solo24 + solo25}; solo la prima SELECT: {entrambi + solo24}"),
    ("A1", "1", f"somma {kg(somma)}, media {media1}, min 0.00, max 1850.00, dichiarazioni {len(vals)}", ""),
    ("A2", str(len(ANNI) - len(anni_vuoti)), "dal 2021 al 2026", ""),
    ("A3", str(len(a3)), "Lombardi c'è, con 0.00",
     f"GROUP BY solo cognome, nome: {len(a3_nomi)} (i Rossi Mario sommati)"),
    ("A4", str(len(persone)), f"{len(a4_null) + len(a4_zero)} a 0 ({len(a4_null)} senza dichiarazioni + Lombardi)",
     f"senza COALESCE: {len(a4_null)} NULL; anno nel WHERE: {len(a3)}; GROUP BY senza CF: {len(a4_nomi)}"),
    ("A5", str(len(a5)), f"{len(a5_piu)} con più di 3, {len(a5) - len(a5_piu)} con esattamente 3",
     f"GROUP BY solo cognome, nome: {len(a5_nomi)} (entra Rossi Mario con 4); "
     f"con JOIN PRODUZIONE e COUNT(*): {len(a5_fan)}"),
    ("A6", str(len(a6)), "nazionale e regionale; DOP 891.15 resta fuori",
     f"senza WHERE sull'anno: {len(a6_tutti)}"),
    ("A7 giusta", str(len(reg_vuote)), ", ".join(reg_vuote), ""),
    ("A7 sbagliata", str(sbagliata), f"{len(reg_sbagliata)} regioni diverse", "manca solo l'Umbria"),
    ("N1", str(len(n1)), ", ".join(sorted(n1)),
     f"LIMIT 1: 1; senza anno fuori: {len(n1_tutti_anni)}; senza anno dentro: 0 (max {kg(mx_tutti)})"),
    ("N2", str(len(n2)), f"media 2025 {media6.quantize(Decimal('0.01'), ROUND_HALF_UP)}",
     f"media di tutti gli anni nella subquery: {len(n2_tutti)}"),
    ("Apiari per comune", str(len(com_usati)), "GROUP BY codice", f"GROUP BY nome: {gruppi_nome_com}"),
]
for r in righe:
    w("| " + " | ".join(r) + " |")
w("")

w("## 4b e A7: apiari per regione\n")
w("| Regione | Apiari | COUNT(*) con LEFT JOIN |\n|---|---|---|")
for r in REGIONI:
    w(f"| {r} | {ap_reg[r]} | {star[r]} |")
w("")

w("## 4c e A6: kg per tipologia\n")
w(f"| Tipologia | {RIF} | Tutti gli anni |\n|---|---|---|")
for t in ["nazionale", "regionale", "territoriale", "DOP"]:
    w(f"| {t} | {kg(kg_tip_rif.get(t, Decimal(0)))} | {kg(kg_tip_tutti[t])} |")
w("")

w("## A2: produzione per anno\n")
w("| Anno | Kg | Apiari |\n|---|---|---|")
for y in ANNI:
    if per_anno[y][1]:
        w(f"| {y} | {kg(per_anno[y][0])} | {per_anno[y][1]} |")
w("")

with open(sys.argv[2], "w", encoding="utf-8") as f:
    f.write("\n".join(L))

print("apicoltori", len(persone), "apiari", len(apiari), "produzione", len(prod))
