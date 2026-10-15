# Lista de Exercícios 01 - Sistemas Distribúidos
Nome: Bernardo Souza Muniz 
**Disciplina:** Sistemas Distribuídos (STD29006)

**Curso:** Engenharia de Telecomunicações - IFSC SJE

**Professor:** Emerson Ribeiro de Mello

### Sobre:
Este repositório é dedicado para a resolução da lista de exercícios 1 da disciplina de Sistemas Distribuídos.

Para clonar o repositório para sua máquina local usando o Git, basta executar o seguinte comando em seu terminal:

```
git clone https://github.com/bernardomuniz/Lista1-STD
cd Lista1-STD
```

### Arquitetura da Solução

**Dispositivo IoT:** Envia periodicamente (a cada 10 segundos) uma mensagem UDP de *multicast* para o endereço `231.0.0.1:1290` informando sua versão atual do software. Possui um servidor TCP escutando na porta `1234/TCP` para receber novas versões de software.

**Gerenciador de Atualizações (Gestor):** Monitora as mensagens multicast UDP para manter uma lista de dispositivos ativos. Fornece uma Interface de Linha de Comando (CLI) para interagir com o usuário, permitindo listar dispositivos, incrementar versões e disparar atualizações via TCP.

### Como executar o projeto:
Siga o passo a passo listado a baixo para iniciar o cenário de testes:
1. Compilar o projeto em Java e Docker:

```
docker build
```

2. Compilar o Dispositivo IoT

```
cd dispositivo-iot && ./gradlew installDist && cd ..
```

3. Compilar o Gerenciador de Atualizações

```
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..
```

4. Iniciar os Dispositivos IoT:

```
docker compose up iot
```

5. Iniciar o gerenciador de atualizações:

```
chmod +x dev-gerenciador.sh 
./dev-gerenciador.sh
```


