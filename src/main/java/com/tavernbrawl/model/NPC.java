package com.tavernbrawl.model;

/**
 * Subclasse que estende Character, representando Monstros, Criaturas e NPCs do Mestre.
 * NÃO possui contadores de Death Saves; morrem imediatamente a 0 HP para otimizar escopo.
 */
public class NPC extends Character {
    private double challengeRating; // Nível de Desafio (CR)
    private String npcType;         // Ex: Monstruosidade, Humanoide, Morto-vivo
    private String behaviorTag;     // Tag de IA tática ou facção de grupo adjacente

    public NPC() {
        this.setEntityType("NPC");
    }

    // --- Getters e Setters Específicos ---
    public double getChallengeRating() {
        return challengeRating;
    }
    public void setChallengeRating(double challengeRating) {
        this.challengeRating = challengeRating;
    }

    public String getNpcType() {
        return npcType;
    }
    public void setNpcType(String npcType) {
        this.npcType = npcType;
    }

    public String getBehaviorTag() {
        return behaviorTag;
    }
    public void setBehaviorTag(String behaviorTag) {
        this.behaviorTag = behaviorTag;
    }
}