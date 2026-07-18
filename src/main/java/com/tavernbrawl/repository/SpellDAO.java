package com.tavernbrawl.repository;

import com.tavernbrawl.model.Spell;
import java.sql.*;

/**
 * Repository para Magias.
 * Gerencia a tabela SPELL e a tabela associativa CHARACTER_SPELL.
 */
public class SpellDAO {

    private final Connection connection;

    public SpellDAO(Connection connection) {
        this.connection = connection;
    }

    public void createTables() {
        String createSpellTable = """
            CREATE TABLE IF NOT EXISTS SPELL (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT,
                spell_level INTEGER NOT NULL,
                casting_time TEXT,
                range TEXT,
                duration TEXT,
                magic_school TEXT,
                requires_concentration BOOLEAN DEFAULT 0,
                damage_dice TEXT,
                saving_throw_type TEXT,
                condition_applied TEXT,
                available_classes_json TEXT
            );
        """;

        String createCharacterSpellTable = """
            CREATE TABLE IF NOT EXISTS CHARACTER_SPELL (
                character_id INTEGER,
                spell_id INTEGER,
                is_prepared BOOLEAN DEFAULT 0,
                PRIMARY KEY (character_id, spell_id),
                FOREIGN KEY (character_id) REFERENCES CHARACTER(id) ON DELETE CASCADE,
                FOREIGN KEY (spell_id) REFERENCES SPELL(id) ON DELETE CASCADE
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createSpellTable);
            stmt.execute(createCharacterSpellTable);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas de Spell: " + e.getMessage());
        }
    }

    public void insert(Spell spell) {
        String sql = """
            INSERT INTO SPELL (
                name, description, spell_level, casting_time, range, duration, 
                magic_school, requires_concentration, damage_dice, saving_throw_type, 
                condition_applied, available_classes_json
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, spell.getName());
            pstmt.setString(2, spell.getDescription());
            pstmt.setInt(3, spell.getLevel());
            pstmt.setString(4, spell.getCastingTime());
            pstmt.setString(5, spell.getRange());
            pstmt.setString(6, spell.getDuration());
            pstmt.setString(7, spell.getMagicSchool());
            pstmt.setBoolean(8, spell.isRequiresConcentration());
            pstmt.setString(9, spell.getDamageDice());
            pstmt.setString(10, spell.getSavingThrowType());
            pstmt.setString(11, spell.getConditionApplied());
            pstmt.setString(12, spell.getAvailableClassesJson());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    spell.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inserir magia: " + e.getMessage());
        }
    }
}