# Petshop — Etapas 1 a 4 (Java)

Implementação Java do modelo UML aprovado (v2 — 22 classes + 4 enums).

- **Etapa 1** — entidades básicas com atributos privados e construtores que validam.
- **Etapa 2** — máquina de estados do agendamento e o primeiro service com
  regra de negócio de verdade (conflito de agenda) + exceções personalizadas.
- **Etapa 3** — vendas: os dois polimorfismos (preço de serviço e forma de
  pagamento), o XOR do ItemVenda, validade/estoque, troco, troca com prazo
  e comissão de veterinário.
- **Etapa 4** — atendimento (`Atendimento` + `realizarConsulta`), camada de
  persistência (`Repositorio` com arquivo binário — requisito 1.h), ids das
  entidades e **BigDecimal em todo o dinheiro**.

Compilado e testado como **Java 8** (roda em qualquer JDK 8 ou superior, sem
dependências externas).

## Como compilar e rodar

| Onde | Como |
|---|---|
| Windows | executar `compilar.bat` (no cmd, dentro da pasta) |
| Linux/Mac | uma vez: `chmod +x compilar.sh` — depois: `./compilar.sh` |
| IntelliJ | abrir esta pasta, marcar `src` como *Sources Root*, rodar as classes de `br.com.petshop.teste` |
| Eclipse | criar projeto Java apontando para `src` e **mudar o encoding para UTF-8** |

Na mão (Linux/Mac): `javac -encoding UTF-8 -d out $(find src -name '*.java')`
e `java -cp out br.com.petshop.teste.TesteVenda`.

O `-encoding UTF-8` importa: os fontes têm acentuação nas mensagens.

## Estrutura (e por que as pastas br/com/petshop)

```
src/br/com/petshop/
├── model/       entidades + enums (Pessoa, Cliente, ..., Agendamento,
│                Atendimento, Venda, ItemVenda, Produto, Servico...,
│                Pagamento..., StatusAgendamento, StatusVenda, Porte, Perfil)
├── exception/   exceções de negócio (as 5 do modelo UML)
├── service/     regras de negócio (AgendamentoService, VendaService)
├── repository/  camada de persistência (Repositorio: ids + arquivo binário)
├── util/        SegurancaUtil (SHA-256), Relogio
└── teste/       TesteEntidades, TesteAgendamento, TesteVenda,
                 TesteAtendimento, TestePersistencia (mains de demonstração)
```

`br.com.petshop` é o **nome do pacote** Java, e as pastas espelham ele:
`br/com/petshop`. A convenção é usar um domínio de internet **invertido**
(uma empresa "petshop.com.br" usaria `br.com.petshop`) para evitar colisão de
nomes entre códigos de origens diferentes — é por isso que a linguagem tem
`java.util` (Oracle), `org.junit` (junit.org), `com.google.common` (Google).
Para compilar/rodar com pacotes, usa-se o nome completo:
`java -cp out br.com.petshop.teste.TesteVenda`.

## Etapa 1 — entidades básicas (validação de dado)

Atributos privados; construtores e setters validam (impossível existir objeto
inválido): nome/endereço/matrícula/CRMV não vazios, CPF com 11 dígitos, idade
não negativa, peso maior que zero, raça/pelagem não vazias, senha com ao menos
6 caracteres (guarda só o hash SHA-256), horário com fim depois do início.

## Etapa 2 — máquina de estados do agendamento

- **`StatusAgendamento`** carrega a tabela de transições do diagrama de
  estados: `AGENDADO -> CONFIRMADO ou CANCELADO`, `CONFIRMADO ->
  EM_ATENDIMENTO, FALTOU ou CANCELADO`, `EM_ATENDIMENTO -> CONCLUIDO`;
  `CONCLUIDO/CANCELADO/FALTOU` são finais. `isAtivo()` diz se o agendamento
  ainda "segura" a agenda do veterinário.
- **`AgendamentoService`**: conflito de agenda (`HorarioConflitanteException`),
  confirmação até 24h antes, check-in só no dia e só de CONFIRMADO,
  cancelamento com motivo que devolve o horário.

## Etapa 3 — vendas

- **Polimorfismo de preço** (`Servico.calcularPreco()`):
  `ConsultaVeterinaria` (fixo), `BanhoETosa` (base × fator do `Porte`:
  1.00/1.50/2.00), `Hospedagem` (diária × dias, área VIP × 1.50).
- **Polimorfismo de pagamento** (`Pagamento.calcularTroco()`):
  `Dinheiro` aceita a mais e devolve troco; `Cartao` e `Pix` cobram o valor
  exato; a menos é recusado (`PagamentoInsuficienteException`).
