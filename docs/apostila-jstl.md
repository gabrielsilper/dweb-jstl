# Apostila de JSTL + EL (JSP)

> Do básico ao essencial: Expression Language, tags core, controle de estado, listas, formatação, funções e boas práticas.

---

## Sumário

1. [O que é JSTL e por que usar](#1-o-que-é-jstl-e-por-que-usar)
2. [Configuração do projeto](#2-configuração-do-projeto)
3. [Fluxo Servlet → JSP (a base de tudo)](#3-fluxo-servlet--jsp-a-base-de-tudo)
4. [Expression Language (EL)](#4-expression-language-el)
5. [Tags de saída e variáveis](#5-tags-de-saída-e-variáveis)
6. [Condicionais](#6-condicionais)
7. [Trabalhando com listas e mapas](#7-trabalhando-com-listas-e-mapas)
8. [Controle de estado (escopos e sessão)](#8-controle-de-estado-escopos-e-sessão)
9. [URLs, links e redirecionamento](#9-urls-links-e-redirecionamento)
10. [Formatação (fmt)](#10-formatação-fmt)
11. [Funções (fn)](#11-funções-fn)
12. [Tratamento de erros](#12-tratamento-de-erros)
13. [Mini projeto: lista de tarefas com sessão](#13-mini-projeto-lista-de-tarefas-com-sessão)
14. [Erros comuns e boas práticas](#14-erros-comuns-e-boas-práticas)
15. [Cola rápida](#15-cola-rápida)

---

## 1. O que é JSTL e por que usar

**O que é:** a JSTL (JavaServer Pages Standard Tag Library) é uma biblioteca de tags que substitui o código Java escrito direto no JSP (os *scriptlets* `<% %>`).

**Problema que resolve:** misturar Java e HTML deixa a página difícil de ler e manter.

**Antes (scriptlet):**

```jsp
<%
  List<String> nomes = (List<String>) request.getAttribute("nomes");
  for (String nome : nomes) {
%>
    <li><%= nome %></li>
<%
  }
%>
```

**Depois (JSTL + EL):**

```jsp
<c:forEach var="nome" items="${nomes}">
  <li>${nome}</li>
</c:forEach>
```

**Resultado:** o HTML gerado é o mesmo, mas o JSP agora só tem **apresentação**. A lógica fica no Servlet ou no Controller.

### As bibliotecas da JSTL

| Biblioteca | Prefixo | Para que serve |
|---|---|---|
| Core | `c` | variáveis, condicionais, loops, URLs |
| Formatting | `fmt` | números, moedas, datas, i18n |
| Functions | `fn` | funções de String e tamanho de coleções |
| SQL | `sql` | acesso a banco direto no JSP (**não use**) |
| XML | `x` | manipular XML (raro hoje) |

---

## 2. Configuração do projeto

### 2.1 Dependências (Jakarta EE 9+, Tomcat 10+)

**O que faz:** adiciona a API e a implementação da JSTL.

```xml
<dependency>
  <groupId>jakarta.servlet.jsp.jstl</groupId>
  <artifactId>jakarta.servlet.jsp.jstl-api</artifactId>
  <version>3.0.0</version>
</dependency>
<dependency>
  <groupId>org.glassfish.web</groupId>
  <artifactId>jakarta.servlet.jsp.jstl</artifactId>
  <version>3.0.1</version>
</dependency>
```

> **Spring Boot com JSP:** além das dependências acima, você precisa de `org.apache.tomcat.embed:tomcat-embed-jasper` e de configurar `spring.mvc.view.prefix=/WEB-INF/views/` e `spring.mvc.view.suffix=.jsp`.

### 2.2 Declarar as taglibs no JSP

**O que faz:** diz ao JSP quais bibliotecas a página vai usar e com qual prefixo.

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"   uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn"  uri="jakarta.tags.functions" %>
```

**Projetos antigos (javax, Tomcat 9 ou anterior):**

```jsp
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions" %>
```

> **Dica:** se a tag aparece "crua" no HTML final (por exemplo, `<c:forEach>` visível no navegador), a taglib não foi declarada ou a dependência está faltando.

---

## 3. Fluxo Servlet → JSP (a base de tudo)

**O que faz:** o Servlet busca os dados, coloca no `request` e encaminha (*forward*) para o JSP, que só exibe. Esse é o padrão MVC.

```
Navegador → Servlet (Controller) → Service/DAO (Model)
                 │
                 └─ request.setAttribute(...) + forward → JSP (View)
```

**Servlet:**

```java
@WebServlet("/produtos")
public class ProdutoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        List<Produto> produtos = List.of(
            new Produto(1, "Teclado", new BigDecimal("150.00")),
            new Produto(2, "Mouse",   new BigDecimal("80.50"))
        );

        req.setAttribute("produtos", produtos);
        req.setAttribute("titulo", "Catálogo");

        req.getRequestDispatcher("/WEB-INF/views/produtos.jsp").forward(req, resp);
    }
}
```

**Classe Produto (precisa de getters):**

```java
public class Produto {
    private int id;
    private String nome;
    private BigDecimal preco;

    // construtor...
    public int getId() { return id; }
    public String getNome() { return nome; }
    public BigDecimal getPreco() { return preco; }
}
```

**JSP:**

```jsp
<h1>${titulo}</h1>
<c:forEach var="p" items="${produtos}">
  <p>${p.nome} - ${p.preco}</p>
</c:forEach>
```

**Resultado:**

```html
<h1>Catálogo</h1>
<p>Teclado - 150.00</p>
<p>Mouse - 80.50</p>
```

> **Por que `/WEB-INF/views/`?** Arquivos dentro de `WEB-INF` não podem ser acessados direto pela URL. Isso obriga a passar pelo Servlet, que é quem prepara os dados.

> **Atenção:** `${p.nome}` chama `getNome()`. Sem o getter, o resultado é erro (`PropertyNotFoundException`). Com Java *records*, a EL 5.0+ também entende `p.nome()` → `${p.nome}` funciona em servidores recentes.

---

## 4. Expression Language (EL)

### 4.1 Sintaxe básica

**O que faz:** `${expressao}` avalia e imprime um valor.

```jsp
${10 + 5}
${"Olá"}
${usuario.nome}
${usuario.endereco.cidade}
```

**Resultado:** `15`, `Olá`, o nome do usuário e a cidade do endereço (navegação encadeada por getters).

### 4.2 Como a EL encontra uma variável

**O que faz:** quando você escreve `${nome}`, a EL procura o atributo nesta ordem:

1. `pageScope` (só esta página)
2. `requestScope` (esta requisição)
3. `sessionScope` (sessão do usuário)
4. `applicationScope` (toda a aplicação)

Retorna o primeiro que encontrar. Se não achar, imprime **vazio**, sem erro.

**Para ser explícito:**

```jsp
${requestScope.nome}
${sessionScope.usuarioLogado}
${applicationScope.versao}
```

### 4.3 Operadores

| Tipo | Símbolo | Alternativa em texto |
|---|---|---|
| Igual | `==` | `eq` |
| Diferente | `!=` | `ne` |
| Menor / maior | `<` `>` | `lt` `gt` |
| Menor ou igual / maior ou igual | `<=` `>=` | `le` `ge` |
| E / ou / não | `&&` `\|\|` `!` | `and` `or` `not` |
| Vazio ou nulo | — | `empty` |
| Ternário | `cond ? a : b` | — |

**Exemplos:**

```jsp
${idade ge 18}
${produto.preco gt 100 and produto.estoque gt 0}
${empty lista}
${not empty usuario}
${usuario.admin ? 'Administrador' : 'Comum'}
```

**Resultado:** `true` ou `false` para os testes, e o texto correspondente no ternário.

> **`empty` é o operador mais útil:** é `true` para `null`, `""`, lista vazia, mapa vazio e array vazio.

### 4.4 Acesso por colchetes

**O que faz:** acessa mapas, listas e propriedades com nome dinâmico.

```jsp
${lista[0]}
${mapa["chave"]}
${mapa[variavelComAChave]}
${produto["nome"]}
```

### 4.5 Objetos implícitos

| Objeto | O que contém | Exemplo |
|---|---|---|
| `param` | parâmetro da URL ou do form (1 valor) | `${param.busca}` |
| `paramValues` | parâmetro com vários valores | `${paramValues.cor[0]}` |
| `header` | cabeçalhos HTTP | `${header["User-Agent"]}` |
| `cookie` | cookies | `${cookie.tema.value}` |
| `pageContext` | contexto da página | `${pageContext.request.contextPath}` |
| `sessionScope` etc. | escopos | `${sessionScope.carrinho}` |

**Exemplo com `param`:** a URL `/busca?termo=java` com

```jsp
Você buscou por: ${param.termo}
```

**Resultado:** `Você buscou por: java`

> **Cuidado:** imprimir `${param.termo}` direto é uma brecha de **XSS**. Veja `<c:out>` na seção 5.

---

## 5. Tags de saída e variáveis

### 5.1 `<c:out>`: imprimir com segurança

**O que faz:** imprime um valor **escapando HTML** (`<` vira `&lt;` etc.), o que evita injeção de script.

```jsp
<c:out value="${param.termo}" />
<c:out value="${usuario.apelido}" default="Sem apelido" />
```

**Se o usuário digitar** `<script>alert(1)</script>`:

- `${param.termo}` → executa o script ❌
- `<c:out value="${param.termo}"/>` → mostra o texto literal ✅

**Resultado com `default`:** se `apelido` for nulo, aparece `Sem apelido`.

> **Regra prática:** use `<c:out>` para todo dado que veio do **usuário** (formulários, parâmetros, campos de texto livre salvos no banco).

### 5.2 `<c:set>`: criar ou alterar variável

**O que faz:** define uma variável em um escopo.

```jsp
<c:set var="desconto" value="10" />
<c:set var="total" value="${subtotal - desconto}" />
<c:set var="tema" value="escuro" scope="session" />
```

**Resultado:** `desconto` e `total` ficam no escopo `page` (padrão). `tema` fica na sessão e sobrevive entre páginas.

**Alterar a propriedade de um objeto ou mapa:**

```jsp
<c:set target="${usuario}" property="nome" value="Gabriel" />
```

Isso chama `usuario.setNome("Gabriel")`.

### 5.3 `<c:remove>`: apagar variável

**O que faz:** remove a variável de um escopo.

```jsp
<c:remove var="tema" scope="session" />
```

**Resultado:** `${sessionScope.tema}` passa a ser vazio.

---

## 6. Condicionais

### 6.1 `<c:if>`

**O que faz:** renderiza o conteúdo se a condição for verdadeira. **Não existe `else`.**

```jsp
<c:if test="${not empty usuarioLogado}">
  <p>Bem-vindo, <c:out value="${usuarioLogado.nome}"/>!</p>
</c:if>

<c:if test="${empty usuarioLogado}">
  <a href="login">Entrar</a>
</c:if>
```

**Guardar o resultado do teste:**

```jsp
<c:if test="${usuario.idade ge 18}" var="maiorDeIdade" />
${maiorDeIdade}
```

**Resultado:** `true` ou `false`.

### 6.2 `<c:choose>` / `<c:when>` / `<c:otherwise>`

**O que faz:** equivale a `if / else if / else` (ou `switch`).

```jsp
<c:choose>
  <c:when test="${pedido.status eq 'PAGO'}">
    <span class="verde">Pago</span>
  </c:when>
  <c:when test="${pedido.status eq 'PENDENTE'}">
    <span class="amarelo">Aguardando pagamento</span>
  </c:when>
  <c:otherwise>
    <span class="vermelho">Cancelado</span>
  </c:otherwise>
</c:choose>
```

**Resultado:** só o primeiro `when` verdadeiro é renderizado. Se nenhum for, entra o `otherwise`.

> **Enums:** `${pedido.status eq 'PAGO'}` funciona comparando com o nome do enum em String.

---

## 7. Trabalhando com listas e mapas

### 7.1 `<c:forEach>` básico

**O que faz:** percorre uma coleção (List, Set, array, Map).

```jsp
<ul>
  <c:forEach var="p" items="${produtos}">
    <li>${p.nome}</li>
  </c:forEach>
</ul>
```

**Resultado:**

```html
<ul>
  <li>Teclado</li>
  <li>Mouse</li>
</ul>
```

### 7.2 `varStatus`: informações do loop

**O que faz:** dá acesso ao índice, à contagem e à posição.

| Propriedade | Significado |
|---|---|
| `index` | índice (começa em 0) |
| `count` | contador (começa em 1) |
| `first` | `true` no primeiro item |
| `last` | `true` no último item |
| `current` | item atual |

```jsp
<table>
  <tr><th>#</th><th>Produto</th></tr>
  <c:forEach var="p" items="${produtos}" varStatus="s">
    <tr class="${s.index % 2 == 0 ? 'par' : 'impar'}">
      <td>${s.count}</td>
      <td>${p.nome}</td>
    </tr>
  </c:forEach>
</table>
```

**Resultado:** tabela numerada (1, 2, 3…) com linhas zebradas.

**Separador entre itens (sem vírgula no final):**

```jsp
<c:forEach var="tag" items="${tags}" varStatus="s">
  ${tag}<c:if test="${not s.last}">, </c:if>
</c:forEach>
```

**Resultado:** `java, spring, jsp`

### 7.3 Loop por intervalo (`begin`, `end`, `step`)

**O que faz:** funciona como um `for` numérico, com ou sem coleção.

```jsp
<c:forEach var="i" begin="1" end="5">
  ${i}
</c:forEach>
```

**Resultado:** `1 2 3 4 5`

```jsp
<c:forEach var="i" begin="0" end="10" step="2">${i} </c:forEach>
```

**Resultado:** `0 2 4 6 8 10`

**Exemplo real, paginação:**

```jsp
<c:forEach var="pag" begin="1" end="${totalPaginas}">
  <c:choose>
    <c:when test="${pag eq paginaAtual}"><strong>${pag}</strong></c:when>
    <c:otherwise><a href="?pagina=${pag}">${pag}</a></c:otherwise>
  </c:choose>
</c:forEach>
```

**Limitar uma coleção** (só os 3 primeiros):

```jsp
<c:forEach var="p" items="${produtos}" end="2">${p.nome}</c:forEach>
```

### 7.4 Percorrer um `Map`

**O que faz:** cada item é uma entrada com `.key` e `.value`.

```java
Map<String, Integer> estoque = new LinkedHashMap<>();
estoque.put("Teclado", 10);
estoque.put("Mouse", 0);
req.setAttribute("estoque", estoque);
```

```jsp
<c:forEach var="item" items="${estoque}">
  ${item.key}: ${item.value} unidades<br>
</c:forEach>
```

**Resultado:**

```
Teclado: 10 unidades
Mouse: 0 unidades
```

### 7.5 Lista vazia: sempre trate

**O que faz:** mostra uma mensagem quando não há itens.

```jsp
<c:choose>
  <c:when test="${empty produtos}">
    <p>Nenhum produto cadastrado.</p>
  </c:when>
  <c:otherwise>
    <c:forEach var="p" items="${produtos}">
      <p>${p.nome}</p>
    </c:forEach>
  </c:otherwise>
</c:choose>
```

### 7.6 Somar valores dentro do loop

```jsp
<c:set var="total" value="0" />
<c:forEach var="item" items="${carrinho}">
  <c:set var="total" value="${total + item.preco * item.quantidade}" />
</c:forEach>
Total: ${total}
```

> **Boa prática:** cálculos assim deveriam vir prontos do Java (`carrinho.getTotal()`). Use isso só para casos simples de exibição.

### 7.7 Loops aninhados

```jsp
<c:forEach var="cat" items="${categorias}">
  <h3>${cat.nome}</h3>
  <ul>
    <c:forEach var="p" items="${cat.produtos}">
      <li>${p.nome}</li>
    </c:forEach>
  </ul>
</c:forEach>
```

### 7.8 `<c:forTokens>`: dividir uma String

**O que faz:** percorre partes de um texto separadas por um delimitador.

```jsp
<c:forTokens var="cor" items="vermelho,verde,azul" delims=",">
  <span>${cor}</span>
</c:forTokens>
```

**Resultado:** três `<span>`: vermelho, verde, azul.

---

## 8. Controle de estado (escopos e sessão)

HTTP **não guarda estado**: cada requisição é independente. Os escopos são a forma de "lembrar" informações.

### 8.1 Os 4 escopos

| Escopo | Dura até… | Uso típico |
|---|---|---|
| `page` | o fim da renderização desta página | variáveis auxiliares do JSP |
| `request` | o fim da requisição (inclui forward) | dados para exibir (listas, mensagens de erro de formulário) |
| `session` | o logout ou a expiração (padrão de 30 min no Tomcat) | usuário logado, carrinho, preferências |
| `application` | o servidor desligar | configurações globais, contador de acessos |

**Como definir no Java:**

```java
req.setAttribute("x", valor);                       // request
req.getSession().setAttribute("x", valor);          // session
getServletContext().setAttribute("x", valor);       // application
```

**Como definir no JSP:**

```jsp
<c:set var="x" value="..." scope="request" />
<c:set var="x" value="..." scope="session" />
```

> **Regra de ouro:** use o **menor escopo possível**. Colocar tudo na sessão gasta memória do servidor e causa bugs (dados "vazando" entre telas).

### 8.2 Login e logout

**Servlet de login:**

```java
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String senha = req.getParameter("senha");

        Usuario u = usuarioService.autenticar(email, senha);

        if (u == null) {
            req.setAttribute("erro", "E-mail ou senha inválidos");
            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
            return;
        }

        req.getSession().setAttribute("usuarioLogado", u);
        resp.sendRedirect(req.getContextPath() + "/home");
    }
}
```

**JSP do login:**

```jsp
<c:if test="${not empty erro}">
  <div class="alerta"><c:out value="${erro}"/></div>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/login">
  <input name="email" value="<c:out value='${param.email}'/>">
  <input name="senha" type="password">
  <button>Entrar</button>
</form>
```

**Resultado:** se errar a senha, a mensagem aparece e o e-mail digitado continua no campo (repovoamento do form via `param`).

**Menu que muda conforme o estado:**

```jsp
<nav>
  <c:choose>
    <c:when test="${not empty sessionScope.usuarioLogado}">
      Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/> |
      <c:if test="${sessionScope.usuarioLogado.admin}">
        <a href="admin">Painel</a> |
      </c:if>
      <a href="logout">Sair</a>
    </c:when>
    <c:otherwise>
      <a href="login">Entrar</a>
    </c:otherwise>
  </c:choose>
</nav>
```

**Logout:**

```java
req.getSession().invalidate();
resp.sendRedirect(req.getContextPath() + "/login");
```

> **Segurança:** esconder um link com `<c:if>` **não protege** a página. A verificação real deve ficar em um `Filter` (ou Spring Security) no servidor.

### 8.3 Mensagem "flash" (sobrevive a um redirect)

**Problema:** depois de um POST, você faz `sendRedirect`. Isso gera uma **nova** requisição, e o que estava no `request` se perde.

**Solução:** guarde na sessão, exiba uma vez e remova.

**Servlet:**

```java
req.getSession().setAttribute("flash", "Produto salvo com sucesso!");
resp.sendRedirect(req.getContextPath() + "/produtos");
```

**JSP:**

```jsp
<c:if test="${not empty sessionScope.flash}">
  <div class="sucesso"><c:out value="${sessionScope.flash}"/></div>
  <c:remove var="flash" scope="session" />
</c:if>
```

**Resultado:** a mensagem aparece uma vez. Se o usuário der F5, ela some.

> Esse é o padrão **PRG (Post → Redirect → Get)**: evita reenviar o formulário ao atualizar a página.

### 8.4 Estado na URL e em campos ocultos

Nem todo estado precisa de sessão. Filtros, página atual e ordenação ficam melhor na URL (o usuário pode compartilhar o link):

```jsp
<a href="?pagina=${param.pagina + 1}&ordem=${param.ordem}">Próxima</a>

<select name="ordem">
  <option value="nome"  ${param.ordem eq 'nome'  ? 'selected' : ''}>Nome</option>
  <option value="preco" ${param.ordem eq 'preco' ? 'selected' : ''}>Preço</option>
</select>
```

**Checkbox marcado conforme o estado:**

```jsp
<input type="checkbox" name="ativo" ${produto.ativo ? 'checked' : ''}>
```

**Campo oculto para edição:**

```jsp
<input type="hidden" name="id" value="${produto.id}">
```

---

## 9. URLs, links e redirecionamento

### 9.1 `<c:url>` e `<c:param>`

**O que faz:** monta a URL **com o context path** da aplicação e codifica os parâmetros (espaços, acentos).

```jsp
<c:url var="linkEditar" value="/produtos/editar">
  <c:param name="id" value="${p.id}" />
  <c:param name="origem" value="lista de produtos" />
</c:url>
<a href="${linkEditar}">Editar</a>
```

**Resultado** (app publicada em `/loja`):

```html
<a href="/loja/produtos/editar?id=1&origem=lista+de+produtos">Editar</a>
```

> **Por que importa:** `href="/produtos"` quebra quando a aplicação não está na raiz do servidor. `<c:url>` ou `${pageContext.request.contextPath}` resolvem isso.

**CSS e JS:**

```jsp
<link rel="stylesheet" href="<c:url value='/css/estilo.css'/>">
```

### 9.2 `<c:redirect>`

**O que faz:** redireciona o navegador para outra URL.

```jsp
<c:if test="${empty sessionScope.usuarioLogado}">
  <c:redirect url="/login" />
</c:if>
```

> Funciona, mas o ideal é redirecionar no Servlet ou no Filter, antes de começar a renderizar.

### 9.3 `<c:import>` vs `<jsp:include>`

**O que faz:** inclui o conteúdo de outro recurso (útil para cabeçalho e rodapé).

```jsp
<c:import url="/WEB-INF/views/fragmentos/header.jsp" />
<jsp:include page="/WEB-INF/views/fragmentos/footer.jsp" />
```

> Para layout reaproveitável, `<%@ include file="..." %>` (em tempo de compilação) ou `<jsp:include>` são os mais usados.

---

## 10. Formatação (fmt)

### 10.1 Definir a localidade

```jsp
<fmt:setLocale value="pt_BR" />
```

**O que faz:** faz números, moedas e datas seguirem o padrão brasileiro. Coloque no topo da página (ou em um header incluído).

### 10.2 `<fmt:formatNumber>`

```jsp
<fmt:formatNumber value="${1500.5}" type="currency" />
<fmt:formatNumber value="${0.256}" type="percent" />
<fmt:formatNumber value="${1234567.891}" maxFractionDigits="2" />
<fmt:formatNumber value="${7}" minIntegerDigits="3" />
<fmt:formatNumber value="${1234.5}" pattern="#,##0.00" />
```

**Resultado (pt_BR):**

```
R$ 1.500,50
26%
1.234.567,89
007
1.234,50
```

### 10.3 `<fmt:formatDate>`

```jsp
<fmt:formatDate value="${pedido.data}" pattern="dd/MM/yyyy" />
<fmt:formatDate value="${pedido.data}" pattern="dd/MM/yyyy HH:mm" />
<fmt:formatDate value="${pedido.data}" type="date" dateStyle="long" />
```

**Resultado:**

```
26/11/2026
26/11/2026 09:35
26 de novembro de 2026
```

> ⚠️ **Pegadinha importante:** `fmt:formatDate` só aceita `java.util.Date`. **Não funciona com `LocalDate` ou `LocalDateTime`.** Opções:
> - formatar no Java e mandar String: `pedido.getDataFormatada()`
> - converter: `Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant())`
> - ou exibir direto `${pedido.data}` (sai no formato ISO: `2026-11-26`)

### 10.4 `<fmt:parseNumber>` e `<fmt:parseDate>`

**O que faz:** converte texto em número ou data.

```jsp
<fmt:parseNumber var="qtd" value="${param.quantidade}" integerOnly="true" />
${qtd * 2}
```

### 10.5 Internacionalização (`fmt:message`)

**O que faz:** busca textos de arquivos `.properties`, permitindo vários idiomas.

`src/main/resources/mensagens_pt_BR.properties`:

```properties
titulo.boasvindas=Bem-vindo, {0}!
botao.salvar=Salvar
```

```jsp
<fmt:setBundle basename="mensagens" />
<fmt:message key="botao.salvar" />
<fmt:message key="titulo.boasvindas">
  <fmt:param value="${usuario.nome}" />
</fmt:message>
```

**Resultado:** `Salvar` e `Bem-vindo, Gabriel!`

---

## 11. Funções (fn)

**O que faz:** funções utilitárias usadas **dentro da EL**.

| Função | O que faz | Exemplo | Resultado |
|---|---|---|---|
| `fn:length(x)` | tamanho de String **ou coleção** | `${fn:length(produtos)}` | `2` |
| `fn:toUpperCase(s)` | maiúsculas | `${fn:toUpperCase("java")}` | `JAVA` |
| `fn:toLowerCase(s)` | minúsculas | `${fn:toLowerCase("JSP")}` | `jsp` |
| `fn:contains(s, t)` | contém (case sensitive) | `${fn:contains("Spring Boot", "Boot")}` | `true` |
| `fn:containsIgnoreCase` | contém, sem diferenciar caixa | `${fn:containsIgnoreCase("Java", "JAVA")}` | `true` |
| `fn:startsWith` / `fn:endsWith` | começa / termina com | `${fn:endsWith("foto.png", ".png")}` | `true` |
| `fn:substring(s, i, f)` | trecho | `${fn:substring("Manaus", 0, 3)}` | `Man` |
| `fn:indexOf(s, t)` | posição | `${fn:indexOf("abc", "c")}` | `2` |
| `fn:replace(s, a, b)` | substitui | `${fn:replace("a-b-c", "-", "/")}` | `a/b/c` |
| `fn:split(s, d)` | divide em array | `${fn:split("a,b", ",")[1]}` | `b` |
| `fn:join(arr, d)` | junta array | `${fn:join(arr, " | ")}` | `a | b` |
| `fn:trim(s)` | remove espaços nas pontas | `${fn:trim("  oi ")}` | `oi` |
| `fn:escapeXml(s)` | escapa HTML | `${fn:escapeXml(param.q)}` | texto seguro |

**Exemplos práticos:**

```jsp
<%-- Contador --%>
<p>${fn:length(produtos)} produto(s) encontrado(s)</p>

<%-- Truncar descrição longa --%>
<c:choose>
  <c:when test="${fn:length(p.descricao) > 50}">
    ${fn:substring(p.descricao, 0, 50)}...
  </c:when>
  <c:otherwise>${p.descricao}</c:otherwise>
</c:choose>

<%-- Escapar dentro de atributo --%>
<input value="${fn:escapeXml(param.busca)}">
```

---

## 12. Tratamento de erros

### 12.1 `<c:catch>`

**O que faz:** captura exceções lançadas dentro do bloco.

```jsp
<c:catch var="erro">
  ${10 / 0}
  <fmt:parseNumber value="abc" />
</c:catch>

<c:if test="${not empty erro}">
  Erro: ${erro.message}
</c:if>
```

**Resultado:** a página não quebra. A mensagem do erro é exibida.

> Use só para casos pontuais. Erros de negócio devem ser tratados no Java, e erros gerais com uma página de erro configurada no `web.xml` (`<error-page>`).

---

## 13. Mini projeto: lista de tarefas com sessão

Junta tudo: sessão, listas, condicionais, `c:url`, flash e PRG.

### Model

```java
public class Tarefa {
    private final int id;
    private final String titulo;
    private boolean concluida;

    public Tarefa(int id, String titulo) { this.id = id; this.titulo = titulo; }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public boolean isConcluida() { return concluida; }   // boolean usa "is"
    public void alternar() { concluida = !concluida; }
}
```

### Servlet

```java
@WebServlet("/tarefas")
public class TarefaServlet extends HttpServlet {

    @SuppressWarnings("unchecked")
    private List<Tarefa> tarefasDaSessao(HttpServletRequest req) {
        HttpSession s = req.getSession();
        List<Tarefa> lista = (List<Tarefa>) s.getAttribute("tarefas");
        if (lista == null) {
            lista = new ArrayList<>();
            s.setAttribute("tarefas", lista);
        }
        return lista;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        List<Tarefa> lista = tarefasDaSessao(req);
        req.setAttribute("pendentes", lista.stream().filter(t -> !t.isConcluida()).count());
        req.getRequestDispatcher("/WEB-INF/views/tarefas.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        List<Tarefa> lista = tarefasDaSessao(req);
        String acao = req.getParameter("acao");

        switch (acao) {
            case "adicionar" -> {
                String titulo = req.getParameter("titulo");
                if (titulo != null && !titulo.isBlank()) {
                    lista.add(new Tarefa(lista.size() + 1, titulo.trim()));
                    req.getSession().setAttribute("flash", "Tarefa adicionada!");
                }
            }
            case "alternar" -> {
                int id = Integer.parseInt(req.getParameter("id"));
                lista.stream().filter(t -> t.getId() == id).findFirst().ifPresent(Tarefa::alternar);
            }
            case "limpar" -> {
                lista.removeIf(Tarefa::isConcluida);
                req.getSession().setAttribute("flash", "Concluídas removidas.");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/tarefas");   // PRG
    }
}
```

### View (`/WEB-INF/views/tarefas.jsp`)

```jsp
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:url var="acaoUrl" value="/tarefas" />

<html>
<body>
  <h1>Minhas tarefas</h1>

  <%-- Mensagem flash --%>
  <c:if test="${not empty sessionScope.flash}">
    <p style="color:green"><c:out value="${sessionScope.flash}"/></p>
    <c:remove var="flash" scope="session"/>
  </c:if>

  <%-- Adicionar --%>
  <form method="post" action="${acaoUrl}">
    <input type="hidden" name="acao" value="adicionar">
    <input name="titulo" placeholder="Nova tarefa" required>
    <button>Adicionar</button>
  </form>

  <%-- Lista --%>
  <c:choose>
    <c:when test="${empty sessionScope.tarefas}">
      <p>Nenhuma tarefa ainda.</p>
    </c:when>
    <c:otherwise>
      <p>${pendentes} pendente(s) de ${fn:length(sessionScope.tarefas)}</p>
      <ul>
        <c:forEach var="t" items="${sessionScope.tarefas}" varStatus="s">
          <li>
            ${s.count}.
            <span style="${t.concluida ? 'text-decoration:line-through' : ''}">
              <c:out value="${t.titulo}"/>
            </span>
            <form method="post" action="${acaoUrl}" style="display:inline">
              <input type="hidden" name="acao" value="alternar">
              <input type="hidden" name="id" value="${t.id}">
              <button>${t.concluida ? 'Desfazer' : 'Concluir'}</button>
            </form>
          </li>
        </c:forEach>
      </ul>

      <c:if test="${pendentes lt fn:length(sessionScope.tarefas)}">
        <form method="post" action="${acaoUrl}">
          <input type="hidden" name="acao" value="limpar">
          <button>Remover concluídas</button>
        </form>
      </c:if>
    </c:otherwise>
  </c:choose>
</body>
</html>
```

**Resultado:** a lista persiste enquanto a sessão existir (mesmo com F5 ou trocando de página). Cada usuário/navegador tem a sua lista. O botão "Remover concluídas" só aparece quando há alguma concluída.

**Desafios para praticar:**

1. Adicionar filtro por URL: `?filtro=pendentes|concluidas|todas`.
2. Mostrar a data de criação formatada com `fmt`.
3. Criar um `Filter` que exija login para acessar `/tarefas`.
4. Trocar a sessão por um DAO com banco de dados (o JSP não deve mudar nada).

---

## 14. Erros comuns e boas práticas

### Erros comuns

| Sintoma | Causa provável |
|---|---|
| Tags `<c:...>` aparecem no HTML final | taglib não declarada ou dependência faltando |
| `${...}` aparece literalmente na tela | EL desativada (`isELIgnored="true"` ou `web.xml` muito antigo) |
| `PropertyNotFoundException` | falta o getter (ou o nome está errado: `${p.Nome}` em vez de `${p.nome}`) |
| Valor aparece vazio sem erro | atributo com nome errado ou no escopo errado |
| `boolean` não funciona | o getter precisa ser `isAtivo()` ou `getAtivo()` |
| Mensagem some depois de salvar | usou `request` + `sendRedirect`. Use flash na sessão |
| `fmt:formatDate` dá erro | passou `LocalDate`/`LocalDateTime` |
| Link quebra em produção | URL sem context path. Use `<c:url>` |
| Mistura de javax e jakarta | URI da taglib incompatível com a versão do servidor |

### Boas práticas

- **Zero scriptlets.** Se precisa de `<% %>`, a lógica está no lugar errado.
- **JSP só exibe.** Filtros, cálculos e regras de negócio ficam no Servlet/Service.
- **`<c:out>` para dados do usuário**, sempre (proteção contra XSS).
- **Menor escopo possível:** request > session > application.
- **Sempre trate lista vazia** com `empty`.
- **JSPs dentro de `/WEB-INF/`** para forçar a passagem pelo controller.
- **Nunca use a tag `sql:`.** Banco de dados se acessa no DAO/Repository.
- **Segurança no servidor**, não só escondendo botões com `<c:if>`.
- **Padrão PRG** após formulários POST.

---

## 15. Cola rápida

```jsp
<%-- Imprimir --%>
${valor}                          <c:out value="${valor}" default="-"/>

<%-- Variáveis --%>
<c:set var="x" value="${...}" scope="page|request|session|application"/>
<c:remove var="x" scope="session"/>

<%-- Condição --%>
<c:if test="${cond}">...</c:if>
<c:choose>
  <c:when test="${a}">...</c:when>
  <c:otherwise>...</c:otherwise>
</c:choose>

<%-- Loops --%>
<c:forEach var="i" items="${lista}" varStatus="s">${s.count} ${i}</c:forEach>
<c:forEach var="n" begin="1" end="10" step="1">${n}</c:forEach>
<c:forEach var="e" items="${mapa}">${e.key}=${e.value}</c:forEach>

<%-- URL --%>
<c:url var="u" value="/rota"><c:param name="id" value="${id}"/></c:url>

<%-- Formatação --%>
<fmt:setLocale value="pt_BR"/>
<fmt:formatNumber value="${preco}" type="currency"/>
<fmt:formatDate value="${data}" pattern="dd/MM/yyyy"/>

<%-- Funções --%>
${fn:length(lista)}  ${fn:toUpperCase(s)}  ${fn:contains(s, 'x')}

<%-- Testes úteis --%>
${empty x}  ${not empty x}  ${a eq b}  ${n gt 0 ? 'sim' : 'não'}
```
