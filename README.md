# TODO List — Spring Boot

แอป Todo สำหรับใช้ฝึก Docker และ Kubernetes มี REST API, หน้าเว็บเล็ก ๆ ที่ `/`, health check และฐานข้อมูล

## เริ่มในเครื่อง (ยังไม่ใช้ Docker)

ต้องมี JDK 21 ขึ้นไป (ทดสอบด้วย JDK 26) และใช้อินเทอร์เน็ตครั้งแรกเพื่อดาวน์โหลด Maven/dependencies

```bash
./mvnw spring-boot:run
```

เปิด http://localhost:8080 และตรวจ http://localhost:8080/health

ค่าเริ่มต้นใช้ H2 แบบไฟล์ ข้อมูลอยู่ใน `data/` และยังอยู่หลัง restart แอป เปลี่ยน port ได้ด้วย:

```bash
PORT=8081 ./mvnw spring-boot:run
```

บน Windows ใช้ `mvnw.cmd` และตั้ง environment variable ตาม shell ที่ใช้

## REST API

| Method | Path | ผลลัพธ์ |
|---|---|---|
| GET | `/api/todos` | รายการทั้งหมด เรียง ID |
| GET | `/api/todos?completed=false` | กรองตามสถานะ |
| GET | `/api/todos/{id}` | ดูรายการเดียว |
| POST | `/api/todos` | เพิ่มรายการ (201 พร้อม Location) |
| PUT | `/api/todos/{id}` | แก้ไขทั้งรายการ |
| PATCH | `/api/todos/{id}/completed` | เปลี่ยนสถานะ |
| DELETE | `/api/todos/{id}` | ลบรายการ (204) |
| GET | `/health` | สุขภาพแอปรวมฐานข้อมูล |
| GET | `/health/liveness` | Liveness สำหรับฝึก probe |
| GET | `/health/readiness` | Readiness สำหรับฝึก probe |

POST/PUT ต้องมี `title` (ไม่ว่าง ไม่เกิน 200 ตัวอักษร) และ `completed` (boolean) ส่วน `description` เป็น optional ไม่เกิน 2,000 ตัวอักษร ข้อมูลผิดได้ 400 และ ID ที่ไม่มีได้ 404

```bash
curl -i -X POST http://localhost:8080/api/todos \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn Docker","description":"Run my first container","completed":false}'

curl http://localhost:8080/api/todos

# ใช้ id ที่ได้จาก POST แทน 1 หากไม่ใช่รายการแรก
curl -X PATCH http://localhost:8080/api/todos/1/completed \
  -H 'Content-Type: application/json' -d '{"completed":true}'

curl -X PUT http://localhost:8080/api/todos/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn Kubernetes","description":"Deploy API","completed":false}'

curl -i -X DELETE http://localhost:8080/api/todos/1
```

## ทดสอบและ build

```bash
./mvnw test
./mvnw package
java -jar target/todo-list-0.0.1-SNAPSHOT.jar
```

Integration tests ใช้ H2 ใน memory แยกจากข้อมูลของผู้ใช้ ทดสอบ CRUD, filter, validation, 404 และ health ผ่าน HTTP จริง

## บทฝึก Docker

มี Dockerfile และ Compose เป็นตัวอย่างอ้างอิง หากต้องการฝึกเขียนเองให้เริ่มจาก source แล้วเปรียบเทียบทีหลัง

```bash
docker build -t todo-list:local .
docker run --rm -p 127.0.0.1:8080:8080 --name todo-list todo-list:local
```

คำสั่ง docker run นี้ใช้ H2 ภายใน container ข้อมูลจึงหายเมื่อ container ถูกลบ สำหรับบทเก็บข้อมูลถาวรให้ใช้ PostgreSQL + Compose ด้านล่าง

## PostgreSQL + Docker Compose

```bash
cp .env.example .env
docker compose up --build -d
docker compose logs -f app
```

เปิด http://localhost:8080 หลังแอปเริ่มทำงาน DB มี healthcheck และแอปรอ DB พร้อมก่อนเริ่ม PostgreSQL เก็บข้อมูลใน named volume

ทดสอบข้อมูลคงอยู่: เพิ่ม Todo → `docker compose down` → `docker compose up -d` → เรียก GET อีกครั้ง ข้อมูลต้องยังอยู่

หยุดและเก็บข้อมูล:

```bash
docker compose down
```

ถ้าตั้งใจล้างข้อมูลแล็บทั้งหมด ใช้ `docker compose down -v` (ลบ volume ฐานข้อมูลด้วย)

หาก port ชน เปลี่ยน `PORT` หรือ `DB_PORT` ใน `.env` เมื่อเปลี่ยนรหัส DB หลัง volume ถูกสร้างแล้ว ต้องเปลี่ยนรหัสใน DB ให้ตรงกันด้วย การแก้ environment อย่างเดียวไม่เปลี่ยนรหัสเดิม

## รัน Java ในเครื่องแต่ใช้ PostgreSQL ของ Compose

```bash
docker compose up -d db
DB_URL=jdbc:postgresql://localhost:5432/todos \
DB_USERNAME=todo DB_PASSWORD=todo_local_password ./mvnw spring-boot:run
```

หากเปลี่ยน DB_PORT หรือ DB_PASSWORD ใน `.env` ให้ใช้ค่าที่ตั้งไว้แทน ตัวแอปไม่ได้อ่าน `.env` อัตโนมัติเมื่อรัน Java โดยตรง

## Environment variables

| ตัวแปร | ค่าเริ่มต้นของแอป | ความหมาย |
|---|---|---|
| PORT | 8080 | port ที่แอปฟัง |
| DB_URL | jdbc:h2:file:./data/todos | JDBC URL |
| DB_USERNAME | sa | ชื่อผู้ใช้ DB |
| DB_PASSWORD | ว่าง | รหัส DB |

ใช้ `db:5432` เมื่อ API อยู่ใน Compose network และ `localhost:5432` เมื่อ API รันบนเครื่อง ใน Kubernetes ให้กำหนด DB_URL ที่ Pod เข้าถึงได้ (localhost ใน Pod ไม่ใช่เครื่อง host)

## โครงสร้าง

- `Todo.java`: entity และข้อมูลของ Todo
- `TodoRepository.java`: อ่านเขียนผ่าน Spring Data JPA
- `TodoController.java`: REST endpoints และ validation
- `ApiErrors.java`: validation response
- `src/main/resources/static/index.html`: หน้าเว็บที่เรียก API เดียวกัน
- `application.properties`: configuration และ health endpoints
- `Dockerfile`, `compose.yaml`: ตัวอย่างสำหรับบท container

โปรเจกต์นี้เป็นแล็บ: ใช้ `ddl-auto=update` และยังไม่มี authentication จึงควรใช้ในเครื่อง/สภาพแวดล้อมฝึก รหัสใน Compose เป็นค่าตัวอย่างสำหรับ local เท่านั้น ส่วน production ค่อยเพิ่ม migration, authentication และ secret management เป็นหัวข้อต่อยอด
