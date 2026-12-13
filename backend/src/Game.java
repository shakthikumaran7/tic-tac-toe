public class Game {
    private Board board;

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    private char currentPlayer;

    public State getState() {
        return state;
    }

    private State state;

    public char[][] getGrid(){
        return board.getGrid();
    }

    enum State{
        PLAYING,X_WON,O_WON,DRAW;
    }

    public Game(){
        board = new Board();
        currentPlayer = 'X';
        state = State.PLAYING;
    }
    public boolean makeMove(int row, int col){
        if(state != State.PLAYING){
            return false;
        }
        if(!board.placeMove(row,col,currentPlayer)){
            return false;
        }
        if(board.getWinner() == 'X'){
            state = State.X_WON;
        }
        else if(board.getWinner() == 'O'){
            state = State.O_WON;
        }
        else if(board.isFull()){
            state = State.DRAW;
        }
        if(state == State.PLAYING){
            if(currentPlayer == 'X'){
                currentPlayer = 'O';
            }
            else {
                currentPlayer = 'X';
            }
        }
        return true;
    }
    public void printBoard(){
        board.print();
    }
}
