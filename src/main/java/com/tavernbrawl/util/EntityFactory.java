package com.tavernbrawl.util;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.NPC;
import com.tavernbrawl.model.Player;

/**
 * Padrão Factory Method: Centraliza a criação e montagem de entidades complexas.
 * Trabalha em conjunto com o padrão Prototype para clonar templates de monstros.
 */
public class EntityFactory {

    /**
     * Cria um Player do zero, populando os atributos básicos para testes ou novas fichas.
     */
    public static Player createPlayer(String name, String characterClass, String race, int ca, int maxHealth) {
        Player player = new Player();
        player.setName(name);
        player.setCharacterClass(characterClass);
        player.setRace(race);
        player.setCa(ca);
        player.setMaxHealth(maxHealth);
        player.setCurrentHealth(maxHealth);
        player.setInitiative(0);
        player.setActive(true);
        return player;
    }

    /**
     * Cria um NPC do zero.
     */
    public static NPC createNPC(String name, String npcType, double cr, int ca, int maxHealth) {
        NPC npc = new NPC();
        npc.setName(name);
        npc.setNpcType(npcType);
        npc.setChallengeRating(cr);
        npc.setCa(ca);
        npc.setMaxHealth(maxHealth);
        npc.setCurrentHealth(maxHealth);
        npc.setInitiative(0);
        npc.setActive(true);
        return npc;
    }

    /**
     * Padrão Prototype: Recebe um template (vindo do banco, por exemplo) e retorna uma
     * cópia exata e independente para ser inserida na arena.
     */
    public static Character spawnFromTemplate(Character template) {
        if (template == null) return null;
        return template.clone();
    }
}