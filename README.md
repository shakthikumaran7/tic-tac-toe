# Tic-Tac-Toe: Core Java + React

A two-player Tic-Tac-Toe game. All game rules live in a plain core Java backend (2D arrays, no frameworks). A React frontend draws the board and sends moves to the backend over HTTP.

I built this to practice core Java game logic and to learn how a browser UI talks to a backend.

## Features

- 3x3 grid, X and O take turns
- Win detection (rows, columns, both diagonals) and draw detection
- Invalid moves are rejected by the server (taken cell, out of range, game already over)
- Winning line is highlighted in the UI
- Restart button
- Console version of the game (`Main.java`) for testing the logic without a UI

## Tech stack

- **Backend:** core Java, `char[3][3]` board, Java's built-in `com.sun.net.httpserver.HttpServer` (no Spring, no libraries)
- **Frontend:** React (Vite), `useState`, `useEffect`, `fetch`

## How it works

```
React (localhost:5173)  --HTTP/JSON-->  Java server (localhost:8080)
   draws the board                       owns the Game and the rules
   sends clicks as moves                 returns the board as JSON
```

The server is the single source of truth. React keeps no game rules: it shows whatever state the server returns.

## Project structure

```
tictactoe/
├── backend/
│   └── src/
│       ├── Board.java        # char[3][3] grid, placeMove, getWinner, isFull
│       ├── Game.java         # turns and game state (PLAYING, X_WON, O_WON, DRAW)
│       ├── Main.java         # console version of the game
│       └── GameServer.java   # HTTP endpoints
└── frontend/                 # React app (Vite)
```

## Running it

You need JDK 17 or newer and Node.js.

**1. Start the backend**

```bash
cd backend/src
javac *.java
java GameServer
```

The server starts on port 8080. (You can also run `GameServer` from IntelliJ.)

**2. Start the frontend** (in a second terminal)

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173.

**Play in the console instead:** run `java Main` in `backend/src`.

## API

| Method | Path | What it does |
|--------|------|--------------|
| GET | `/state` | Returns the current game |
| POST | `/move?row=0&col=2` | Places the current player's symbol at that cell |
| POST | `/restart` | Starts a new game |

Example response:

```json
{"board":[["X","_","_"],["_","O","_"],["_","_","_"]],"currentPlayer":"X","state":"PLAYING"}
```

`_` is an empty cell. `state` is one of `PLAYING`, `X_WON`, `O_WON`, `DRAW`.

**Status codes**

- `200`: success
- `400`: invalid move, or `row`/`col` missing or not numbers
- `405`: `/move` called with something other than POST

Try it with curl:

```bash
curl -X POST "http://localhost:8080/move?row=1&col=1"
curl http://localhost:8080/state
```

## What I learned

- Modeling a game with a 2D array and checking rows, columns, and diagonals
- Keeping rules in one place (`Game`) and exposing only what's needed through methods
- Building a small HTTP API with no framework, including query parsing and status codes
- Why browsers block cross-origin requests (CORS) and how a server allows them
- React basics: components, state, `useEffect`, and calling an API with `fetch`

## Ideas for next steps

- Send the winning cells from the server instead of recomputing them in React
- Add a computer opponent (minimax)
- Unit tests for `Board` and `Game`
- Move the backend to Spring Boot
