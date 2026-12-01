# Guia do aplicativo Lista de Compras

**Para quem está começando:** este guia explica o programa sem mostrar trechos de código. Os nomes de arquivos e funções servem para você encontrá-los no projeto. As seções 1 a 5 dão uma visão geral; as seções seguintes aprofundam o funcionamento passo a passo, inclusive os limites atuais, a execução do projeto e as perguntas de uma apresentação técnica. Por ser Markdown, o documento não tem um número fixo de páginas.

### Como estudar este guia

Leia primeiro as seções 1 a 5 para conhecer o mapa do projeto. Depois abra cada arquivo no Android Studio enquanto estuda as seções 6 a 15. Não é necessário memorizar instruções: tente explicar **quem recebe a ação, onde os dados são salvos e como a tela mostra o resultado**. Os nomes entre crases identificam arquivos, funções ou elementos da interface, não são trechos de código para copiar.

## 1. O que o aplicativo faz e como ele se organiza

O aplicativo permite **cadastrar, listar, editar, marcar como comprado e excluir produtos**. Cada produto tem nome, quantidade, unidade de medida e categoria. É possível preparar uma mensagem com a lista e abri-la no WhatsApp para que a pessoa escolha com quem compartilhar. O envio **não acontece automaticamente**.

Os produtos ficam em um **banco SQLite no aparelho**. Portanto, continuam lá quando o aplicativo é fechado, mas o projeto não implementa conta, servidor nem sincronização entre aparelhos.

### A ideia por trás das partes

Pense no programa como uma pequena equipe:

1. **Tela (Activity):** recebe os toques e decide o que fazer.
2. **Modelo (`Produto`):** representa um produto e suas informações.
3. **Adaptador (Adapter):** transforma cada produto em um cartão na lista.
4. **DAO:** consulta ou altera os produtos guardados no banco.
5. **Arquivos XML:** definem aparência, textos, ícones e configurações Android.

O caminho mais comum é: **toque → tela recebe o evento → DAO acessa o banco → tela lê os dados atualizados → adaptador mostra os cartões**.

### Arquivos de configuração

| Arquivo | Para que serve |
| --- | --- |
| `settings.gradle.kts` | Dá nome ao projeto, inclui o módulo `app` e define os repositórios de plugins e bibliotecas. |
| `build.gradle.kts` | Configuração geral do plugin Android, que pode ser usada pelos módulos. |
| `app/build.gradle.kts` | Configura o aplicativo: identificador, versões do Android, opções de compilação e bibliotecas usadas. |
| `gradle/libs.versions.toml` | Centraliza as versões e os nomes das bibliotecas e do plugin Android. |
| `gradle.properties` | Guarda preferências de execução do Gradle, como memória, cache e estilo Kotlin. |
| `gradle/gradle-daemon-jvm.properties` | Indica a versão do Java usada pelo Gradle. |
| `gradle/wrapper/gradle-wrapper.properties` e `gradle/wrapper/gradle-wrapper.jar` | Fixam e ajudam a obter a versão do Gradle usada pelo projeto. |
| `gradlew` e `gradlew.bat` | Scripts para executar o Gradle no terminal; o segundo é para Windows. |
| `local.properties` | Caminhos locais da máquina de desenvolvimento, como o SDK Android. Não é uma função do app. |
| `.gitignore` | Indica arquivos locais e gerados que normalmente não devem entrar no controle de versões. |
| `app/src/main/AndroidManifest.xml` | Declara as telas e informa ao Android qual delas abre primeiro. Também define nome, ícones, tema e configurações de backup. |

No manifesto, `MainActivity` é a tela inicial e pode ser aberta pelo Android; `FormCadastroProdutoActivity` é uma tela interna do aplicativo. Pastas como `build/`, `.gradle/` e `.idea/` contêm saídas ou ajustes das ferramentas, não regras de negócio.

## 2. Tela principal e ações do usuário

**Arquivo:** `app/src/main/java/br/com/listadecompra/MainActivity.kt`

A `MainActivity` controla a tela da lista. Ela recebe os eventos dos cartões porque implementa a interface `ProdutoListener`.

| Função | O que acontece, em linguagem simples |
| --- | --- |
| `onCreate` | Prepara a tela e o espaço para as barras do sistema; conecta o banco, os textos, a lista e o adaptador; configura o botão **+** para abrir o formulário e o botão verde para chamar o compartilhamento. |
| `onResume` | É chamada quando a tela aparece ou volta a ficar ativa. Pede para recarregar os produtos, inclusive após um cadastro ou uma edição. |
| `carregarProdutos` | Busca todos os produtos, envia-os ao adaptador, conta quantos estão comprados, atualiza o resumo e exibe uma mensagem se a lista estiver vazia. |
| `aoClicar` | Ao tocar em um cartão, abre o formulário levando o ID do produto; assim o formulário sabe qual item editar. |
| `aoMarcarComprado` | Atualiza no banco o status do produto marcado ou desmarcado e recarrega a lista e o contador. |
| `aoExcluir` | Abre uma pergunta de confirmação. Se a pessoa confirmar, exclui pelo ID, recarrega os produtos e mostra um aviso. Se cancelar, não exclui. |
| `enviarWhatsApp` | Busca a lista. Se estiver vazia, mostra um aviso. Caso contrário, monta a mensagem com situação de comprado, nome, quantidade, unidade e totais; depois pede ao Android para abri-la especificamente no WhatsApp. Se o WhatsApp não estiver instalado, informa isso. |

**O que aparece nessa tela:**

- `app/src/main/res/layout/activity_main.xml` define título, resumo numérico, lista, aviso quando ela estiver vazia e os botões de adicionar e compartilhar.
- `app/src/main/res/layout/item_produto.xml` define o cartão repetido para cada item: nome, quantidade e unidade, categoria, caixa **Comprado** e botão de exclusão.

**Exemplo para contar na reunião:** ao marcar “Arroz” como comprado, o cartão informa a ação à `MainActivity`. Ela atualiza o registro no SQLite, recarrega a lista e aumenta o número de comprados. O status continua salvo depois que o app é fechado.

## 3. Cadastro, edição e modelo do produto

**Arquivo:** `app/src/main/java/br/com/listadecompra/FormCadastroProdutoActivity.kt`

