# Documento de Requisitos - TavernBrawl
**Autor:** Natan Xavier

## 1. Requisitos Funcionais (RF)
*O que o sistema obrigatoriamente deve fazer.*

* **RF01 - Gestão de Entidades (CRUD):** O sistema deve permitir criar, visualizar, editar e excluir Jogadores e NPCs.
  * Deve suportar atributos base do D&D 5e (HP, CA, Iniciativa, Percepção Passiva).
  * Deve permitir salvar "Templates" de monstros para reutilização rápida.
* **RF02 - Gestão de Arsenal e Magias:** O sistema deve permitir a criação e edição de armas, ataques e magias, herdando estruturas padronizadas.
* **RF03 - Preparação de Batalhas (Encounter Builder):** O usuário deve poder criar encontros prévios vinculados a uma Campanha (ex: alocar 4 Goblins e 1 Chefe em um encontro salvo da campanha Oakhaven).
* **RF04 - Sincronização de Entidades:** Ao editar o status base de um NPC, o sistema deve questionar se a alteração deve ser aplicada globalmente (atualizando encontros pré-salvos) ou apenas localmente.
* **RF05 - Motor de Iniciativa:**
  * Deve suportar rolagem automática e inserção manual de valores.
  * Deve ordenar os turnos de forma decrescente.
  * Deve permitir a inversão tática de turnos entre entidades com a mesma *Tag* (ex: dois aliados agindo em sequência).
  * Deve permitir pular ou atrasar turnos.
* **RF06 - Calculadora de Combate:** O sistema deve calcular automaticamente o dano resultante, subtraindo do HP ou HP Temporário do alvo, considerando rolagens de dados (d4 a d100).
* **RF07 - Sistema de Modificadores (Buffs/Debuffs):** "O sistema deve suportar itens mágicos com magias vinculadas (Composição) e resolução automática de condições baseada em testes de resistência.
* **RF08 - Rastreamento de Status:** O sistema deve registrar condições (Envenenado, Caído, etc.), magias ativas (Concentração) e notificar o usuário nos turnos relevantes.
* **RF09 - Log e Histórico:** * O sistema deve manter um registro em tempo real das ações da batalha.
  * O sistema deve salvar o histórico de combates finalizados para consultas futuras.

## 2. Requisitos Não Funcionais (RNF)
*Restrições e premissas técnicas do sistema.*

* **RNF01 - Desempenho:** O software deve ser leve e otimizado para rodar de forma fluida em processadores a partir de um Intel Core i5 (9ª/10ª geração) com baixo consumo de memória RAM.
* **RNF02 - Tecnologia de Interface:** A interface gráfica (GUI) será desenvolvida em JavaFX.
* **RNF03 - Persistência de Dados:** Os dados de campanhas, personagens e configurações devem ser salvos localmente, sem dependência de internet.
* **RNF04 - Padrões de Projeto:** O código-fonte deve aplicar rigorosamente os princípios de Programação Orientada a Objetos (POO) e Design Patterns (como Decorator, Observer e Factory) para garantir manutenibilidade e escalabilidade.
