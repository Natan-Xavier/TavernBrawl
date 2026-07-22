package com.tavernbrawl.model;

/**
 * Subclasse que estende Character, representando os personagens dos Jogadores (PCs).
 * Contém exclusivamente os campos de Death Saves para controle do Loop de Turnos.
 */
public class Player extends Character {
    private String characterClass;
    private String subclass;
    private String race;

    // Campos Exclusivos da Regra de Negócio de Jogadores (ETA item 3)
    private int deathSaveSuccesses = 0;
    private int deathSavesFailures = 0;

    public Player() {
        this.setEntityType("PLAYER");
    }

    /**
     * Reseta os contadores de Death Saves. Útil ao receber cura ou estabilizar.
     */
    public void resetDeathSaves() {
        this.deathSaveSuccesses = 0;
        this.deathSavesFailures = 0;
    }

    // --- Getters e Setters Específicos ---
    public String getCharacterClass() {
        return characterClass;
    }
    public void setCharacterClass(String characterClass) {
        this.characterClass = characterClass;
    }

    public String getSubclass() {
        return subclass;
    }
    public void setSubclass(String subclass) {
        this.subclass = subclass;
    }

    public String getRace() {
        return race;
    }
    public void setRace(String race) {
        this.race = race;
    }

    public int getDeathSaveSuccesses() {
        return deathSaveSuccesses;
    }
    public void setDeathSaveSuccesses(int successes) {
        this.deathSaveSuccesses = successes;
    }

    public int getDeathSavesFailures() {
        return deathSavesFailures;
    }
    public void setDeathSavesFailures(int failures) {
        this.deathSavesFailures = failures;
    }
}