O mesmo formulário faz duas tarefas. **ID igual a zero** significa produto novo. Se a tela receber o **ID de um produto existente**, ela entra no fluxo de edição e preenche os campos com os dados já salvos.

| Função ou elemento | Papel no fluxo |
| --- | --- |
| `onCreate` | Monta a tela, conecta campos e banco, lê o ID recebido, altera o título e preenche os campos quando for edição. Também liga os botões **Salvar** e **Cancelar** às suas ações. |
| `preencherCampos` | Procura o produto pelo ID e, se o encontrar, apresenta nome, quantidade, unidade e categoria. Guarda também se ele estava comprado para não perder esse status na edição. Se não encontrar, simplesmente retorna. |
| `salvar` | Lê os quatro campos, tira espaços das extremidades, sinaliza os campos vazios e interrompe a operação se algum deles faltar. Depois cria a representação do produto: com ID zero, insere no banco; com outro ID, atualiza o registro. Por fim, mostra um aviso e fecha o formulário. |
| `EXTRA_ID` | Nome da informação usada para levar o ID da tela principal ao formulário. É o que permite diferenciar a edição do cadastro. |

**Arquivos relacionados:**

- `app/src/main/res/layout/activity_form_cadastro_produto.xml`: aparência do formulário. Contém campos de nome, quantidade, unidade selecionável e categoria, além de **Salvar** e **Cancelar**. O componente de posicionamento chamado *barreira* mantém a categoria abaixo dos campos da linha anterior.
- `app/src/main/java/br/com/listadecompra/model/Produto.kt`: modelo que reúne ID, nome, quantidade, unidade, categoria e estado de comprado. Um produto novo começa com ID zero e comprado igual a falso. A possibilidade de copiar um produto trocando só um campo é usada ao marcar ou desmarcar **Comprado**.

**Faça estes três trajetos para aprender:**

1. **Cadastrar:** tocar em **+** → preencher → salvar → voltar à lista atualizada.
2. **Editar:** tocar em um cartão → modificar um campo → salvar → ver o mesmo item atualizado.
3. **Cancelar:** abrir o formulário → tocar em **Cancelar** → voltar sem gravar mudanças.

**Limites reais do comportamento atual:** a quantidade fica armazenada como texto. O programa verifica se ela foi informada, mas não confirma se é maior que zero. Além disso, a mesma mensagem de “produto cadastrado” aparece após a edição, e o formulário não verifica se a gravação realmente deu certo antes de exibir o aviso.

## 4. Banco SQLite e montagem dos cartões

### Estrutura do banco

**Arquivo:** `app/src/main/java/br/com/listadecompra/data/BancoHelper.kt`

| Parte | Responsabilidade |
| --- | --- |
| `onCreate` | Na criação inicial do banco, cria a tabela `produtos`. Ela guarda um ID gerado automaticamente, nome, quantidade, unidade, categoria e estado de comprado. No banco, comprado é representado por `0` ou `1`. |
| `onUpgrade` | Quando a versão do banco mudar, apaga a tabela antiga e a cria novamente. **Importante:** desse jeito, uma atualização futura apagará os produtos existentes; seria preciso uma migração para preservá-los. |
| Constantes do arquivo | Guardam nome do banco, versão, nome da tabela e nomes das colunas para serem usados de maneira consistente pelas consultas. |

**Arquivo:** `app/src/main/java/br/com/listadecompra/data/ProdutoDAO.kt`

É um **contrato**: define as operações disponíveis, sem dizer como o banco as realiza. `listarTodos` devolve a lista; `buscarporID` encontra um item ou nada; `inserir` acrescenta um produto e devolve o ID criado; `atualizar` altera um produto; `excluir` o remove. As duas últimas devolvem a quantidade de registros afetados.

**Arquivo:** `app/src/main/java/br/com/listadecompra/data/ProdutoDAOSQLite.kt`

É a implementação desse contrato usando SQLite:

| Função | O que faz |
| --- | --- |
| `listarTodos` | Consulta todos os itens por ordem crescente de ID e transforma cada resultado em `Produto`. |
| `buscarporID` | Consulta o ID informado e devolve o produto correspondente ou nenhum resultado. |
| `inserir` | Grava um novo produto na tabela. |
| `atualizar` | Modifica os dados do produto que tem o ID informado. |
| `excluir` | Remove da tabela o produto com aquele ID. |
| `paraContentValues` | Traduz um `Produto` para os campos que o SQLite consegue gravar; transforma o estado comprado em `1` ou `0`. |
| `cursorParaProdutos` | Faz o caminho inverso: lê uma linha retornada pelo banco e monta um `Produto`; o valor `1` indica comprado. |

### Como os cartões aparecem

**Arquivo:** `app/src/main/java/br/com/listadecompra/ui/ProdutoListener.kt`

É o contrato entre cartão e tela principal. Define os recados `aoClicar`, `aoMarcarComprado` e `aoExcluir`. Quem efetivamente decide o que fazer com eles é a `MainActivity`.

**Arquivo:** `app/src/main/java/br/com/listadecompra/ui/ProdutoAdapter.kt`

| Função ou classe | Explicação |
| --- | --- |
| `atualizar` | Recebe uma lista nova e pede que os cartões sejam redesenhados. |
| `ProdutoViewHolder` | Guarda as referências aos textos, caixa de seleção e botão de excluir de um cartão. |
| `onCreateViewHolder` | Cria o cartão usando o desenho definido em `item_produto.xml`. |
| `onBindViewHolder` | Coloca os dados do produto no cartão e conecta toque, caixa de seleção e lixeira aos recados do listener. Antes de ajustar o checkbox, desliga temporariamente seu evento antigo para evitar marcações acidentais durante a reutilização dos cartões. |
| `getItemCount` | Diz quantos cartões existem na lista. |

**Arquivo:** `app/src/main/java/br/com/listadecompra/ui/ProdutoSimplesAdpter.kt`

É um segundo adaptador, **não utilizado pela tela principal atual**. Seu `ViewHolder` guarda dois textos; `onCreateViewHolder` cria uma linha padrão do Android; `onBindViewHolder` apresenta nome, quantidade e unidade; `getItemCount` retorna quantas linhas existem. Não confunda sua presença no projeto com uma funcionalidade ativa.

