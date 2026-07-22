package com.tavernbrawl.util.dice;

public class AutoDiceRoller implements DiceRoller {
    @Override
    public int roll(int faces) {
        return (int) (Math.random() * faces) + 1;
    }
}