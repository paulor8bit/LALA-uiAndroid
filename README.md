# LALA Home ♥

Um launcher Android aconchegante em estilo pixel/retrô: janelas com bordas chanfradas,
um `clock.exe` com relógio grande e gatinho animado, menu em grade numerada e uma barra
de tarefas com botão **Start**, como um computador antigo dentro do celular.

**[⬇ Baixar o APK (última versão)](../../releases/latest)** · Android 6.0 ou mais novo

<p align="center">
  <img src="docs/home.png" width="270" alt="Tela inicial">
  <img src="docs/start-menu.png" width="270" alt="Menu Start">
  <img src="docs/search.png" width="270" alt="Pesquisa de apps">
</p>

## Recursos

### 🗂 Menu personalizável e grupos
Coloque no menu quantos apps quiser, sem limite: toque no **+** para adicionar, ou segure um app para
**trocar, renomear, mover ou remover**. Crie **grupos** (pastas) como "Jogos" ou "Trabalho"
pelo menu Start → *Novo grupo…*, ou segurando um app → *Mover para um grupo…*.

<p align="center">
  <img src="docs/group.png" width="270" alt="Grupo aberto">
</p>

### 🙈 Ocultar apps
Na lista de aplicativos, segure um app → **Ocultar app**. Ele some da lista e da pesquisa e
vai para Start → **Apps ocultos**, onde você ainda pode **abrir** o app ou **mostrar** de novo.

<p align="center">
  <img src="docs/hidden.png" width="270" alt="Janela de apps ocultos">
</p>

### 🔍 Pesquisa que entende erro de digitação
Deslize para cima, toque na lupa da janela `menu` ou use Start → *Pesquisar…*.
A busca acha o app pelo nome, pelo começo das palavras, pelas iniciais e até com letras
erradas ou faltando: `wats` → WhatsApp, `spotfy` → Spotify, `ytb` → YouTube,
`crome` → Chrome. Também entende apelidos como `zap` e `insta`, e oferece procurar na Loja.

<p align="center">
  <img src="docs/search-typo.png" width="270" alt="Pesquisa com erro de digitação">
</p>

### 🪟 Janelas que minimizam e papel de parede
Os botões `_` e `x` minimizam as janelas `clock.exe` e `menu` para a barra de tarefas,
mostrando o seu papel de parede. Toque no botão da barra para a janela voltar.
Start → *Mostrar área de trabalho* minimiza tudo de uma vez.

<p align="center">
  <img src="docs/wallpaper.png" width="270" alt="Menu minimizado mostrando o papel de parede">
  <img src="docs/desktop.png" width="270" alt="Área de trabalho com as duas janelas minimizadas">
</p>

### 🎨 Cinco temas
Cozy Camp, Sakura Soda, Mint Choco, Midnight e Lemon Tea (Start → *Tema*).
O fundo pode ser o seu papel de parede ou o xadrez do tema.

<p align="center">
  <img src="docs/themes.png" width="820" alt="Temas Sakura Soda, Mint Choco, Midnight e Lemon Tea">
</p>

### E mais
- Página de atalhos com ícones pixel: Telefone, Mensagens, Contatos, Câmera, Galeria, Música, Navegador, Ajustes, Loja
- Páginas com todos os apps instalados, com os ícones "pixelizados"
- Toque no relógio (alarmes), na data (agenda), no nome (mudar nome) e no gatinho (♥)
- Deslize para os lados para trocar de página e para baixo para abrir as notificações
- Relógio 12h/24h, bateria na barra de cima, textos em português ou inglês conforme o celular

## Instalação
1. Baixe o `LALA-Home.apk` na página de [Releases](../../releases/latest) e abra no celular
   (permita "instalar de fontes desconhecidas").
2. Aperte o botão Home e escolha **LALA Home** → **Sempre**
   (ou Start → *App de início…*).

## Build
Sem Gradle, apenas com pacotes do Ubuntu:

    apt-get install android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange
    ./build.sh    # gera LALA-Home.apk

**Release automática:** na aba **Actions** → *Release APK* → **Run workflow**, o GitHub
compila o APK e publica (ou atualiza) a Release `v<versão>` com o `LALA-Home.apk` anexado.
A versão vem de `android:versionName` no `AndroidManifest.xml`; enviar uma tag `v*` também dispara.

`keystore/debug.jks` é uma chave de depuração (senha `android`) mantida no repositório para
que novas versões possam ser instaladas por cima da anterior.

As capturas de tela em `docs/` são renderizadas a partir do código real da tela com
Robolectric (gráficos nativos): `cd tools/screenshots && mvn test` depois do `./build.sh`.
Os ícones coloridos com letra são substitutos usados só nas imagens; no celular aparecem os
ícones de verdade dos apps.

Fonte: VT323, de Peter Hull (SIL Open Font License).