## 5. Recursos, testes e preparo para apresentar

### Arquivos que completam o aplicativo

| Arquivo ou grupo | Para que serve |
| --- | --- |
| `app/src/main/res/values/strings.xml` | Reúne textos da interface, mensagens, resumo e opções de unidade de medida. |
| `app/src/main/res/values/colors.xml` | Define as cores reutilizadas na aparência. |
| `app/src/main/res/values/dimens.xml` | Define medidas reutilizáveis, como tamanho do título e margens. |
| `app/src/main/res/values/themes.xml` | Define o tema visual Material e suas cores principais. |
| `app/src/main/res/values-night/themes.xml` | Variação para o modo escuro, baseada no tema Material. |
| `app/src/main/res/drawable/ic_adicionar.xml`, `ic_excluir.xml` e `ic_whatsapp.xml` | Desenhos dos botões de adicionar, excluir e compartilhar. |
| `app/src/main/res/drawable/ic_launcher_background.xml` e `ic_launcher_foreground.xml` | Camadas gráficas do ícone padrão. |
| `app/src/main/res/values/ic_launcher_background.xml` | Cor de fundo do ícone adaptativo. |
| `app/src/main/res/mipmap-*/ic_launcher*.webp` e `mipmap-anydpi-v26/ic_launcher*.xml` | Ícones do aplicativo em diferentes tamanhos e formatos. |
| `app/src/main/ic_launcher-playstore.png` | Imagem do ícone preparada para uso em loja. |
| `app/src/main/res/xml/backup_rules.xml` e `data_extraction_rules.xml` | Arquivos de configuração de cópia e transferência de dados citados no manifesto; mantêm regras de exemplo, sem seleção específica de arquivos. |
| `app/src/test/java/br/com/listadecompra/ExampleUnitTest.kt` | Teste local de exemplo: confere uma soma, não as funcionalidades da lista. |
| `app/src/androidTest/java/br/com/listadecompra/ExampleInstrumentedTest.kt` | Teste em dispositivo ou emulador de exemplo: confere o identificador do aplicativo. |

### Roteiro simples de demonstração

1. Abra o app vazio: mostre a mensagem de ausência de produtos.
2. Cadastre “Arroz”, quantidade “2”, unidade “Quilograma (kg)” e categoria “Alimentos”.
3. Explique o cartão e o contador; marque o produto como comprado.
4. Toque no cartão, edite a quantidade e mostre que o status comprado foi mantido.
5. Toque na lixeira: primeiro cancele, depois mostre o que acontece ao confirmar.
6. Cadastre novamente um item e toque no botão verde: explique que o app **prepara** a mensagem, mas a pessoa precisa escolher o destinatário e confirmar o envio no WhatsApp.
7. Feche e reabra o aplicativo para demonstrar que os dados estão salvos no aparelho.

### Respostas rápidas para o time técnico

- **Precisa de internet para cadastrar?** Não. As operações da lista usam SQLite local. Usar o WhatsApp depende do próprio aplicativo e das suas condições de funcionamento.
- **Os dados aparecem em outro celular?** Não há sincronização implementada.
- **Onde fica cada responsabilidade?** `Activity` coordena; `Adapter` desenha cartões; `Produto` representa dados; `DAO` acessa o banco; XML define interface e configurações.
- **Quais melhorias são prioritárias?** Criar testes das funcionalidades reais, conferir o resultado das operações do banco, validar melhor a quantidade e fazer migrações de banco que preservem dados.

**Pontos para mencionar com transparência:** alguns textos do projeto estão com caracteres de acentuação incorretos; há mensagens de erro definidas mas não utilizadas; o compartilhamento não inclui a categoria; e o adaptador simples existe no projeto, mas não participa da tela atual. Essas observações mostram que você distingue o funcionamento presente das melhorias possíveis.

## 6. O ciclo de vida das telas: o que acontece antes de qualquer toque

No Android, uma tela não fica ativa para sempre. O sistema a cria, coloca em primeiro plano, pode interrompê-la quando outra tela abre e pode retomá-la depois. Isso explica por que `onCreate` e `onResume` têm responsabilidades diferentes neste projeto.

### Abertura pela primeira vez

1. O Android lê `AndroidManifest.xml` e encontra `MainActivity` marcada como tela inicial.
2. Ele cria a `MainActivity` e chama `onCreate`. O arquivo visual `activity_main.xml` é carregado nesse momento.
3. O aplicativo habilita o desenho até as bordas da tela. Um ajuste de espaçamento evita que o conteúdo fique escondido pelas barras do sistema; esse ajuste também está presente no formulário.
4. A tela cria um `ProdutoDAOSQLite`, que usa `BancoHelper` para acessar o banco. A tabela é criada quando o SQLite precisar abrir um banco que ainda não existe.
5. A tela prepara `ProdutoAdapter` e associa esse adaptador ao `RecyclerView`. O `LinearLayoutManager` organiza os cartões numa lista vertical.
6. Depois de `onCreate`, o Android chama `onResume`. Só então `carregarProdutos` consulta os itens e atualiza os elementos exibidos.

**Por que não carregar apenas em `onCreate`?** Porque `onCreate` não é chamado toda vez que se volta do formulário. `onResume` permite que um produto recém-cadastrado ou editado apareça sem a pessoa precisar reiniciar o app.

### Passagem entre as duas telas

Quando a pessoa toca em **+**, a tela principal cria uma solicitação de navegação para `FormCadastroProdutoActivity`. Sem ID extra, o formulário entende que deve criar um item. Quando toca em um cartão, a solicitação leva o ID daquele produto; o formulário entende que deve editá-lo. Ao tocar em **Salvar** ou **Cancelar**, o formulário termina. A tela principal volta a ficar ativa, recebe `onResume` e consulta o banco novamente.

**Ponto sutil:** a tela principal não espera uma resposta com todos os dados do formulário. Ela simplesmente relê o banco ao voltar. Essa escolha mantém o formulário mais simples, mas significa fazer outra consulta.

### Dados em memória versus dados permanentes

O adaptador mantém uma lista de produtos **na memória enquanto a tela está ativa**. O banco SQLite guarda a versão **persistente no aparelho**. Quando o app volta a abrir, o adaptador começa vazio e recebe uma nova lista vinda do banco. Por isso, é o SQLite — e não o cartão na tela — que garante a permanência dos itens.

