package com.tavernbrawl.service.decorator;

public abstract class RollDecorator implements CombatRoll {
    protected CombatRoll wrappee;

    public RollDecorator(CombatRoll wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public int roll() {
        return wrappee.roll();
    }

    @Override
    public String getDescription() {
        return wrappee.getDescription();
    }
}