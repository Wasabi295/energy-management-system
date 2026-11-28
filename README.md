# Energy Management System - Assignment 2

Aplicatie pentru gestionarea utilizatorilor si a dispozitivelor de masurare a energiei.
Fata de Assignment 1 s-au adaugat RabbitMQ, un microserviciu de monitorizare si un simulator de masuratori.

## Componente

- **frontend** - aplicatie React (pagina de login, pagina de admin si pagina de client)
- **user-service** - microserviciu Spring Boot pentru utilizatori (CRUD + login), port 8081
- **device-service** - microserviciu Spring Boot pentru dispozitive (CRUD + asociere cu userii), port 8082
- **monitoring-service** - microserviciu Spring Boot care primeste masuratorile si calculeaza consumul pe fiecare ora, port 8083
- **user-db / device-db / monitoring-db** - cate o baza de date PostgreSQL pentru fiecare microserviciu
- **rabbitmq** - message broker (sincronizare + masuratori)
- **traefik** - reverse proxy, singurul punct de intrare in aplicatie (portul 80)
- **simulator** - aplicatie desktop (Java) care trimite masuratori in RabbitMQ

Traefik trimite cererile astfel:
- `/api/users/...` -> user-service
- `/api/devices/...` -> device-service
- `/api/monitoring/...` -> monitoring-service
- restul -> frontend

## RabbitMQ

**Masuratori (Data Collection Broker)** - coada `device-measurements` (point-to-point).
Simulatorul trimite mesaje JSON de forma:

```
{"timestamp": 1795215000000, "device_id": "...", "measurement_value": 0.192}
```

monitoring-service le citeste din coada, le afiseaza in consola si le aduna pe ore in tabelul `hourly_consumption`.
Masuratorile pentru un device necunoscut sunt ignorate.

**Sincronizare (Synchronization Broker)** - exchange-ul `sync-exchange` (topic, publish-subscribe).

| Eveniment | Trimis de | Coada de sincronizare | Ce se intampla |
|---|---|---|---|
| `user.created` / `user.deleted` | user-service | `sync-queue-device-service` | device-service adauga / sterge id-ul userului (device-urile userului sters raman neasignate) |
| `device.created` / `device.deleted` | device-service | `sync-queue-monitoring` | monitoring-service adauga / sterge device-ul (si consumul lui) |

Fiecare serviciu care are nevoie de evenimente are coada lui de sincronizare, legata la exchange cu un routing key
(`user.*` sau `device.*`), astfel incat fiecare primeste doar evenimentele care il intereseaza.

## Rulare

Este nevoie de Docker Desktop. Din folderul proiectului:

```
docker compose up -d --build
```

Oprire:

```
docker compose down
```

Pentru a sterge si datele din baze se foloseste `docker compose down -v`.

### Simulatorul

Are nevoie de Java 17+ si Maven. Se construieste o singura data:

```
cd simulator
mvn package
```

Se ruleaza cu id-ul unui device (se vede in pagina de admin, coloana ID):

```
java -jar target/device-simulator.jar <device-id>
```

Setarile sunt in `simulator/src/main/resources/config.properties`. Se pot schimba si fara recompilare, punand un
fisier `config.properties` in folderul din care se ruleaza:
- `send.interval.ms` - la cat timp se trimite un mesaj (implicit 2000 ms; fiecare mesaj = 10 minute de consum).
  Pentru timp real: `600000`.
- `start.time` - de unde incepe timpul simulat: `today` (azi, ora 00:00), `now` sau o data, ex. `2026-11-20T00:00`.

Consumul porneste de la o valoare de baza aleatoare si este mai mic noaptea, mediu ziua si mai mare seara,
cu mici variatii aleatoare. Orele sunt in UTC.

## Adrese

| Adresa | Ce este |
|---|---|
| http://localhost | aplicatia |
| http://localhost:8080 | dashboard Traefik |
| http://localhost:15672 | RabbitMQ management (ems / ems) |
| http://localhost/api/users/swagger-ui.html | Swagger user-service |
| http://localhost/api/devices/swagger-ui.html | Swagger device-service |
| http://localhost/api/monitoring/swagger-ui.html | Swagger monitoring-service |
| http://localhost/api/monitoring/devices/{id}/consumption?date=2026-11-20 | consumul pe ore al unui device |
| localhost:5433 / 5434 / 5435 | user-db / device-db / monitoring-db (postgres / root) |

La pornire se creeaza automat un cont de admin: **admin / admin123**.

## Roluri

- **ADMIN** - poate face CRUD pe useri si pe device-uri si poate asocia device-uri unui client
- **CLIENT** - vede doar device-urile asociate lui

## Alte fisiere

- `docs/deployment-diagram.puml` - diagrama de deployment (PlantUML)
- `db/` - dump-ul bazelor de date
- `postman/` - colectie Postman cu toate cererile
