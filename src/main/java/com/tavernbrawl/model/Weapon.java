package com.tavernbrawl.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidade que representa armas e equipamentos ofensivos no sistema TavernBrawl.
 */
public class Weapon implements Cloneable {
    private int id;
    private String name;
    private String description;
    private String damageDice;
    private String damageType;
    private String rarity;
    private String range;
    private int magicBonus;
    private boolean isAttunementRequired;

    // Persistência Híbrida: Lista de propriedades (ex: Finesse, Heavy) salva como JSON no SQLite
    private String propertiesJson;

    // Relacionamentos
    private List<Spell> boundAbilities = new ArrayList<>();

    public Weapon() {}

    /**
     * Retorna a rolagem bruta da arma. Modificadores e críticos são
     * processados pelo DamageCalculatorService isoladamente.
     */
    public int rollDamage() {
        // TODO: Implementar lógica de extração do damageDice (ex: "1d8") e geração via Random
        return 0;
    }

    /**
     * Valida rapidamente se a arma possui uma propriedade específica.
     */
    public boolean hasProperty(String property) {
        if (propertiesJson == null || property == null) return false;
        // Avaliação simplificada. Pode ser aprimorada via JsonParser posteriormente.
        return propertiesJson.contains(property);
    }

    // --- Padrão Prototype ---
    @Override
    public Weapon clone() {
        try {
            Weapon cloned = (Weapon) super.clone();
            cloned.boundAbilities = new ArrayList<>(this.boundAbilities);

            // Garante que a instância seja tratada como nova
            cloned.setId(0);

            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Erro ao clonar Weapon: " + e.getMessage());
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

    public String getDamageDice() {
        return damageDice;
    }
    public void setDamageDice(String damageDice) {
        this.damageDice = damageDice;
    }

    public String getDamageType() {
        return damageType;
    }
    public void setDamageType(String damageType) {
        this.damageType = damageType;
    }

    public String getRarity() {
        return rarity;
    }
    public void setRarity(String rarity) {
        this.rarity = rarity;
    }

    public String getRange() {
        return range;
    }
    public void setRange(String range) {
        this.range = range;
    }

    public int getMagicBonus() {
        return magicBonus;
    }
    public void setMagicBonus(int magicBonus) {
        this.magicBonus = magicBonus;
    }

    public boolean isAttunementRequired() {
        return isAttunementRequired;
    }
    public void setAttunementRequired(boolean attunementRequired) {
        this.isAttunementRequired = attunementRequired;
    }

    public String getPropertiesJson() {
        return propertiesJson;
    }
    public void setPropertiesJson(String propertiesJson) {
        this.propertiesJson = propertiesJson;
    }

    public List<Spell> getBoundAbilities() {
        return boundAbilities;
    }
    public void setBoundAbilities(List<Spell> boundAbilities) {
        this.boundAbilities = boundAbilities;
    }
}