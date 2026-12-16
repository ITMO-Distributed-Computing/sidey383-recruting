# Подготовка стенда Kubernetes

Манифесты описывают namespace `recruiting-lab`, два экземпляра каждого HTTP-сервиса и Traefik, три PostgreSQL instance, три совмещённых Kafka broker/controller и отдельные постоянные тома. Нужны минимум три узла, на которых разрешено планирование рабочих подов, а также StorageClass и CNI с поддержкой NetworkPolicy. Узел control plane тоже подходит, если на нём разрешено планирование. Запас CPU/RAM должен позволять разместить оставшиеся реплики после отказа узла. HA control plane и доступность внешнего LoadBalancer обеспечиваются площадкой.

Версии интерфейсов: Traefik 3.6.2 с CRD `traefik.io/v1alpha1` и JWT plugin v1.6.0; CloudNativePG 1.28+; Strimzi 1.3.1 с CRD `kafka.strimzi.io/v1`, Kafka 4.3.2. Совместимость в живом кластере проверяется до экспериментов. Используется HMAC HS256: issuer выпускает sub, role, iss=recruiting, aud=recruiting-api, iat, exp. Секрет передаётся из Kubernetes Secret в оба процесса и декодируется из Base64. Генератор использует совместимый с Java и плагином алфавит. Плагин проверяет подпись, iss, aud, role и срок действия присутствующего exp; наши токены всегда содержат exp. Плагин передаёт `sub` в `X-User-Id`, а сервисы отклоняют запрос, если идентификатор отсутствует или не является положительным целым числом. Токены стороннего issuer не являются поддерживаемым контрактом.

## Подготовка (без изменений в кластере)

```bash
bash gradlew test bootJar --no-daemon
kubectl kustomize deploy/kubernetes > /tmp/recruiting-manifests.yaml
mkdir -p .local
umask 077
python3 deploy/prepare_credentials.py > .local/credentials.json
```

Файл содержит общие credentials и три basic-auth Secret для ролей CloudNativePG. Генерировать его следует один раз на стенд и хранить вне репозитория; повторная генерация означает смену паролей и JWT-ключа. `.local` исключена из Git. Ни генератор credentials, ни Kustomize не применяют ресурсы к кластеру.

## Развёртывание (отдельный этап)

1. Установить CRD Traefik из выбранной версии, операторы CloudNativePG и Strimzi по официальным инструкциям. Эти системные компоненты не устанавливаются манифестами приложения. Для имитации отказов отдельно установить Chaos Mesh; для сбора ресурсов — Metrics Server.
2. Собрать по `Dockerfile` три образа `recruiting/{user-service,posting-service,application-service}:stage2`, передавая имя сервиса как `--build-arg SERVICE=…`. Импортировать архив `docker save` в containerd на каждом узле, где запускаются поды (`sudo k3s ctr -n k8s.io images import <архив>`), либо заменить образы в `apps.yaml` на адреса доступного registry. Если Docker Hub не отдаёт теги MinIO и `mc` из `minio.yaml`, скачать соответствующие `linux-amd64` бинарники из официальных GitHub-релизов, сверить SHA-256 и собрать образы под теми же тегами с `deploy/minio.Dockerfile` (`--target minio` и `--target mc`; файлы контекста называются `minio` и `mc`). Их также нужно импортировать.
3. Создать namespace и Secret, затем инфраструктуру:

```bash
kubectl apply -f deploy/kubernetes/namespace.yaml
kubectl apply -f .local/credentials.json
kubectl apply -f deploy/kubernetes/postgres.yaml
kubectl apply -f deploy/kubernetes/kafka.yaml
kubectl apply -f deploy/kubernetes/minio.yaml
```