## 7. `MainActivity.kt` explicado etapa por etapa

### Objetos que a tela mantém

- `dao`: caminho para consultar e alterar produtos no SQLite. A variável é declarada com o contrato `ProdutoDAO`, mas recebe a implementação `ProdutoDAOSQLite`.
- `adapter`: objeto que controla os cartões visíveis no `RecyclerView`.
- `txtVazio`: texto exibido apenas quando não existem produtos.
- `txtResumo`: texto que mostra total de produtos e número de comprados.

Esses objetos são preparados em `onCreate` antes de serem usados. Assim, os eventos dos botões e o carregamento da lista encontram as referências de que precisam.

### `onCreate`: montagem e ligação dos botões

Depois de montar `activity_main.xml`, a função localiza os componentes pelos seus identificadores, cria o DAO, constrói o adaptador e informa ao `RecyclerView` como organizar e desenhar os itens. O botão **+** abre o formulário sem fornecer ID; o botão do WhatsApp chama `enviarWhatsApp`. Um botão não grava nada sozinho: ele apenas dispara uma ação programada na tela.

### `carregarProdutos`: uma consulta, três atualizações visuais

Primeiro, a função pede a `listarTodos` a lista completa. Depois passa os produtos ao adaptador, que redesenha os cartões. Em seguida, percorre a lista para contar os itens cujo estado `comprado` é verdadeiro e monta o resumo com dois números: **total** e **comprados**. Por último, decide se `txtVazio` deve aparecer. Se houver ao menos um item, o aviso de lista vazia é escondido.

**Exemplo:** com três produtos, dois marcados, a tela apresenta três cartões e um resumo de três produtos e dois comprados. Desmarcar um deles não remove o produto; apenas muda a contagem para um comprado.

### `aoClicar`: abrir o item certo

O adaptador conhece o produto tocado, mas não é responsável por navegar. Ele comunica o evento à `MainActivity`. Ela abre o formulário e envia o ID. O formulário consulta os dados atuais no banco a partir desse identificador, em vez de depender somente dos textos que estavam desenhados no cartão.

### `aoMarcarComprado`: preservar os outros campos

O evento informa o produto e o novo estado da caixa de seleção. A tela prepara uma versão do mesmo produto mantendo nome, quantidade, unidade, categoria e ID, mas trocando o estado `comprado`. O DAO atualiza o registro cujo ID corresponde ao produto. A função recarrega tudo para mostrar o status e o resumo atualizados.

### `aoExcluir`: confirmação antes da remoção

Ao tocar na lixeira, a tela abre um diálogo que inclui o nome do produto. **Cancelar** não chama o banco. **Excluir** pede ao DAO para remover pelo ID, recarrega a lista e exibe um aviso breve, chamado *Toast*. Se for o último produto, o resumo passa a zero e aparece a mensagem de lista vazia.

### `enviarWhatsApp`: preparar, não enviar

1. A tela consulta o banco novamente para usar o estado mais recente da lista.
2. Se não houver itens, mostra um aviso e encerra essa ação.
3. Se houver, cria um título para a mensagem e acrescenta uma linha por produto com marcador de situação, nome, quantidade e unidade.
4. Acrescenta total de produtos e total de comprados.
5. Pede ao Android para compartilhar um texto com o pacote do WhatsApp. O app de compras não escolhe contato e não confirma o envio.
6. Se o Android não conseguir encontrar o WhatsApp, mostra um aviso de aplicativo não instalado.

O campo **categoria não entra nessa mensagem**, embora apareça no cartão. A mensagem inclui todos os produtos, tanto comprados como não comprados; ela não filtra apenas pendências. Os símbolos de situação presentes no arquivo merecem revisão, pois aparecem como caracteres problemáticos no conteúdo atual.

## 8. `FormCadastroProdutoActivity.kt` explicado etapa por etapa

### Quais valores o formulário precisa controlar?

Ele guarda referências a quatro campos de entrada e aos componentes que podem mostrar erros ao redor deles: nome, quantidade, unidade e categoria. Também guarda `idProduto` e `comprado`. Esses dois últimos valores são fundamentais para editar corretamente: o ID identifica o registro que será alterado e o estado de comprado evita que a edição o desmarque por acidente.

### O início de `onCreate`

Ao abrir, o formulário monta seu XML, ajusta o espaço das barras do sistema e prepara o DAO. Em seguida, conecta cada elemento da interface ao respectivo campo. Depois procura, na informação recebida da tela principal, um ID. Se nenhum ID foi enviado, usa zero e mantém o título de novo produto. Se veio um ID diferente de zero, troca o título para edição e chama `preencherCampos`.

O botão **Salvar** chama `salvar`. O botão **Cancelar** simplesmente fecha o formulário; não há uma gravação automática ao cancelar.

### `preencherCampos`: transformar um registro em dados editáveis

A função consulta `buscarporID`. Se não encontrar um produto, termina sem preencher os campos nem apresentar um erro específico. Se encontrar, coloca os valores encontrados nas entradas de nome, quantidade, unidade e categoria. Ela também memoriza o estado de comprado. Ao carregar a unidade no campo de seleção, define seu valor sem abrir automaticamente a lista de opções.

**Exemplo:** um produto “Leite” marcado como comprado pode ter sua quantidade editada. Mesmo sem uma caixa de “comprado” no formulário, o estado verdadeiro continua associado ao produto quando ele é salvo.

### `salvar`: validação, escolha da operação e retorno

1. Lê os textos dos quatro campos.
2. Retira espaços no início e no fim de cada texto. Um campo contendo somente espaços passa a ser considerado vazio.
3. Para cada campo vazio, coloca uma mensagem de erro junto à entrada; para um campo preenchido, retira seu erro anterior.
4. Se qualquer um dos quatro campos estiver vazio, termina sem gravar e permanece no formulário.
5. Se todos tiverem conteúdo, monta um `Produto` com o ID e o estado de comprado que a tela está guardando.
6. Com ID zero, chama `inserir`. Com ID diferente de zero, chama `atualizar`.
7. Mostra o aviso de sucesso e fecha a tela. Ao voltar, a `MainActivity` recarrega o banco em `onResume`.

