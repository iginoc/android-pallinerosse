# Palline Rosse

Un semplice gioco per Android in cui controlli una pallina in movimento utilizzando l'accelerometro del tuo dispositivo.

## Funzionalità
- **Controllo tramite Accelerometro**: Muovi il tuo dispositivo per guidare la pallina.
- **Obiettivo**: Colpisci tutte le palline gialle statiche per rimuoverle dal campo di gioco.
- **Sfida**: Evita di toccare le linee sparse per il livello. Se ne tocchi una, il gioco finisce (Game Over).
- **Vittoria**: Vinci quando tutte le palline gialle sono state raccolte.

## Come Giocare
1. Avvia l'app.
2. Inclina lo smartphone per muovere la pallina principale.
3. Raccogli tutte le palline gialle.
4. Evita le linee colorate.
5. Se perdi o vinci, puoi riavviare la partita tramite il pulsante "RESTART".

## Requisiti
- Dispositivo Android con accelerometro.
- Android SDK 21 o superiore.

## Struttura del Progetto
- `MainActivity.kt`: Gestisce il ciclo di vita dell'attività e i sensori.
- `BouncingBallView.kt`: Gestisce il rendering del gioco e la logica delle collisioni.
- `Ball.kt` / `Line.kt`: Classi modello per gli elementi del gioco.
