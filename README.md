## 1. Problema Solucionado

O aplicativo de Lista de Compras foi desenvolvido para solucionar problemas relacionados à falta de organização e planejamento das compras do dia a dia, como o esquecimento de produtos, a dificuldade de controlar as quantidades necessárias e a perda de listas feitas em papel. A aplicação centraliza essas informações em um único lugar, permitindo cadastrar produtos com nome, quantidade, unidade de medida, categoria e preço unitário. Também facilita a localização dos itens por meio da pesquisa por nome ou categoria e permite acompanhar quais produtos já foram comprados.

Além disso, o aplicativo ajuda no planejamento financeiro ao calcular o total estimado da compra com base na quantidade e no preço unitário de cada produto. Para trazer mais praticidade, a lista pode ser compartilhada pelo WhatsApp ou impressa em um relatório que inclui os preços e o total estimado. Dessa forma, a aplicação contribui para a economia de tempo, a redução de esquecimentos e uma melhor organização das compras.

##2. Telas
**Tela principal — Meus Produtos: **É a primeira tela exibida ao abrir o aplicativo. Nela, os produtos aparecem com nome, quantidade, unidade de medida, categoria, preço unitário e a opção de marcar cada item como comprado. A tela também mostra o número de produtos, quantos já foram comprados e o total estimado da lista. O usuário pode pesquisar por nome ou categoria, excluir um item após confirmação, compartilhar a lista pelo WhatsApp e imprimir um relatório. Para adicionar um produto, toca no botão +; para editar, toca no produto desejado.

**Tela de cadastro e edição: **Essa tela é usada tanto para incluir um novo produto quanto para alterar um produto existente. No cadastro, os campos aparecem vazios; na edição, são preenchidos com as informações já salvas. O usuário informa nome, quantidade, unidade de medida, categoria e preço unitário. Ao tocar em Salvar, o aplicativo verifica se os dados são válidos e registra as informações. Também é possível tocar em Cancelar para sair sem salvar. Nos dois casos, o usuário retorna à tela principal, onde pode visualizar a lista atualizada.

##3. Fluxo de Telas 

Abrir aplicativo
       ↓
Tela principal — Meus Produtos
       ├── Botão + ─────────────→ Novo Produto
       │                              ├── Salvar → Tela principal (lista atualizada)
       │                              └── Cancelar/Voltar → Tela principal
       │
       ├── Tocar em um produto ─→ Editar Produto
       │                              ├── Salvar → Tela principal (lista atualizada)
       │                              └── Cancelar/Voltar → Tela principal
       │
       ├── Marcar Comprado ──────→ Atualiza o item na própria tela
       ├── Excluir ──────────────→ Confirmação → Exclui ou cancela
       ├── Imprimir ─────────────→ Interface de impressão do Android
       └── WhatsApp ─────────────→ WhatsApp para compartilhar a lista


##4. Especificações técnicas e arquitetura
- Plataforma: aplicativo Android desenvolvido em Kotlin, com interfaces definidas em arquivos XML.
- Versões do Android: minSdk 26 (Android 8.0), targetSdk 37 e compileSdk 37.
- Organização do código: o pacote model contém a classe Produto; data reúne o acesso ao banco; ui contém os adaptadores e listeners da lista. As Activities controlam as telas principal e de cadastro.
- Persistência: os produtos são armazenados localmente em SQLite. A interface ProdutoDAO define as operações de listar, buscar, inserir, atualizar e excluir; ProdutoDAOSQLite implementa essas operações, enquanto BancoHelper cria e atualiza o banco.
- Interface: a lista de produtos utiliza RecyclerView, com componentes AndroidX e Material Design.