- **`ItemVenda` (XOR do UML)**: cada item referencia OU produto OU serviço —
  nunca os dois, nunca nenhum. O preço unitário congela na hora da venda.
- **`Produto`**: `isVencido()` (validade antes de hoje), `baixarEstoque`
  (`EstoqueInsuficienteException`), `isEstoqueBaixo` (mínimo).
- **`StatusVenda`** (máquina de estados): `ABERTA -> PAGA ou CANCELADA`,
  `PAGA -> TROCADA`; `CANCELADA/TROCADA` são finais.
- **`VendaService`**: validade (`ProdutoVencidoException`), estoque,
  pagamento/troco, cancelamento e troca devolvendo estoque, prazo de troca
  de 7 dias.
- **`Cliente.isInadimplente()`**: venda ABERTA (não paga) torna o cliente
  inadimplente — e o `AgendamentoService` bloqueia novos agendamentos.
- **`Funcionario.calcularSalario()`**: salário base; `Veterinario`
  sobrescreve com 10% de comissão sobre as vendas pagas que realizou.

## Etapa 4 — atendimento, ids e persistência

- **`Atendimento`** (a 22ª e última classe do UML): gerado por
  `Veterinario.realizarConsulta(agendamento, diagnostico)`, que exige o
  agendamento EM_ATENDIMENTO (com check-in feito) e do próprio veterinário;
  guarda o diagnóstico e CONCLUI o agendamento — pela máquina de estados,
  cada agendamento gera no máximo um atendimento.
- **`Repositorio`** (camada de persistência, requisito 1.h): guarda todo o
  estado (clientes, animais, funcionários, produtos, serviços,
  agendamentos, vendas, atendimentos) em **arquivo binário** por
  serialização de objetos (`petshop.dat`); primeira execução (sem arquivo)
  começa com repositório novo. Também é quem **atribui os ids**.
- Os services agora registram tudo no `Repositorio` (as listas deixaram de
  ser "só em memória").

## Dinheiro é BigDecimal (nunca double)

`double` nem representa 0.1 exato (0.1 + 2.0 - 2.1 dá 4.44e-17 de resto).
Todo o dinheiro do sistema é `BigDecimal` **construído de `String`**
(`new BigDecimal("80.00")`), com escala fixada em 2 casas
(`RoundingMode.HALF_EVEN`, o arredondamento bancário) nos resultados de
multiplicação. Duas armadilhas clássicas evitadas:

1. **Nunca `new BigDecimal(0.1)`** — nasce já com o erro do double; a
   construção correta é de `String`.
2. **Igualdade é por `compareTo`, nunca `equals`** — `equals` também exige a
   mesma escala (`80.0` não é `equals` a `80.00`); todos os testes e o
   `VendaService` comparam com `compareTo(...) == 0`.

Com isso a comissão sai exata: 10% de 150.00 é 15.00, e o salário
5000.00 + 15.00 = 5015.00 sem resto de arredondamento.

## Igualdade de entidades: id OU identidade (o "bug do equals")

`Animal.equals()` (e o das demais entidades) é **por id OU por identidade**
(mesmo objeto, atalho `this == outro`); o `hashCode` segue a mesma regra.
Sem id, duas instâncias diferentes **não** são iguais — por isso o teste
"animal pertence à cliente" do `Agendamento` (que usa
`cliente.getAnimais().contains(animal)`) funciona com a MESMA instância
cadastrada, e quebraria com instâncias diferentes e id nulo.

Quem resolve isso é o **`Repositorio`**, que atribui o id ao registrar —
e ao carregar do arquivo os ids voltam junto. A regressão no
`TestePersistencia` prova as duas pontas: uma instância NOVA com o id
carregado É reconhecida pelo `contains`; instância sem id NÃO é.

## Validação de dado × regra de negócio

"Senha ≥ 6 caracteres", "CPF com 11 dígitos", "nome não vazio" são
**validações de dado/formato**: ficam nos construtores como barreira técnica,
mas **não entram na lista das 10+ regras de negócio**. Regra de negócio diz
respeito ao **funcionamento do petshop** (estados, prazos, conflitos,
estoque, pagamento).

## Regras de negócio implementadas (as 10+ de verdade)

1. Um veterinário não pode ter dois agendamentos ativos em horários
   sobrepostos (`HorarioConflitanteException`).
2. Horário já ocupado não pode ser reservado de novo (`HorarioConflitanteException`).
3. O agendamento só muda de status pelas transições permitidas pela máquina
   de estados (`TransicaoInvalidaException`).
4. A confirmação do cliente só é aceita até 24h antes do horário marcado.
5. Check-in (início do atendimento) só no dia do agendamento, e só a partir
   de CONFIRMADO.
