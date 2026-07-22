package com.tavernbrawl.service.decorator;

/**
 * Decorator genérico para qualquer buff ou debuff.
 * Evita a explosão de classes recebendo o nome e o valor dinamicamente.
 */
public class DynamicModifierDecorator extends RollDecorator {

    private final String modifierName;
    private final int modifierValue;

    public DynamicModifierDecorator(CombatRoll wrappee, String modifierName, int modifierValue) {
        super(wrappee);
        this.modifierName = modifierName;
        this.modifierValue = modifierValue;
    }

    @Override
    public int roll() {
        // Soma (ou subtrai, se for debuff) o valor recebido à rolagem original
        return super.roll() + modifierValue;
    }

    @Override
    public String getDescription() {
        String sign = modifierValue >= 0 ? "+" : "";
        return super.getDescription() + " " + sign + modifierValue + " (" + modifierName + ")";
    }
}