# Lista1-STD
Este repositório é dedicado para a resolução da lista de exercícios 1 da disciplina de Sistemas Distribuídos.

1. Clonar o Repositório

git clone <URL_DO_SEU_REPOSITORIO>
cd Lista1-STD


2. Compilar os Projetos Java

Execute a compilação do Gradle para gerar as distribuições executáveis em ambos os projetos:

# Compilar o Dispositivo IoT
cd dispositivo-iot && ./gradlew installDist && cd ..

# Compilar o Gerenciador de Atualizações
cd gerenciador-atualizacoes && ./gradlew installDist && cd ..


3. Iniciar os Dispositivos IoT (Mínimo de 3 contêineres)

Utilize o Docker Compose para subir 3 instâncias do dispositivo IoT na versão inicial v1.0:

VERSAO=v1.0 docker compose up -d --scale iot=3 iot


Para verificar se os contêineres estão rodando corretamente:

docker compose ps


4. Executar o Gerenciador de Atualizações (CLI Interativa)

Como o gerenciador requer interação do usuário via linha de comando, inicie o contêiner no modo interativo (-it):

docker compose run --rm -it gestor


Ao iniciar, o gerenciador exibirá a CLI interativa para envio de comandos.

