import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        Scanner sc = new Scanner(System.in);
        while(game.getState() == Game.State.PLAYING){
            game.printBoard();
            System.out.println("Player " + game.getCurrentPlayer() + " enter row and column");
            int row = sc.nextInt();
            int col = sc.nextInt();
            if(!game.makeMove(row,col)){
                System.out.println("Invalid move, try again");
            }
        }
        game.printBoard();
        System.out.println(game.getState());
    }
}
