package com.tavernbrawl.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade abstrata base que representa qualquer combatente na arena de TavernBrawl.
 */
public abstract class Character implements Cloneable {

    // Atributos de Identificação e Identidade Visual
    private int id;
    private String name;
    private String description;
    private String size;
    private String entityType; // Diferencia "PLAYER" ou "NPC" no Single Table Inheritance

    // Atributos de Combate Base

    private int ca;
    private int maxHealth;
    private int currentHealth;
    private int tempHealth;

    // Atributos Base de Habilidades (Scores de 1 a 20)

    private int strength;
    private int dexterity;
    private int constitution;
    private int intelligence;
    private int wisdom;
    private int charisma;

    // Estatísticas de Turno e Movimentação

    private int initiative;
    private int movement;
    private int bonusProficiency;

    // Estado e Flags de Controle de Loop de Turno (Módulo do EncounterManager)

    private boolean isActive = true;
    private boolean isResurrected = false;
    // Resetados no início do turno
    private int actionPoints = 1;
    private int bonusActionPoints = 1;

    // Relacionamentos e Polimorfismo

    // Suporte para mecânicas de metamorfose (ex: Forma Selvagem)
    private Integer activeFormId;

    private List<Weapon> inventory = new ArrayList<>();
    private List<Spell> spellbook = new ArrayList<>();

    // Persistência Híbrida Relacional-JSON (Campos complexos serializados em String)

    // Map de perícias (Skill, Boolean)
    private String proficienciesJson;

    // Map de salvamentos proficientes
    private String savingThrowsJson;

    // Lista de tipos de dano resistentes
    private String resistancesJson;

    // Lista de tipos de dano imunes
    private String immunitiesJson;

    // Lista de tipos de dano vulneráveis
    private String vulnerabilitiesJson;

    // Lista/Map de condições ativas (Condição, Turnos)
    private String conditionsJson;

    // A Lista para rodar durante o combate em memória
    private List<String> activeConditions = new ArrayList<>();

    // Map de slots por nível. Ex: {"1":4, "2":3}
    private String spellSlotsJson;

    /**
     * Calcula o modificador de atributo padrão da regra de D&D 5e: Arredondado para baixo (score - 10) / 2.
     */
    public int getAbilityModifier(int score) {
        return (int) Math.floor((score - 10) / 2.0);
    }

    public void takeDamage(int amount) {
        if (amount <= 0) return;

        // Primeiro consome HP temporário se houver
        if (this.tempHealth > 0) {
            if (amount <= this.tempHealth) {
                this.tempHealth -= amount;
                return;
            } else {
                amount -= this.tempHealth;
                this.tempHealth = 0;
            }
        }

        // Reduz o HP real garantindo que não fique negativo
        this.currentHealth = Math.max(0, this.currentHealth - amount);
    }

    public void heal(int amount) {
        if (amount <= 0) return;
        this.currentHealth = Math.min(this.maxHealth, this.currentHealth + amount);
    }

    public void addCondition(String condition) {
        if (!this.activeConditions.contains(condition)) {
            this.activeConditions.add(condition);
        }
    }

    public boolean hasCondition(String condition) {
        return this.activeConditions.contains(condition);
    }

    // --- Getters e Setters ---
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public String getSize() {
        return size;
    }
    public void setSize(String size) {
        this.size = size;
    }

    public String getEntityType() {
        return entityType;
    }
    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public int getCa() {
        return ca;
    }
    public void setCa(int ca) {
        this.ca = ca;
    }

    public int getMaxHealth() {
        return maxHealth;
    }
    public void setMaxHealth(int maxHealth) {
        this.maxHealth = maxHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }
    public void setCurrentHealth(int currentHealth) {
        this.currentHealth = currentHealth;
    }

    public int getTempHealth() {
        return tempHealth;
    }
    public void setTempHealth(int tempHealth) {
        this.tempHealth = tempHealth;
    }

