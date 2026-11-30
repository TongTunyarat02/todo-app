# ====================
# Stage 1: Build JAR
# ====================
#--ตัวที่เลือกต้องมี maven ติดตั้งมาให้ด้วย
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# copy Maven configuration
COPY pom.xml .
# copy source code
COPY src ./src
# build JAR file
RUN mvn clean package -DskipTests

# ===========================
# Stage 2: Run application
# ===========================
# 1) เลือก base image ตั้งต้นที่มี Java สำหรับรันแอป
# FROM eclipse-temurin:21-jre

# 2) กำหนด directory ที่จะทำงาน ใน image
# /app เป็น path ภายใน image ไม่ใช่โฟลเดอร์บน Mac ของคุณ Docker จะสร้างให้ถ้ายังไม่มี
# WORKDIR /app

# 3) copy ไฟล์ JAR ไปไว้ใน image
# ไฟล์ในเครื่องเรา                          |  ไฟล์ภายใน image
# target/todo-list-0.0.1-SNAPSHOT.jar    |  /app/app.jar
# อันนี้ใช้สำหรับ multi-state
# COPY --from=build /app/target/todo-list-0.0.1-SNAPSHOT.jar app.jar
# อันนี้ใช้สำหรับ single state
RUN cp target/todo-list-0.0.1-SNAPSHOT.jar app.jar

# 4) ประกาศว่าแอปภายใน container ตั้งใจใช้ port 3000
# EXPOSE เป็นข้อมูลประกอบ ไม่ได้เปลี่ยน port ของแอปหรือเปิด port บนเครื่องเรา
# ต้องตั้งให้แอปฟังที่ port 3000 ด้วย เช่น -e PORT=3000 ตอน docker run
# ถ้าต้องการเข้า localhost:8000 ให้ใช้ -p 127.0.0.1:8000:3000
#|           สิ่งที่กำหนด               |                         หน้าที่                           |
#|----------------------------------|--------------------------------------------------------|
#| EXPOSE 3000 ใน Dockerfile        | ระบุเป็นข้อมูลว่าแอปตั้งใจใช้ port 3000                        |
#| -e PORT=3000 -p 8080:3000 ตอนรัน  | เชื่อม port 8080 ของเครื่องเราเข้ากับ port 3000 ใน container |
EXPOSE 3000

# 5) กำหนดคำสั่ง run app
# ENTRYPOINT กำหนดคำสั่งหลักที่จะทำงานเมื่อเริ่ม container
# java	     เรียกโปรแกรม Java ที่มีอยู่ใน base image
# -jar	     บอก Java ให้รันแอปจากไฟล์ JAR
# app.jar	 ไฟล์แอปที่เราคัดลอกเข้า image
ENTRYPOINT ["java", "-jar", "app.jar"]