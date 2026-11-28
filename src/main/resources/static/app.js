const state = { clients: [], products: [], employees: [], orders: [] };
const titles = { overview: "Visão geral", orders: "Encomendas", clients: "Clientes", products: "Produtos", team: "Equipe" };
const statusNames = {
  RASCUNHO: "Rascunho", PENDENTE: "Pendente", EM_PRODUCAO: "Em produção",
  PRONTO: "Pronta", ENTREGUE: "Entregue", CANCELADA: "Cancelada"
};
const sectorNames = { ATENDIMENTO: "Atendimento", PRODUCAO: "Produção", ADMINISTRACAO: "Administração", ENTREGA: "Entrega" };
const money = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });
const date = new Intl.DateTimeFormat("pt-BR", { dateStyle: "medium", timeZone: "UTC" });
const dialog = document.querySelector("#editor-dialog");
const form = document.querySelector("#editor-form");
const notice = document.querySelector("#notice");
let submitEditor = null;
let noticeTimer;

function escapeHtml(value) {
  return String(value ?? "").replace(/[&<>"']/g, character => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[character]);
}

function showNotice(message, isError = false) {
  notice.textContent = message;
  notice.classList.toggle("error", isError);
  notice.hidden = false;
  window.clearTimeout(noticeTimer);
  noticeTimer = window.setTimeout(() => { notice.hidden = true; }, 5500);
}

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) }
  });
  const contentType = response.headers.get("content-type") || "";
  const body = contentType.includes("json") ? await response.json() : null;
  if (!response.ok) {
    const validation = body?.erros ? Object.values(body.erros).join(" · ") : "";
    throw new Error(validation || body?.detail || body?.message || `Falha na requisição (${response.status})`);
  }
  return body;
}

function pageContent(page) {
  return Array.isArray(page) ? page : (page?.content || []);
}

async function loadData() {
  document.querySelector("#last-updated").textContent = "Atualizando...";
  try {
    const [clients, products, employees, orders] = await Promise.all([
      api("/clientes?size=100&sort=id,desc"),
      api("/produtos?size=100&sort=id,desc"),
      api("/funcionarios?size=100&sort=id,desc"),
      api("/encomendas?size=100&sort=id,desc")
    ]);
    state.clients = pageContent(clients);
    state.products = pageContent(products);
    state.employees = pageContent(employees);
    state.orders = pageContent(orders);
    render();
    document.querySelector("#last-updated").textContent =
      `Atualizado às ${new Intl.DateTimeFormat("pt-BR", { timeStyle: "short" }).format(new Date())}`;
  } catch (error) {
    document.querySelector("#last-updated").textContent = "Não foi possível carregar";
    showNotice(error.message, true);
  }
}

function formatDate(value) {
  if (!value) return "Sem prazo";
  const parsed = new Date(`${value}T00:00:00Z`);
  return Number.isNaN(parsed.getTime()) ? "—" : date.format(parsed);
}

function badge(status) {
  return `<span class="status-pill status-${escapeHtml(status)}">${escapeHtml(statusNames[status] || status)}</span>`;
}

function orderCells(order, compact = false) {
  const number = String(order.id).padStart(4, "0");
  return `<td><span class="cell-primary">#${number}</span><span class="cell-secondary">${order.quantidadeItens} ${order.quantidadeItens === 1 ? "item" : "itens"}</span></td>
    <td>${escapeHtml(order.clienteNome || "Cliente")}</td>
    <td>${escapeHtml(formatDate(order.dataEntregaPrevista))}</td>
    <td><span class="cell-primary">${money.format(order.valorTotal || 0)}</span><span class="cell-secondary">Saldo ${money.format(order.saldoPendente || 0)}</span></td>
    <td>${badge(order.status)}</td>${compact ? "" : `<td>${actionButtons(order)}</td>`}`;
}