**Distinção importante:** a interface sugere teclado numérico para quantidade, mas a validação apresentada não verifica se a quantidade é numérica positiva ou se tem o formato adequado à unidade escolhida. A categoria é obrigatória no formulário, embora sua coluna no SQLite não esteja marcada como obrigatória.

### O papel de `EXTRA_ID`

É uma convenção compartilhada pelas duas Activities. A principal grava o ID com esse nome na solicitação de abertura, e o formulário o lê com o mesmo nome. Sem essa combinação, o formulário não saberia qual registro buscar para edição. O ID é a identidade do produto: editar “Arroz” não depende de o nome continuar igual, mas de seu identificador permanecer o mesmo.

## 9. Dados e SQLite: do objeto ao registro e de volta

### `Produto.kt`: o que cada atributo significa

| Atributo | Significado | Valor inicial ou cuidado |
| --- | --- | --- |
| `id` | Identidade do produto no banco. | Começa em zero para um produto ainda não inserido; o SQLite gera o ID definitivo. |
| `nome` | Descrição apresentada no cartão. | O formulário exige texto não vazio. |
| `quantidade` | Quantidade informada pela pessoa. | É texto no modelo e no banco; não é um número usado para cálculos. |
| `unidade` | Forma de medir a quantidade, como quilograma ou litro. | Escolhida entre opções apresentadas no formulário. |
| `categoria` | Grupo descritivo, como Alimentos. | Exigida pelo formulário e mostrada no cartão. |
| `comprado` | Indica se o item já foi adquirido. | Começa falso em cadastros novos; é gravado como 0 ou 1. |

`Produto` é um modelo de dados: ele não abre telas e não executa consultas. A facilidade de criar uma cópia alterando apenas `comprado` ajuda a não perder os outros atributos ao marcar um cartão.

### `BancoHelper.kt`: o mapa físico

O helper usa o mecanismo `SQLiteOpenHelper` do Android. O nome do banco definido no projeto é `ListaDeTarefa`, embora o produto se chame Lista de Compras; trata-se do nome efetivamente configurado para o arquivo de banco, não de outra funcionalidade. A versão atual do banco é **1**. Na criação inicial, `onCreate` monta a tabela `produtos`.

O ID é gerado automaticamente e funciona como chave principal. Nome, quantidade, unidade e estado de comprado são obrigatórios pela definição da tabela; a categoria não tem essa exigência na estrutura do banco. Isso não impede que o formulário exija categoria na interface. O estado de comprado começa em 0 quando não for informado.

`onUpgrade` só entra em cena quando a versão configurada do banco aumenta. A implementação presente remove a tabela inteira antes de recriá-la. Isso é simples em um protótipo, mas **não preserva os dados** numa futura atualização. Para publicar uma versão que mantenha os produtos, seria necessário planejar uma migração.

### `ProdutoDAO.kt`: por que existe uma interface?

A interface descreve as operações que a aplicação espera, independentemente de detalhes do banco. Assim, a tela pode falar com um `ProdutoDAO`, enquanto `ProdutoDAOSQLite` decide como executar essas operações. Essa separação torna mais fácil raciocinar sobre responsabilidades e facilita futuros testes ou outra forma de armazenamento.

As respostas dos métodos têm significados diferentes: `listarTodos` devolve uma coleção; `buscarporID` pode devolver nenhum item; `inserir` devolve o identificador gerado ou um valor de falha do SQLite; `atualizar` e `excluir` devolvem quantos registros foram afetados. **O código da interface não realiza nenhuma dessas ações:** ele apenas declara o contrato.

### `ProdutoDAOSQLite.kt`: o caminho de leitura

Em `listarTodos`, a implementação abre acesso de leitura ao banco, pede as linhas da tabela em ordem crescente de ID e percorre cada resultado. Um *cursor* funciona como um marcador que anda pelas linhas retornadas. Para cada linha, `cursorParaProdutos` lê as colunas, converte o estado 1 para verdadeiro e cria um objeto `Produto`. Ao final, o cursor é fechado automaticamente pelo modo como foi utilizado.

`buscarporID` faz uma busca mais específica. O ID é fornecido como parâmetro da seleção, em vez de ser misturado diretamente à expressão de consulta. Se o cursor apontar para uma linha, ela se torna um `Produto`; se não houver linha, a função devolve ausência de resultado. Isso explica por que `preencherCampos` precisa estar preparado para não encontrar o item.

### `ProdutoDAOSQLite.kt`: o caminho de escrita

`paraContentValues` prepara um conjunto de valores para o SQLite: copia nome, quantidade, unidade e categoria e converte o estado de comprado para 1 ou 0. O **ID não é incluído nessa preparação**: na inserção, o banco cria o ID; na atualização, o ID serve para selecionar a linha correta.

- `inserir` pede acesso de escrita e cria uma nova linha a partir dos valores preparados.
- `atualizar` pede acesso de escrita, encontra a linha pelo ID e substitui os campos pelos valores atuais do produto.
- `excluir` pede acesso de escrita e remove apenas a linha com o ID informado.

**Exemplo completo:** o formulário monta “Arroz, 2, Quilograma (kg), Alimentos, não comprado”. O DAO converte isso em valores de banco. Mais tarde, `listarTodos` percorre a linha gravada, reconstrói o objeto `Produto` e o adaptador o apresenta como cartão.

**Detalhe para o time técnico:** o modelo usa ID do tipo inteiro, enquanto os métodos de busca e exclusão no contrato recebem um inteiro longo; a tela converte o ID ao chamá-los. O código atual faz as operações de banco diretamente nos fluxos da interface, sem uma camada assíncrona específica.

## 10. `RecyclerView`, adaptadores e eventos

### Por que não criar manualmente um cartão para cada produto?

O `RecyclerView` foi feito para listas que podem crescer. Ele reutiliza estruturas visuais quando a pessoa rola a tela. `ProdutoAdapter` fornece os dados e diz como cada estrutura deve ser preenchida. `ProdutoViewHolder` guarda as referências aos componentes internos do cartão. O arquivo `item_produto.xml` continua sendo apenas o desenho desse cartão.

### A sequência de um cartão

