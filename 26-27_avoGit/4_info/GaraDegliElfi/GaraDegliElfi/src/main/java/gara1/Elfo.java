package gara1;

public class Elfo {
    private String nome;
    private String mestiere;

    public Elfo(String nome, String mestiere) {
        this.nome = nome;
        this.mestiere = mestiere;
    }

    public String getNome() {
        return nome;
    }

    public void lavora(Regalo r) {
        String statoAttuale = r.getStato();
        switch (mestiere) {
            case "postino":
                if (statoAttuale.equals("in attesa")) {
                    boolean letterinaLetta = r.leggiLettera();
                    String testo = r.getDesiderioLetterina();
                    if (letterinaLetta) {
                        System.out.println(nome + " legge la letterina del regalo " + r.getNumero()
                                + ": " + testo);
                    } else {
                        System.out.println(nome + " ha provato a leggere la letterina del regalo " + r.getNumero()
                                + ": " + testo + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(nome + ": non tocca a me");
                }
                System.out.println("Il regalo : " + r.getNumero() + " passa da " + statoAttuale + " a " + r.getStato());
                break;
            case "falegname":
                if (statoAttuale.equals("da costruire")) {
                    boolean fatto = r.costruisci();
                    if (fatto) {
                        System.out.println(nome + " costruisce il regalo " + r.getNumero());
                    } else {
                        System.out.println(nome + " ha provato a costruire il regalo " + r.getNumero()
                                + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(nome + ": non tocca a me");
                }
                System.out.println("Il regalo : " + r.getNumero() + " passa da " + statoAttuale + " a " + r.getStato());
                break;
            case "impacchettatore":
                if (statoAttuale.equals("da incartare")) {
                    boolean fatto = r.impacchetta();
                    if (fatto) {
                        System.out.println(nome + " incarta il regalo " + r.getNumero());
                    } else {
                        System.out.println(nome + " ha provato a incartare il regalo " + r.getNumero()
                                + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(nome + ": non tocca a me");
                }
                System.out.println("Il regalo : " + r.getNumero() + " passa da " + statoAttuale + " a " + r.getStato());
                break;
            case "tuttofare":      // passo 4
                boolean fatto = false;
                if (statoAttuale.equals("in attesa")) {
                    fatto = r.leggiLettera();
                } else if (statoAttuale.equals("da costruire")) {
                    fatto = r.costruisci();
                } else if (statoAttuale.equals("da incartare")) {
                    fatto = r.impacchetta();
                }
                if (fatto) {
                    System.out.println(nome + " ha lavorato sul regalo " + r.getNumero());
                } else {
                    System.out.println(nome + " ha provato a fare qualcosa per il regalo " + r.getNumero()
                            + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                }
                System.out.println(nome + " fa quello che serve: il regalo " + r.getNumero()
                        + " ora è " + r.getStato());
                System.out.println(nome + " Il regalo : " + r.getNumero() + " passa da " + statoAttuale + " a " + r.getStato());
                break;
            default:
                System.out.println(nome + ": non so fare niente");
                System.out.println("Il regalo : " + r.getNumero() + " passa da " + statoAttuale + " a " + r.getStato());
        }
    }

    @Override
    public String toString() {
        return nome + " (" + mestiere + ")";
    }
}