# LALA Home

Launcher Android em estilo pixel/retrô aconchegante: janelas com bordas chanfradas,
`clock.exe` com relógio grande e gatinho animado, menu em grade numerada, barra
inferior com botão **Start**, pontos de página e botões back/next.

## Recursos
- Página 1 com atalhos: Telefone, Mensagens, Contatos, Câmera, Galeria, Música, Navegador, Ajustes, Loja
- Páginas seguintes com todos os apps instalados (ícones "pixelizados"), em ordem alfabética
- Menu Start: Ajustes, Tema (5 temas), Nome, Relógio 12h/24h, Todos os apps, App de início, Créditos
- Deslize para os lados para trocar de página; segure um app para ver as informações; deslize para baixo para abrir as notificações
- Toque no relógio (alarmes), na data (agenda), no gatinho (♥) e no `_` para minimizar o relógio

## Build
Sem Gradle, apenas com pacotes do Ubuntu:

    apt-get install android-sdk-platform-23 aapt apksigner zipalign dalvik-exchange
    ./build.sh    # gera LALA-Home.apk

`keystore/debug.jks` é uma chave de depuração (senha `android`) mantida no repo para
que novas versões possam ser instaladas por cima da anterior.

Fonte: VT323, de Peter Hull (SIL Open Font License).