1. `getItemCount` informa o total de produtos a mostrar.
2. Quando o `RecyclerView` precisa de um cartão, `onCreateViewHolder` monta sua aparência a partir do XML e cria um `ProdutoViewHolder`.
3. `onBindViewHolder` escolhe o produto da posição solicitada e preenche nome, quantidade com unidade, categoria e estado da caixa de seleção.
4. O adaptador associa os toques do cartão, da caixa e da lixeira às três ações de `ProdutoListener`.
5. A `MainActivity`, que implementa esse listener, recebe o evento e decide abrir o formulário, atualizar o banco ou pedir confirmação de exclusão.

**Por que desligar temporariamente o listener do checkbox?** Um cartão pode ser reutilizado para outro produto. Quando o adaptador muda programaticamente o estado da caixa, um listener antigo poderia interpretar a mudança visual como um novo toque da pessoa e gravar um status indevido. Desligá-lo antes de ajustar o estado e religá-lo depois evita esse efeito.

### O que `atualizar` faz e o que não faz

Quando a `MainActivity` consulta o banco, `atualizar` substitui a lista interna do adaptador e solicita que a lista inteira seja redesenhada. O adaptador não consulta nem altera o SQLite por conta própria: ele depende dos dados entregues pela tela. Esse redesenho geral é simples, mas uma estratégia de atualização apenas dos cartões alterados seria mais eficiente para listas muito grandes.

### O segundo adaptador

`ProdutoSimplesAdpter.kt` usa um visual padrão de duas linhas do Android, sem a caixa de comprado, a lixeira ou o cartão Material da interface atual. Ele também implementa a lógica básica de contar, criar e preencher linhas. Porém, **não é conectado ao `RecyclerView` da `MainActivity`**: descreva-o como arquivo presente no projeto, não como uma tela ou um modo alternativo disponível ao usuário.

## 11. Leia os XMLs visuais sem confundi-los com lógica

Arquivos XML de `res/layout/` dizem **o que aparece e onde aparece**. A linguagem Kotlin das Activities e dos adaptadores diz **o que fazer quando algo acontece**. Identificadores visuais permitem que Kotlin encontre um componente declarado no XML.

### `activity_main.xml`: partes da tela inicial

- Um título no topo identifica o aplicativo; uma linha separa visualmente o cabeçalho do conteúdo.
- “Meus Produtos” identifica a seção da lista.
- `txtResumo` recebe dinamicamente o número de produtos e comprados; o número visto como prévia no editor visual não substitui a contagem real.
- `rvProduto` é a área em que o `RecyclerView` mostra os cartões. Seu espaço inferior evita que os botões flutuantes cubram os últimos itens.
- `txtOculto` começa escondido e só aparece quando `carregarProdutos` encontra lista vazia.
- `fabAdicionar` abre o formulário; `fabWhatsApp` chama a preparação da mensagem.

O layout utiliza restrições para relacionar a posição dos componentes à tela e uns aos outros. O texto do botão WhatsApp tem uma descrição de acessibilidade. O botão de adicionar não apresenta uma descrição explícita equivalente nesse arquivo, o que pode ser melhorado.

### `activity_form_cadastro_produto.xml`: partes do formulário

- O título começa como “Novo Produto”; em edição, a Activity altera esse texto.
- Cada `TextInputLayout` envolve um campo e permite mostrar uma mensagem de erro próxima dele.
- Nome e categoria recebem texto livre. A quantidade sugere entrada decimal. A unidade usa um menu com opções definidas em `strings.xml`.
- Quantidade e unidade aparecem na mesma linha. A *barreira* marca o limite inferior desses elementos para posicionar a categoria abaixo de ambos, inclusive se a altura de algum campo mudar ao mostrar erro.
- **Salvar** tenta validar e gravar; **Cancelar** apenas fecha a tela.

### `item_produto.xml`: um único modelo de cartão

O arquivo define aparência para **um** produto, não uma lista de produtos. Nele existem nome com destaque, quantidade e unidade, categoria, `CheckBox` e botão com ícone de lixeira. É o `ProdutoAdapter` que repete esse modelo para todos os registros. A aparência do cartão usa componentes Material e cores provenientes do tema ou de recursos.

## 12. Textos, cores, ícones, manifesto e compilação

### Textos e medidas

`strings.xml` contém nome do app, títulos, sugestões dos campos, avisos, erros e uma lista de unidades de medida. A mensagem de confirmação de exclusão recebe o nome do produto, e o resumo recebe os números total e comprado. Centralizar textos facilita revisar a linguagem da interface e, futuramente, preparar traduções.

Nem todo texto definido nesse arquivo é usado. Por exemplo, há mensagens específicas de erro de cadastro, edição e exclusão e uma mensagem de sucesso de edição, mas os fluxos atuais não consultam o resultado da gravação para escolher essas mensagens. Existem também textos de exemplo ou sobras de implementação.

`colors.xml` reúne cores como tons de verde, vermelho da lixeira e cores neutras. `dimens.xml` reúne dimensões reutilizáveis; nem todo tamanho ou margem precisa obrigatoriamente vir dele, pois os XMLs de layout também podem definir valores diretamente. `themes.xml` escolhe a base Material e define cores importantes da identidade visual. A variante `values-night/themes.xml` usa uma configuração mais simples para o modo noturno.

### Ícones e desenhos

Arquivos em `drawable/` fornecem os desenhos vetoriais de adicionar, excluir e WhatsApp, além das camadas do ícone de lançamento. Arquivos em `mipmap-*/` oferecem versões do ícone de lançamento adequadas às densidades de tela. A imagem `ic_launcher-playstore.png` é um recurso de apresentação do ícone para loja; não participa dos fluxos de cadastro ou consulta.

### Manifesto

`AndroidManifest.xml` é a ficha de apresentação do aplicativo para o Android. A ficha declara:

- o nome mostrado para o app e seus ícones;
- o tema visual;
- a `MainActivity` como entrada inicial do launcher;
- o formulário como Activity interna;
- o ajuste de tamanho da janela quando o teclado aparece;
- o suporte a layouts da direita para a esquerda;
- as referências às regras de backup e extração.

