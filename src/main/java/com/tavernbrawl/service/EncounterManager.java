package com.tavernbrawl.service;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.Player;
import com.tavernbrawl.util.Observer;
import com.tavernbrawl.util.Subject;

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
     * Lógica isolada do Teste de Morte exclusiva para Players (ETA Item 3)
     */
    private void processDeathSave(Player player) {
        logAction(player.getName() + " está rolando um Teste de Resistência à Morte.");

        // Simulação de rolagem pura (1 a 20)
        int roll = (int) (Math.random() * 20) + 1;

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

    public void logAction(String message) {
        combatLog.add(message);
        // System.out.println(message); // Descomente para debug visual no Console
        notifyObservers("LOG_UPDATED", message);
    }

    // --- Outros Métodos Omitidos (Getters e Setters de Lista) ---
    public void addCombatant(Character character) { this.combatants.add(character); }
    public void setInitiativeQueue(List<Character> queue) { this.initiativeQueue = queue; }
    public void setEncounterName(String name) { this.encounterName = name; }
}