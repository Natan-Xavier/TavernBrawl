package com.tavernbrawl.service;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.Player;
import com.tavernbrawl.util.Observer;
import com.tavernbrawl.util.Subject;
import com.tavernbrawl.util.dice.DiceRoller;
import com.tavernbrawl.util.dice.AutoDiceRoller;
import com.tavernbrawl.service.decorator.CombatRoll;
import com.tavernbrawl.service.decorator.BaseAttackRoll;
import com.tavernbrawl.service.decorator.DynamicModifierDecorator;

import java.util.ArrayList;
import java.util.List;

/**
 * Motor central de fluxo de controle do combate.
 * Atua como Subject no padrão Observer para disparar eventos e reações (ex: UI, Logs).
 */
public class EncounterManager implements Subject {

    private String encounterName;
    private String locationDescription;
    private List<Character> combatants = new ArrayList<>();
    private List<Character> initiativeQueue = new ArrayList<>();
    private int currentTurnIndex = 0;
    private int roundCounter = 1;
    private boolean isActive = false;
    private List<String> combatLog = new ArrayList<>();

    // Hub de Observadores (Padrão Observer)
    private List<Observer> observers = new ArrayList<>();

    @Override
    public void registerObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    @Override
    public void notifyObservers(String eventType, Object context) {
        for (Observer observer : observers) {
            observer.onEventTriggered(eventType, this, context);
        }
    }
    /**
     * Hub central de gatilhos do combate assíncrono (Reações, Escudos, etc).
     */
    public boolean processTrigger(String triggerEvent, Character source, Character target) {
        notifyObservers(triggerEvent, target);
        // Lógica futura: Checar se o target possui uma reação válida equipada para esse trigger
        return true;
    }

    public void startCombat() {
        this.isActive = true;
        this.roundCounter = 1;
        this.currentTurnIndex = 0;
        logAction("Combate Iniciado: " + encounterName);
        notifyObservers("COMBAT_STARTED", null);

        if (!initiativeQueue.isEmpty()) {
            executeTurnStartLogic(initiativeQueue.get(currentTurnIndex));
        }
    }

    public void nextTurn() {
        if (!isActive || initiativeQueue.isEmpty()) return;
        currentTurnIndex++;

        // Checa se o round acabou e reseta a fila
        if (currentTurnIndex >= initiativeQueue.size()) {
            currentTurnIndex = 0;
            roundCounter++;
            logAction("--- Início do Round " + roundCounter + " ---");
            notifyObservers("ROUND_CHANGED", roundCounter);
        }

        Character currentCombatant = initiativeQueue.get(currentTurnIndex);
        executeTurnStartLogic(currentCombatant);
    }

    // Injeção da Estratégia de Rolagem de Dados (Padrão: Automático)
    private DiceRoller diceRoller = new AutoDiceRoller();

    public void setDiceRoller(DiceRoller newRoller) {
        this.diceRoller = newRoller;
    }

    /**
     * Executa a página 3 do Fluxograma (Validação de HP e Testes de Morte).
     */
    private void executeTurnStartLogic(Character combatant) {
        // Verifica mecânica de ressurreição no meio do combate
        if (!combatant.isActive() && combatant.isResurrected()) {
            combatant.setActive(true);
            combatant.setResurrected(false);
            logAction(combatant.getName() + " foi ressuscitado e retorna ao combate!");
        }


        // Validação obrigatória de Vida a 0
        if (combatant.getCurrentHealth() <= 0) {
            if (combatant instanceof Player player) {

                // É um Player: Processa Teste de Morte (Death Save)
                processDeathSave(player);
                if (!player.isActive()) {

                    // Pula o turno se estiver inconsciente/morto
                    nextTurn();
                    return;
                }
            } else {

                // É um NPC: Morre imediatamente
                combatant.setActive(false);
                logAction(combatant.getName() + " foi derrotado.");
                nextTurn();
                return;
            }
        }

        if (!combatant.isActive()) {
            nextTurn();
            return;
        }

        // Restaura pontos de ação do turno
        combatant.setActionPoints(1);
        combatant.setBonusActionPoints(1);

        // TODO: Processar efeitos passivos (conditions_json) como Dano de Veneno/Fogo

        logAction("Turno de " + combatant.getName());
        notifyObservers("TURN_CHANGED", combatant);
    }

