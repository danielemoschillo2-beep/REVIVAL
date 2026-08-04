# TRY2

Prototipo Java 2D in evoluzione verso un roguelite a stanze procedurali.

## Requisiti

- JDK 17 o successivo
- macOS, Linux o un terminale compatibile con `sh`

## Compilazione

```sh
./scripts/build.sh
```

I file compilati vengono salvati in `bin/`, senza modificare le cartelle dei
sorgenti.

## Avvio

```sh
./scripts/run.sh
```

## Controlli attuali

- `WASD`: movimento
- `Invio`: attacco o interazione
- `P`: pausa
- `C`: schermata del personaggio
- `T`: informazioni di debug

## Struttura

- `VRM/main`: ciclo di gioco e sistemi principali
- `VRM/entity`: giocatore ed entità di base
- `VRM/monster`: implementazioni dei mostri
- `VRM/oggetti`: oggetti di gioco
- `VRM/tile`: caricamento e rendering della mappa
- `VRM/res`: immagini, mappe e audio

Le risorse vengono caricate dal classpath. Durante l'esecuzione, la directory
principale del progetto deve quindi essere inclusa nel classpath; lo script
`run.sh` se ne occupa automaticamente.
