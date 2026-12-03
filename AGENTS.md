# SítioPro Android — instruções permanentes

- Use Kotlin idiomático, Jetpack Compose e Material 3.
- Adote MVVM leve e fluxo unidirecional: Composable → ViewModel → Repository → Room/REST.
- Prefira constructor injection e evite service locator, abstrações especulativas e overengineering.
- Aplique KISS, YAGNI e SOLID de forma pragmática. Não crie camada `domain`, use cases, interfaces ou mappers sem necessidade concreta.
- Room será a futura fonte dos dados exibidos offline. A UI nunca deve depender diretamente da rede.
- Use Coroutines, Flow e StateFlow. Não introduza RxJava.
- Não adicione Hilt ou Koin inicialmente; reavalie apenas diante de complexidade real e com autorização.
- Nunca registre secrets, senhas ou tokens em logs.
- Nunca armazene tokens em SharedPreferences ou DataStore em texto simples. O futuro refresh token deve ser protegido pelo Android Keystore.
- Use DataStore somente para preferências não secretas.
- Não altere silenciosamente contratos do backend. Confira o OpenAPI Mobile V1 antes de implementar DTOs REST.
- Não atualize dependências incidentalmente. Se um upgrade for necessário, explique impacto e peça autorização.
- Se encontrar bug estrutural grave ou risco de perda de dados, pare e peça autorização.
- Execute testes focados antes da validação completa.
- Não crie commit, repositório remoto ou push sem autorização explícita.
- Não introduza bibliotecas apenas por conveniência.
- Acessibilidade, contraste, áreas de toque e responsividade são obrigatórios.
- Priorize código simples, testável e de manutenção sustentável.

Este documento é vivo, mas novas regras permanentes só devem ser adicionadas após autorização.
