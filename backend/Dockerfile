# ===== 构建阶段 =====
FROM maven:3.9-amazoncorretto-17 AS build
WORKDIR /app

# 先复制 pom.xml 并下载依赖（利用 Docker 缓存）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源码并打包
COPY src ./src
RUN mvn package -DskipTests -B

# ===== 运行阶段 =====
FROM amazoncorretto:17-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
