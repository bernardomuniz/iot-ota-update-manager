# Lista de Exercícios 01 - Sistemas Distribuídos
**Nome**: Bernardo Souza Muniz | Engenharia de Telecomunicações - IFSC São José

**Disciplina:** Sistemas Distribuídos (STD29006) | Emerson Ribeiro de Mello

## Sobre:
Este repositório é dedicado para a resolução da lista de exercícios 1 da disciplina de Sistemas Distribuídos.

### Arquitetura da Solução:

**Dispositivo IoT:** Envia periodicamente (a cada 10 segundos) uma mensagem UDP de multicast para o endereço `231.0.0.1:1290` informando sua versão atual do software. Possui um servidor TCP escutando na porta `1234/TCP` para receber novas versões de software.

**Gerenciador de Atualizações:** Monitora as mensagens multicast UDP para manter uma lista de dispositivos ativos. Fornece uma Interface de Linha de Comando (CLI) para interagir com o usuário, permitindo listar dispositivos, incrementar versões e disparar atualizações via TCP.

## Vamos começar: 

Para clonar o repositório para sua máquina local usando o Git, basta executar o seguinte comando em seu terminal:

```
git clone https://github.com/bernardomuniz/Lista1-STD
cd Lista1-STD
```

## Compilação do projeto:
Siga o passo a passo listado a baixo para realizar a compilação do projeto:

1. Compilar o projeto em Java e Docker:

```
docker build gerenciador-atualizacoes/

docker build dispositivo-iot/
```

2. Compilar o Gerenciador de Atualizações:

```
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..
```

3. Compilar o Dispositivo IoT:

```
cd dispositivo-iot && ./gradlew installDist && cd ..
```

## Inicialização dos dispositivos IOTs e do gerenciador de atualizações:
Siga o passo a passo listado a baixo para realizar a inicialização dos contêiners IOTs e do gestor de atualizações:

1. Iniciar o gerenciador de atualizações:

```
docker compose run gestor
```

2. Iniciar os Dispositivos IoT:

Como opção de escolha, é possível inicializar cada dispostivo IOT com uma versão de firmware diferente. Utilize o seguinte comando sempre que for inicializar um novo dispositivo IOT:

```
VERSAO=[versão-de-firmware] docker compose run iot

# Ex.: inicializando um contêiner IOT com a versão 1.0
VERSAO=1.0 docker compose run iot
```

Caso queira inicializar todos os aparelhos com uma versão de firmware única, basta criar um arquivo `.env` na raíz do projeto e criar a variável `VERSAO`, atribuindo o valor de firmware desejado com uma casa decimal. Com isso, todos os contêiners IOT que forem inicializados utilizaram a versão de firmware que está configurada no arquivo ambiente. Utilize o seguinte comando:

```
docker compose run iot
```

No diretório raiz do projeto existe um arquivo nomeado como `.env.example`. Nele, é dado um exemplo de como deve estar declarada a variável `VERSAO`.

## Cenário de teste:
Após realizar a compilação do projeto, foi montado um cenário com 3 dispositivos IOTs em versões diferentes. Os comandos listados abaixo foram executados para realização do teste:

1. Inicializando o gestor de atualizações:
```
docker compose run gestor
```

2. Inicializando 3 contêiners IOT com versões diferentes:
```
VERSAO=1.1 docker compose run iot

VERSAO=1.2 docker compose run iot

VERSAO=2.2 docker compose run iot
```

Após inicializar o gestor de atualizações e os dispositivos IOT, é possível visualizar as mensagens em multicast anunciando a versão de firmware de cada contêiner IOT e interface CLI do gestor de atualizações:

<p align="center">
  <img src="images/imagem1.png" alt="Menu inicial" width="800">
</p>

Selecionando a opção `[1]` é possível listar os IOTs que estão online na rede docker:

<p align="center">
  <img src="images/imagem2.png" alt="Opção 1" width="800">
