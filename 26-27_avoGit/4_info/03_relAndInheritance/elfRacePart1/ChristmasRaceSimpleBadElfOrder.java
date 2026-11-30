package elfRacePart1;

import java.util.Scanner;

public class ChristmasRaceSimpleBadElfOrder {
    public static void main(String[] args) {
        // 1. gli ordini di Babbo Natale
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Babbo Natale, quanti regali per squadra? ");
        int gifts = keyboard.nextInt();
        System.out.print("Babbo Natale, quanti turni dura la gara? ");
        int turns = keyboard.nextInt();


        // 2. gli elfi della tabella
        Elf pigna = new Elf("Pigna", "postino");
        Elf trucciolo = new Elf("Trucciolo", "falegname");
        Elf nastrina = new Elf("Nastrina", "impacchettatore");

        // 3. le squadre
        Team snowflakes = new Team("I Fiocchi", gifts);
        snowflakes.addTeamMember(pigna);
        snowflakes.addTeamMember(nastrina);
        snowflakes.addTeamMember(trucciolo);

        // le letterine: a ogni squadra le sue, una per regalo; i desideri a giro
        String[] wishes = {"un trenino", "una bambola", "un pallone"};

        for (int i = 0; i < gifts; i++) {
            String wish = wishes[i % wishes.length];
            snowflakes.receiveLetter(new Letter(wish));
        }

        // 4. la fabbrica e la gara
        Factory workshop = new Factory(turns);
        workshop.add(snowflakes);
        workshop.race();

        // 5. Babbo Natale ritira i regali pronti: ogni squadra gli dà i suoi
        System.out.println("--- Babbo Natale ritira i regali ---");
        Gift[] snowflakesSack = snowflakes.deliver();
        System.out.println(snowflakes.getName() + ": " + snowflakesSack.length + " regali");

        System.out.println("--- Babbo Natale decreta il vincitore ---");
        Team best = workshop.getBestTeam();
        if(best != null)
            System.out.println("Vince " + best.getName());
        else
            System.out.println("Nessuna squadra ha finito");
        //chiudo scanner
        keyboard.close();
    }
}