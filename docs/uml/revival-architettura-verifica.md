# Revival — verifica del diagramma UML del capitolo 3

Vista d'insieme verificata sui sorgenti locali il 3 settembre 2026. Il diagramma non modifica il codice del gioco. Le righe si riferiscono a questa versione dei file e possono cambiare dopo ulteriori modifiche.

## File da utilizzare

- [Sorgente PlantUML](./revival-architettura.puml), modificabile e corredato di riferimenti di riga nei commenti.
- [Immagine PNG](./revival-architettura.png), 2400 × 2605 px, sfondo bianco.
- [Immagine SVG](./revival-architettura.svg), vettoriale con larghezza dichiarata di 2400 px.

In Word è preferibile inserire l'SVG; il PNG è disponibile per compatibilità. Mantenere le proporzioni. Per una figura a tutta pagina, verificare la leggibilità alla dimensione finale di stampa.

## Perimetro della vista

Sono rappresentate soltanto `VRM.main.GamePanel`, `VRM.entity.Player`, `VRM.main.EntityManager`, `VRM.room.RoomManager`, `VRM.main.CollisionChecker` e `VRM.main.UI`.

I comparti dei riquadri mostrano soltanto una selezione di attributi e operazioni pubblici dichiarati nelle rispettive classi. `EntityManager`, `RoomManager` e `CollisionChecker` non dichiarano attributi pubblici: il comparto degli attributi è quindi vuoto, non sostituito da attributi inventati. Tipi come `Entity`, `Room`, `RoomContent`, `Item`, `Graphics` e `Graphics2D` compaiono soltanto nelle firme, non come classi aggiuntive.

Il rombo pieno identifica i componenti creati e mantenuti come campi da `GamePanel`, secondo il criterio richiesto per questa vista. Non implica che tutti i riferimenti siano privati o che il linguaggio Java imponga una distruzione sincrona: alcuni campi sono pubblici e modificabili. I collegamenti di uso sono rappresentati con frecce semplici; due punte sintetizzano due usi verificati in direzioni opposte. Le chiamate tramite `gp` non sono composizioni dei sottosistemi che le effettuano.

## Relazioni incluse e prove nel codice

I percorsi seguenti sono relativi alla radice del progetto `/Users/daniele/Desktop/TRY2`.

| ID | Relazione | Tipo | Evidenza esatta |
|---|---|---|---|
| C1 | GamePanel → RoomManager | Composizione | `VRM/main/GamePanel.java:55`: `private RoomManager roomManager;`; riga 86: `roomManager = new RoomManager(this);`. Riassegnazione a una nuova istanza alla riga 220. Il campo privato non viene mostrato tra gli attributi pubblici. |
| C2 | GamePanel → Player | Composizione | `VRM/main/GamePanel.java:61`: `public Player player = new Player(this, keyHandler);`. Nuova istanza per la nuova partita alla riga 219. |
| C3 | GamePanel → CollisionChecker | Composizione | `VRM/main/GamePanel.java:51`: `public CollisionChecker cChecker = new CollisionChecker(this);`. |
| C4 | GamePanel → EntityManager | Composizione | `VRM/main/GamePanel.java:60`: `public final EntityManager entityManager = new EntityManager();`. |
| C5 | GamePanel → UI | Composizione | `VRM/main/GamePanel.java:52`: `public UI ui = new UI(this);`. |
| U1 | RoomManager → Player | Uso tramite parametro | `VRM/room/RoomManager.java:43`: `public void update(Player player)`; il riposizionamento chiama `player.setWorldPosition(...)` alle righe 225–227. Anche `advanceToNextFloor(Player player)` alla riga 237. |
| U2 | RoomManager → EntityManager | Uso tramite gp | `VRM/room/RoomManager.java:37`, 77 e 247: `gp.entityManager.useRoomContent(currentRoom.getContent());`, per associare il contenuto della stanza attiva. |
| U3 | Player → CollisionChecker | Uso tramite gp | `VRM/entity/Player.java:219` e 232: `gp.cChecker.isRoomMovementBlocked(...)`; riga 624: `gp.cChecker.checkEntity(...)`. |
| U4 | CollisionChecker → Player | Uso tramite gp | `VRM/main/CollisionChecker.java:236` e 237: accesso a `gp.player.solidArea` e coordinate; riga 247: confronto con la hitbox del giocatore. |
| U5 | Player → EntityManager | Uso tramite gp | `VRM/entity/Player.java:263`: `gp.entityManager.addProjectile(projectile);`; riga 426: `gp.entityManager.removeObject(drop);`. |
| U6 | Player → UI | Uso tramite gp | `VRM/entity/Player.java:480`: `gp.ui.addMessage("Raccolto: " + nearest.name);`; riga 586: `gp.ui.showDamageFeedback();`. |
| U7 | UI → Player | Uso tramite gp | `VRM/main/UI.java:431` e 444: lettura di `gp.player.maxLife` e `gp.player.life`; riga 816: `gp.player.getCollectedItems()`. |
| U8 | UI → EntityManager | Uso tramite gp | `VRM/main/UI.java:270`: `gp.entityManager.getMonsters()` per il boss; riga 357: `gp.entityManager.getShopOffers()` per lo shop. |
| U9 | CollisionChecker → EntityManager | Uso tramite gp | `VRM/main/CollisionChecker.java:97`: iterazione su `gp.entityManager.getObjects()` all'interno di `checkObject`. Il diagramma documenta la dipendenza implementata, senza affermare che ogni metodo venga eseguito in ogni fotogramma. |

