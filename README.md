# Luau Editor 3D — projeto Android

Este é um invólucro Android com controles nativos básicos e o editor carregado diretamente do Render.

## Segurança e armazenamento
- O APK não contém `index.html`, CSS, JavaScript ou os arquivos do servidor.
- O conteúdo do editor é carregado por HTTPS de `https://luau-server.onrender.com/`.
- O WebView usa `LOAD_NO_CACHE`, bloqueia acesso a arquivos locais e conteúdo misto.
- O armazenamento web temporário é apagado ao encerrar a Activity e novamente antes de iniciar uma nova sessão.
- Cookies são apagados ao encerrar/iniciar: o usuário poderá precisar entrar novamente.
- `allowBackup=false` evita backup automático dos dados do aplicativo.

**Limite técnico:** enquanto o editor está aberto, o WebView precisa manter dados temporários em memória/armazenamento interno para que a aplicação web funcione. O Android WebView não oferece um modo oficial totalmente sem armazenamento. A limpeza reduz a persistência, mas não garante remoção forense imediata em caso de encerramento abrupto do processo. O conteúdo entregue ao navegador também pode ser inspecionado por alguém com controle do dispositivo; a proteção real do código sensível é mantê-lo no servidor.

## Gerar APK sem instalar ferramentas no celular
1. Crie um repositório GitHub e envie o conteúdo desta pasta para a raiz.
2. Abra a aba **Actions**.
3. Execute **Build Luau Editor Android APK** (Run workflow), ou faça push na branch `main`.
4. Abra a execução concluída e baixe o artefato `LuauEditor3D-debug-apk`.
5. Extraia o APK e instale no Android.

## Configuração
- URL atual: `https://luau-server.onrender.com/`
- applicationId: `com.tu.luaueditor3d` (mantido para compatibilidade com o pacote Android anterior).
- Para mudar a URL, edite `RENDER_URL` em `app/build.gradle.kts`.

## Importante
Esta primeira versão fornece uma estrutura Android funcional com barra nativa, navegação e carregamento remoto. Ela não reimplementa o editor inteiro em componentes Android nativos: o editor 3D existente continua sendo executado pelo WebView remoto para preservar as funções atuais sem empacotar o código-fonte no APK.