    /**
     * Executa a conjuração de uma magia que exige um Teste de Resistência (Saving Throw).
     * Magias de dano geralmente causam metade do dano se o alvo passar no teste.
     */
    public void executeSpellCast(Character caster, Character target, com.tavernbrawl.model.Spell spell) {
        if (!caster.isActive() || !target.isActive()) {
            logAction("Conjuração inválida: um dos combatentes está fora de combate.");
            return;
        }

        logAction(caster.getName() + " conjura " + spell.getName() + " contra " + target.getName() + "!");

        // 1. Calcular a CD (Classe de Dificuldade) da Magia do Conjurador
        // CD = 8 + Bônus de Proficiência (vamos assumir 2 para o teste) + Modificador do Atributo Conjurador
        int proficiencyBonus = 2;
        int spellcastingModifier = caster.getAbilityModifier(caster.getIntelligence()); // Usando INT como base
        int spellSaveDC = 8 + proficiencyBonus + spellcastingModifier;

        logAction("CD da Magia: " + spellSaveDC);

        // 2. O Alvo rola o Teste de Resistência (Saving Throw)
        // Simulando a rolagem de 1d20 + Modificador do atributo exigido pela magia (Ex: Destreza)
        int d20Roll = diceRoller.roll(20);
        int targetSaveModifier = target.getAbilityModifier(target.getDexterity());
        int totalSaveRoll = d20Roll + targetSaveModifier;

        logAction(target.getName() + " rola resistência: d20(" + d20Roll + ") + " + targetSaveModifier + " = " + totalSaveRoll);

        // 3. Resolução de Dano
        DamageCalculatorService calculator = new DamageCalculatorService();

        // O calculateSpellDamage deve tratar se é crítico, mas para saving throws não há acerto crítico
        int baseDamage = calculator.calculateDamage(spell, caster, target, false);

        if (totalSaveRoll >= spellSaveDC) {
            logAction("Sucesso! " + target.getName() + " resistiu parcialmente à magia.");
            notifyObservers("SPELL_SAVED", target);

            // Regra da Metade do Dano
            int halfDamage = Math.max(1, baseDamage / 2); // Garante mínimo de 1 de dano
            logAction(target.getName() + " sofreu " + halfDamage + " de dano (metade).");
        } else {
            logAction("Falha! " + target.getName() + " recebeu o impacto em cheio.");
            notifyObservers("SPELL_FAILED_SAVE", target);

            logAction(target.getName() + " sofreu " + baseDamage + " de dano total.");
        }
    }

    /**
     * Lógica isolada do Teste de Morte exclusiva para Players (ETA Item 3)
     */
    private void processDeathSave(Player player) {
        logAction(player.getName() + " está rolando um Teste de Resistência à Morte.");

        // Simulação de rolagem pura (1 a 20)
        int roll = diceRoller.roll(20);

        if (roll == 1) {
            player.setDeathSavesFailures(player.getDeathSavesFailures() + 2);
            logAction("Falha Crítica! (2 falhas).");
        } else if (roll == 20) {
            player.setCurrentHealth(1);
            player.resetDeathSaves();
            logAction("Sucesso Crítico! " + player.getName() + " recupera 1 HP.");
        } else if (roll >= 10) {
            player.setDeathSaveSuccesses(player.getDeathSaveSuccesses() + 1);
            logAction("Sucesso.");
        } else {
            player.setDeathSavesFailures(player.getDeathSavesFailures() + 1);
            logAction("Falha.");
        }

        // Validação final do status do Player
        if (player.getDeathSavesFailures() >= 3) {
            player.setActive(false);
            logAction(player.getName() + " morreu.");
            notifyObservers("COMBATANT_DIED", player);
        } else if (player.getDeathSaveSuccesses() >= 3) {
            player.resetDeathSaves();
            logAction(player.getName() + " está estável.");
        }
    }

    /**
     * Mecânica de inversão de turnos se possuírem a mesma tag/grupo.
     */
    public void swapTurn(Character c1, Character c2) {
        int index1 = initiativeQueue.indexOf(c1);
        int index2 = initiativeQueue.indexOf(c2);

        if (index1 == -1 || index2 == -1) return;

        // Regra: Somente aliados adjacentes na fila (Ex: diferença de índice = 1)
        if (Math.abs(index1 - index2) == 1) {
            initiativeQueue.set(index1, c2);
            initiativeQueue.set(index2, c1);
            logAction(c1.getName() + " e " + c2.getName() + " inverteram a iniciativa!");
            notifyObservers("INITIATIVE_SWAPPED", null);
        }
    }

