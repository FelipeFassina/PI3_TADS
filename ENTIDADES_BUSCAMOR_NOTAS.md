# Entidades do Buscamor — primeira versão

## Decisões aplicadas
- `Usuario` representa clientes, funcionários e administradores por meio de `UserRole`.
- A entidade `Funcionario` foi removida.
- `Quarto` representa uma unidade física individual. `numero` é único dentro de cada motel.
- A disponibilidade temporal do quarto deve ser calculada pelas reservas; não existe `quantidadeDisponivel`.
- `Reserva` guarda o período solicitado e os horários reais de check-in/check-out.
- Os funcionários que executam check-in e check-out são referências à entidade `Usuario`.
- `Pagamento` permite mais de uma tentativa/registro de pagamento por reserva.

## Atenção para as próximas etapas
1. Atualizar DTOs, Services, Controllers e testes que ainda referenciem `Funcionario`.
2. Configurar a hierarquia de permissões no Spring Security. `getAuthorities()` agora retorna apenas a role própria do usuário.
3. Definir no fluxo de cadastro se `login` será sempre igual ao `email`.
4. Criar validações de período e concorrência de reservas no Service/Repository.
5. Definir a estratégia de persistência do H2 em `application.properties`.
6. A entidade `Pagamento` apenas registra dados; a integração com gateway será implementada posteriormente.

Os DTOs continuam sendo a fronteira da API: entidades JPA não devem ser retornadas diretamente pelos Controllers.
