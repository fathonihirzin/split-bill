# Split Bill API

Spring Boot 4.2.0 · Java 17 · JPA · PostgreSQL · Lombok

## Requirements

- Docker with Compose v2

## Quick start (Linux Only)
```bash
git clone https://github.com/fathonihirzin/split-bill.git
cd split-bill
cp .env.example .env
docker compose up --build -d
```

## Running project in intelleij

```bash
1. set SDK 17 in Project Structure
2. makesure maven home path set to Bundled
3. setup database (see .env.example for reference)
```
![img.png](img.png)`

API is live at http://localhost:4110

## Endpoints

- PARTICIPANT ENDPOINT

| Method | Path                   | Description           |
|---|------------------------|-----------------------|
| POST   | /api/participants      | Create a participant  |
| GET    | /api/participants      | List all participants |
| GET    | /api/participants/{id} | Get one participant   |
| PUT    | /api/participants/{id} | Full update           |
| PATCH  | /api/participants/{id} | Partial update        |
| DELETE | /api/participants/{id} | Delete                |

- GROUP ENDPOINT

| Method | Path             | Description     |
|---|------------------|-----------------|
| POST   | /api/groups      | Create a group  |
| GET    | /api/groups      | List all groups |
| GET    | /api/groups/{id} | Get one group   |
| PUT    | /api/groups/{id} | Full update     |
| PATCH  | /api/groups/{id} | Partial update  |
| DELETE | /api/groups/{id} | Delete          |

- EXPENSE ENDPOINT

| Method | Path               | Description       |
|---|--------------------|-------------------|
| POST   | /api/expenses      | Create a expense  |
| GET    | /api/expenses      | List all expenses |
| GET    | /api/expenses/{id} | Get one expense   |
| PUT    | /api/expenses/{id} | Full update       |
| PATCH  | /api/expenses/{id} | Partial update    |
| DELETE | /api/expenses/{id} | Delete            |

- PAYMENT ENDPOINT

| Method | Path               | Description       |
|---|--------------------|-------------------|
| POST   | /api/payments      | Create a payment  |
| GET    | /api/payments      | List all payment  |
| DELETE | /api/payments/{id} | Delete            |

- SETTLEMENT ENDPOINT

| Method | Path             | Description       |
|---|------------------|-------------------|
| GET    | /api/settlements | List all settlement  |

- AUDIT ENDPOINT

| Method | Path        | Description                              |
|---|-------------|------------------------------------------|
| GET    | /api/audits | List all record of expenses and payments |

## curl example:
#### - Please check split-bill.postman.collection.json for curl example all endpoints


### service-charge calculation
```bash
1. Github username: fathonihirzin
2. Unicode sum: 102+97+116+104+111+110+105+104+105+114+122+105+110 = 1405
3. Service charge = 1405 % 10 = 5
```

### submission question:
```bash
The hardest part is to design all objects to not face the n + 1 query and reducing round trip to database. Since its using jpa, 
I must carefully deisgn how each other object relation. Dont make jpa generate unnecessary object from its relation because of that. 
Other than that, The feature I choose is anyone can pay any amount. When you are split-billing, sometimes someone gonna pay more or less
```

