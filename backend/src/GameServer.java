import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public class GameServer {
    static Game game;
    public static void main(String[] args) {
        try{
            HttpServer server = HttpServer.create(new InetSocketAddress(8080),0);

            server.createContext("/hello", new MyHandler());
            server.createContext("/state",new StateHandler());
            server.createContext("/move", new MoveHandler());
            server.createContext("/restart",new RestartHandler());
            game = new Game();
            server.setExecutor(null);
            server.start();
            System.out.println("Server is running on port 8080");
        }catch (IOException e){
            System.out.println("Error starting the server: " + e.getMessage());
        }


    }
    static String toJson(Game game){
         char[][] grid = game.getGrid();
         StringBuilder sb = new StringBuilder();
         sb.append("{\"board\":");
         sb.append("[");
         for(int i = 0; i < grid.length; i++){
             sb.append("[");
             for(int j = 0; j < grid[i].length; j++){
                 sb.append("\"" + grid[i][j] + "\"");
                 if(j < grid[i].length - 1){
                     sb.append(",");
                 }

             }
             sb.append("]");
             if(i < grid.length - 1){
                 sb.append(",");
             }

         }
         sb.append("],");
         sb.append("\"currentPlayer\":" + "\"" + game.getCurrentPlayer() + "\"," + "\"state\":\"" + game.getState() + "\"}");
         return sb.toString();
    }
    static void sendJson(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "http://localhost:5173");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    static Map<String, String> parseQuery(String query) {
        Map<String, String> params = new HashMap<>();
        if (query == null) return params;
        for (String pair : query.split("&")) {
            String[] parts = pair.split("=");
            if (parts.length == 2) params.put(parts[0], parts[1]);
        }
        return params;
    }
    static class MyHandler implements HttpHandler{
        @Override
        public void handle(HttpExchange exchange) throws IOException{
            String response = "Hello";
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200,bytes.length);
            try(OutputStream os = exchange.getResponseBody()){
                os.write(bytes);

            }catch (Exception e){
                System.out.println(e);
            }
        }

    }
    static class StateHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendJson(exchange, 200, toJson(game));
        }
    }

    static class RestartHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            game = new Game();
            sendJson(exchange, 200, toJson(game));
        }
    }

    static class MoveHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equals("POST")) {
                sendJson(exchange, 405, "{\"error\":\"Use POST\"}");
                return;
            }
            Map<String, String> params = parseQuery(exchange.getRequestURI().getQuery());
            try {
                int row = Integer.parseInt(params.get("row"));
                int col = Integer.parseInt(params.get("col"));
                if (game.makeMove(row, col)) {
                    sendJson(exchange, 200, toJson(game));
                } else {
                    sendJson(exchange, 400, "{\"error\":\"Invalid move\"}");
                }
            } catch (NumberFormatException e) {
                sendJson(exchange, 400, "{\"error\":\"row and col must be numbers\"}");
            }
        }
    }


}
