
# Elo Bank

Desenvolvo o Elo Bank, um banco digital fictício criado para aplicar Engenharia de Software, principalmente na área de Quality Assurance (QA).

O sistema é testado desde a análise dos requisitos até a execução dos testes e o registro de defeitos. Para organizar esse processo, utilizo o Jira e o Zephyr Essential.

A Landing Page está implementada e o projeto reúne 62 casos de teste documentados, 51 executados manualmente, 12 defeitos registrados e 38 testes automatizados, com requisitos e regras de negócio organizados no Jira e no Zephyr Essential.

## Tecnologias

No frontend, estou utilizando:

- React
- TypeScript
- Vite
- HTML e CSS
- Lucide React

No backend, utilizo Java e Spring Boot, com o código na pasta `backend/`.

Na parte de qualidade de software, utilizo:

- Jira — Organização de histórias de usuário e defeitos
- Zephyr Essential — Gerenciamento e execução dos testes
- DevTools — Testes de responsividade e inspeção da interface
- Java e JUnit — Testes automatizados

## O que já foi desenvolvido

Até agora, desenvolvi a página inicial do Elo Bank, incluindo:

- Interface responsiva para computadores e celulares.
- Menu de navegação e acesso às seções da página.
- Barra de navegação contextual durante a rolagem.
- Seção de perguntas frequentes (FAQ).
- Navegação por teclado.
- Elementos visuais representando o aplicativo e o cartão do banco.

As funcionalidades bancárias, como cadastro de clientes, abertura de contas e transferências, têm requisitos, regras de negócio, casos de teste e defeitos documentados no Jira e no Zephyr Essential.

## Qualidade de Software (QA)

Meu foco principal no Elo Bank é trabalhar com QA.

Organizo os requisitos, as regras de negócio e as histórias de usuário no Jira, com casos de teste e execuções acompanhados pelo Zephyr Essential. No total, são 62 casos de teste documentados, 51 executados manualmente, 12 defeitos registrados e 38 testes automatizados.

### Testes da Landing Page

Concluí a primeira etapa de testes funcionais da Landing Page, abrangendo duas histórias de usuário:

- **EL-3:** Navegação pela página inicial.
- **EL-4:** Navegação em dispositivos móveis.

Foram realizados testes de carregamento, navegação entre seções, funcionamento do FAQ, responsividade e acessibilidade básica por teclado.

**Resultados da execução final:**

| Indicador | Resultado |
|---|---|
| Casos de teste executados | 10 |
| Casos aprovados | 10 |
| Defeitos identificados | 1 |
| Defeitos corrigidos | 1 |
| Defeitos pendentes | 0 |

Durante os testes, identifiquei um problema na navegação contextual da página, registrado como **EL-5** no Jira.

Após a correção, executei novamente o teste e confirmei que o comportamento estava de acordo com o esperado.

O histórico da falha e do reteste aprovado foi preservado no Zephyr Essential.

### Documentação dos testes

Organizei os resultados e as evidências em uma documentação específica, disponível no próprio repositório.

**[Consultar documentação de QA da Landing Page](./docs/qa/landing-page/README.md)**

**[Visualizar relatório de execução dos testes (PDF)](./docs/qa/landing-page/relatorio-execucao.pdf)**

### Próximas etapas de QA

A cobertura de QA é acompanhada no Jira e no Zephyr Essential, com 62 casos de teste documentados e 51 executados manualmente.

A automação conta com 38 testes automatizados com Java e JUnit.

## Como executar

Para executar o frontend localmente, é necessário ter o Node.js instalado. Para o backend, consulte o [README da pasta `backend/`](./backend/README.md).

Clone o repositório:

```bash
git clone https://github.com/bcosta-dev/EloBank.git
```

Entre na pasta:

```bash
cd EloBank
```

Instale as dependências:

```bash
npm install
```

Inicie a aplicação:

```bash
npm run dev
```

Depois, abra o endereço informado no terminal, normalmente `http://localhost:5173`.

---

**Status:** Landing Page implementada, backend na pasta `backend/` e QA documentado.

São 62 casos de teste documentados, 51 executados manualmente, 12 defeitos registrados e 38 testes automatizados.