</p>

Com a opção `[2]`, é possível incrementar a versão de firmware do gestor de atualizações. Neste caso foi atualizado até a versão 1.5:

<p align="center">
  <img src="images/imagem3.png" alt="Opção 2" width="800">
</p>

Para realizar uma atualização de firmware nos dispositivos IOT, basta selecionar a opção `[3]`:
- Dispositivos IOT que estão em uma versão inferior ao do gestor são atualizados.

- Dispositivos IOT que estão em uma versão igual ou superior ao do gestor mantém a mesma versão.

- Caso algum contêiner IOT esteja inativo durante a tentativa de atualização, ele é removido da lista de dispotivos ativos.

Na imagem abaixo, é possível verificar que somente 2 dispositivos IOT atualizaram. O que estava com a versão 2.2 não foi alterado.

<p align="center">
  <img src="images/imagem4.png" alt="Opção 3" width="800">
</p>

Para simular um dispositivo IOT inativo, foi executado o comando `docker ps` e posteriormente parado a execução dele com `docker stop`.

<p align="center">
  <img src="images/imagem5.png" alt="Vendo contêiners ativos" width="800">
</p>

Ao tentar atualizar novamente os dispostivos IOT com uma versão 1.6, se o gestor não conseguir fechar a conexão TCP, remove o dispositivo da lista:

<p align="center">
  <img src="images/imagem6.png" alt="Removendo dispositivo" width="800">
</p>

Ao listar novamente os dispositivos ativos, é possível verificar que possui somente 2, pois o terceiro foi removido pelo Gerenciador de atualizações:

<p align="center">
  <img src="images/imagem7.png" alt="Listando dispositivos ativos" width="800">
</p>

Por fim, ao pressionar a opção `[4]`, o gerenciador é finalizado.

<p align="center">
  <img src="images/imagem8.png" alt="Opção 4" width="800">
</p>

Para parar o serviço de todos os contêiners que ainda estão em execução na máquina, utilize o seguinte comando:

```
docker stop $(docker ps -q)
```

## Implementações do sistema:
Na tabela abaixo é listado os requisitos atendidos pelo projeto:

<div align="center">

| Requisito | Status |
| --- | --- |
| O dispositivo IoT evia a cada 10 segundos uma mensagem UDP de multicast para o endereço 231.0.0.1:1290 contendo a versão do software que está executando. | Atendido |
| O gerenciador de atualizações escuta o endereço UDP de multicast 231.0.0.1:1290 e processa as mensagens recebidas, atualizando a lista de dispositivos IoT ativos e suas versões de software. | Atendido |
| O gerenciador de atualizações fornece uma interface de linha de comando (CLI) que permite o usuário interagir com o sistema. | Atendido |
| O gerenciador de atualizações, no processo de atualização do software em um dispositivo IoT, conecta na porta 1234/TCP de cada dispositivo IoT ativo e atualiza aqueles que estão com uma versão inferior a atual. O dispositivo IoT ao ser atualizado substitui a versão antiga pela nova. | Atendido |
| O gerenciador ao tentar se conectar a um dispositivo IoT para enviar a atualização e se verificar que ele está inativo, registra uma mensagem de erro no console, remove o dispositivo da lista de ativos e continua com a atualização para próximo dispositivo da lista. | Atendido |
| Inicialização do contêiner IoT passando versão inicial do software como um argumento de linha de comando. | Atendido |
| O gerenciador de atualizações deve sempre iniciar com a versão do software definida como v1.0 e ousuário pode incrementar essa versão através da interface CLI. | Atendido |
| Montagem de um cenário de teste com pelo menos três dispositivos IoT e um gerenciador de atualizações. | Atendido |
| Montagem de um arquivo ``README.md`` com o passo a passo da execução do projeto para reprodução do cenário de teste e registro de capturas de tela demonstrando o funcionamento do do sistema. | Atendido |

</div>

