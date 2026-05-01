# ============================================
# OA 后端 Dockerfile
# Spring Boot 2.7 + Java 8
# ============================================

FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="OA Team <oa@example.com>"
LABEL description="企业OA办公系统后端"
LABEL version="1.0.0"

WORKDIR /app

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 安装 wget 用于健康检查
RUN apk add --no-cache wget

# 复制本地已编译的jar包
COPY target/oa-backend-1.0.0.jar app.jar

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD wget -qO- http://localhost:8080/api/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:docker}", \
  "-jar", "app.jar"]
