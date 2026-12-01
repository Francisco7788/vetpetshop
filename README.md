# VetPetShop — Sistema de Gerenciamento de PetShop e Clínica Veterinária

**Disciplina:** IMD0040 — Linguagem de Programação II
**Repositório:** https://github.com/Francisco7788/vetpetshop


##  Equipe

| Nome | Matrícula |
|---|---|
| Nelson Ryan Silva de Vasconcelos | 20250062976  |
| Francisco Warlen Sarmento Silva | 20200139115 |
| Vinicius Noronha Lobato Souto | 20250062439  |

##  Como compilar e rodar

| Onde | Como |
|---|---|
| Windows | executar `compilar.bat` (no cmd, dentro da pasta) |
| Linux/Mac | uma vez: `chmod +x compilar.sh` — depois: `./compilar.sh` (compila e roda as demonstrações) |
| IntelliJ | abrir esta pasta, marcar `src` como *Sources Root* |
| Eclipse | criar projeto Java apontando para `src` e **mudar o encoding para UTF-8** |

Na mão (Linux/Mac):

```
javac -encoding UTF-8 -d out @.sources.txt   # (compilar.sh já gera .sources.txt)
java -cp out br.com.petshop.ui.Main          # o SISTEMA (menu interativo)
java -cp out br.com.petshop.teste.TesteVenda # demonstrações, uma por etapa
```

O `-encoding UTF-8` importa: os fontes têm acentuação nas mensagens.

**Primeiro acesso ao sistema:** login `admin`, senha `admin123`. No menu
Administração há "Criar dados de exemplo" (logins `ana/ana12345` veterinária e
`carlos/carlos123` recepção) e "Simular data/hora", usado para demonstrar as
regras de 24h, check-in no dia e 7 dias de troca em qualquer dia da apresentação.

## 📁 Estrutura (e por que as pastas br/com/petshop)

```
src/br/com/petshop/
├── model/           entidades + enums (Pessoa, Cliente, Funcionario,
│                    Veterinario, Usuario, Animal, Cachorro, Gato,
│                    HorarioDisponivel, Agendamento, Atendimento, Produto,
│                    ItemVenda, Servico, ConsultaVeterinaria, BanhoETosa,
│                    Hospedagem, Venda, Pagamento, Dinheiro, Cartao, Pix;
│                    enums Perfil, Porte, StatusAgendamento, StatusVenda)
├── exception/       exceções de negócio (as 5 do modelo UML)
├── service/         regras de negócio (AgendamentoService, VendaService)
├── repository/      camada de persistência (Repositorio: ids + arquivo binário)
├── util/            SegurancaUtil (SHA-256), Relogio
├── ui/              Main (menu de console) + Entrada (leitura do teclado)
└── teste/           TesteEntidades, TesteAgendamento, TesteVenda,
                     TesteAtendimento, TestePersistencia (mains de demonstração)
```

`br.com.petshop` é o **nome do pacote** Java, e as pastas espelham ele:
`br/com/petshop`. A convenção é usar um domínio de internet **invertido**
(uma empresa "petshop.com.br" usaria `br.com.petshop`) para evitar colisão de
nomes entre códigos de origens diferentes — é por isso que a linguagem tem
`java.util` (Oracle), `org.junit` (junit.org), `com.google.common` (Google).

##  Funcionalidades (requisito 1.l — 15+, com 7 além do CRUD básico)

**CRUD básico:** 1. Cadastrar cliente · 2. Cadastrar animal · 3. Cadastrar
produto · 4. Cadastrar serviço · 5. Editar cliente · 6. Editar preço de
produto · 7. Remover animal · 8. Remover produto · 9. Listagens (clientes,
estoque, serviços, vendas, agendamentos, atendimentos).

**Além do CRUD (regras de negócio / interação entre classes):**
10. Autenticação com senha em hash SHA-256 e 3 perfis (ADMIN, VETERINARIO,
    RECEPCIONISTA) com menus e permissões diferentes
