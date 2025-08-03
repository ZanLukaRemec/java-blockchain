FROM openjdk:11-jdk-slim as builder
WORKDIR /app
COPY src ./src
RUN javac -d . -sourcepath src src/blockchain/BlockchainNode.java

FROM openjdk:11-jre-slim

RUN apt-get update && \
    apt-get install -y netcat-openbsd && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=builder /app/blockchain ./blockchain
ENTRYPOINT ["java", "blockchain.BlockchainNode"]
CMD ["8001"]