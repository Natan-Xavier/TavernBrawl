package com.tavernbrawl.service;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.Weapon;
import com.tavernbrawl.util.JsonParser;

import java.util.List;

/**
 * Serviço de domínio puro contendo a lógica matemática e resolução de danos.
 * Opera isoladamente do fluxo de turnos (Separation of Concerns).
 */
public class DamageCalculatorService {

    /**
     * Calcula o dano final e aplica ao alvo, processando modificadores e críticos.
     */
    public int calculateDamage(Weapon weapon, Character attacker, Character target, boolean isCritical) {
        // 1. Rolagem base da arma
        int rawDamage = weapon.rollDamage();

        // 2. Regra de Acerto Crítico (Dobram-se apenas os dados rolados, não modificadores fixos)
        if (isCritical) {
            rawDamage += weapon.rollDamage();
        }

        // 3. Adiciona modificadores fixos (Ex: Força ou Destreza) e bônus mágico da arma
        int abilityModifier = attacker.getAbilityModifier(attacker.getStrength());
        int baseTotalDamage = rawDamage + abilityModifier + weapon.getMagicBonus();

        // Garante que o dano mínimo de um acerto seja 1
        baseTotalDamage = Math.max(1, baseTotalDamage);

        // 4. Extrai as listas JSON de vulnerabilidades e resistências do alvo
        List<String> immunities = JsonParser.toList(target.getImmunitiesJson());
        List<String> resistances = JsonParser.toList(target.getResistancesJson());
        List<String> vulnerabilities = JsonParser.toList(target.getVulnerabilitiesJson());

        int finalDamage = baseTotalDamage;
        String damageType = weapon.getDamageType();

        // 5. Aplica a aritmética de D&D 5e em ordem de prioridade
        if (immunities != null && immunities.contains(damageType)) {
            finalDamage = 0;
        } else if (resistances != null && resistances.contains(damageType)) {
            finalDamage = (int) Math.floor(finalDamage / 2.0);
        } else if (vulnerabilities != null && vulnerabilities.contains(damageType)) {
            finalDamage *= 2;
        }

        // 6. Aplica o dano real no objeto alvo
        target.takeDamage(finalDamage);

        return finalDamage;
    }

    /**
     * Calcula o dano final de uma magia contra um alvo (Sobrecarga para Spells).
     */
    public int calculateDamage(com.tavernbrawl.model.Spell spell, Character caster, Character target, boolean isCritical) {
        // Aproveita o método que já criamos para rolar os dados da magia
        int baseDamage = calculateBaseSpellDamage(spell);

        // Retorna o dano (No futuro, podemos adicionar lógica de vulnerabilidade elemental aqui)
        return baseDamage;
    }
    /**
     * Calcula o dano base de uma magia lendo a string de dados (Ex: "8d6").
     */
    public int calculateBaseSpellDamage(com.tavernbrawl.model.Spell spell) {
        String[] diceParts = spell.getDamageDice().toLowerCase().split("d");
        if (diceParts.length != 2) return 0;

        int numberOfDice = Integer.parseInt(diceParts[0]);
        int diceFaces = Integer.parseInt(diceParts[1]);
        int totalDamage = 0;

        for (int i = 0; i < numberOfDice; i++) {
            totalDamage += (int) (Math.random() * diceFaces) + 1;
        }

        return totalDamage;
    }

}