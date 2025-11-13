package de.hsrm.demo.coded;

public class Karte {
    private int kartenNummer; 
    private  int pin; 
    private int balance; 

    public int getKartenNummer(){
        return kartenNummer; 
    }

    public int getPin(){
        return pin; 
    }
     public int getBalance(){
        return balance; 
    }
    
    public Karte(int nummer, int pin, int balance) {
    this.kartenNummer = nummer;
    this.pin = pin;
    this.balance = balance;
}

 
    public void setBalance(int balance) 
    { this.balance = balance; 
    }



}

