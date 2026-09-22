# bpmn-signer

Дана директорія містить Kubernetes-маніфести для розгортання сервісу `signer` в окремому ізольованому неймспейсі `bpmn-signer`.

## Мета ізоляції
Винесення ключів та сертифікатів КЕП у неймспейс `bpmn-signer` з окремими правами доступу (RBAC), щоб розробники з доступом до неймспейсу `bpmn-stg` не мали доступу до секретів `signer-secret` та `signer-certs`.

---

## Структура файлів

| Файл | Опис | Неймспейс |
| :--- | :--- | :--- |
| `01-secret-signer.yaml.example` | Приклад секрету з токеном, паролем та індексами КЕП (`01-secret-signer.yaml` додано в `.gitignore`) | `bpmn-signer` |
| `02-secret-certs.yaml.example` | Приклад секрету з сертифікатами (`02-secret-certs.yaml` додано в `.gitignore`) | `bpmn-signer` |
| `03-secret-imagepull.yaml.example` | Приклад секрету доступу до Harbor (`03-secret-imagepull.yaml` додано в `.gitignore`) | `bpmn-signer` |
| `04-configmap.yaml` | Конфігурації Nginx (`nginx.conf`, `default`), PHP-FPM (`www.conf`, `docker-custom-php.ini`) та бібліотеки КЕП (`osplm.ini`) | `bpmn-signer` |
| `05-deployment.yaml` | Деплоймент `signer` (контейнери `signer-frontend` та `signer-backend`) | `bpmn-signer` |
| `06-service.yaml` | ClusterIP сервіс `signer` (порти 80 та 9000) | `bpmn-signer` |
| `07-service-externalname-stg.yaml` | Сервіс типу `ExternalName` у неймспейсі `bpmn-stg` для безшовного перенаправлення трафіку | `bpmn-stg` |

---

## Порядок застосування

### Крок 1. Застосування ресурсів у неймспейсі `bpmn-signer`

```bash
# Переконайтеся, що неймспейс існує:
kubectl get ns bpmn-signer || kubectl create namespace bpmn-signer

# Застосуйте секрети та конфіги:
kubectl apply -f 01-secret-signer.yaml
kubectl apply -f 02-secret-certs.yaml
kubectl apply -f 03-secret-imagepull.yaml
kubectl apply -f 04-configmap.yaml

# Застосуйте деплоймент та сервіс:
kubectl apply -f 05-deployment.yaml
kubectl apply -f 06-service.yaml
```

### Крок 2. Перевірка статусу запуску в `bpmn-signer`

```bash
# Перевірити стан подів:
kubectl get pods -n bpmn-signer -l app=signer

# Перевірити логи бекенду:
kubectl logs -n bpmn-signer -l app=signer -c signer-backend

# Перевірити доступність сервісу:
kubectl get svc -n bpmn-signer signer
```

---

## Організація доступу з неймспейсу `bpmn-stg`

### Варіант 1: Безшовний доступ через `ExternalName` (Рекомендовано)
Щоб сервіси в `bpmn-stg`, які звертаються за адресою `http://signer` або `http://signer:80`, продовжували працювати без будь-яких змін:

1. Видаліть старий сервіс або деплоймент у `bpmn-stg`:
   ```bash
   kubectl delete svc signer -n bpmn-stg
   ```
2. Застосуйте `07-service-externalname-stg.yaml`:
   ```bash
   kubectl apply -f 07-service-externalname-stg.yaml
   ```
   Усі DNS-запити до `signer` у `bpmn-stg` автоматично перенаправлятимуться на `signer.bpmn-signer.svc.cluster.local`.

3. Після перевірки працездатності видаліть старий деплоймент `signer` у `bpmn-stg`:
   ```bash
   kubectl delete deployment signer -n bpmn-stg
   kubectl delete secret signer-secret signer-certs -n bpmn-stg
   kubectl delete cm signer-configs -n bpmn-stg
   ```

### Варіант 2: Пряме звернення за FQDN
Будь-який под у кластері (зокрема в `bpmn-stg`) може звертатися напряму за адресою:
```
http://signer.bpmn-signer:80
або
http://signer.bpmn-signer.svc.cluster.local:80
```