11. Agendar consulta (conflito de agenda, inadimplência, posse do animal)
12. Confirmar agendamento (até 24h antes)
13. Check-in (só no dia) e registro de falta
14. Realizar consulta com diagnóstico obrigatório (gera Atendimento e conclui
    o agendamento)
15. Abrir venda, adicionar itens (produto/serviço) e pagar com troco por forma
    de pagamento (dinheiro/cartão/Pix)
16. Cancelar venda (devolve estoque) e trocar venda (7 dias, devolve estoque)
17. Reposição de estoque e alertas de validade/estoque mínimo
18. Relatório de salários com comissão do veterinário (polimorfismo)
19. Salvar/carregar todo o estado em arquivo binário (`petshop.dat`)
20. Bloqueio de agendamento de cliente inadimplente

##  Dinheiro é BigDecimal (nunca double)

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

##  Igualdade de entidades: id OU identidade (o "bug do equals")

`Pessoa.equals()` (e o das demais entidades) é **por id OU por identidade**
(mesmo objeto, atalho `this == outro`); o `hashCode` segue a mesma regra.
Sem id, duas instâncias diferentes **não** são iguais — por isso o teste
"animal pertence à cliente" do `Agendamento` (que usa
`cliente.getAnimais().contains(animal)`) funciona com a MESMA instância
cadastrada, e quebraria com instâncias diferentes e id nulo.

Quem resolve isso é o **`Repositorio`**, que atribui o id ao registrar —
e ao carregar do arquivo os ids voltam junto. A regressão no
`TestePersistencia` prova as duas pontas: uma instância NOVA com o id
carregado É reconhecida pelo `contains`; instância sem id NÃO é.

##  Validação de dado × regra de negócio

"Senha ≥ 6 caracteres", "CPF com 11 dígitos", "nome não vazio" são
**validações de dado/formato**: ficam nos construtores como barreira técnica,
mas **não entram na lista das 10+ regras de negócio**. Regra de negócio diz
respeito ao **funcionamento do petshop** (estados, prazos, conflitos,
estoque, pagamento).

##  Regras de negócio implementadas (24)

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
20. Preço do banho e tosa pelo porte do animal (PEQUENO 1.00, MEDIO 1.50,
    GRANDE 2.00).
21. Hospedagem cobra diária × dias; área VIP custa 50% a mais por dia.
22. Veterinário recebe 10% de comissão sobre as vendas pagas que realizou.
23. A consulta só é realizada pelo próprio veterinário do agendamento, só
    com check-in feito (EM_ATENDIMENTO), e conclui o agendamento — no
    máximo um atendimento por agendamento (a máquina de estados garante).
24. Diagnóstico é obrigatório no atendimento.

##  Regras identificadas, mas não implementadas

- Cancelamento tardio de agendamento CONFIRMADO (menos de 24h) com cobrança
  de no-show.
- Inadimplência por prazo: hoje qualquer venda aberta bloqueia o agendamento;
  o ideal é considerar quanto tempo ela está aberta.
- Plano de fidelidade do cliente com desconto em serviços.
- Limite de capacidade física (canis/áreas) na hospedagem.
- Controle de dose e agenda de retorno automático para vacinas.
- Remoção de cliente/funcionário: hoje não removemos pessoas; o correto no
  mundo real é desativar o usuário (`Usuario.desativar()`), preservando o
  histórico de vendas e atendimentos.

##  Situações de risco (situação → problema → impacto → mitigação)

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
   atomicamente; o `Main` já se recusa a sobrescrever: se o arquivo não
   carrega, o programa termina sem gravar por cima. Classes: `Repositorio`, `Main`.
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
   agenda silenciosa (sem exceção, sem aviso). Mitigação: todos os
   veterinários são criados pelo menu (que sempre passa pelo repositório)
   e a comparação usa `equals`; como melhoria futura, validar a presença no
   repositório antes de agendar. Classes: `AgendamentoService`, `Repositorio`, `Veterinario`.