As regras de backup e transferência em `res/xml/` ainda são essencialmente modelos. A presença desses arquivos e a opção de permitir backup **não significam que o app tenha um serviço próprio de sincronização**, nem garantem que todo dado seja copiado em qualquer aparelho: o comportamento final depende do Android e da configuração de backup.

### Gradle e versões

`settings.gradle.kts` reúne repositórios e registra o módulo `app`. O `build.gradle.kts` da raiz apresenta o plugin Android. `app/build.gradle.kts` aplica o plugin, define o identificador `br.com.listadecompra`, versão do app **1.0**, API mínima **26** e APIs de compilação/alvo **37**. Também declara bibliotecas para compatibilidade Android, telas, restrições de layout, lista reciclável, componentes Material e testes.

`gradle/libs.versions.toml` centraliza os números de versão dessas bibliotecas. O projeto usa o wrapper Gradle **9.6**; `gradle-daemon-jvm.properties` aponta Java **25** para executar o Gradle, enquanto as opções de compilação do código-fonte no módulo indicam compatibilidade Java **11**. **São configurações diferentes:** uma diz respeito à ferramenta de construção, a outra ao código compilado. `local.properties` é específico da máquina e não deve ser tratado como requisito de funcionalidade do produto.

## 13. Testes, casos de uso e limitações verificáveis

### O que os testes atuais verificam

`ExampleUnitTest.kt` executa um teste local que confere uma soma simples. `ExampleInstrumentedTest.kt` executa em aparelho ou emulador e confere o identificador do aplicativo. Esses dois arquivos são exemplos iniciais: **não verificam cadastro, edição, exclusão, persistência, contagem ou compartilhamento**. Não apresente o projeto como se já tivesse cobertura automatizada dessas funcionalidades.

### Checklist manual para entender e demonstrar cada regra

| Cenário | Ação | Resultado esperado pelo fluxo atual |
| --- | --- | --- |
| Lista vazia | Abrir o app sem produtos | Resumo zerado e aviso de lista vazia. |
| Novo produto | Preencher quatro campos e salvar | Novo cartão ao voltar; dados persistem no banco. |
| Campo ausente | Deixar nome, quantidade, unidade ou categoria vazio | Erro no campo correspondente; o formulário não fecha. |
| Edição | Tocar em um cartão e alterar o nome | O mesmo registro aparece com novo nome. |
| Cancelamento | Abrir edição, mudar texto e cancelar | Alteração não é gravada. |
| Marcação | Marcar e desmarcar comprado | Checkbox e contador refletem o novo estado. |
| Exclusão cancelada | Abrir confirmação e cancelar | Produto permanece na lista. |
| Exclusão confirmada | Confirmar na lixeira | Produto desaparece; total diminui. |
| Compartilhar sem itens | Tocar no WhatsApp com a lista vazia | Aviso de que não há produtos para compartilhar. |
| WhatsApp ausente | Compartilhar com itens, sem o aplicativo instalado | Aviso de aplicativo não instalado. |
| Retorno ao app | Fechar e reabrir após cadastrar | Produtos locais são carregados novamente. |

Esse checklist descreve **o comportamento que o projeto tenta implementar**. Em um teste real, registre também modelo do aparelho, versão do Android e resultados observados, pois a aparência e a disponibilidade do WhatsApp podem variar.

### Limitações e riscos a mencionar com precisão

1. **Atualização de banco apaga a tabela:** `onUpgrade` não faz migração dos produtos existentes.
2. **Resultado das gravações não é conferido na tela:** o DAO devolve indicadores de resultado, mas cadastro, edição, marcação e exclusão não os usam para decidir se devem apresentar sucesso.
3. **Quantidade não tem validação numérica completa:** não basta o campo estar preenchido para representar uma quantidade útil.
4. **Textos com caracteres incorretos:** há recursos de texto com sinais de codificação danificada; os marcadores da mensagem de compartilhamento também devem ser revisados antes de uma entrega final.
5. **Compartilhamento depende do WhatsApp instalado:** o aplicativo direciona o texto a esse pacote, sem mecanismo alternativo de compartilhamento.
6. **Categoria não é compartilhada:** aparece na lista, mas não no texto enviado ao WhatsApp.
7. **Sem sincronização ou autenticação próprias:** os registros são locais; a configuração Android de backup não equivale a uma conta na nuvem do projeto.
8. **Testes são de exemplo:** ainda faltam testes automatizados das regras principais.
9. **Acesso direto ao banco no fluxo da interface:** para listas grandes ou consultas lentas, valeria estudar execução fora da linha principal e uma estrutura de estado mais robusta.
10. **Acessibilidade e manutenção:** convém revisar descrições de todos os botões com ícone e retirar ou integrar recursos e o adaptador alternativo que não são usados.

**Importante:** esses pontos são oportunidades de evolução ou comportamentos observáveis no código; não significam, por si só, que o aplicativo não consiga cumprir o fluxo básico de lista de compras.

## 14. Apresentação para o time: narrativa, perguntas e glossário

### Uma explicação de dois minutos

> “É um aplicativo Android de lista de compras. A tela principal mostra os produtos salvos no SQLite do aparelho. Posso cadastrar e editar nome, quantidade, unidade e categoria; marcar um produto como comprado; excluí-lo com confirmação; e preparar uma mensagem para compartilhar pelo WhatsApp. O modelo `Produto` descreve os dados, o DAO acessa o banco, a `MainActivity` e o formulário coordenam as ações, e o adaptador transforma os produtos em cartões. Ao voltar do formulário, a tela relê o banco para mostrar os dados atualizados. Hoje o armazenamento é local; o projeto ainda não tem sincronização nem testes reais das funcionalidades.”

### Se pedirem para detalhar um fluxo, use esta ordem

**Cadastro:** botão **+** → formulário sem ID → quatro campos preenchidos → validação → DAO insere no SQLite → formulário fecha → `onResume` da tela principal → consulta → adaptador cria cartões → resumo atualizado.

**Edição:** toque no cartão → ID enviado ao formulário → busca pelo ID → campos preenchidos → pessoa modifica → DAO atualiza a linha do mesmo ID → volta à tela principal → nova consulta.

**Marcação:** toque no checkbox → adaptador comunica o evento → `MainActivity` preserva dados e troca o status → DAO atualiza o ID → tela relê e redesenha.

