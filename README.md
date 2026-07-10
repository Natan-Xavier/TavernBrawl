# ⚔️ TavernBrawl

Um gerenciador tático de combates desktop para Dungeons & Dragons 5e construído em Java. O TavernBrawl automatiza o rastreamento de turnos, HP, cálculos de dano e magias, permitindo que Mestres foquem na narrativa e no controle da mesa de forma ágil.

## Objetivo do Projeto
Administrar combates complexos no D&D 5e pode atrasar o ritmo do jogo. O TavernBrawl foi projetado para resolver a carga matemática e logística da mesa (como rastrear condições, concentração e bônus dinâmicos de dano), mantendo a flexibilidade para rolagens de dados manuais e decisões táticas do Mestre.

## Funcionalidades Principais

* **Motor de Iniciativa Flexível:** Fila dinâmica com suporte a rolagens automáticas, inserções manuais e inversão tática de turnos entre aliados.
* **Gestão de Entidades (Personagens e NPCs):** Criação e edição de fichas completas herdando regras universais (CA, HP máximo/temporário, atributos e proficiências).
* **Calculadora de Combate:** Resolução automática de dano (com suporte a resistências, imunidades e vulnerabilidades) e cálculo de bônus via Decorator Pattern.
* **Arsenal e Magias Vinculados:** Armas e itens mágicos suportam magias embutidas (Composição), filtradas por classe e escola mágica.
* **Persistência Local (SQLite):** Banco de dados embutido para salvar campanhas, templates genéricos de monstros e histórico de batalhas sem depender de internet.

## 🛠️ Arquitetura e Tecnologias

O sistema é construído sob uma forte fundação de **Programação Orientada a Objetos (POO)** e **Design Patterns**, focando na leveza para rodar fluentemente em hardwares mais modestos.

* **Backend:** Java (Lógica de Domínio e Regras do D&D 5e)
* **Frontend:** JavaFX (Dashboard do Mestre interativo e fluido)
* **Banco de Dados:** SQLite (Acesso estruturado via padrão DAO)
* **Design Patterns Aplicados:**
  * *Decorator:* Para empilhar dinamicamente buffs, debuffs e bônus de dano de armas.
  * *Observer:* Para atualização em tempo real da interface visual conforme o turno avança ou o HP altera.
  * *Factory & Prototype:* Para instanciar rapidamente "clones" de monstros a partir do acervo salvo no banco de dados.

## Como Executar
*(As instruções de instalação e build com Maven/Gradle serão adicionadas aqui conforme o desenvolvimento da aplicação avançar).*

---
**Desenvolvido por Natan Xavier**
