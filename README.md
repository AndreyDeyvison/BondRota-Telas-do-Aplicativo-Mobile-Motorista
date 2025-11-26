# 🎓 Sistema BondRota


## 🎯 Objetivo do Projeto
Sistema desenvolvido para municípios de pequeno porte que necessitam gerenciar o transporte de estudantes universitários para faculdades em outras cidades.

### 1 📊 Problema Resolvido
Muitos municípios menores enfrentam desafios para:

- Organizar o transporte diário de alunos
- Controlar a lotação dos veículos
- Garantir segurança e eficiência no deslocamento
- Otimizar recursos públicos limitados


### 2 💡 Solução Proposta
Este software oferece uma plataforma completa para:

- Gestão municipal do transporte universitário
- Controle de acesso dos alunos 
- Monitoramento em tempo real das viagens
- Administração eficiente dos recursos de transporte

### 3 🏛️ Público-Alvo
Prefeituras municipais que:

- Possuem programas de transporte universitário
- Precisam de sistema acessível e de fácil implementação
- Buscam modernizar a gestão de transporte público
- Desejam oferecer melhor serviço aos estudantes


## 📱 Funcionalidades Do Aplicativo do Motorista
### 1 🔐 Autenticação

- Validação via CPF do motorista
- Senha: data de nascimento


### 2 🗺️ Rastreamento em Tempo Real do Motorista

- Mapa com localização atual do motorista
- Envio a da locaçização a cada 5 segundo para o banco de dados, <br>
que será puxado pelo aluno(motorista e aluno da mesma rota apenas) <br>
para acompanhar a rota(tanto na saída da garagem, tanto no trajeto de <br>
volta para buscar os alunos nas faculdades)
- Para a transmissão e começa apertando um botão
- Integração com Firebase Realtime Database

##### 2.1 📋 Pré-requisitos

- Criar projeto no Firebase Console
- Habilitar o Realtime Database
- Configurar regras de segurança
- Baixar arquivo de configuração
- Colocar esse arquivo dentro do projeto do AndroidStudio

### 3 🛠️ Tecnologias

- Mobile: Android Studio/Java
- Backend: API REST
- Banco de Dados: Firebase Realtime Database

### 4 📋 Fluxo Principal
Splash Screen → Tela de Carregamento:

<img src="fotos/fotoCarregamento.jpeg" width="25%">

Login → Validação com CPF e data de nascimento

<img src="fotos/fotoLogin.jpeg" width="25%">

Mapa → Localização em tempo real do motorista Com botão que incia e para a tranmissão para o aluno

<img src="fotos/fotoAplicativo.jpeg" width="25%">



## 🧑‍🤝‍🧑 Contribuidores.
* [Edvaldo](https://github.com/edvaldo-f)
* [Andrey](https://github.com/AndreyDeyvison)
* [Frederico](https://github.com/fredsaggio)


## ⛓️ Links adicionais do projeto BondRota.
* [Desktop](https://github.com/fredsaggio/gerenciador-onibus)
* [API](https://github.com/edvaldo-f/API-BondRota.git)
* [Mobile(Motoristas)](https://github.com/AndreyDeyvison/BondRota-Telas-do-Aplicativo-Mobile-Motorista)


## 🤝 Contribuições, Sugestões e Feedback

Valorizamos o feedback da comunidade para melhorar o **BondRota**. Embora Pull Requests para alterações diretas no código-fonte não estejam abertos no momento, você pode interagir com o projeto das seguintes maneiras:

### 💡 Sugestões e Relato de Bugs
Para sugerir novas funcionalidades, melhorias na documentação ou relatar um erro encontrado na API:
* Utilize a aba **[Issues](https://github.com/edvaldo-f/API-BondRota/issues)** do GitHub.
* Crie uma nova "Issue" e descreva sua sugestão ou o erro encontrado de forma detalhada.

### 📝 Exemplos de Uso
Encorajamos o uso da API em projetos pessoais ou exemplos.
* Sinta-se à vontade para criar seus próprios repositórios demonstrando como consumir os endpoints do BondRota.
* Você pode nos notificar sobre seu projeto através de uma Issue, e podemos listá-lo aqui como exemplo de uso!