function actionButtons(order) {
  const id = Number(order.id);
  const buttons = [];
  if (order.status === "RASCUNHO") {
    buttons.push(`<button class="small-button" data-action="configure" data-id="${id}">Configurar</button>`);
    buttons.push(`<button class="small-button" data-action="confirm" data-id="${id}">Confirmar</button>`);
  }
  if (["PENDENTE", "EM_PRODUCAO", "PRONTO"].includes(order.status) && Number(order.saldoPendente) > 0) {
    buttons.push(`<button class="small-button" data-action="payment" data-id="${id}">Pagamento</button>`);
  }
  if (order.status === "PENDENTE") buttons.push(`<button class="small-button" data-action="start" data-id="${id}">Iniciar</button>`);
  if (order.status === "EM_PRODUCAO") buttons.push(`<button class="small-button" data-action="ready" data-id="${id}">Marcar pronta</button>`);
  if (order.status === "PRONTO") buttons.push(`<button class="small-button" data-action="deliver" data-id="${id}">Entregar</button>`);
  if (!["ENTREGUE", "CANCELADA"].includes(order.status)) buttons.push(`<button class="small-button" data-action="cancel" data-id="${id}">Cancelar</button>`);
  const extra = [];
  if (!["ENTREGUE", "CANCELADA"].includes(order.status)) {
    extra.push(`<button class="small-button" data-action="specification" data-id="${id}">Alterar especificação</button>`);
    extra.push(`<button class="small-button" data-action="attachment" data-id="${id}">Anexar referência</button>`);
  }
  if (["RASCUNHO", "PENDENTE"].includes(order.status)) {
    extra.push(`<button class="small-button" data-action="signal" data-id="${id}">Ajustar sinal</button>`);
  }
  if (["PENDENTE", "EM_PRODUCAO"].includes(order.status)) {
    extra.push(`<button class="small-button" data-action="assign" data-id="${id}">Designar produção</button>`);
  }
  if (order.status === "EM_PRODUCAO") {
    extra.push(`<button class="small-button" data-action="revision" data-id="${id}">Confirmar leitura da ficha</button>`);
  }
  if (extra.length) buttons.push(`<details class="row-more"><summary class="small-button">Mais ▾</summary><div class="row-more-menu">${extra.join("")}</div></details>`);
  return `<div class="row-actions">${buttons.join("") || '<span class="cell-secondary">Sem ações</span>'}</div>`;
}

function renderOrders() {
  const filter = document.querySelector("#order-filter").value;
  const visible = state.orders.filter(order => !filter || order.status === filter);
  document.querySelector("#orders-table").innerHTML = visible.map(order => `<tr>${orderCells(order)}</tr>`).join("");
  document.querySelector("#orders-empty").hidden = visible.length > 0;
  const recent = [...state.orders].slice(0, 5);
  document.querySelector("#recent-orders").innerHTML = recent.map(order => `<tr>${orderCells(order, true)}</tr>`).join("");
  document.querySelector("#recent-empty").hidden = recent.length > 0;
  const active = state.orders.filter(order => !["ENTREGUE", "CANCELADA"].includes(order.status));
  document.querySelector("#stat-active").textContent = active.length;
  document.querySelector("#stat-pending").textContent = state.orders.filter(order => order.status === "PENDENTE").length;
  document.querySelector("#stat-ready").textContent = state.orders.filter(order => order.status === "PRONTO").length;
  document.querySelector("#stat-balance").textContent = money.format(
    active.reduce((sum, order) => sum + Number(order.saldoPendente || 0), 0)
  );
}

function render() {
  renderOrders();
  document.querySelector("#clients-table").innerHTML = state.clients.map(client => `<tr>
    <td><span class="cell-primary">${escapeHtml(client.nome)}</span><span class="cell-secondary">${escapeHtml(client.documento || "Sem documento")}</span></td>
    <td>${client.tipo === "PESSOA_JURIDICA" ? "Pessoa jurídica" : "Pessoa física"}</td>
    <td>${escapeHtml(client.telefone || "—")}</td><td>${escapeHtml(client.email || "—")}</td>
    <td>${escapeHtml(client.dataCadastro ? new Intl.DateTimeFormat("pt-BR").format(new Date(client.dataCadastro)) : "—")}</td>
    <td><button class="small-button" data-record-action="client-contact" data-id="${Number(client.id)}">Editar contato</button></td>
  </tr>`).join("");
  document.querySelector("#clients-empty").hidden = state.clients.length > 0;
  document.querySelector("#products-table").innerHTML = state.products.map(product => `<tr>
    <td><span class="cell-primary">${escapeHtml(product.nome)}</span></td><td>${escapeHtml(product.descricao || "—")}</td>
    <td>${money.format(product.precoBase || 0)}</td><td>${product.pontosCapacidade} pontos</td>
    <td>${product.ativo ? '<span class="status-pill status-PRONTO">Ativo</span>' : '<span class="status-pill status-CANCELADA">Inativo</span>'}</td>
    <td><div class="row-actions"><button class="small-button" data-record-action="product-price" data-id="${Number(product.id)}">Reajustar</button>
      <button class="small-button" data-record-action="product-toggle" data-id="${Number(product.id)}">${product.ativo ? "Desativar" : "Reativar"}</button></div></td>
  </tr>`).join("");
  document.querySelector("#products-empty").hidden = state.products.length > 0;
  document.querySelector("#team-table").innerHTML = state.employees.map(employee => `<tr>
    <td><span class="cell-primary">${escapeHtml(employee.nome)}</span></td>
    <td>${escapeHtml(sectorNames[employee.setor] || employee.setor)}</td>
    <td>${employee.ativo ? '<span class="status-pill status-PRONTO">Ativo</span>' : '<span class="status-pill status-CANCELADA">Inativo</span>'}</td>
    <td><div class="row-actions"><button class="small-button" data-record-action="employee-sector" data-id="${Number(employee.id)}">Transferir setor</button>
      <button class="small-button" data-record-action="employee-toggle" data-id="${Number(employee.id)}">${employee.ativo ? "Desativar" : "Reativar"}</button></div></td>
  </tr>`).join("");
  document.querySelector("#team-empty").hidden = state.employees.length > 0;
}

