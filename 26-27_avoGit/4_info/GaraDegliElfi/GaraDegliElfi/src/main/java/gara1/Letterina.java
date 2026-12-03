package gara1;

public class Letterina {
    private String desiderio;
    private boolean letta;

    public Letterina(String desiderio){
        this.desiderio = desiderio;
        this.letta = false;
    }

    public boolean isLetta(){
        return this.letta;
    }

    public String getDesiderio(){
        return this.desiderio;
    }

    public void leggi(){
        this.letta = true;
    }

}
