import { useState, useEffect } from "react";
import "./App.css";

const API = "http://localhost:8080";

const LINES = [
  [[0, 0], [0, 1], [0, 2]],
  [[1, 0], [1, 1], [1, 2]],
  [[2, 0], [2, 1], [2, 2]],
  [[0, 0], [1, 0], [2, 0]],
  [[0, 1], [1, 1], [2, 1]],
  [[0, 2], [1, 2], [2, 2]],
  [[0, 0], [1, 1], [2, 2]],
  [[0, 2], [1, 1], [2, 0]],
];

function findWinningLine(board) {
  for (const [a, b, c] of LINES) {
    const v = board[a[0]][a[1]];
    if (v !== "_" && v === board[b[0]][b[1]] && v === board[c[0]][c[1]]) {
      return [a, b, c];
    }
  }
  return [];
}

function App() {
  const [game, setGame] = useState(null);
  const [error, setError] = useState("");

  async function request(path, method) {
    try {
      const res = await fetch(`${API}${path}`, { method });
      const data = await res.json();
      if (res.ok) {
        setGame(data);
        setError("");
      } else {
        setError(data.error);
      }
    } catch {
      setError("Cannot reach the server");
    }
  }

  useEffect(() => {
    request("/state", "GET");
  }, []);

  if (!game) return <p>{error || "Loading..."}</p>;

  let status;
  if (game.state === "PLAYING") status = `Player ${game.currentPlayer}'s turn`;
  else if (game.state === "DRAW") status = "It's a draw!";
  else status = `${game.state[0]} wins!`;
  const winningCells = game.state.endsWith("_WON") ? findWinningLine(game.board) : [];

  return (
    <div className="app">
      <h1>Tic-Tac-Toe</h1>
      <p className="status">{status}</p>
      <div className="board">
        {game.board.map((rowCells, row) =>
          rowCells.map((cell, col) => (
            <button
              key={`${row}-${col}`}
              className={`cell ${winningCells.some(([r, c]) => r === row && c === col) ? "win" : ""}`}
              onClick={() => request(`/move?row=${row}&col=${col}`, "POST")}
            >
              {cell === "_" ? "" : cell}
            </button>
          ))
        )}
      </div>
      <p className="error">{error}</p>
      <button onClick={() => request("/restart", "POST")}>Restart</button>
    </div>
  );
}

export default App;