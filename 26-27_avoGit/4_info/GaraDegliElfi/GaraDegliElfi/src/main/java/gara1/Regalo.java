package gara1;

public class Regalo {
    private int numero;
    private String stato;
    private Letterina letterina;

    public Regalo(int numero, Letterina l){
        this.numero = numero;
        this.letterina = l;
        this.stato = "IN_ATTESA";

    }

    public int getNumero(){
        return numero;
    }

    public String getStato() {
        return stato;
    }

    public String getDesiderioLetterina(){
        return letterina.getDesiderio();
    }

    public boolean isPronto(){
        if(this.stato.equals("PRONTO")){
            return true;
        }
        return false;
    }

    public boolean leggiLettera(){
        if(this.stato.equals("IN_ATTESA") && !letterina.isLetta()){
            letterina.leggi();
            this.stato = "DA_COSTRUIRE";
            return true;
        }
        return false;
    }

    public boolean costruisci(){
        if(this.stato.equals("DA_COSTRUIRE")){
            this.stato = "DA_INCARTARE";
            return true;
        }
        return false;
    }

    public boolean impacchetta(){
        if(this.stato.equals("DA_INCARTARE")){
            this.stato = "PRONTO";
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Regalo{" +
                "numero=" + numero +
                ", letterina=" + letterina +
                ", stato='" + stato + '\'' +
                '}';
    }
}
