# Arquitetura e decisões

- `Session.kt` — processo `sh` por sessão; thread leitora do stdout (stderr redirecionado) e executor de escrita para não bloquear a UI.
- `History.kt` — histórico em SharedPreferences (sem dados sensíveis).
- `MainActivity.kt` — UI em código (sem XML/AndroidX), preto/branco/cinza, monoespaçada.

## Decisões
- **Sem AndroidX**: app pequeno, inicialização rápida.
- **ProcessBuilder em vez de PTY**: PTY exige código nativo (JNI). Planejado para 0.1.x, junto com emulação de terminal ANSI.
- **Sem root**: roda no sandbox do app (`filesDir` como HOME); `/system/bin` fornece só ferramentas básicas do Android.
- Nenhum comando roda sem ação do usuário.

## Roadmap
0.2 Files · 0.3 Editor (destaque de sintaxe) · 0.4 Git/HTTP/Projetos (rootfs Linux em espaço de usuário) · 1.0 integração e docs.
