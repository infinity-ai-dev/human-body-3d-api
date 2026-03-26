# Multi-stage build para reduzir tamanho da imagem
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copiar arquivos de configuração do Maven
COPY pom.xml .
COPY src ./src

# Compilar aplicação
RUN mvn clean package -DskipTests

# Imagem final (sem alpine - suporta multi-arch)
FROM eclipse-temurin:17-jre

WORKDIR /app

# Criar usuário não-root
RUN groupadd -g 1001 appgroup && \
    useradd -u 1001 -g appgroup -s /bin/bash appuser

# Copiar JAR da etapa de build
COPY --from=build /app/target/*.jar app.jar

# Criar diretórios para storage
RUN mkdir -p /app/storage/models /app/storage/temp /app/storage/thumbnails && \
    chown -R appuser:appgroup /app

USER appuser

# Variáveis de ambiente
ENV JAVA_OPTS="-Xms512m -Xmx2g -Djava.net.preferIPv4Stack=true"
ENV SPRING_PROFILES_ACTIVE=prod

# Expor porta
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/api/v1/health || exit 1

# Executar aplicação
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

