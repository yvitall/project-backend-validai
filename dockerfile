# Imagem base: Java 21 (leve, baseada em Alpine Linux)
FROM eclipse-temurin:21-jdk-alpine

# Define o diretório de trabalho dentro do container
WORKDIR /app

# Copia todos os arquivos do projeto para dentro do container   
COPY . .

# Dá permissão de execução para o gradlew
RUN chmod +x gradlew

# Compila o projeto gerando o arquivo .jar (ignora os testes nesta etapa de build)
RUN ./gradlew build -x test

# Expõe a porta 8080 (a mesma que o Spring Boot usa)
EXPOSE 8080

# Comando que roda quando o container inicia: executa o .jar gerado
ENTRYPOINT ["java", "-jar", "build/libs/validai-0.0.1-SNAPSHOT.jar"]