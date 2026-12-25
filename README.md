# Решатель квадратных уравнений на Java 17

Приложение находит действительные корни уравнения `ax² + bx + c = 0`.

## Локальный запуск

```bash
mvn package
printf '%s\n' '1 3 2' | java -jar target/quadratic-solver-1.0.0.jar
```

Введите три коэффициента `a b c`, разделённые пробелами. Программа вычисляет дискриминант и выводит два корня, один корень или сообщение об отсутствии действительных корней. Если `a = 0`, обрабатывается вырожденное линейное уравнение.

Пример для `x² + 3x + 2 = 0`:

```text
D = 1.0
x1 = -1.0
x2 = -2.0
```

## Docker и HTTP API

```bash
docker build -t quadratic-solver:local .
bash tests/e2e/quadratic-solver.sh quadratic-solver:local
docker run --rm -d -p 127.0.0.1:8080:8080 quadratic-solver:local --http
```

HTTP API принимает `POST /solve` с тремя коэффициентами в теле запроса:

```bash
curl --fail --data '1 3 2' http://127.0.0.1:8080/solve
```

## CI/CD и деплой

GitHub Actions запускает проверки безопасности, JUnit, сборку Docker-образа и HTTP E2E. При push или ручном запуске на `master` и `hw-3` проверенный образ публикуется в GHCR. Ansible разворачивает образ по digest и проверяет решение квадратного уравнения на сервере.

Для деплоя нужны SSH на порту 22, Docker Engine с CLI, Python 3 с пакетом `requests` и свободный порт `127.0.0.1:8080`. У SSH-пользователя должен быть доступ к Docker.

| GitHub Actions Secret | Значение |
| --- | --- |
| `DEPLOY_HOST` | Адрес сервера |
| `DEPLOY_USER` | Имя SSH-пользователя |
| `DEPLOY_SSH_KEY` | Приватный ключ CI |
| `DEPLOY_KNOWN_HOSTS` | Проверенный публичный ключ SSH-хоста |
