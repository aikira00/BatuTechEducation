package elfRacePart2;

public class Postman extends Elf {
    public Postman(String name) {
        super(name);
    }

    @Override
    public void work(Gift g) {
        String curGiftState = g.getState();
        if (curGiftState.equals("in attesa")) {
            boolean isLetterRead = g.readLetter();
            String text = g.getGiftTextLetter();
            if(isLetterRead){
                System.out.println(getName() + " legge la letterina del regalo " + g.getNumber()
                        + ": " + text);
            }
            else{
                System.out.println(getName() + " ha provato a leggere la letterina del regalo " + g.getNumber()
                        + ": " + text + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
            }
        } else {
            System.out.println(getName() + ": non tocca a me");
        }
        System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
    }

    @Override
    public String toString() {
        return getName() + " (postino)";
    }
}
