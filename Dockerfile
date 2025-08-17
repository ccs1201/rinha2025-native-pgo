# Use uma imagem mínima para apps nativos
#FROM alpine:latest
FROM ubuntu:questing-20250721

# Define diretório de trabalho
WORKDIR /app

# Copia apenas o binário nativo
COPY scripts/output/app-optimized .

# Deixa o binário executável
RUN chmod +x app-optimized

# Porta que seu app expõe (ajuste se necessário)
EXPOSE 8080

# Comando de execução
CMD ["./app-optimized"]