function activeEmployees() {
  return state.employees.filter(employee => employee.ativo);
}

function options(items, label) {
  return items.map(item => `<option value="${Number(item.id)}">${escapeHtml(label(item))}</option>`).join("");
}

function field(label, name, input, full = false) {
  return `<label class="field${full ? " full" : ""}">${label}${input.replace("class=\"control\"", `class="control" name="${name}"`)}</label>`;
}

function input(name, type = "text", extra = "") {
  return `<input class="control" type="${type}" ${extra}>`;
}

function select(name, optionHtml, placeholder = "Selecione...") {
  return `<select class="control" required><option value="">${placeholder}</option>${optionHtml}</select>`;
}

function openEditor(title, fields, onSubmit, submitLabel = "Salvar") {
  document.querySelector("#editor-title").textContent = title;
  document.querySelector("#editor-fields").innerHTML = fields;
  document.querySelector("#editor-submit").textContent = submitLabel;
  submitEditor = onSubmit;
  form.reset();
  dialog.showModal();
}

function todayISO() {
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  return local.toISOString().slice(0, 10);
}

function openNew(kind) {
  if (kind === "client") {
    openEditor("Novo cliente",
      field("Nome completo", "nome", input("nome", "text", 'required maxlength="120"'), true) +
      field("Tipo de cliente", "tipo", select("tipo", '<option value="PESSOA_FISICA">Pessoa física</option><option value="PESSOA_JURIDICA">Pessoa jurídica</option>')) +
      field("Telefone", "telefone", input("telefone", "tel", 'maxlength="20"')) +
      field("E-mail", "email", input("email", "email", 'maxlength="120"')) +
      field("CPF / CNPJ", "documento", input("documento", "text", 'maxlength="18"')),
      data => api("/clientes", { method: "POST", body: JSON.stringify(Object.fromEntries(data)) }));
  } else if (kind === "product") {
    openEditor("Novo produto",
      field("Nome", "nome", input("nome", "text", 'required maxlength="120"')) +
      field("Preço base (R$)", "precoBase", input("precoBase", "number", 'required min="0.01" step="0.01"')) +
      field("Pontos de capacidade", "pontosCapacidade", input("pontosCapacidade", "number", 'required min="1" step="1"')) +
      field("Descrição", "descricao", `<textarea class="control" maxlength="500"></textarea>`, true),
      data => api("/produtos", { method: "POST", body: JSON.stringify({
        ...Object.fromEntries(data), precoBase: Number(data.get("precoBase")),
        pontosCapacidade: Number(data.get("pontosCapacidade"))
      }) }));
  } else if (kind === "employee") {
    openEditor("Novo integrante",
      field("Nome", "nome", input("nome", "text", 'required maxlength="120"'), true) +
      field("Setor", "setor", select("setor", Object.entries(sectorNames).map(([key, value]) => `<option value="${key}">${value}</option>`).join("")), true),
      data => api("/funcionarios", { method: "POST", body: JSON.stringify(Object.fromEntries(data)) }));
  } else if (kind === "order") {
    if (!state.clients.length || !activeEmployees().length) {
      showNotice("Cadastre pelo menos um cliente e um integrante ativo antes de abrir uma encomenda.", true);
      return;
    }
    const attendants = activeEmployees().filter(item => item.setor === "ATENDIMENTO" || item.setor === "ADMINISTRACAO");
    openEditor("Abrir encomenda",
      field("Cliente", "clienteId", select("clienteId", options(state.clients, client => client.nome)), true) +
      field("Atendente responsável", "atendenteId", select("atendenteId", options(attendants.length ? attendants : activeEmployees(), person => person.nome)), true) +
      field("Canal de atendimento", "canalOrigem", select("canalOrigem", '<option value="WHATSAPP">WhatsApp</option><option value="INSTAGRAM">Instagram</option><option value="PRESENCIAL">Presencial</option>')) +
      field("Ocasião", "ocasiao", select("ocasiao", '<option value="ANIVERSARIO">Aniversário</option><option value="CASAMENTO">Casamento</option><option value="CORPORATIVO">Corporativo</option><option value="COMEMORACAO">Comemoração</option><option value="OUTRA">Outra</option>')) +
      field("Especificação inicial", "especificacaoInicial", `<textarea class="control" required maxlength="1000"></textarea>`, true),
      data => api("/encomendas", { method: "POST", body: JSON.stringify({
        ...Object.fromEntries(data), clienteId: Number(data.get("clienteId")), atendenteId: Number(data.get("atendenteId"))
      }) }), "Criar rascunho");
  } else if (kind === "configure") {
    const employees = activeEmployees();
    if (!state.products.some(product => product.ativo) || !employees.length) {
      showNotice("Cadastre um produto ativo e um integrante antes de configurar a encomenda.", true);
      return;
    }
    openEditor("Configurar itens e prazo",
      field("Produto", "produtoId", select("produtoId", options(state.products.filter(product => product.ativo), product => `${product.nome} · ${money.format(product.precoBase)}`)), true) +
      field("Quantidade", "quantidade", input("quantidade", "number", 'required min="1" step="1" value="1"')) +
      field("Capacidade diária", "capacidadeMaxima", input("capacidadeMaxima", "number", 'required min="1" step="1" value="100"')) +
      field("Personalização", "personalizacao", `<textarea class="control" maxlength="1000"></textarea>`, true) +
      field("Data de entrega", "dataEntrega", input("dataEntrega", "date", `required min="${todayISO()}"`), true) +
      field("Responsável", "responsavelId", select("responsavelId", options(employees, person => person.nome)), true),
      (data, editorForm) => {
        const orderId = editorForm.dataset.orderId;
        return api(`/encomendas/${orderId}/configuracao-inicial`, { method: "POST", body: JSON.stringify({
          produtoId: Number(data.get("produtoId")), quantidade: Number(data.get("quantidade")),
          personalizacao: data.get("personalizacao"), dataEntrega: data.get("dataEntrega"),
          capacidadeMaxima: Number(data.get("capacidadeMaxima")), responsavelId: Number(data.get("responsavelId"))
        }) });
      }, "Salvar configuração");
  }
}

