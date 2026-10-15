# Lista de Exercícios 01 - Sistemas Distribúidos
**Nome**: Bernardo Souza Muniz 

**Disciplina:** Sistemas Distribuídos (STD29006)

**Curso:** Engenharia de Telecomunicações - IFSC SJE

**Professor:** Emerson Ribeiro de Mello

### Sobre:
Este repositório é dedicado para a resolução da lista de exercícios 1 da disciplina de Sistemas Distribuídos.

### Arquitetura da Solução

**Dispositivo IoT:** Envia periodicamente (a cada 10 segundos) uma mensagem UDP de multicast para o endereço `231.0.0.1:1290` informando sua versão atual do software. Possui um servidor TCP escutando na porta `1234/TCP` para receber novas versões de software.

**Gerenciador de Atualizações:** Monitora as mensagens multicast UDP para manter uma lista de dispositivos ativos. Fornece uma Interface de Linha de Comando (CLI) para interagir com o usuário, permitindo listar dispositivos, incrementar versões e disparar atualizações via TCP.

### Vamos começar: 

Para clonar o repositório para sua máquina local usando o Git, basta executar o seguinte comando em seu terminal:

```
git clone https://github.com/bernardomuniz/Lista1-STD
cd Lista1-STD
```


### Compilação do projeto:
Siga o passo a passo listado a baixo para realizar a compilação do projeto:

1. Compilar o projeto em Java e Docker:

```
docker build /gerenciador-atualizacoes

docker build /dispositivo-iot
```

2. Compilar o Gerenciador de Atualizações:

```
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..
```

3. Compilar o Dispositivo IoT:

```
cd dispositivo-iot && ./gradlew installDist && cd ..
```

### Inicialização dos dispositivos IOTs e do gerenciador de atualizações:
Siga o passo a passo listado a baixo para realizar a inicialização dos contêiners IOTs e do gestor de atualizações:

1. Iniciar o gerenciador de atualizações:

```
docker compose run gestor
```

2. Iniciar os Dispositivos IoT:

Como opção de escolha, é possível inicializar cada contêiner IOT com uma versão de firmware diferente. Para acionar um contêiner IOT, utilize o seguinte comando:

```
export VERSAO=[versão-de-firmware]; docker compose up iot


# Ex.: inicializando um contêiner IOT com a versão 1.0
export VERSAO=1.0; docker compose up iot
```

Caso queira inicializar todos os aparelhos com uma versão de firmware única, basta criar um arquivo `.env` na raíz do projeto e criar a variável `VERSAO`, atribuindo o valor de firmware desejado com uma casa decimal. Com isso, todos os contêiners IOT que forem inicializados utilizaram a versão de firmware que está configurada no arquivo ambiente. Utilize o seguinte comando:

```
docker compose up iot
```

No diretório raiz do projeto existe um arquivo nomeado como `.env.example`. Nele, é dado um exemplo de como deve estar declarada a variável `VERSAO`.