5. **Relógio de demonstração esquecido.** Situação: o administrador usa
   "Simular data/hora" no menu para demonstrar as regras de prazo e esquece
   de restaurar o relógio real antes de sair. Problema: `Relogio` é uma
   variável estática em memória (não é serializada), então durante TODA a
   sessão seguinte as regras de 24h, check-in no dia e 7 dias de troca são
   avaliadas contra a data simulada, não a real. Impacto: confirmações
   recusadas (ou aceitas) indevidamente e trocas julgadas fora do prazo —
   o sistema parece com defeito sem estar. Mitigação: o próprio menu mostra
   a data/hora corrente em toda tela e a opção 3 restaura o relógio real;
   como o estado não persiste, basta reiniciar a aplicação. Classes:
   `Relogio`, `Main`.

##  Decisões de implementação

1. **`id` (Long)**: não está no UML porque é detalhe de persistência — quem
   atribui é o `Repositorio`.
2. **Exceções de negócio estendem `RuntimeException`**: a camada que chama
   decide onde tratar; não obriga `throws` em toda a pilha. As 5 do modelo
   UML estão implementadas: `HorarioConflitante`, `TransicaoInvalida`,
   `ProdutoVencido`, `EstoqueInsuficiente`, `PagamentoInsuficiente`.
3. **Tudo-ou-nada**: `agendar` valida tudo antes de ocupar o horário; `pagar`
   calcula o troco antes de mudar o status — se for recusado, nada muda.
4. **Preço congelado no item**: o `ItemVenda` guarda o preço da hora da
   venda; mudanças posteriores no preço do produto/serviço não alteram
   vendas antigas (por isso remover produto já vendido é bloqueado).
5. **Estoque baixa na venda e volta no cancelamento/troca**; venda trocada
   perde a comissão (só vendas PAGA contam).
6. **`Relogio`**: fonte única de "agora"; nos testes e no menu de
   administração o relógio pode ser fixado para as regras de prazo (24h,
   dia do check-in, 7 dias de troca) serem demonstradas de forma
   determinística.
7. **Arquivo binário por serialização**: o estado é UM grafo só (vendas
   apontam para clientes/produtos/pagamentos, agendamentos para clientes e
   veterinários) — salvar o `Repositorio` salva tudo de uma vez, e carregar
   recupera as mesmas ligações. Senha continua só como hash SHA-256 no
   arquivo.
8. **Camadas**: model (entidades + máquinas de estado) / service (regras
   com o mundo: relógio, conflitos, estoque, troco) / repository
   (persistência + ids) / ui (menu de console, sem regra de negócio) /
   teste (demonstrações). Nenhuma regra de negócio mora no `Main`: ele só
   conversa com o usuário e repassa às entidades e services.

##  Diagrama de Classes (UML)

O diagrama completo (todas as classes, relações e multiplicidades) está em
`docs/uml-classes.png` / arquivo Mermaid `docs/uml-classes.mmd` do
repositório, gerado a partir do código. As máquinas de estados dos dois
agregados com estado dinâmico:

```mermaid
stateDiagram-v2
  [*] --> AGENDADO
  AGENDADO --> CONFIRMADO : confirmar (até 24h antes)
  AGENDADO --> CANCELADO : cancelar (motivo)
  CONFIRMADO --> EM_ATENDIMENTO : check-in (no dia)
  CONFIRMADO --> FALTOU : registrar falta
  CONFIRMADO --> CANCELADO : cancelar (motivo)
  EM_ATENDIMENTO --> CONCLUIDO : consulta com diagnóstico
  CONCLUIDO --> [*]
  CANCELADO --> [*]
  FALTOU --> [*]
```

```mermaid
stateDiagram-v2
  [*] --> ABERTA
  ABERTA --> PAGA : pagar (total exato)
  ABERTA --> CANCELADA : cancelar (devolve estoque)
  PAGA --> TROCADA : trocar (até 7 dias, motivo)
  PAGA --> [*]
  CANCELADA --> [*]
  TROCADA --> [*]
```

Fora dessas transições, a entidade lança `TransicaoInvalidaException`.

