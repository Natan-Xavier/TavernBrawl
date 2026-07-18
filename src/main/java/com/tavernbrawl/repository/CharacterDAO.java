package com.tavernbrawl.repository;

import com.tavernbrawl.model.Character;
import com.tavernbrawl.model.NPC;
import com.tavernbrawl.model.Player;

import java.sql.*;

/**
 * Data Access Object para a entidade Character e suas subclasses (Player e NPC).
 * Implementa o padrão Single Table Inheritance definido no MER.
 */
public class CharacterDAO {

    /**
     * Garante que a tabela unificada exista no banco SQLite respeitando o MER.
     */
    public void createTableIfNotExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS CHARACTER (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                entity_type TEXT NOT NULL,
                name TEXT,
                size TEXT,
                ca INTEGER,
                maxHealth INTEGER,
                currentHealth INTEGER,
                tempHealth INTEGER,
                strength INTEGER,
                dexterity INTEGER,
                constitution INTEGER,
                intelligence INTEGER,
                wisdom INTEGER,
                charisma INTEGER,
                initiative INTEGER,
                movement INTEGER,
                bonusProficiency INTEGER,
                active_form_id INTEGER,
                characterClass TEXT,
                race TEXT,
                challengeRating REAL,
                behaviorTag TEXT,
                proficiencies_json TEXT,
                resistances_json TEXT,
                immunities_json TEXT,
                vulnerabilities_json TEXT,
                conditions_json TEXT,
                spell_slots_json TEXT,
                saving_throws_json TEXT
            );
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erro ao criar tabela CHARACTER: " + e.getMessage());
        }
    }

    /**
     * Insere um novo combatente no banco de dados.
     * Diferencia os campos dependendo se é Player ou NPC.
     */
    public void insert(Character character) {
        String sql = """
            INSERT INTO CHARACTER (
                entity_type, name, size, ca, maxHealth, currentHealth, tempHealth, 
                strength, dexterity, constitution, intelligence, wisdom, charisma, 
                initiative, movement, bonusProficiency, active_form_id, 
                characterClass, race, challengeRating, behaviorTag, 
                proficiencies_json, resistances_json, immunities_json, vulnerabilities_json, 
                conditions_json, spell_slots_json, saving_throws_json
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Preenche os campos base de Character
            pstmt.setString(1, character.getEntityType());
            pstmt.setString(2, character.getName());
            pstmt.setString(3, character.getSize());
            pstmt.setInt(4, character.getCa());
            pstmt.setInt(5, character.getMaxHealth());
            pstmt.setInt(6, character.getCurrentHealth());
            pstmt.setInt(7, character.getTempHealth());
            pstmt.setInt(8, character.getStrength());
            pstmt.setInt(9, character.getDexterity());
            pstmt.setInt(10, character.getConstitution());
            pstmt.setInt(11, character.getIntelligence());
            pstmt.setInt(12, character.getWisdom());
            pstmt.setInt(13, character.getCharisma());
            pstmt.setInt(14, character.getInitiative());
            pstmt.setInt(15, character.getMovement());
            pstmt.setInt(16, character.getBonusProficiency());

            if (character.getActiveFormId() != null) {
                pstmt.setInt(17, character.getActiveFormId());
            } else {
                pstmt.setNull(17, Types.INTEGER);
            }

            // Downcasting e preenchimento de campos específicos por subclasse
            if (character instanceof Player p) {
                pstmt.setString(18, p.getCharacterClass());
                pstmt.setString(19, p.getRace());
                pstmt.setNull(20, Types.REAL);
                pstmt.setNull(21, Types.VARCHAR);
            } else if (character instanceof NPC n) {
                pstmt.setNull(18, Types.VARCHAR);
                pstmt.setNull(19, Types.VARCHAR);
                pstmt.setDouble(20, n.getChallengeRating());
                pstmt.setString(21, n.getBehaviorTag());
            } else {
                pstmt.setNull(18, Types.VARCHAR);
                pstmt.setNull(19, Types.VARCHAR);
                pstmt.setNull(20, Types.REAL);
                pstmt.setNull(21, Types.VARCHAR);
            }

            // Campos JSON da Persistência Híbrida
            pstmt.setString(22, character.getProficienciesJson());
            pstmt.setString(23, character.getResistancesJson());
            pstmt.setString(24, character.getImmunitiesJson());
            pstmt.setString(25, character.getVulnerabilitiesJson());
            pstmt.setString(26, character.getConditionsJson());
            pstmt.setString(27, character.getSpellSlotsJson());
            pstmt.setString(28, character.getSavingThrowsJson());

            pstmt.executeUpdate();

            // Resgata o ID gerado pelo SQLite e injeta no objeto Java
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    character.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao salvar Character: " + e.getMessage());
        }
    }

    /**
     * Busca um combatente pelo ID e instancia a subclasse correta (Player ou NPC)
     * com base no entity_type.
     */
    public Character findById(int id) {
        String sql = "SELECT * FROM CHARACTER WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCharacter(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar Character por ID: " + e.getMessage());
        }
        return null;
    }

    /**
     * Mapeia os dados brutos do SQLite para o Objeto Java correspondente (Factory Method interno).
     */
    private Character mapResultSetToCharacter(ResultSet rs) throws SQLException {
        String entityType = rs.getString("entity_type");
        Character character;

        // Instancia a classe correta com base no banco
        if ("PLAYER".equals(entityType)) {
            Player p = new Player();
            p.setCharacterClass(rs.getString("characterClass"));
            p.setRace(rs.getString("race"));
            character = p;
        } else {
            NPC n = new NPC();
            n.setChallengeRating(rs.getDouble("challengeRating"));
            n.setBehaviorTag(rs.getString("behaviorTag"));
            character = n;
        }

        // Popula os campos comuns da classe base
        character.setId(rs.getInt("id"));
        character.setName(rs.getString("name"));
        character.setSize(rs.getString("size"));
        character.setCa(rs.getInt("ca"));
        character.setMaxHealth(rs.getInt("maxHealth"));
        character.setCurrentHealth(rs.getInt("currentHealth"));
        character.setTempHealth(rs.getInt("tempHealth"));
        character.setStrength(rs.getInt("strength"));
        character.setDexterity(rs.getInt("dexterity"));
        character.setConstitution(rs.getInt("constitution"));
        character.setIntelligence(rs.getInt("intelligence"));
        character.setWisdom(rs.getInt("wisdom"));
        character.setCharisma(rs.getInt("charisma"));
        character.setInitiative(rs.getInt("initiative"));
        character.setMovement(rs.getInt("movement"));
        character.setBonusProficiency(rs.getInt("bonusProficiency"));

        int activeFormId = rs.getInt("active_form_id");
        if (!rs.wasNull()) {
            character.setActiveFormId(activeFormId);
        }

        // Popula as strings JSON
        character.setProficienciesJson(rs.getString("proficiencies_json"));
        character.setResistancesJson(rs.getString("resistances_json"));
        character.setImmunitiesJson(rs.getString("immunities_json"));
        character.setVulnerabilitiesJson(rs.getString("vulnerabilities_json"));
        character.setConditionsJson(rs.getString("conditions_json"));
        character.setSpellSlotsJson(rs.getString("spell_slots_json"));
        character.setSavingThrowsJson(rs.getString("saving_throws_json"));

        return character;
    }
}