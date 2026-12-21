# Plano de Implementação — Simulador de Vida Artificial (Ecossistema Costeiro)

Este plano converte o projeto atual de MSSN (jogo *Rock-Paper-Scissors*) no **Simulador de Vida Artificial** definido em [report-al.tex](file:///d:/GitHub/Projeto_MSSN/doc/report-al.tex), organizando o trabalho em **6 fases incrementais**, onde cada fase deixa o projeto compilável e testável.

---

## Fase 1 — Limpeza de Base, Bugs e Arquitetura de Simulador

Objetivo: corrigir os bugs existentes, remover resquícios de "jogo" e preparar a configuração centralizada do simulador.

### Alterações
1. **Corrigir bugs identificados**:
   - [GameGUI.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameGUI.java): atualizar caminhos `java/imagens/` → `java/images/`.
   - [AvoidObstacle.java](file:///d:/GitHub/Projeto_MSSN/java/src/physics/AvoidObstacle.java): corrigir `new PVector(me.getVel().y, me.getPos().x)` para `new PVector(me.getVel().y, -me.getVel().x)` e selecionar o obstáculo **mais próximo** em `farSight` (em vez de devolver o primeiro da lista).
   - [AutomatoCelular.java](file:///d:/GitHub/Projeto_MSSN/java/src/ca/AutomatoCelular.java): corrigir `pixel2Celula` para dividir `(x - xmin)` por `larguraCelula` em vez de `alturaCelula`.
2. **Cache de Sprites (Performance)**:
   - Carregar `heron.png`, `viper.png`, `rat.png` e `eggs.png` **uma única vez** no arranque (`setup`) em vez de chamar `parent.loadImage(path)` a cada nascimento/reprodução.
3. **Remover legado de Jogo & Código Morto**:
   - Remover `Player1`, `Player2`, `checkPlayerWinner`, `alertWinner` e referências a "Pedra/Papel/Tesoura" em [GameConstants.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameConstants.java) e [GamePopulation.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GamePopulation.java).
   - Remover código morto de MSSN (`btnSound`, `vazio`, `updateCelulas`/Jogo da Vida em `AutomatoCelular`, `attraction`/`G` em `Mover`, `eat()` em `Heron`/`Viper`, `updateSpeed` em `Boid`).
   - Substituir constantes estáticas dispersas por uma estrutura limpa de configuração (`SimConfig` ou `GameConstants` refatorado) com parâmetros separados por espécie, mutação, metabolismo, terreno e ninhos.

---

## Fase 2 — Genoma Multi-Trait (`DNA`), Mutação Gaussiana e Trade-offs Metabólicos

Objetivo: dar a cada indivíduo um genoma evolutivo com custos reais de sobrevivência dependentes de `dt`.

### Alterações
1. **Expandir [DNA.java](file:///d:/GitHub/Projeto_MSSN/java/src/physics/DNA.java)**:
   - Traits evolutivos centrais:
     - `maxSpeed` ($v_{\max}$): velocidade base.
     - `visionDistance` ($r_{\text{sense}}$) e `visionAngle`: alcance e abertura de perceção.
     - `biomeTolerance` ($\tau \in [0, 1]$): tolerância a biomas hostis.
   - **Trade-off de tolerância**: velocidade efetiva reduzida pela tolerância:
     $$v_{\text{eff}} = v_{\max} \cdot (1 - \alpha \cdot \tau)$$
     (ex.: $\alpha = 0.35$, garantindo que agentes mais resistentes são ligeiramente menos rápidos).
   - **Mutação Gaussiana**: na cópia do `DNA` com `mutate = true`, cada trait tem probabilidade configurável (`mutationRate`) de sofrer perturbação $\mathcal{N}(0, \sigma^2)$ (`Random.nextGaussian() * mutationStd`), com limites mínimos/máximos seguros (*clamping*).
2. **Sistema Energético dependente de `dt`** ([GameObject.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameObject.java), [Heron.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/Heron.java), [Viper.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/Viper.java), [Rat.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/Rat.java)):
   - **Custo metabólico contínuo** (independente de FPS):
     $$\Delta E_{\text{metab}} = -\left(c_{\text{base}} + w_v \cdot v_{\max}^2 + w_s \cdot r_{\text{sense}}\right) \cdot \Delta t$$
   - **Interações com biomas** (multiplicadas por `dt` e atenuadas por $(1 - \tau)$ quando `terrainDamageOn` está ativo):
     - `Heron`: dano atenuado em `WATER`; `OBSTACLES` letal (ou dano alto se mortalidade instantânea desligada).
     - `Viper`: dano atenuado em `GRASS`; ganha energia (*sun-basking*) em `ROCKS` **até um teto abaixo do limiar de reprodução** (para obrigar à caça); `OBSTACLES`/`WATER` letais.
     - `Rat`: ganha energia ao pastar `GRASS` (passa a `FERTILE`); dano atenuado em `ROCKS`; `OBSTACLES`/`WATER` letais.

---

## Fase 3 — Visão Dinâmica e Comportamentos de Perseguir (`Pursuit`) e Fugir (`Evade`)

Objetivo: substituir o movimento puramente aleatório (`Wander`) por navegação ecológica realista baseada na visão de cada agente.

### Alterações
1. **Perceção de Entidades Dinâmicas** ([Eye.java](file:///d:/GitHub/Projeto_MSSN/java/src/physics/Eye.java) / `GamePopulation.java`):
   - Manter a deteção de obstáculos estáticos do terreno (`AvoidObstacle`) e acrescentar deteção de **presas**, **predadores** e **ninhos** dentro do campo de visão (`farSight` frontal + `nearSight` a 360° para perigo imediato).
   - Considerar a geometria toroidal (ou distância direta no mapa) ao encontrar o alvo mais próximo.
   - Permitir ativar/desativar `Eye.display(p, plt)` via tecla de debug (`V`) para visualizar o cone de visão em evolução.
2. **Novos Steering Behaviors** em `java/src/physics/`:
   - `Pursuit.java` (novo): persegue a presa mais próxima prevendo a sua posição futura com `dna.deltaTPursuit` (já existente em `DNA`).
   - `Evade.java` (novo): foge do predador mais próximo (ou direção oposta ao predador previsto), com prioridade superior à perseguição.
   - `Seek.java` (novo): deslocação direta para alvos estáticos (usado pelo `Rat` para ir a `Nest` visível, e opcionalmente a `GRASS` próxima quando com energia baixa).
3. **Hierarquia de Comportamentos por Espécie**:
   - **Heron**: `AvoidObstacle` > `Pursuit(Viper)` > `Wander`.
   - **Viper**: `AvoidObstacle` > `Evade(Heron)` > `Pursuit(Rat)` > `Wander`.
   - **Rat**: `AvoidObstacle` > `Evade(Viper)` > `Seek(Nest)` > `Wander`.

---

## Fase 4 — Ninhos/Ovos (`Nest`) e Reprodução Baseada em Energia

Objetivo: substituir a reprodução instantânea por colisão por um ciclo de vida biologicamente fiel à teia alimentar costeira.

### Alterações
1. **Nova classe `Nest.java`** em `java/src/game/`:
   - Representa um ninho de `Heron` no solo, desenhado com [eggs.png](file:///d:/GitHub/Projeto_MSSN/java/images/eggs.png) e um pequeno arco/barra de progresso de incubação.
   - Guarda posição, `DNA` herdado (já mutado), energia inicial da cria e `incubationTimer`.
   - Quando `incubationTimer >= INCUBATION_TIME`, eclode num novo `Heron` com esse `DNA`.
2. **Predação por distância real** (em vez de apenas mesma célula do CA):
   - `Heron` captura `Viper` → `Viper` morre, `Heron` ganha energia.
   - `Viper` captura `Rat` → `Rat` morre, `Viper` ganha energia.
   - `Rat` alcança `Nest` → `Nest` é destruído, `Rat` ganha um boost alto de energia (remove-se o combate irrealista entre `Rat` e `Heron` adulto).
3. **Reprodução por limiar de energia + cooldown**:
   - **`Rat` e `Viper`**: quando `energy >= REPRO_THRESHOLD` e `reproCooldown <= 0` (respeitando limite máximo de população), gastam `REPRO_COST` e geram cria com `DNA` mutado.
   - **`Heron`**: quando `energy >= REPRO_THRESHOLD`, `reproCooldown <= 0`, e se encontra sobre terreno adequado perto de vegetação (`GRASS`, `FERTILE` ou `UNFERTILE`), gasta `REPRO_COST` e coloca um `Nest` com `DNA` mutado.

---

## Fase 5 — Interface do Simulador (Pré-Corrida) e Controlos Interativos

Objetivo: transformar `GameGUI` num painel de configuração científica e adicionar controlos de execução ao simulador.

### Alterações
1. **Refatorar [GameGUI.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameGUI.java)**:
   - **Populações Iniciais**: spinners/campos individuais para `Herons`, `Vipers`, `Rats`.
   - **Mutação**: checkbox `Enable Mutation`, taxa de mutação ($\mu$) e desvio padrão ($\sigma$).
   - **Ambiente**: checkbox `Terrain Energy Cost`, checkbox `Obstacle/Water Mortality`, intervalo de regeneração da erva (`min`–`max` s), tempo de incubação dos ovos.
   - **Trade-offs Metabólicos**: pesos de custo de velocidade ($w_v$) e de perceção ($w_s$).
   - **Presets rápidos**: ex. *Balanced*, *High Mutation*, *No Mutation (Control)* para facilitar experiências comparativas.
   - Botão `Start Simulation` que inicia a simulação com a configuração escolhida.
2. **Controlos na janela Processing** ([GameApp.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameApp.java)):
   - `Space`: Pausar / Retomar.
   - `V`: Ligar / Desligar visualização dos cones de visão (`Eye.display`).
   - `1` / `2` / `4`: Velocidade da simulação (`1x`, `2x`, `4x`) para acelerar gerações.
   - `E`: Exportar CSV no momento.
   - `R`: Reiniciar simulação (novo mapa com a mesma configuração).

---

## Fase 6 — Gráficos em Tempo Real, Logging Evolutivo (CSV) e Calibração

Objetivo: permitir observar em tempo real tanto a dinâmica populacional como a evolução dos traits, e exportar dados prontos para análise no relatório.

### Alterações
1. **Janela com 2 Painéis** ([ProcessingSetup.java](file:///d:/GitHub/Projeto_MSSN/java/src/setup/ProcessingSetup.java) e [GameApp.java](file:///d:/GitHub/Projeto_MSSN/java/src/game/GameApp.java)):
   - Redimensionar janela para `1200×640` (mantendo o mapa `800×600` à esquerda e um painel de telemetria de `400px` à direita).
   - **Gráfico 1 (Topo Direito)**: Curvas de população em tempo real (`Herons`, `Vipers`, `Rats`, `Nests`).
   - **Gráfico 2 (Fundo Direito)**: Evolução temporal das médias dos traits (`maxSpeed`, `visionDistance`, `biomeTolerance`) — com seletor rápido por tecla (`T`) para alternar o trait ou a espécie em foco.
   - **HUD compacto**: tempo de simulação, velocidade (`1x`/`2x`/`4x`), contagens atuais e legenda de teclas.
2. **Evoluir [PopulationLogger.java](file:///d:/GitHub/Projeto_MSSN/java/src/tools/PopulationLogger.java)**:
   - Atualizar colunas do CSV para refletir as espécies e métricas evolutivas:
     `Time;Herons;Vipers;Rats;Nests;Heron_AvgSpeed;Heron_AvgVision;Heron_AvgTol;Viper_AvgSpeed;Viper_AvgVision;Viper_AvgTol;Rat_AvgSpeed;Rat_AvgVision;Rat_AvgTol`
   - Gravar com timestamp (ex.: `logs/sim_YYYYMMDD_HHMMSS.csv`) ao premir `E`, ao fechar a janela ou em extinção total.

---

## Plano de Verificação e Calibração

Após cada fase e no final da Fase 6:
1. **Compilação limpa**: `javac -cp java/core.jar` sem erros nem warnings.
2. **Teste de controlo (Mutação OFF)**: verificar que:
   - `Heron` persegue `Viper` e põe ninhos (`eggs.png`) que eclodem ao fim do tempo de incubação.
   - `Viper` foge de `Heron`, persegue `Rat` e recupera energia em `ROCKS` sem reproduzir infinitamente só em rochas.
   - `Rat` foge de `Viper`, come `GRASS` e procura/destrói `Nest`.
   - `V` mostra os cones de visão corretamente orientados e `AvoidObstacle` evita obstáculos de forma suave.
3. **Teste evolutivo (Mutação ON a `4x`)**: correr durante vários minutos de simulação, calibrar constantes de energia/reprodução/incubação para evitar extinções imediatas e confirmar no gráfico + CSV que os traits evoluem ao longo das gerações.