    /**
     * Executa uma tentativa de ataque físico/marcial usando uma arma.
     * Valida o acerto contra a CA do alvo e despacha para o calculador de dano se acertar.
     */
    public void executeWeaponAttack(Character attacker, Character target, com.tavernbrawl.model.Weapon weapon) {
        if (!attacker.isActive() || !target.isActive()) {
            logAction("Ataque inválido: um dos combatentes está fora de combate.");
            return;
        }

        // 1. Simulação da rolagem do d20 + Modificadores do Atacante (Ex: Força) + Bônus Mágico da Arma
        int d20Roll = diceRoller.roll(20);
        int attackModifier = attacker.getAbilityModifier(attacker.getStrength());
        int totalAttackRoll = d20Roll + attackModifier + weapon.getMagicBonus();

        logAction(attacker.getName() + " ataca " + target.getName() + " com " + weapon.getName() + " (Rolagem: d20(" + d20Roll + ") + " + (attackModifier + weapon.getMagicBonus()) + " = " + totalAttackRoll + ")");

        // 2. Verificação de Acerto Crítico (20 Natural)
        if (d20Roll == 20) {
            logAction("¡ACERTO CRÍTICO!");
            notifyObservers("ATTACK_CRITICAL", target);

            // Instancia o calculador puro passando true para o crítico
            DamageCalculatorService calculator = new DamageCalculatorService();
            int damageDealt = calculator.calculateDamage(weapon, attacker, target, true);

            logAction(target.getName() + " sofreu " + damageDealt + " de dano crítico.");
            return;
        }

        // 3. Verificação de Falha Crítica (1 Natural)
        if (d20Roll == 1) {
            logAction("Falha Crítica! O ataque errou feio.");
            notifyObservers("ATTACK_MISSED", target);
            return;
        }

        // 4. Validação de Acerto Comum contra a Classe de Armadura (CA)
        if (totalAttackRoll >= target.getCa()) {
            logAction("Acertou! O ataque superou a CA de " + target.getCa());
            notifyObservers("ATTACK_HIT", target);

            // Aplica o dano normal (isCritical = false)
            DamageCalculatorService calculator = new DamageCalculatorService();
            int damageDealt = calculator.calculateDamage(weapon, attacker, target, false);

            logAction(target.getName() + " sofreu " + damageDealt + " de dano.");
        } else {
            logAction("Errou! O ataque não superou a CA de " + target.getCa());
            notifyObservers("ATTACK_MISSED", target);
        }
    }

    /**
     * Executa uma magia em Área de Efeito (AoE).
     * Os alvos são passados por uma lista, garantindo que o Mestre
     * tenha controle total de quem foi afetado na mesa presencial.
     */
    public void executeAoESpell(Character caster, List<Character> targets, com.tavernbrawl.model.Spell spell) {
        if (!caster.isActive()) {
            logAction("Conjuração inválida: o conjurador está fora de combate.");
            return;
        }

        logAction(caster.getName() + " conjura " + spell.getName() + " em área!");
        int spellSaveDC = 8 + 2 + caster.getAbilityModifier(caster.getIntelligence());
        logAction("CD da Magia na Área: " + spellSaveDC);

        // O dano base é rolado apenas UMA vez para todas as criaturas na área
        DamageCalculatorService calculator = new DamageCalculatorService();
        int baseAoEDamage = calculator.calculateBaseSpellDamage(spell);
        logAction("Dano da explosão: " + baseAoEDamage);

        // Itera sobre os alvos selecionados manualmente pelo usuário
        for (Character target : targets) {
            if (!target.isActive()) continue;

            // Alvo tenta resistir (No futuro, substituiremos o random() pelo DiceRoller Strategy)
            int d20Roll = diceRoller.roll(20);
            int targetSaveModifier = target.getAbilityModifier(target.getDexterity());
            int totalSaveRoll = d20Roll + targetSaveModifier;

            if (totalSaveRoll >= spellSaveDC) {
                int halfDamage = Math.max(1, baseAoEDamage / 2);
                logAction(target.getName() + " resistiu! Sofre " + halfDamage + " de dano.");
                // Modifica o HP através de um método seguro
                target.takeDamage(halfDamage);
            } else {
                logAction(target.getName() + " falhou! Sofre " + baseAoEDamage + " de dano total.");
                target.takeDamage(baseAoEDamage);

                // Aplicação de Condições (Ex: Magia aplicou "Congelado")
                if (spell.getConditionApplied() != null) {
                    target.addCondition(spell.getConditionApplied());
                    logAction("Status aplicado: " + target.getName() + " está agora " + spell.getConditionApplied() + "!");
                }
            }
        }
    }


    public void logAction(String message) {
        combatLog.add(message);

        // System.out.println(message);
        notifyObservers("LOG_UPDATED", message);
    }

    // --- Outros Métodos Omitidos (Getters e Setters de Lista) ---
    public void addCombatant(Character character) { this.combatants.add(character); }
    public void setInitiativeQueue(List<Character> queue) { this.initiativeQueue = queue; }
    public void setEncounterName(String name) { this.encounterName = name; }
}