function openOrderAction(action, id) {
  const order = state.orders.find(item => Number(item.id) === Number(id));
  if (!order) return;
  if (action === "configure") {
    openNew("configure");
    form.dataset.orderId = String(id);
    return;
  }
  const active = activeEmployees();
  const employeeSelect = field("Responsável", "funcionarioId", select("funcionarioId", options(active, person => person.nome)), true);
  if (action === "specification") {
    openEditor(`Atualizar ficha · #${String(id).padStart(4, "0")}`,
      field("Nova especificação", "especificacao", `<textarea class="control" required maxlength="1000"></textarea>`, true) +
      field("Responsável", "responsavelId", select("responsavelId", options(active, person => person.nome)), true),
      data => api(`/encomendas/${id}/especificacao`, { method: "PATCH", body: JSON.stringify({
        especificacao: data.get("especificacao"), responsavelId: Number(data.get("responsavelId"))
      }) }), "Salvar nova versão");
    return;
  }
  if (action === "attachment") {
    openEditor(`Anexar referência · #${String(id).padStart(4, "0")}`,
      field("Nome do arquivo", "nomeArquivo", input("nomeArquivo", "text", 'required maxlength="120"'), true) +
      field("URL do arquivo", "url", input("url", "url", 'required maxlength="1000"'), true) +
      field("Responsável", "responsavelId", select("responsavelId", options(active, person => person.nome)), true),
      data => api(`/encomendas/${id}/anexos`, { method: "POST", body: JSON.stringify({
        nomeArquivo: data.get("nomeArquivo"), url: data.get("url"),
        responsavelId: Number(data.get("responsavelId"))
      }) }), "Anexar arquivo");
    return;
  }
  if (action === "signal") {
    const admins = active.filter(person => person.setor === "ADMINISTRACAO");
    if (!admins.length) {
      showNotice("Cadastre ou ative um integrante da administração para ajustar o sinal.", true);
      return;
    }
    openEditor(`Ajustar sinal · #${String(id).padStart(4, "0")}`,
      field("Percentual exigido", "percentual", input("percentual", "number", 'required min="0" max="100" step="0.01" value="50"')) +
      field("Responsável (administração)", "responsavelId", select("responsavelId", options(admins, person => person.nome)), true),
      data => api(`/encomendas/${id}/percentual-sinal`, { method: "PATCH", body: JSON.stringify({
        percentual: Number(data.get("percentual")), responsavelId: Number(data.get("responsavelId"))
      }) }), "Atualizar percentual");
    return;
  }
  if (action === "assign") {
    const operators = active.filter(person => person.setor === "PRODUCAO");
    if (!operators.length) {
      showNotice("Cadastre ou transfira um integrante para o setor de produção.", true);
      return;
    }
    openEditor(`Designar produção · #${String(id).padStart(4, "0")}`,
      field("Operador", "operadorId", select("operadorId", options(operators, person => person.nome)), true) +
      field("Responsável pela designação", "responsavelId", select("responsavelId", options(active, person => person.nome)), true),
      data => api(`/encomendas/${id}/equipe`, { method: "POST", body: JSON.stringify({
        operadorId: Number(data.get("operadorId")), responsavelId: Number(data.get("responsavelId"))
      }) }), "Designar");
    return;
  }
  if (action === "revision") {
    const operators = active.filter(person => person.setor === "PRODUCAO");
    if (!operators.length) {
      showNotice("Cadastre ou transfira um integrante para o setor de produção.", true);
      return;
    }
    openEditor(`Confirmar leitura · #${String(id).padStart(4, "0")}`,
      field("Operador de produção", "funcionarioId", select("funcionarioId", options(operators, person => person.nome)), true),
      data => api(`/encomendas/${id}/confirmar-revisao`, { method: "POST", body: JSON.stringify({
        funcionarioId: Number(data.get("funcionarioId"))
      }) }), "Confirmar leitura");
    return;
  }
  if (action === "payment") {
    openEditor(`Registrar pagamento · #${String(id).padStart(4, "0")}`,
      field("Valor (R$)", "valor", input("valor", "number", `required min="0.01" max="${Number(order.saldoPendente)}" step="0.01" value="${Number(order.saldoPendente).toFixed(2)}"`)) +
      field("Forma de pagamento", "forma", select("forma", '<option value="PIX">Pix</option><option value="DINHEIRO">Dinheiro</option><option value="CARTAO_CREDITO">Cartão de crédito</option><option value="CARTAO_DEBITO">Cartão de débito</option><option value="TRANSFERENCIA">Transferência</option>')) +
      field("Recebido por", "recebidoPorId", select("recebidoPorId", options(active, person => person.nome)), true),
      data => api(`/encomendas/${id}/pagamentos`, { method: "POST", body: JSON.stringify({
        valor: Number(data.get("valor")), forma: data.get("forma"), recebidoPorId: Number(data.get("recebidoPorId"))
      }) }), "Registrar pagamento");
    return;
  }
  if (action === "cancel") {
    openEditor(`Cancelar encomenda · #${String(id).padStart(4, "0")}`,
      field("Motivo do cancelamento", "motivo", `<textarea class="control" required maxlength="500"></textarea>`, true) +
      field("Responsável", "responsavelId", select("responsavelId", options(active, person => person.nome)), true),
      data => api(`/encomendas/${id}/cancelar`, { method: "POST", body: JSON.stringify({
        motivo: data.get("motivo"), responsavelId: Number(data.get("responsavelId"))
      }) }), "Confirmar cancelamento");
    return;
  }
  const actions = {
    confirm: ["confirmar", "Confirmar encomenda"],
    start: ["iniciar-producao", "Iniciar produção"],
    ready: ["pronta", "Marcar como pronta"],
    deliver: ["entrega", "Registrar entrega"]
  };
  const [endpoint, label] = actions[action] || [];
  if (!endpoint) return;
  openEditor(`${label} · #${String(id).padStart(4, "0")}`, employeeSelect,
    data => api(`/encomendas/${id}/${endpoint}`, { method: "POST", body: JSON.stringify({
      funcionarioId: Number(data.get("funcionarioId"))
    }) }), label);
}