6. Cancelamento de agendamento exige motivo.
7. Cancelamento de agendamento devolve o horário ao veterinário.
8. O animal tem que pertencer ao cliente que solicita o agendamento.
9. O horário tem que ser ofertado pelo veterinário escolhido.
10. Só usuário ATIVO autentica.
11. Item de venda referencia OU produto OU serviço (XOR do UML).
12. Produto vencido não é vendido (`ProdutoVencidoException`).
13. Não se vende mais do que o estoque tem (`EstoqueInsuficienteException`).
14. Venda sem itens não pode ser paga; itens só entram em venda ABERTA.
15. O pagamento deve corresponder ao total da venda; pagamento a menos é
    recusado (`PagamentoInsuficienteException`).
16. Dinheiro devolve troco; cartão e Pix cobram exatamente o valor.
17. Cancelamento da venda devolve o estoque dos produtos.
18. Troca só até 7 dias após o pagamento, com motivo, e devolve o estoque.
19. Cliente com venda aberta (não paga) está inadimplente e não pode agendar.
20. Preço do banho e tosa pelo porte do animal (PEQUENO 1.00, MÉDIO 1.50,
    GRANDE 2.00).
21. Hospedagem cobra diária × dias; área VIP custa 50% a mais por dia.
22. Veterinário recebe 10% de comissão sobre as vendas pagas que realizou.
23. A consulta só é realizada pelo próprio veterinário do agendamento, só
    com check-in feito (EM_ATENDIMENTO), e conclui o agendamento — no
    máximo um atendimento por agendamento (a máquina de estados garante).
24. Diagnóstico é obrigatório no atendimento.

## Decisões de implementação

1. **`id` (Long)**: não está no UML porque é detalhe de persistência — quem
   atribui é o `Repositorio` (etapa 4, implementado).
2. **Exceções de negócio estendem `RuntimeException`**: a camada que chama
   decide onde tratar; não obriga `throws` em toda a pilha. As 5 do modelo
   UML estão implementadas: `HorarioConflitante`, `TransicaoInvalida`,
   `ProdutoVencido`, `EstoqueInsuficiente`, `PagamentoInsuficiente`.
3. **Tudo-ou-nada**: `agendar` valida tudo antes de ocupar o horário; `pagar`
   calcula o troco antes de mudar o status — se for recusado, nada muda.
   (O teste da etapa 2 pegou um bug real de "ocupava antes de validar",
   corrigido na hora.)
4. **Preço congelado no item**: o `ItemVenda` guarda o preço da hora da
   venda; mudanças posteriores no preço do produto/serviço não alteram
   vendas antigas.
5. **Estoque baixa na venda e volta no cancelamento/troca**; venda trocada
   perde a comissão (só vendas PAGA contam).
6. **`Relogio`**: fonte única de "agora"; nos testes o relógio é fixado para
   as regras de prazo (24h, dia do check-in, 7 dias de troca) testarem
   sempre igual, em qualquer dia que rodar.
7. **Arquivo binário por serialização**: o estado é UM grafo só (vendas
   apontam para clientes/produtos/pagamentos, agendamentos para clientes e
   veterinários) — salvar o `Repositorio` salva tudo de uma vez, e carregar
   recupera as mesmas ligações. Senha continua só como hash SHA-256 no
   arquivo.
8. **Camadas**: model (entidades + máquinas de estado) / service (regras
   com o mundo: relógio, conflitos, estoque, troco) / repository
   (persistência + ids) / teste (demonstrações). Falta a camada de
   apresentação (menu, etapa 5).

## Verificação (executada no sandbox: JDK 21, compilado como Java 8)

| Teste | Resultado |
|---|---|
| TesteEntidades (etapa 1) | 23 OK, 0 falha(s) |
| TesteAgendamento (etapa 2) | 26 OK, 0 falha(s) |
| TesteVenda (etapa 3) | 53 OK, 0 falha(s) |
| TesteAtendimento (etapa 4) | 14 OK, 0 falha(s) |
| TestePersistencia (etapa 4) | 28 OK, 0 falha(s) |

Destaques da saída: consulta só sai de agendamento EM_ATENDIMENTO e do
próprio veterinário, com diagnóstico obrigatório; arquivo binário de ~4 KB
carrega tudo de volta (status PAGA/CONCLUIDO, pagamento ainda é `Dinheiro`,
veterinária ainda é `Veterinario` — polimorfismo sobrevive à serialização);
o `contains` reconhece outra instância com o mesmo id (bug do equals
coberto por regressão); comissão exata 5015.00 com BigDecimal.

## Próxima etapa (proposta)

5. **Menu de apresentação**: `Main` com login (`Usuario`), cadastros,
   agenda, vendas e trocas, salvando no `Repositorio` ao sair.
