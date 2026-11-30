package elfRacePart1;

public class Gift {
    private int number;
    private final Letter letter;
    private String state;


    public Gift(int number, Letter letter) {
        this.number = number;   // lo decide la squadra: 1, 2, 3, ...
        this.letter = letter;
        this.state = "in attesa";   // il primo lavoro, quando la letterina sarà letta
    }

    public int getNumber() {

        return number;
    }

    public String getState() {

        return state;
    }


    // l'elfo passa da qui: il regalo fa leggere la sua letterina e riferisce il testo
    public boolean readLetter() {
        if(this.state.equals("in attesa")){
            letter.read();
            this.state = "da costruire";
        }

        return letter.isRead();
    }

    public String getGiftTextLetter(){
        return this.letter.getText();
    }

    public boolean buildGift(){
        if(letter.isRead() && "da costruire".equals(this.state)){
            this.state = "da incartare";
            return true;
        }
        return false;
    }

    public String toString(){
        return "Regalo numero: " + this.number + " stato "+ this.state + " con desiderio: " + this.letter.getText();
    }

    public boolean wrapGift(){
        if(letter.isRead() && "da incartare".equals(this.state)){
            this.state = "pronto";
            return true;
        }
        return false;
    }

    public boolean isReady() {
        return state.equals("pronto");
    }

}
