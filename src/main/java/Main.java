import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Scanner;

public class Main {
  public static void main(String[] args) {
    if (args.length == 1 && args[0].equals("--http")) {
      try {
        QuadraticHttpServer.start();
      } catch (IOException e) {
        throw new UncheckedIOException("Не удалось запустить HTTP-сервер :(", e);
      }
      return;
    }

    try (Scanner scanner = new Scanner(System.in)) {
      scanner.useLocale(Locale.ROOT);
      solve(scanner, System.out);
    }
  }

  static void solve(Scanner scanner, PrintStream output) {
    if (!scanner.hasNextDouble()) {
      output.println("Ошибка: введите коэффициенты a, b и c");
      return;
    }
    double a = scanner.nextDouble();
    if (!scanner.hasNextDouble()) {
      output.println("Ошибка: введите коэффициенты a, b и c");
      return;
    }
    double b = scanner.nextDouble();
    if (!scanner.hasNextDouble()) {
      output.println("Ошибка: введите коэффициенты a, b и c");
      return;
    }
    double c = scanner.nextDouble();

    if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(c)) {
      output.println("Ошибка: коэффициенты должны быть конечными числами");
      return;
    }

    if (a == 0.0) {
      if (b == 0.0) {
        output.println(c == 0.0 ? "Бесконечно много решений" : "Решений нет");
      } else {
        output.println("Линейное уравнение");
        output.println("x = " + (-c / b));
      }
      return;
    }

    double discriminant = b * b - 4.0 * a * c;
    output.println("D = " + discriminant);
    if (discriminant < 0.0) {
      output.println("Действительных корней нет");
    } else if (discriminant == 0.0) {
      output.println("x = " + (-b / (2.0 * a)));
    } else {
      double sqrtD = Math.sqrt(discriminant);
      double x1 = (-b + sqrtD) / (2.0 * a);
      double x2 = (-b - sqrtD) / (2.0 * a);
      output.println("x1 = " + x1);
      output.println("x2 = " + x2);
    }
  }
}
