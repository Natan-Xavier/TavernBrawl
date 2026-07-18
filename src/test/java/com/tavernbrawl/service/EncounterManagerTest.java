package com.tavernbrawl.service;

import com.tavernbrawl.model.NPC;
import com.tavernbrawl.model.Player;
import com.tavernbrawl.util.EntityFactory;
import com.tavernbrawl.util.Observer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suíte de testes unitários para o motor de combate (EncounterManager).
 * Garante que a lógica esteja blindada antes da construção da UI.
 */
class EncounterManagerTest implements Observer {

    private EncounterManager encounterManager;
    private Player hero;
    private NPC enemy;

    @BeforeEach
    void setUp() {
        encounterManager = new EncounterManager();
        encounterManager.setEncounterName("Batalha na Floresta Obscura");

        // Registra a própria classe de teste para escutar os Logs e printar no console
        encounterManager.registerObserver(this);

        // Utilizamos a Factory para montar os combatentes
        hero = EntityFactory.createPlayer("Elara", "Druida", "Elfo", 15, 35);
        enemy = EntityFactory.createNPC("Besta Deslocadora", "Monstruosidade", 3.0, 14, 85);

        // Simulamos rolagens de iniciativa manuais
        hero.setInitiative(18);
        enemy.setInitiative(12);

        // Adiciona na fila (Maior iniciativa primeiro)
        encounterManager.setInitiativeQueue(Arrays.asList(hero, enemy));
    }

    @Test
    void testCombatStartAndNextTurn() {
        encounterManager.startCombat();

        // Elara (Druida) começa o turno com HP cheio
        assertTrue(hero.isActive());
        assertEquals(35, hero.getCurrentHealth());

        // Simulamos o inimigo recebendo dano massivo (Morre instantaneamente por ser NPC)
        enemy.takeDamage(100);
        assertEquals(0, enemy.getCurrentHealth());

        // Passamos o turno para a Besta Deslocadora
        encounterManager.nextTurn();

        // O Motor deve detectar 0 HP no início do turno do NPC e desativá-lo
        assertFalse(enemy.isActive(), "O NPC deveria ser desativado imediatamente ao chegar a 0 HP.");
    }

    @Test
    void testPlayerDeathSaveLogic() {
        encounterManager.startCombat();

        // O herói cai a 0 HP
        hero.takeDamage(50);
        assertEquals(0, hero.getCurrentHealth());

        // O próprio EncounterManager gerencia o Death Save na transição de turno
        // Como a rolagem no Manager é aleatória (Math.random()), nós apenas validamos
        // se o turno foi processado sem quebrar o motor
        assertDoesNotThrow(() -> {
            encounterManager.nextTurn(); // Tentará processar o turno de Elara caída
        });
    }

    /**
     * Captura os eventos do Observer e printa no console do IntelliJ para visualizarmos a ação.
     */
    @Override
    public void onEventTriggered(String eventType, Object source, Object context) {
        if ("LOG_UPDATED".equals(eventType) && context instanceof String) {
            System.out.println("[Motor de Combate] " + context);
        }
    }
}