4. Дождаться Ready PostgreSQL/Kafka и завершения minio-init. Создать в `recruiting-lab` TLS Secret `recruiting-tls` с сертификатом для адреса API. Для локального стенда допускается самоподписанный сертификат; k6 использует `INSECURE_TLS=true` только явно.
5. На домашнем стенде `minio.yaml` создаёт LoadBalancer на `9000`, а `S3_PUBLIC_URL` у `posting-service` задан как `http://192.168.0.3:9000`. На другом стенде заменить его на доступный клиентам адрес MinIO/S3: схема, адрес и порт должны совпадать с тем, для чего подписывается URL. При использовании внешнего S3 заменить также `S3_ENDPOINT` и credentials, а локальный `minio.yaml` не применять.
6. Запустить приложения и Traefik:

```bash
kubectl apply -f deploy/kubernetes/apps.yaml
kubectl apply -f deploy/kubernetes/traefik.yaml
kubectl -n recruiting-lab rollout status deployment/user-service
kubectl -n recruiting-lab rollout status deployment/posting-service
kubectl -n recruiting-lab rollout status deployment/application-service
kubectl -n recruiting-lab rollout status deployment/traefik
```

Публичный вход — LoadBalancer Service `recruiting-lab/traefik`: HTTP на `8080` перенаправляет на HTTPS на `8443`. На стенде K3s эти порты позволяют оставить `80/443` встроенному Traefik. Используйте адрес `https://<адрес-стенда>:8443` для клиентов и `BASE_URL` для k6. На bare metal требуется соответствующий LB/VIP механизм.

Traefik учитывает только namespace стенда, заголовки идентичности и внутренний токен удаляет перед JWT-проверкой. Публичные маршруты имеют повышенный priority и не вызывают проверку токена. NetworkPolicy закрывает прямой вход в сервисы; доверенные X-User-* не являются криптографической защитой без этой сетевой границы. Не публикуйте напрямую порты приложений.

## Данные и наблюдаемость

CloudNativePG создаёт users и роли; CRD Database создают postings/applications. Flyway каждого приложения создаёт таблицы своей БД; Hibernate проверяет схему. Репликация PostgreSQL асинхронная: при failover возможна потеря последних подтверждённых записей. Для исследования синхронного режима нужен отдельный вариант конфигурации и повторный эксперимент. Репликация не заменяет backup/PITR.

Kafka создаёт vacancy-events с тремя партициями, RF=3 и minISR=2; producer acks=all. Совмещение controller/broker — компромисс лабораторного стенда. Потеря большинства узлов прекращает работу кворума. MinIO здесь одиночный: его отказ/отказ тома не маскируется как отказоустойчивое S3.

Приложения отдают `/actuator/prometheus` и health на management port 9090. Kubernetes probes используют его напрямую. Scraper в том же namespace с label `app.kubernetes.io/name=prometheus` допускается NetworkPolicy. Метрики JVM не равны RAM всего контейнера; для CPU/RAM используйте `experiments/collect_resources.py` (Metrics Server) либо cAdvisor/Prometheus.

## Локальные зависимости

`docker-compose.yml` — одиночный dev-стенд PostgreSQL/Kafka/MinIO, не замена Kubernetes HA-эксперименту. Заполните `.env` по `.env.example`; `init-databases.sh` создаёт отдельные users/postings/applications только при инициализации нового тома PostgreSQL. Для существующего тома требуется ручная подготовка баз с сохранением данных. Не удаляйте том для применения конфигурации.

Для одновременного локального запуска задайте разные MANAGEMENT_PORT (например, 9081/9082/9083). Приложения можно запустить Gradle bootRun по отдельности с DB_PASSWORD соответствующего сервиса, JWT_SECRET для user-service, INTERNAL_TOKEN для posting/application, S3_ACCESS_KEY/S3_SECRET_KEY для posting. Прямой dev-доступ требует доверенных X-User-* и не предназначен для внешних клиентов. Локальный broker auto-creates topics; кластерная конфигурация использует явный KafkaTopic.

Источники: [CloudNativePG](https://cloudnative-pg.io/docs/1.28/), [Strimzi](https://strimzi.io/docs/operators/1.3.1/deploying.html), [Traefik file provider](https://doc.traefik.io/traefik/reference/routing-configuration/other-providers/file/), [JWT plugin](https://github.com/agilezebra/jwt-middleware/tree/v1.6.0).
