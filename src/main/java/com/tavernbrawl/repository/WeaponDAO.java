package com.tavernbrawl.repository;

import com.tavernbrawl.model.Weapon;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object para Armas.
 * Gerencia a tabela WEAPON e a tabela associativa CHARACTER_WEAPON.
 */
public class WeaponDAO {

    private final Connection connection;

    public WeaponDAO(Connection connection) {
        this.connection = connection;
    }

    public void createTables() {
        String createWeaponTable = """
            CREATE TABLE IF NOT EXISTS WEAPON (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                damage_dice TEXT NOT NULL,
                damage_type TEXT NOT NULL,
                magic_bonus INTEGER DEFAULT 0,
                properties_json TEXT
            );
        """;

        String createCharacterWeaponTable = """
            CREATE TABLE IF NOT EXISTS CHARACTER_WEAPON (
                character_id INTEGER,
                weapon_id INTEGER,
                is_equipped BOOLEAN DEFAULT 0,
                PRIMARY KEY (character_id, weapon_id),
                FOREIGN KEY (character_id) REFERENCES CHARACTER(id) ON DELETE CASCADE,
                FOREIGN KEY (weapon_id) REFERENCES WEAPON(id) ON DELETE CASCADE
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createWeaponTable);
            stmt.execute(createCharacterWeaponTable);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabelas de Weapon: " + e.getMessage());
        }
    }

    public void insert(Weapon weapon) {
        String sql = "INSERT INTO WEAPON (name, damage_dice, damage_type, magic_bonus, properties_json) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, weapon.getName());
            pstmt.setString(2, weapon.getDamageDice()); // Ex: "1d8"
            pstmt.setString(3, weapon.getDamageType());
            pstmt.setInt(4, weapon.getMagicBonus());
            pstmt.setString(5, "[]"); // Placeholder para JSON de propriedades (Finesse, Heavy, etc)

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    weapon.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao inserir arma: " + e.getMessage());
        }
    }

}