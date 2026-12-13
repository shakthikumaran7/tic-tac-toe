public class Board {
    public char[][] getGrid() {
        return grid;
    }

    //defiing the board layout
    private char[][] grid = new char[3][3];
    public Board(){
        //assigning the board with _
        for(int i = 0; i < grid.length; i++){
            for(int j = 0; j < grid[i].length; j++){
                grid[i][j] = '_';
            }
        }
    }

    public void print(){
        for(int i = 0; i < grid.length; i++){
            for(int j = 0; j < grid[i].length; j++){
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }
    }

    public boolean placeMove(int row, int col, char symbol){
        //for array index exception
        if(row < 0 || col > 2 || col < 0 || row > 2){
            return false;
        }
        if(grid[row][col] != '_'){
            return false;
        }
        grid[row][col] = symbol;

        return true;
    }
    public char getWinner(){
        //check rows
        for(int i =0; i <= 2; i++){
            if(grid[i][1] != '_' && grid[i][1] == grid[i][0] && grid[i][1] == grid[i][2]){
                return grid[i][1];
            }
        }
        //check columns
        for(int j = 0; j <= 2; j++){
           if(grid[1][j] != '_' && grid[1][j] == grid[0][j] && grid[1][j] == grid[2][j]) {
               return grid[1][j];
           }
        }
        //check diagonals
        //left diagonal
        if(grid[1][1] != '_' && grid[1][1] == grid[0][0] && grid[1][1] == grid[2][2]){
            return grid[1][1];
        }
        //right diagonal
        if(grid[1][1] != '_' && grid[1][1] == grid[0][2] && grid[1][1] == grid[2][0]){
            return grid[1][1];
        }
        return '_';
    }

    //draw detection
    public boolean isFull(){
        for(int i = 0; i < grid.length; i++){
            for(int j = 0; j < grid[i].length; j++){
                if(grid[i][j] == '_'){
                    return false;
                }
            }
        }
        return true;
    }

}
