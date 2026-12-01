# NEXTERM

> Your terminal. Your environment.

NEXTERM é um terminal Android nativo escrito em Kotlin. A versão inicial executa comandos reais usando `/system/bin/sh`, dentro do espaço privado do aplicativo.

## Estado atual — 0.1.0

- Execução real de comandos no shell do Android.
- Sessões independentes, com criação, troca e encerramento.
- Histórico de comandos persistente.
- Comandos encadeados, argumentos, pipes e redirecionamentos suportados pelo shell.
- Saída selecionável e rolagem automática.
- Interface minimalista em preto e branco.

### Limitações conhecidas

Esta versão ainda não é uma distribuição GNU/Linux e não substitui o Termux. Ela não inclui root, PTY/terminal ANSI completo, gerenciador de pacotes Linux, editor, gerenciador de arquivos ou ferramentas como Python e Node.js. O shell e os comandos disponíveis dependem do Android e das permissões do aplicativo.

## Gerar o APK pelo GitHub Actions

O workflow `.github/workflows/build.yml` compila o APK automaticamente:

1. Envie o conteúdo desta pasta para a raiz de um repositório GitHub.
2. Garanta que a branch principal se chame `main` (ou envie para `dev`).
3. Abra a aba **Actions** no repositório.
4. Selecione **Build NEXTERM APK**.
5. Aguarde a execução terminar com sucesso.
6. Abra a execução e baixe o artefato **nexterm-debug-apk**.
7. Extraia o arquivo ZIP baixado e instale `app-debug.apk` no Android.

Também é possível iniciar manualmente em **Actions → Build NEXTERM APK → Run workflow**.

O APK `debug` é assinado com a chave de depuração gerada pelo Android Gradle Plugin e serve para testes. Para distribuir uma versão de produção, será necessário configurar uma chave de assinatura própria e protegê-la como segredo do GitHub.

## Requisitos da compilação

- JDK 17
- Gradle 8.7
- Android SDK Platform 34
- Android Build Tools 34.0.0

O GitHub Actions instala essas ferramentas automaticamente durante a compilação.

## Estrutura

```text
nexterm/
├── .github/workflows/build.yml
├── app/
│   ├── src/main/
│   │   ├── java/dev/nexterm/
│   │   │   ├── MainActivity.kt
│   │   │   ├── Session.kt
│   │   │   └── History.kt
│   │   ├── res/values/themes.xml
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── docs/ARCHITECTURE.md
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Próximas etapas

- **0.2:** gerenciador de arquivos.
- **0.3:** editor de código.
- **0.4:** integração com Git, scripts e servidor HTTP local.
- **1.0:** integração dos módulos e preparação para distribuição.

## Licença

Ainda não definida. Escolha uma licença antes de publicar o projeto como código aberto.
