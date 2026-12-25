import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Scanner;

final class QuadraticHttpServer {
  private static final int PORT = 8080;
  private static final int MAX_REQUEST_BYTES = 4096;

  private QuadraticHttpServer() {}

  static void start() throws IOException {
    HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
    server.createContext("/solve", QuadraticHttpServer::solve);
    server.start();
  }

  private static void solve(HttpExchange exchange) throws IOException {
    try (exchange) {
      if (!exchange.getRequestURI().getPath().equals("/solve")) {
        respond(exchange, 404, "Маршрут не найден\n");
        return;
      }
      if (!exchange.getRequestMethod().equals("POST")) {
        exchange.getResponseHeaders().set("Allow", "POST");
        respond(exchange, 405, "Используйте POST\n");
        return;
      }

      byte[] body = exchange.getRequestBody().readNBytes(MAX_REQUEST_BYTES + 1);
      if (body.length > MAX_REQUEST_BYTES) {
        respond(exchange, 413, "Слишком длинный запрос\n");
        return;
      }

      ByteArrayOutputStream result = new ByteArrayOutputStream();
      try (Scanner scanner = new Scanner(new String(body, StandardCharsets.UTF_8));
           PrintStream output = new PrintStream(result, false, StandardCharsets.UTF_8)) {
        scanner.useLocale(Locale.ROOT);
        Main.solve(scanner, output);
      }

      String response = result.toString(StandardCharsets.UTF_8);
      int status = response.startsWith("Ошибка:") ? 400 : 200;
      respond(exchange, status, response);
    }
  }

  private static void respond(HttpExchange exchange, int status, String message) throws IOException {
    byte[] body = message.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
  }
}
