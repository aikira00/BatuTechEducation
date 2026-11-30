package elfRacePart1;

public class Elf {
    private String name;
    private String job;

    public Elf(String name, String job) {
        this.name = name;
        this.job = job;
    }

    public String getName() {
        return name;
    }

    public void work(Gift g) {
        String curGiftState = g.getState();
        switch (job) {
            case "postino":
                if (curGiftState.equals("in attesa")) {
                    boolean isLetterRead = g.readLetter();
                    String text = g.getGiftTextLetter();
                    if(isLetterRead){
                        System.out.println(name + " legge la letterina del regalo " + g.getNumber()
                                + ": " + text);
                    }
                  else{
                        System.out.println(name + " ha provato a leggere la letterina del regalo " + g.getNumber()
                                + ": " + text + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(name + ": non tocca a me");
                }
                System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
                break;
            case "falegname":
                if (curGiftState.equals("da costruire")) {
                    boolean isDone = g.buildGift();
                    if(isDone){
                        System.out.println(name + " costruisce il regalo " + g.getNumber());
                    }
                    else{
                        System.out.println(name + " ha provato a costruire il regalo " + g.getNumber()
                                + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(name + ": non tocca a me");
                }
                System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
                break;
            case "impacchettatore":
                if (curGiftState.equals("da incartare")) {
                    boolean isDone = g.wrapGift();
                    if(isDone){
                        System.out.println(name + " incarta il regalo " + g.getNumber());
                    }
                    else{
                        System.out.println(name + " ha provato a incartare il regalo " + g.getNumber()
                                + " MA QUALCOSA NON VA!!! QUI LANCEREI ECCEZIONE/ERRORE");
                    }
                } else {
                    System.out.println(name + ": non tocca a me");
                }
                System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
                break;
            case "tuttofare":      // passo 4
                boolean isDone = false;
                if (curGiftState.equals("in attesa")) {
                    isDone = g.readLetter();
                } else if (curGiftState.equals("da costruire")){
                    isDone = g.buildGift();
                }
                else if (curGiftState.equals("da incartare")) {
                    isDone = g.wrapGift();
                }
                System.out.println(name + " fa quello che serve: il regalo " + g.getNumber()
                        + " ora è " + g.getState());
                System.out.println(name + " Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
                break;
            default:
                System.out.println(name + ": non so fare niente");
                System.out.println("Il regalo : " + g.getNumber() + " passa da " + curGiftState + " a " + g.getState() );
        }
    }

    @Override
    public String toString() {
        return name + " (" + job + ")";
    }
}
