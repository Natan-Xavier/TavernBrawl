package com.tavernbrawl.model;

/**
 * Entidade que representa magias e habilidades mágicas no sistema TavernBrawl.
 */
public class Spell implements Cloneable {
    private int id;
    private String name;
    private String description;
    private int level;
    private String castingTime;
    private String range;
    private String duration;
    private String magicSchool;
    private boolean requiresConcentration;
    private String damageDice;
    private String savingThrowType;
    private String conditionApplied;
    private String conditionEffect;

    // Persistência Híbrida: Lista de classes conjuradoras permitidas salva como JSON
    private String availableClassesJson;

    public Spell() {}

    public boolean isCantrip() {
        return this.level == 0;
    }

    /**
     * Retorna a rolagem bruta da magia escalada pelo nível de upcast.
     */
    public int rollDamage(int castLevel) {
        // TODO: Implementar lógica de upcast de dados (damageDice)
        return 0;
    }

    // --- Padrão Prototype ---
    @Override
    public Spell clone() {
        try {
            Spell cloned = (Spell) super.clone();

            // Garante que a instância seja tratada como nova
            cloned.setId(0);

            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Erro ao clonar Spell: " + e.getMessage());
        }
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

    public int getLevel() {
        return level;
    }
    public void setLevel(int level) {
        this.level = level;
    }

    public String getCastingTime() {
        return castingTime;
    }
    public void setCastingTime(String castingTime) {
        this.castingTime = castingTime;
    }

    public String getRange() {
        return range;
    }
    public void setRange(String range) {
        this.range = range;
    }

    public String getDuration() {
        return duration;
    }
    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getMagicSchool() {
        return magicSchool;
    }
    public void setMagicSchool(String magicSchool) {
        this.magicSchool = magicSchool;
    }

    public boolean isRequiresConcentration() {
        return requiresConcentration;
    }
    public void setRequiresConcentration(boolean requiresConcentration) {
        this.requiresConcentration = requiresConcentration;
    }

    public String getDamageDice() {
        return damageDice;
    }
    public void setDamageDice(String damageDice) {
        this.damageDice = damageDice;
    }

    public String getSavingThrowType() {
        return savingThrowType;
    }
    public void setSavingThrowType(String savingThrowType) {
        this.savingThrowType = savingThrowType;
    }

    public String getConditionApplied() {
        return conditionApplied;
    }
    public void setConditionApplied(String conditionApplied) {
        this.conditionApplied = conditionApplied;
    }

    public String getAvailableClassesJson() {
        return availableClassesJson;
    }
    public void setAvailableClassesJson(String availableClassesJson) {
        this.availableClassesJson = availableClassesJson;
    }
}