    public int getStrength() {
        return strength;
    }
    public void setStrength(int strength) {
        this.strength = strength;
    }

    public int getDexterity() {
        return dexterity;
    }
    public void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    public int getConstitution() {
        return constitution;
    }
    public void setConstitution(int constitution) {
        this.constitution = constitution;
    }

    public int getIntelligence() {
        return intelligence;
    }
    public void setIntelligence(int intelligence) {
        this.intelligence = intelligence;
    }

    public int getWisdom() {
        return wisdom;
    }
    public void setWisdom(int wisdom) {
        this.wisdom = wisdom;
    }

    public int getCharisma() {
        return charisma;
    }
    public void setCharisma(int charisma) {
        this.charisma = charisma;
    }

    public int getInitiative() {
        return initiative;
    }
    public void setInitiative(int initiative) {
        this.initiative = initiative;
    }

    public int getMovement() {
        return movement;
    }
    public void setMovement(int movement) {
        this.movement = movement;
    }

    public int getBonusProficiency() {
        return bonusProficiency;
    }
    public void setBonusProficiency(int bonusProficiency) {
        this.bonusProficiency = bonusProficiency;
    }

    public boolean isActive() {
        return isActive;
    }
    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isResurrected() {
        return isResurrected;
    }
    public void setResurrected(boolean resurrected) {
        isResurrected = resurrected;
    }

    public int getActionPoints() {
        return actionPoints;
    }
    public void setActionPoints(int actionPoints) {
        this.actionPoints = actionPoints;
    }

    public int getBonusActionPoints() {
        return bonusActionPoints;
    }
    public void setBonusActionPoints(int bonusActionPoints) {
        this.bonusActionPoints = bonusActionPoints;
    }

    public Integer getActiveFormId() {
        return activeFormId;
    }
    public void setActiveFormId(Integer activeFormId) {
        this.activeFormId = activeFormId;
    }

    public List<Weapon> getInventory() {
        return inventory;
    }
    public List<Spell> getSpellbook() {
        return spellbook;
    }

    // Getters/Setters dos campos JSON estruturados
    public String getProficienciesJson() {
        return proficienciesJson;
    }
    public void setProficienciesJson(String proficienciesJson) {
        this.proficienciesJson = proficienciesJson;
    }

    public String getSavingThrowsJson() {
        return savingThrowsJson;
    }
    public void setSavingThrowsJson(String savingThrowsJson) {
        this.savingThrowsJson = savingThrowsJson;
    }

    public String getResistancesJson() {
        return resistancesJson;
    }
    public void setResistancesJson(String resistancesJson) {
        this.resistancesJson = resistancesJson;
    }

    public String getImmunitiesJson() {
        return immunitiesJson;
    }
    public void setImmunitiesJson(String immunitiesJson) {
        this.immunitiesJson = immunitiesJson;
    }

    public String getVulnerabilitiesJson() {
        return vulnerabilitiesJson;
    }
    public void setVulnerabilitiesJson(String vulnerabilitiesJson) {
        this.vulnerabilitiesJson = vulnerabilitiesJson;
    }

    public String getConditionsJson() {
        return conditionsJson;
    }
    public void setConditionsJson(String conditionsJson) {
        this.conditionsJson = conditionsJson;
    }

    public String getSpellSlotsJson() {
        return spellSlotsJson;
    }
    public void setSpellSlotsJson(String spellSlotsJson) {
        this.spellSlotsJson = spellSlotsJson;
    }

    @Override
    public Character clone() {
        try {
            Character cloned = (Character) super.clone();
            // Garante que as listas internas sejam novas instâncias (Deep Copy)
            cloned.inventory = new java.util.ArrayList<>(this.inventory);
            cloned.spellbook = new java.util.ArrayList<>(this.spellbook);
            // Reseta IDs de combate locais para não colidirem
            cloned.setId(0);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Erro ao clonar o combatente: " + e.getMessage());
        }
    }


}