function openRecordAction(action, id) {
  const recordId = Number(id);
  if (action === "client-contact") {
    const client = state.clients.find(item => Number(item.id) === recordId);
    if (!client) return;
    openEditor(`Contato de ${client.nome}`,
      field("Telefone", "telefone", input("telefone", "tel", `maxlength="20" value="${escapeHtml(client.telefone || "")}"`)) +
      field("E-mail", "email", input("email", "email", `maxlength="120" value="${escapeHtml(client.email || "")}"`), true),
      data => api(`/clientes/${recordId}/contato`, { method: "PATCH", body: JSON.stringify({
        telefone: data.get("telefone"), email: data.get("email")
      }) }), "Salvar contato");
  } else if (action === "product-price") {
    const product = state.products.find(item => Number(item.id) === recordId);
    if (!product) return;
    openEditor(`Preço de ${product.nome}`,
      field("Novo preço base (R$)", "novoPreco", input("novoPreco", "number", `required min="0.01" step="0.01" value="${Number(product.precoBase).toFixed(2)}"`), true),
      data => api(`/produtos/${recordId}/preco`, { method: "PATCH", body: JSON.stringify({
        novoPreco: Number(data.get("novoPreco"))
      }) }), "Atualizar preço");
  } else if (action === "employee-sector") {
    const employee = state.employees.find(item => Number(item.id) === recordId);
    if (!employee) return;
    openEditor(`Setor de ${employee.nome}`,
      field("Novo setor", "novoSetor", select("novoSetor", Object.entries(sectorNames)
        .map(([key, value]) => `<option value="${key}"${employee.setor === key ? " selected" : ""}>${value}</option>`).join("")), true),
      data => api(`/funcionarios/${recordId}/setor`, { method: "PATCH", body: JSON.stringify({
        novoSetor: data.get("novoSetor")
      }) }), "Transferir");
  } else if (action === "product-toggle" || action === "employee-toggle") {
    const isProduct = action === "product-toggle";
    const record = (isProduct ? state.products : state.employees).find(item => Number(item.id) === recordId);
    if (!record) return;
    const actionName = record.ativo ? "desativar" : "reativar";
    api(`/${isProduct ? "produtos" : "funcionarios"}/${recordId}/${actionName}`, { method: "PATCH" })
      .then(async () => {
        const statusText = actionName === "desativar" ? "desativado" : "reativado";
        showNotice(`${isProduct ? "Produto" : "Integrante"} ${statusText}.`);
        await loadData();
      })
      .catch(error => showNotice(error.message, true));
  }
}