**Exclusão:** toque na lixeira → diálogo → pessoa confirma → DAO exclui pelo ID → tela relê e atualiza aviso e contagem.

**Compartilhamento:** toque no botão verde → leitura da lista → preparação de mensagem e totais → solicitação ao Android para abrir o WhatsApp → decisão de envio cabe à pessoa.

### Perguntas que a equipe pode fazer

| Pergunta | Resposta direta |
| --- | --- |
| Por que usar um DAO? | Para deixar o acesso aos dados separado do código visual das telas. |
| Onde os produtos ficam depois que o app fecha? | No SQLite local do aparelho. |
| O que impede duplicatas? | O banco dá IDs diferentes aos registros, mas o projeto não proíbe nomes repetidos. |
| Posso cadastrar uma categoria nova? | Sim, o campo categoria aceita texto livre; a lista de opções é da unidade. |
| O checkbox só muda a aparência? | Não; sua alteração é enviada à tela e gravada no banco. |
| Por que a lista atualiza ao voltar do formulário? | Porque `onResume` chama `carregarProdutos`. |
| A pessoa pode enviar a lista sem WhatsApp? | O fluxo atual foi direcionado especificamente ao WhatsApp; não há alternativa implementada. |
| O app tem servidor ou login? | Não. Os dados são locais e a solução não sincroniza aparelhos. |
| Quais riscos há para uma nova versão? | A atualização do esquema do banco, como escrita hoje, elimina os dados antigos; é preciso migrá-los. |
| O projeto está totalmente testado? | Não; os dois testes existentes são exemplos e não cobrem as regras de compras. |

### Glossário rápido

- **Activity:** tela controlada pelo Android.
- **Layout:** descrição visual de uma tela ou cartão, escrita em XML.
- **Modelo:** objeto que reúne os dados de um produto.
- **SQLite:** banco de dados local disponível no Android.
- **Tabela:** conjunto organizado de registros do banco; aqui, a tabela de produtos.
- **Registro ou linha:** um produto gravado na tabela.
- **ID:** número que identifica unicamente um registro, mesmo que seu nome seja alterado.
- **DAO:** conjunto de operações que faz a ponte entre aplicativo e banco.
- **Interface:** contrato que diz quais funções outra parte precisa disponibilizar.
- **Adapter:** peça que liga dados aos itens visíveis numa lista.
- **RecyclerView:** componente Android que apresenta listas e reutiliza seus itens visuais.
- **ViewHolder:** referências aos elementos de um item visual reutilizado.
- **Cursor:** forma de percorrer os resultados de uma consulta SQLite.
- **Intent:** solicitação Android para abrir outra tela ou compartilhar informação com outro aplicativo.
- **Toast:** aviso breve exibido na tela.
- **Gradle:** ferramenta que organiza dependências e constrói o aplicativo.

**Resumo para memorizar:** o app mostra e recebe ações nas Activities; o adaptador apresenta os produtos; `Produto` carrega as informações; o DAO consulta e altera o SQLite; e os XMLs dão forma e textos à interface. Quando explicar cada recurso, siga essa cadeia em vez de tentar decorar linhas do programa.

## 15. Abrir, executar e localizar o resultado do projeto

### Pré-requisitos e primeira abertura

Para executar o projeto, instale o Android Studio com o SDK Android necessário e abra a pasta `ListaDeCompra` como projeto existente. Aguarde o Android Studio sincronizar o Gradle: nessa fase ele lê os arquivos de configuração, resolve as bibliotecas e pode solicitar instalação de componentes ausentes. O computador precisa ter acesso às dependências usadas na primeira preparação do ambiente. Se a sincronização falhar, verifique as mensagens do próprio Android Studio antes de concluir que existe erro nas telas.

Escolha um emulador Android ou um aparelho com versão compatível com a **API mínima 26** do projeto. Se usar aparelho físico, ele precisa estar configurado para receber uma execução de desenvolvimento pelo Android Studio. Selecione a configuração do módulo `app` e use a ação **Run**. O Android Studio compila, instala e abre o aplicativo; a primeira tela mostrada deve ser `MainActivity`.

### Como reconhecer cada tipo de arquivo no Android Studio

- Em **`app/src/main/java/`**, abra os arquivos Kotlin que descrevem a ação das telas, o modelo, o acesso ao banco e os adaptadores.
- Em **`app/src/main/res/layout/`**, abra os três desenhos de interface. Compare cada identificador visual com o componente que a Activity ou o Adapter controla.
- Em **`app/src/main/res/values/`**, encontre os textos, cores e medidas; em **`drawable/`** e **`mipmap-*/`**, encontre os desenhos e ícones.
- Em **`app/src/main/AndroidManifest.xml`**, confirme qual Activity começa o aplicativo.
- Em **`app/src/test/`** e **`app/src/androidTest/`**, veja os testes locais e em dispositivo. Eles podem ser executados separadamente no Android Studio, mas ainda não exercitam as regras reais da lista.

### Compilação e arquivos gerados

Os diretórios `build/` na raiz e em `app/` são produzidos pelas ferramentas durante a compilação. Por exemplo, o projeto contém um APK de desenvolvimento em `app/build/outputs/apk/debug/app-debug.apk`. **APK** é o pacote instalável do Android; sua existência não substitui a revisão do aplicativo nem significa, por si só, que os testes de negócio passaram. Arquivos sob `app/build/intermediates/` são etapas internas da compilação: não é necessário estudá-los um a um para compreender as funcionalidades.

`gradlew` e `gradlew.bat` oferecem outra maneira de usar a versão de Gradle definida pelo projeto, sem depender de um Gradle instalado separadamente. Um iniciante pode ficar com a interface do Android Studio; o importante é saber que a ferramenta lê as configurações, transforma Kotlin e recursos em aplicativo instalável e informa eventuais erros.

### Método de estudo recomendado

Execute uma ação por vez no app e acompanhe seu caminho nos arquivos: comece pelo botão no layout, encontre a função associada na Activity, siga para o DAO, procure o campo no modelo e volte ao adaptador para ver como o resultado aparece. Repita esse percurso para **cadastrar, editar, marcar, excluir e compartilhar**. Se você conseguir explicar cada caminho com suas próprias palavras, estará preparado para demonstrar o projeto sem precisar ler código em voz alta.
