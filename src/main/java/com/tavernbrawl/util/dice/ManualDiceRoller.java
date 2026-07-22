package com.tavernbrawl.util.dice;

public class ManualDiceRoller implements DiceRoller {
    private int manualResult;

    // A tela vai chamar esse método para guardar o valor que o usuário digitou
    public void setManualResult(int result) {
        this.manualResult = result;
    }

    @Override
    public int roll(int faces) {
        return this.manualResult;
    }
}