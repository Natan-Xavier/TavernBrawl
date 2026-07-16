
# Arquitetura do Sistema e Design Patterns
**Autor:** Natan Xavier

## 1. Padrão Arquitetural: Arquitetura em Camadas (Layered Architecture)
Para garantir que o sistema seja modular, escalável e fácil de manter, o projeto será dividido em três camadas principais, isolando a interface gráfica da persistência de dados.

* **Camada de Visão (UI/Frontend):** Desenvolvida em JavaFX. Responsável pelo Dashboard do Mestre, logs visuais e telas de edição. Não possui regras de negócio.
* **Camada de Domínio (Business Logic/Backend):** Contém as regras de D&D 5e, cálculo de modificadores, controle de turnos e as entidades puras (Player, NPC, Encounter).
* **Camada de Acesso a Dados (Persistence):** Responsável por gerenciar a conexão com o banco de dados embutido SQLite e executar comandos SQL.

## 2. Estratégia de Persistência (SQLite)
O sistema utilizará um banco de dados **SQLite** local. Toda a comunicação com o banco será feita através do padrão **DAO (Data Access Object)**. 
* As classes de Domínio (ex: `Player`) não sabem que o banco de dados existe. 
* Quando o sistema precisar salvar um personagem, ele passará o objeto para a classe `PlayerDAO`, que conterá os comandos SQL necessários para persistir as informações de forma isolada.

## 3. Design Patterns Aplicados

### 3.1. DAO (Data Access Object)
* **Objetivo:** Isolar a lógica de persistência da lógica de negócios.
* **Aplicação:** Criação de interfaces como `MonsterDAO` e `CampaignDAO` para gerenciar o salvamento, leitura e atualização de fichas e históricos no arquivo SQLite.

### 3.2. Decorator (Motor de Modificadores e Danos)
* **Objetivo:** Adicionar responsabilidades a um objeto dinamicamente sem engessar a classe base com dezenas de estruturas condicionais (if/else).
* **Aplicação:** O cálculo de dano base de uma arma será envelopado por "decoradores" que representam buffs, magias ativas ou efeitos temporários (ex: `AtaqueBase` -> envolto por `DanoFogoDecorator` -> envolto por `BuffBebidaDecorator`). O cálculo final soma todas as camadas de forma limpa.

### 3.3. Observer (Notificação de Turnos e UI)
* **Objetivo:** Definir uma dependência um-para-muitos entre objetos para que, quando um objeto mude de estado, todos os seus dependentes sejam notificados automaticamente.
* **Aplicação:** O `EncounterManager` (gerenciador de combate) será o sujeito observado. A interface do JavaFX e o sistema de Logs serão os observadores. Quando o turno muda ou o HP de uma criatura cai, a UI se atualiza instantaneamente.

### 3.4. Factory Method (Instanciação de Entidades)
* **Objetivo:** Centralizar a lógica de criação de objetos complexos.
* **Aplicação:** Uma `EntityFactory` será responsável por ler os dados brutos vindos do SQLite (ou templates de monstros) e construir o objeto Java correto com todos os seus atributos e listas de magias devidamente povoados.

### 3.5. Prototype (Clonagem para Batalhas)
* **Objetivo:** Criar novos objetos a partir de uma instância existente (template).
* **Aplicação:** Ao puxar três instâncias de um "Orc" para um encontro pré-criado, o sistema clonará o template original salvo no banco. Isso garante que alterações de HP em combate no "Orc 1" não modifiquem a ficha padrão do Orc no acervo global.
