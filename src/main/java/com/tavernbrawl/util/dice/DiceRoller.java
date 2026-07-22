package com.tavernbrawl.util.dice;

public interface DiceRoller {
    /**
     * Rola um dado com o número de faces especificado.
     * Ex: roll(20) para um d20.
     */
    int roll(int faces);
}