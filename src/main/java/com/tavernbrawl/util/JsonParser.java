package com.tavernbrawl.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

/**
 * Utilitário responsável pela serialização e desserialização dos atributos dinâmicos
 * (Listas e Maps) para o formato JSON exigido pela persistência híbrida no SQLite.
 */
public class JsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Converte qualquer Objeto (List, Map, etc) em uma String JSON.
     */
    public static String toJson(Object obj) {
        if (obj == null) return null;
        try {
            return mapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao converter objeto para JSON: " + e.getMessage());
            return null;
        }
    }

    /**
     * Converte uma String JSON de volta para uma Lista de Strings.
     * Útil para: resistances_json, immunities_json, vulnerabilities_json.
     */
    public static List<String> toList(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return mapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao converter JSON para List: " + e.getMessage());
            return null;
        }
    }

    /**
     * Converte uma String JSON de volta para um Map de String -> Integer.
     * Útil para: spell_slots_json (Ex: Nível da Magia -> Quantidade de Slots).
     */
    public static Map<String, Integer> toMapStringInteger(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return mapper.readValue(json, new TypeReference<Map<String, Integer>>() {});
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao converter JSON para Map<String, Integer>: " + e.getMessage());
            return null;
        }
    }

    /**
     * Converte uma String JSON de volta para um Map de String -> Boolean.
     * Útil para: proficiencies_json, saving_throws_json.
     */
    public static Map<String, Boolean> toMapStringBoolean(String json) {
        if (json == null || json.trim().isEmpty()) return null;
        try {
            return mapper.readValue(json, new TypeReference<Map<String, Boolean>>() {});
        } catch (JsonProcessingException e) {
            System.err.println("Erro ao converter JSON para Map<String, Boolean>: " + e.getMessage());
            return null;
        }
    }
}