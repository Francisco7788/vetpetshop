# VetPetShop — Sistema de Gerenciamento de PetShop e Clínica Veterinária

**Disciplina:** IMD0040 — Linguagem de Programação II
**Repositório:** https://github.com/Francisco7788/vetpetshop
**Turma/horário para apresentação:** (preencher com a planilha dos grupos)

##  Equipe

| Nome | Matrícula |
|---|---|
| Francisco ... | 202xxxxxxx |
| (integrante 3) | 202xxxxxxx |
| (integrante 4) | 202xxxxxxx |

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

## Regras identificadas, mas não implementadas

- Cancelamento tardio de agendamento CONFIRMADO (menos de 24h) com cobrança
  de no-show.
- Inadimplência por prazo: hoje qualquer venda aberta bloqueia o agendamento;
  o ideal é considerar quanto tempo ela está aberta.
- Plano de fidelidade do cliente com desconto em serviços.
- Limite de capacidade física (canis/áreas) na hospedagem.
- Controle de dose e agenda de retorno automático para vacinas.

## Situações de risco (situação → problema → impacto → mitigação)

1. **Conflito de agenda simultâneo.** Situação: dois recepcionistas agendam
   simultaneamente o último horário disponível do veterinário. Problema: o
   `AgendamentoService.agendar()` verifica `HorarioDisponivel.ocupado` e os
   conflitos e só depois grava; entre a verificação e a gravação, a outra
   chamada também passa. Impacto: duas consultas no mesmo horário, e um
   cliente é atendido fora do horário ou dispensado. Mitigação: (no escopo
   atual, single-thread, o bloco é atômico; com múltiplos acessos) lock
   otimista/versão no registro do horário, recusando a segunda gravação com
   `HorarioConflitanteException`. Classes: `AgendamentoService`,
   `HorarioDisponivel`, `Agendamento`.
2. **Corrupção do arquivo de dados.** Situação: o programa é fechado ou
   perde energia no meio de `Repositorio.salvarEmArquivo()`. Problema: a
   gravação fica pela metade. Impacto: `petshop.dat` ilegível
   (`StreamCorruptedException`) e perda de todo o estado na próxima
   execução. Mitigação: gravar em arquivo temporário e renomear
   atomicamente; validar o arquivo ao carregar. Classes: `Repositorio`.
3. **Igualdade por id antes da persistência.** Situação: entidade criada mas
   ainda sem `id` é comparada com outra igual (ex.: `contains` de animal).
   Problema: `equals` por id retorna falso sem id. Impacto: duplicados ou
   rejeição indevida de operação válida. Mitigação: id atribuído pelo
   `Repositorio` no ato do cadastro e testes de regressão cobrindo as duas
   pontas. Classes: `Repositorio`, `Pessoa`, `Animal`.
4. **Veterinário não registrado no repositório.** Situação: agendar com um
   `Veterinario` recém-criado que não passou por `Repositorio.salvar()`.
   Problema: a igualdade por identidade faz
   `existente.getVeterinario().equals(veterinario)` falhar, e o loop de
   conflito não enxerga os agendamentos dele. Impacto: sobreposição de
   agenda silenciosa (sem exceção, sem aviso). Mitigação: validar que o
   veterinário existe no repositório antes de agendar, ou comparar por
   CRMV. Classes: `AgendamentoService`, `Repositorio`, `Veterinario`.
5. **(completar pelo grupo)** Situação: ... Problema: ... Impacto: ...
   Mitigação: ... Classes: ...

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

## Verificação (JDK 21, compilado como Java 8)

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

## 🗺️ Diagrama de Classes (UML)

> 

## Próxima etapa 

5. **Menu de apresentação**: `Main` com login (`Usuario`), cadastros,
   agenda, vendas e trocas, salvando no `Repositorio` ao sair.