U3/U4 e U6/U7 sono riunite in due collegamenti bidirezionali. La figura contiene quindi 12 collegamenti visibili, corrispondenti a 5 composizioni e 9 direzioni di uso verificate.

## Membri selezionati

| Classe | Attributi pubblici mostrati (righe) | Operazioni pubbliche mostrate (righe) |
|---|---|---|
| GamePanel | `logicalWidth` (39), `logicalHeight` (40), `gameState` (65) | `startGameThread` (236), `update` (281), `paintComponent` (307), `startNewRun(long seed)` (212), `toggleFullscreen` (147) |
| Player | `maxInventorySize` (37) | `update` (130), `draw` (714), `setWorldPosition` (240), `acquireItem` (372), `getCollectedItems` (549) |
| EntityManager | Nessuno | `useRoomContent` (14), `update` (93), `getMonsters` (29), `addProjectile` (69) |
| RoomManager | Nessuno | `update` (43), `getCurrentRoom` (269), `advanceToNextFloor` (237), `updateTransition` (88) |
| CollisionChecker | Nessuno | `checkRoom` (27), `checkEntity(Entity, List<Entity>)` (144), `checkPlayer(Entity)` (223) |
| UI | `commandNum` (36), `currentDialogue` (35) | `draw` (102), `addMessage` (65), `showDamageFeedback` (72), `resetForNewRun` (149) |

I nomi sulle composizioni (`player`, `entityManager`, `cChecker`, `ui`, `roomManager`) sono quelli dei veri campi di `GamePanel`; non sono nuove proprietà dei componenti.

## Omissioni intenzionali per leggibilità

- I riferimenti di ritorno verso `GamePanel` esistono, ma non sono disegnati come ulteriori frecce parallele: `RoomManager.java:19,28`; `CollisionChecker.java:14,18`; `UI.java:25,48`. `Player` riceve `gp` alla riga 56 e lo passa a `super(gp)` alla 58; la superclasse `Entity` dichiara `protected GamePanel gp` alla riga 16 e lo assegna nel costruttore alla 72.
- `GamePanel` estende `JPanel` e implementa `Runnable` (`GamePanel.java:32`); `Player` estende `Entity` (`Player.java:27`). Queste classi esterne alla lista richiesta non vengono aggiunte come nodi.
- Non è disegnata una composizione `EntityManager → Player`: `GamePanel` crea il giocatore separatamente e il gestore lavora sul `RoomContent` corrente (`EntityManager.java:12–18`).
- Non sono disegnati collegamenti diretti `UI → RoomManager` o `Player → RoomManager`: nei punti esaminati, le operazioni sulle stanze passano dall'interfaccia di `GamePanel`, che mantiene `roomManager` privato.
- Collezioni interne, statistiche complete, risorse, input, dettagli di rendering e altri sottosistemi sono esclusi dalla vista introduttiva.

## Didascalia suggerita

**Architettura generale di Revival.** `GamePanel` istanzia e coordina i principali sottosistemi del motore. Il diagramma distingue il possesso dei componenti dalle collaborazioni relative a navigazione, collisioni, gestione delle entità e interfaccia grafica. Per leggibilità sono riportati soltanto alcuni membri pubblici e sono omessi i riferimenti di ritorno verso `GamePanel`.

## Riproduzione della figura

Renderizzato localmente con PlantUML 1.2026.7, motore Smetana e Java in modalità headless. Non è stato inviato codice a servizi di rendering remoti. Il renderer è stato scaricato dal repository ufficiale in una cartella temporanea, senza aggiungere dipendenze al gioco.

Con un'installazione locale di PlantUML, dalla radice del progetto:

```sh
java -Djava.awt.headless=true -jar /percorso/plantuml.jar -charset UTF-8 -tsvg docs/uml/revival-architettura.puml
java -Djava.awt.headless=true -jar /percorso/plantuml.jar -charset UTF-8 -tpng docs/uml/revival-architettura.puml
```

La direttiva `scale 2400 width` è già inclusa nel sorgente. Le annotazioni di verifica sono commenti PlantUML e non compaiono nella figura.