document.querySelectorAll(".nav-link, [data-view]").forEach(button => button.addEventListener("click", () => {
  const view = button.dataset.view;
  document.querySelectorAll(".view").forEach(section => section.classList.toggle("active", section.id === `view-${view}`));
  document.querySelectorAll(".nav-link").forEach(link => link.classList.toggle("active", link.dataset.view === view));
  document.querySelector("#page-title").textContent = titles[view] || titles.overview;
}));

document.addEventListener("click", event => {
  const openButton = event.target.closest("[data-open]");
  if (openButton) openNew(openButton.dataset.open);
  const recordButton = event.target.closest("[data-record-action]");
  if (recordButton) openRecordAction(recordButton.dataset.recordAction, recordButton.dataset.id);
  const actionButton = event.target.closest("[data-action]");
  if (actionButton) {
    const menu = actionButton.closest("details");
    if (menu) menu.open = false;
    openOrderAction(actionButton.dataset.action, actionButton.dataset.id);
  }
});

document.querySelector("#order-filter").addEventListener("change", renderOrders);
document.querySelector("#refresh-button").addEventListener("click", loadData);
document.querySelector("#editor-close").addEventListener("click", () => dialog.close());
document.querySelector("#editor-cancel").addEventListener("click", () => dialog.close());
form.addEventListener("submit", async event => {
  event.preventDefault();
  if (!submitEditor) return;
  const submitButton = document.querySelector("#editor-submit");
  submitButton.disabled = true;
  submitButton.textContent = "Salvando...";
  try {
    await submitEditor(new FormData(form), form);
    dialog.close();
    form.removeAttribute("data-order-id");
    showNotice("Alterações salvas com sucesso.");
    await loadData();
  } catch (error) {
    showNotice(error.message, true);
  } finally {
    submitButton.disabled = false;
    submitButton.textContent = "Salvar";
  }
});

document.querySelector("#today-label").textContent = new Intl.DateTimeFormat("pt-BR", {
  weekday: "long", day: "numeric", month: "long"
}).format(new Date()).toLocaleUpperCase("pt-BR");
loadData();
