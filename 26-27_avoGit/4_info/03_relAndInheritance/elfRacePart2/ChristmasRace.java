package elfRacePart2;

import java.util.Scanner;

public class ChristmasRace {
    public static void main(String[] args) {
        // 1. gli ordini di Babbo Natale
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Babbo Natale, quanti regali per squadra? ");
        int gifts = keyboard.nextInt();
        System.out.print("Babbo Natale, quanti turni dura la gara? ");
        int turns = keyboard.nextInt();



        // 2. gli elfi della tabella
        Elf pigna = new Postman("Pigna");
        Elf trucciolo = new Carpenter("Trucciolo");
        Elf nastrina = new Wrapper("Nastrina");
        Elf vischio = new Postman("Vischio");
        Elf tizzone = new Carpenter("Tizzone");
        Elf brina = new Wrapper("Brina");
        Elf cannella = new Carpenter("Cannella");
        Elf zenzero = new Wrapper("Zenzero");
        Elf bisco = new Handyman("Bisco");          // passo 4
        Elf scintilla = new Handyman("Scintilla");  // passo 4

        // 3. le squadre
        Team snowflakes = new Team("I Fiocchi", gifts);
        snowflakes.addTeamMember(pigna);
        snowflakes.addTeamMember(trucciolo);
        snowflakes.addTeamMember(nastrina);
        Team baubles = new Team("Le Palline", gifts);
        baubles.addTeamMember(brina);
        baubles.addTeamMember(tizzone);
        baubles.addTeamMember(vischio);
        Team stockings = new Team("Le Calze", gifts);
        stockings.addTeamMember(cannella);
        stockings.addTeamMember(zenzero);
        Team candyCanes = new Team("I Bastoncini", gifts);   // passo 4
        candyCanes.addTeamMember(bisco);
        candyCanes.addTeamMember(scintilla);

        // le letterine: a ogni squadra le sue, una per regalo; i desideri a giro
        String[] wishes = {"un trenino", "una bambola", "un pallone"};
        for (int i = 0; i < gifts; i++) {
            String wish = wishes[i % wishes.length];
            snowflakes.receiveLetter(new Letter(wish));
            baubles.receiveLetter(new Letter(wish));
            stockings.receiveLetter(new Letter(wish));
            candyCanes.receiveLetter(new Letter(wish));   // passo 4
        }

        // 4. la fabbrica e la gara
        Factory workshop = new Factory(turns);
        workshop.add(snowflakes);
        workshop.add(baubles);
        workshop.add(stockings);
        workshop.add(candyCanes);   // passo 4
        workshop.race();

        // 5. Babbo Natale ritira i regali pronti: ogni squadra gli dà i suoi
        System.out.println("--- Babbo Natale ritira i regali ---");
        Gift[] snowflakesSack = snowflakes.deliver();
        System.out.println(snowflakes.getName() + ": " + snowflakesSack.length + " regali");
        Gift[] baublesSack = baubles.deliver();
        System.out.println(baubles.getName() + ": " + baublesSack.length + " regali");
        Gift[] stockingsSack = stockings.deliver();
        System.out.println(stockings.getName() + ": " + stockingsSack.length + " regali");
        Gift[] candyCanesSack = candyCanes.deliver();   // passo 4
        System.out.println(candyCanes.getName() + ": " + candyCanesSack.length + " regali");
        System.out.println("--- Babbo Natale decreta il vincitore ---");
        Team best = workshop.getBestTeam();
        if(best != null)
            System.out.println("Vince " + best.getName());
        else
            System.out.println("Nessuna squadra ha finito");
        keyboard.close();
    }
}
