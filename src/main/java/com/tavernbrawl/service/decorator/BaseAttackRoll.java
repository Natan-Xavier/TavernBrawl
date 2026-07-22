package com.tavernbrawl.service.decorator;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.Weapon;

public class BaseAttackRoll implements CombatRoll {
    private final Character attacker;
    private final Weapon weapon;
    private final int d20Result;

    public BaseAttackRoll(Character attacker, Weapon weapon, int d20Result) {
        this.attacker = attacker;
        this.weapon = weapon;
        this.d20Result = d20Result;
    }

    @Override
    public int roll() {
        int attackModifier = attacker.getAbilityModifier(attacker.getStrength());
        return d20Result + attackModifier + weapon.getMagicBonus();
    }

    @Override
    public String getDescription() {
        int attackModifier = attacker.getAbilityModifier(attacker.getStrength());
        int totalBonus = attackModifier + weapon.getMagicBonus();
        return "d20(" + d20Result + ") + " + totalBonus + " (Base)";
    }
}