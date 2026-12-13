# YomuDoom Changelog

## 0.21.22

### Português (Brasil)

- A tela **Apoie o projeto** passa a enviar um contador anônimo e agregado (abertura da tela, toques em Patreon/Stripe e cópia da chave Pix), sem identificadores ou dados pessoais. O envio é feito em segundo plano e nunca atrasa a abertura dos links.
- Atualiza a política de privacidade para descrever esse contador.
- Atualiza o link do Patreon para a nova página (patreon.com/MarcoAlmeidaArch); o endereço antigo deixou de funcionar.
- A tela de apoio explica que Patreon, Stripe e Pix são formas diferentes de doar para a mesma pessoa, Marco Almeida, desenvolvedor do YomuDoom e de outros apps gratuitos (como o MtgaTutor), por isso as páginas de pagamento mostram o nome dele.

### English

- The **Support us** screen now sends an anonymous, aggregated counter (screen open, Patreon/Stripe taps and Pix key copy) with no identifiers or personal data. It runs in the background and never delays opening the links.
- Updates the privacy policy to describe this counter.
- Updates the Patreon link to the new page (patreon.com/MarcoAlmeidaArch); the old address no longer works.
- The support screen explains that Patreon, Stripe and Pix are different ways to donate to the same person, Marco Almeida, YomuDoom's developer, who also maintains other free apps (such as MtgaTutor), which is why the payment pages show his name.

## 0.21.21

### Português (Brasil)

- Melhora o recorte e a ordenação do **Modo Balão**:
  - Passa a detectar também **balões escuros/pretos** completos (evitando cortes nas letras da borda).
  - Evita fatiar um mesmo balão vertical em dois e aumenta o padding do recorte.
  - Melhora a divisão de painéis e a tolerância de linha na ordenação RTL de mangás.

### English

- Improves **Bubble Mode** cropping and reading order:
  - Adds **dark/black speech bubble** detection so text edges are not clipped.
  - Prevents vertically stacked text blocks inside a single bubble from being split.
  - Improves panel gutter detection and RTL row sorting tolerance.

## 0.21.20

### Português (Brasil)

- Corrige crash (`NullPointerException` no ML Kit com R8) ao ativar o **Modo Balão** na versão release:
  - Adiciona regras de keep para o ML Kit no ProGuard/R8, inicializa `MlKitContext` com o contexto da aplicação e protege o detector contra falhas de inicialização.

### English

- Fixes crash (`NullPointerException` in ML Kit under R8) when enabling **Bubble Mode** in release builds:
  - Adds ML Kit ProGuard/R8 keep rules, initializes `MlKitContext` with application context, and guards detector initialization.

## 0.21.19

### Português (Brasil)

- Reformula o **Modo Balão** com validação por OCR e animação no lugar:
  - Valida cada balão com ML Kit Text Recognition offline, eliminando falsos positivos em áreas sem texto e separando balões colados em ordem fiel de mangá.
  - Exibe o balão crescendo suavemente na sua própria posição original sobre a página, mantendo o contexto ao redor.

### English

- Reworks **Bubble Mode** with offline OCR validation and in-place growth animation:
  - Validates each bubble with on-device ML Kit Text Recognition, eliminating non-text false positives and splitting compound bubbles in true manga reading order.
  - Smoothly grows the active bubble in-place over its original position on the page.

## 0.21.18

### Português (Brasil)

- Corrige falha nativa (`SIGSEGV`) ao ativar o **Modo Balão** em páginas AVIF/WebP:
  - Substitui a decodificação via `BitmapFactory` pelo `tachiyomi.decoder.ImageDecoder` nativo do leitor e remove `recycle()` manual de bitmaps.

### English

- Fixes native crash (`SIGSEGV`) when enabling **Bubble Mode** on AVIF/WebP pages:
  - Replaces `BitmapFactory` decoding with the reader's native `tachiyomi.decoder.ImageDecoder` and removes manual bitmap `recycle()`.

## 0.21.17

### Português (Brasil)

- Aprimora o **Modo Balão** no leitor:
  - Fecha automaticamente os menus do leitor ao ativar o Modo Balão, exibindo o balão ampliado imediatamente.
  - Ajusta os limiares do detector para scans comprimidos e textos curtos, com fallback automático para os quadros em ordem de leitura quando não houver balões isolados.

### English

- Improves **Bubble Mode** in the reader:
  - Automatically closes reader menus when enabling Bubble Mode so the enlarged bubble overlay appears immediately.
  - Tunes detector thresholds for compressed scans and short text, with automatic panel fallback in reading order when no isolated bubbles are found.

## 0.21.16

### Português (Brasil)

- Adiciona o **Modo Balão** no leitor de mangás:
  - Detecção on-device de painéis e balões de fala com ordenação automática de leitura (RTL para mangás e LTR para HQs).
  - Exibição ampliada do balão atual em overlay animado, avançando para o próximo balão (e próxima página/capítulo) a cada toque na tela.
  - Botão de atalho na barra inferior do leitor para ativar/desativar o modo rapidamente.

### English

- Adds **Bubble Mode** to the manga reader:
  - On-device panel and speech bubble detection with automatic reading-order sorting (RTL for manga, LTR for comics).
  - Enlarged animated bubble overlay that advances to the next bubble (and next page/chapter) on each tap.
  - Quick toggle button in the reader bottom bar.

## 0.21.15

### Português (Brasil)

- Corrige e aprimora de forma definitiva o reconhecimento de mangás e capítulos baixados ao reinstalar ou atualizar o app:
  - Elimina cache obsoleto e força reindexação imediata do disco de downloads ao atualizar a versão do aplicativo (`dl_index_cache_v5`).
  - Implementa busca e correspondência ultra resiliente a diferenças de maiúsculas/minúsculas, pontuação, acentuação e caracteres Unicode nos nomes das pastas de mangás (`findMangaDir`).
  - Adiciona busca cruzada de mangás baixados: caso a fonte original não esteja identificada, o leitor e a biblioteca buscam os capítulos nas pastas de download existentes.
  - Implementa tolerância a hashes de URL e extensões (`.cbz`, `.zip`) na detecção de capítulos baixados, permitindo que capítulos sejam reconhecidos mesmo se a URL da fonte tiver mudado.
  - Permite leitura direta caso o usuário selecione uma pasta de armazenamento que já contenha as pastas das fontes ou mangás diretamente.

### English

- Fully fixes and hardens detection and recognition of downloaded manga and chapters after app reinstall or update:
  - Discards stale disk caches and forces immediate re-indexing of download directories upon app upgrade (`dl_index_cache_v5`).
  - Implements highly resilient case-insensitive and normalized alphanumeric directory matching for manga titles (`findMangaDir`).
  - Adds cross-directory fallback: if a source ID is unmapped, both the library and reader locate the manga's chapters across existing download folders.
  - Adds tolerance for URL MD5 hashes and archive extensions (`.cbz`, `.zip`) in chapter directory detection, keeping chapters marked as downloaded even if source URLs shifted.
  - Supports base storage locations that directly contain source or manga folders without requiring a nested `downloads` subfolder.

## 0.21.14

### Português (Brasil)

- Corrige o reconhecimento de capítulos baixados após reinstalar o app e restaurar backup:
  - Adiciona `SourcesRestorer` para restaurar e persistir fontes stub diretamente no banco de dados durante a restauração do backup, preservando nome e idioma da fonte mesmo antes de reinstalar as extensões.
  - Salva o idioma da fonte (`lang`) nos metadados de backup de fontes (`BackupSource`), garantindo correspondência exata das pastas de download.
  - Implementa resolução dinâmica e auto-descoberta no `DownloadCache`: caso uma pasta de download pertença a uma fonte ainda não mapeada, o app analisa o nome da pasta e as obras internas comparando com o banco de dados e registra a fonte automaticamente.
  - Atualiza `DownloadProvider` para buscar diretórios de fontes e mangás por correspondência aproximada e fallback de caracteres não-ASCII, garantindo que capítulos baixados sejam encontrados e possam ser lidos mesmo offline ou sem extensões instaladas.
  - Conecta o `DownloadCache` às mudanças de extensões instaladas (`installedExtensionsFlow`) e invalida o cache persistido se estiver vazio ao inicializar com arquivos presentes no disco.
  - Protege `StorageManager` contra seleção aninhada caso o usuário selecione a própria pasta `downloads` como local de armazenamento.

### English

- Fixes downloaded chapters not being recognized after reinstalling the app and restoring a backup:
  - Adds `SourcesRestorer` to restore and persist stub sources into the database during backup restoration, retaining source name and language even before reinstalling extensions.
  - Saves source language (`lang`) in source backup metadata (`BackupSource`) for exact download folder matching.
  - Implements dynamic source resolution and auto-discovery in `DownloadCache`: if a download folder belongs to a source not yet mapped, it inspects folder names and inner manga against the database to automatically register the source.
  - Enhances `DownloadProvider` to locate source and manga directories using fuzzy/cache matching and non-ASCII fallback, enabling offline reading even without installed extensions.
  - Observes `installedExtensionsFlow` in `DownloadCache` to instantly refresh index upon extension installation and invalidates empty disk cache on startup when folders exist on disk.
  - Guards `StorageManager` against nested directory creation if the user selects the `downloads` folder as their base storage location.

## 0.21.13

### Português (Brasil)

- Elimina totalmente a adivinhação externa automática em lote:
  - "Recuperar capas ausentes" agora busca estritamente as capas originais das fontes instaladas das obras, sem consultar bancos de dados externos automaticamente, prevenindo definitivamente a troca de capas entre obras diferentes.
  - Injeta cabeçalhos oficiais da extensão de origem (User-Agent, Referer) nas requisições de capa para evitar bloqueios anti-hotlink e erros 403.
  - "Restaurar capas originais" limpa de forma abrangente todas as capas customizadas atribuídas incorretamente e remove arquivos de placeholder corrompidos, forçando a revalidação imediata das artes originais da fonte.
  - A seleção de capas de terceiros (AniList, MangaDex, Kitsu) permanece disponível exclusivamente via seleção manual consciente na tela de detalhes da obra ("Editar capa" -> "Capas disponíveis").

### English

- Completely removes automated external guessing in bulk operations:
  - "Recover missing covers" now strictly retrieves official artwork from the manga's own source extension without querying external databases, permanently preventing cross-title cover mixups.
  - Injects official source extension headers (User-Agent, Referer) during cover fetching to avoid 403 or anti-hotlink blocks.
  - "Restore original covers" thoroughly purges all misassigned custom covers and cleans placeholder artifacts, instantly reverting every manga back to its authentic source cover.
  - Third-party cover searching (AniList, MangaDex, Kitsu) remains available exclusively through conscious manual selection in the manga details screen ("Edit cover" -> "Available covers").

## 0.21.12

### Português (Brasil)

- Corrige travamento na recuperação de capas em bibliotecas grandes:
  - Adiciona fechamento estrito de conexões HTTP (`use`), evitando esgotamento de conexões no pool do OkHttp.
  - Implementa cliente HTTP dedicado para capas com timeouts rápidos (5s connect / 8s read / 10s call).
  - Adiciona timeout individual de 15 segundos por obra, garantindo que um link indisponível ou lento nunca bloqueie o restante da fila.
  - Limita buscas externas a no máximo 2 variações de título para evitar throttling e rate-limiting (429).

### English

- Fixes cover recovery freeze/hang on large libraries:
  - Enforces strict HTTP response closure (`use`), preventing OkHttp connection pool starvation.
  - Adds dedicated cover HTTP client with fast timeouts (5s connect / 8s read / 10s call).
  - Adds 15-second per-entry timeout, ensuring slow or dead links never hang the recovery queue.
  - Limits external queries to at most 2 variations per title to prevent throttling and rate-limiting (429).

## 0.21.11

### Português (Brasil)

- Ao clicar na notificação de conclusão da recuperação de capas ausentes, o app agora abre a tela "Capas atualizadas" exibindo o nome e a capa de todas as obras atualizadas (com toque para abrir os detalhes da obra).
- A notificação de conclusão expandida agora exibe a lista dos títulos atualizados diretamente na gaveta de notificações do Android.

### English

- Tapping the missing covers recovery completion notification now opens the "Updated covers" screen showing the title and cover of all updated entries (with tap to open manga details).
- The expanded completion notification now shows the list of updated titles directly in Android's notification shade.

## 0.21.10

### Português (Brasil)

- Adiciona a ação "Restaurar capas originais" no menu da Biblioteca para redefinir instantaneamente as capas das obras para as artes originais das fontes instaladas.
- Garante prioridade absoluta para a capa original da fonte do mangá em "Recuperar capas ausentes", impedindo que buscas online sobrescrevam capas existentes.
- Exige compatibilidade estrita de título (score >= 60) e suporte a títulos alternativos para capas online, eliminando atribuições de obras aleatórias (como O Soldado Esqueleto recebendo The Beginning After the End).
- Remove o Kitsu como provedor primário de buscas automáticas por retornar mangás arbitrários para títulos em português.

### English

- Adds "Restore original covers" action in Library menu to instantly reset covers back to their original source artwork.
- Guarantees top priority for the manga's original source cover during "Recover missing covers", preventing online searches from overwriting valid source covers.
- Requires strict title matching (score >= 60) including alternative titles, preventing completely unrelated manga covers from being assigned.
- Demotes Kitsu in automated recovery to prevent arbitrary replacements on localized titles.

## 0.21.9

### Português (Brasil)

- Bloqueia e descarta o banner de aviso anti-hotlink do MangaDex ("You can read this at MangaDex") em toda a aplicação.
- Adiciona envio automático do cabeçalho `Referer: https://mangadex.org/` em todas as requisições de imagens do MangaDex para carregar as capas oficiais reais em vez do placeholder.
- Expande a detecção de capas corrompidas no cache para expurgar automaticamente qualquer imagem que seja o banner do MangaDex.
- "Recuperar capas ausentes" agora detecta obras com essa capa indevida e as substitui imediatamente pelas artes oficiais limpas do AniList e Kitsu.
- Prioriza pôsteres oficiais do AniList e Kitsu antes de fontes secundárias.
- Fecha imediatamente o diálogo de notas de atualização ao clicar em baixar, mantendo o progresso unicamente na barra de notificações sem flickers.

### English

- Completely filters out and discards the MangaDex anti-hotlink placeholder banner ("You can read this at MangaDex").
- Automatically injects `Referer: https://mangadex.org/` header across all MangaDex image requests to load real covers instead of placeholder banners.
- Extends cover cache validation to purge any cached MangaDex placeholder banners.
- "Recover missing covers" now detects entries with placeholder images and replaces them with pristine official posters from AniList and Kitsu.
- Prioritizes official AniList and Kitsu posters over secondary sources.
- Immediately closes the update patch notes dialog upon clicking download, showing progress only in the notification bar without flickering.

## 0.21.8

### Português (Brasil)

- Corrige encerramento inesperado (crash) no Guia Inicial ao clicar em "Restaurar backup" ou "Instalar fontes recomendadas".
- Atualiza o nome de arquivos de relatórios e erros para o padrão YomuDoom (`yomudoom_crash_logs.txt`, `yomudoom_restore_error.txt`, `yomudoom_update_errors.txt`, `yomudoom_library.csv`).
- Aprimora a recuperação de capas ausentes na biblioteca, descartando respostas corrompidas de erro/HTML e baixando as capas oficiais.
- Otimiza o ranqueamento de capas online priorizando títulos idênticos sobre spin-offs ou obras secundárias (como Kaiju No. 8).
- Restaura a experiência original e limpa de atualização do aplicativo via barra de notificações.

### English

- Fixes crash in Onboarding Guide when clicking "Restore backup" or "Install recommended sources".
- Updates report and error log file names to YomuDoom branding (`yomudoom_crash_logs.txt`, `yomudoom_restore_error.txt`, `yomudoom_update_errors.txt`, `yomudoom_library.csv`).
- Improves library missing cover recovery by cleaning up corrupted/HTML error files from cache and downloading official posters.
- Optimizes online cover search ranking to prioritize exact title matches over spin-offs (such as Kaiju No. 8).
- Restores clean in-app update experience with status bar notification downloads.

## 0.21.7

### Português (Brasil)

- Reformula a busca de Capas Disponíveis trazendo apenas artes oficiais distintas (Capa original da Fonte, AniList, Kitsu e capa principal do MangaDex).
- Remove a iteração de centenas de volumes/capítulos individuais quebrados.
- Integra a API GraphQL do AniList para obter pôsteres oficiais em alta resolução.
- Corrige bloqueio de carregamento de imagens do MangaDex aplicando User-Agent dedicado no cliente de rede.

### English

- Overhauls Available Covers search to only return distinct official cover arts (Source original cover, AniList, Kitsu, and MangaDex main cover).
- Removes the repetitive iteration of hundreds of individual broken volume/chapter covers.
- Integrates AniList GraphQL API for high-resolution official posters.
- Fixes MangaDex image loading blocks by applying a dedicated User-Agent in the network client.

## 0.21.6

### Português (Brasil)

- Corrige o download de atualizações no aplicativo garantindo o reconhecimento de APKs universais nos lançamentos do GitHub.
- Exibe barra de progresso em tempo real (0% a 100%) no diálogo de atualização ao clicar em baixar.
- Abre automaticamente a tela do instalador de pacotes do Android assim que o download do APK é finalizado.

### English

- Fixes in-app update downloads by ensuring universal APKs from GitHub releases are properly recognized.
- Displays a real-time progress bar (0% to 100%) inside the update dialog when downloading starts.
- Automatically launches the Android package installer prompt as soon as the APK download finishes.

## 0.21.5

### Português (Brasil)

- Corrige busca de capas alternativas no MangaDex e Kitsu executando em segundo plano (`Dispatchers.IO`), evitando erro de rede na interface.
- Adiciona campo de pesquisa no diálogo de capas disponíveis para buscar por nomes alternativos ou em outros idiomas.
- Melhora o carregamento das imagens de capa com fallback nativo, tratamento de erros e placeholder.

### English

- Fixes alternative cover searching on MangaDex and Kitsu by running in the background (`Dispatchers.IO`), avoiding network on main thread errors.
- Adds a search field in the available covers dialog to query with alternative or localized titles.
- Improves cover image loading with native source fallback, error handling, and placeholders.

## 0.21.4

### Português (Brasil)

- Exibe barra de progresso em tempo real na notificação durante a recuperação de capas ausentes em massa na biblioteca.
- Adiciona opção para visualizar e selecionar capas alternativas diretamente na tela da obra (capas de volumes do MangaDex e pôsteres do Kitsu).
- Permite trocar ou definir a capa da obra facilmente pelo menu da obra, pelo diálogo de visualização da capa ou no painel de capa ausente.

### English

- Displays a real-time progress bar in notification during mass recovery of missing covers in the library.
- Adds option to browse and select alternative covers directly from the manga screen (volume covers from MangaDex and posters from Kitsu).
- Allows changing or setting the manga cover easily from the manga menu, the full cover dialog, or the missing cover panel.

## 0.21.2

### Português (Brasil)

- Pergunta a idade na primeira instalação para configurar a exibição de conteúdo +18.
- Torna o estado do filtro +18 mais visível quando esse conteúdo está desativado.
- Mantém a escolha de idade local ao dispositivo, sem incluí-la ou sobrescrevê-la em backups.

### English

- Asks for age on first install to configure whether 18+ content is shown.
- Makes the 18+ filter state clearer when this content is disabled.
- Keeps the age choice local to the device without including or overwriting it in backups.

## 0.21.1

### Português (Brasil)

- Remove a loja de extensões pré-configurada; novas instalações começam sem lojas.
- Mantém lojas e extensões já configuradas por usuários existentes.
- Mantém cadastro manual de lojas externas com aviso de segurança e responsabilidade.
- Remove deeplinks de lojas, recomendações de fontes e instalação coletiva de extensões.
- Remove a variante e os recursos planejados para a Google Play.

### English

- Removes the preconfigured extension store; new installations start with no stores.
- Preserves stores and extensions already configured by existing users.
- Keeps manual external-store configuration with a security and responsibility notice.
- Removes store deeplinks, source recommendations, and bulk extension installation.
- Removes the planned Google Play variant and assets.

## 0.21.0

### Português (Brasil)

- Inicia a beta pública do YomuDoom no GitHub.
- Corrige a verificação de permissão de instalação no Android 8 e 9 e mantém a compatibilidade com HyperOS.
- Corrige a atualização de idioma no calendário de próximos lançamentos.
- Adiciona uma política de privacidade pública e acessível pela tela Sobre.
- Torna o lint de release obrigatório e adiciona análise CodeQL.
- Adiciona SHA-256 e impressão digital do certificado aos releases oficiais.

### English

- Starts the public YomuDoom beta on GitHub.
- Fixes install-permission detection on Android 8 and 9 while preserving HyperOS compatibility.
- Fixes locale updates in the upcoming releases calendar.
- Adds a public privacy policy accessible from the About screen.
- Makes release lint mandatory and adds CodeQL analysis.
- Adds SHA-256 and the signing certificate fingerprint to official releases.

## 0.20.24

- Changed the default chapter order for new titles to ascending.
- Kept manually selected chapter ordering for each title unchanged.
- Kept the manual “Check for updates” action available in the About screen.

## 0.20.23

- Added a manual “Check for updates” action to the About screen.
- Reduced the automatic update-check interval from three days to one day.
- Ensured manual checks bypass the automatic interval and provide visible feedback.

## 0.20.22

- Added voluntary support options through Patreon, Stripe, and Pix.
- Added a Pix copy action and kept all support options free of rewards or exclusive features.
- Added a neutral support reminder shown only after six months of use.

## 0.20.21

- Documented the exact Mihon baseline and the complete YomuDoom modification inventory.
- Removed obsolete donation strings and cleaned visible Mihon branding from all translations.
- Added the public security policy, ownership rules, and repository hardening documentation.
- Documented extension and tracker compatibility boundaries.

## 0.20.20

- Added HyperOS-compatible permission detection through Android AppOps.
- Kept onboarding permission checks synchronized while the step is visible.

## 0.20.19

- Fixed onboarding permission checks not refreshing after returning from Android or HyperOS settings.
- Added safe fallbacks when device permission settings cannot be opened.
- Prevented intermittent onboarding crashes caused by unavailable system settings activities.

## 0.20.18

- Added a YomuDoom launcher icon generated specifically for the project.
- Stopped Webtoon auto-scroll whenever the reader is touched.
- Preserved the selected chapter order and centered the last opened chapter when entering a library title.
- Consolidated project identity, attribution, and release documentation for the new repository baseline.

## 0.20.17

- Added a subtle indicator when 18+ content is hidden.
- Improved extension onboarding guidance.
- Added a refresh button to the Recommendations tab.
- Replaced the full-screen update page with a compact dialog.
- Fixed the startup crash caused by the missing NSFW filter registration.

## 0.20.16

- Changed the Android application ID to `app.yomudoom` and the Debug suffix to `app.yomudoom.dev`.
- Added YomuDoom branding, launcher icon, splash icon, and notification icons.
- Removed donation campaigns, Support Us, legacy help links, and external Mihon social links.
- Removed the WhatsApp APK helper; releases are distributed through GitHub.
- Added GitHub-based update configuration for `YomuDoom/YomuDoom`.

## 0.20.15

- Moved Continue reading to a themed floating action button.
- Adjusted the button to a 75dp touch target.

## 0.20.10 - 0.20.14

- Added the YomuDoom onboarding feature guide.
- Fixed the onboarding scroll crash.
- Added onboarding descriptions for search, similar works, recommendations, auto-scroll, and automatic ordering.
- Added similar works and local recommendations.
- Added configurable Webtoon auto-scroll.
- Improved consolidated search and source ordering.

## 0.20.1 - 0.20.9

- Added progressive source loading and cached source state.
- Added source grouping and consolidated search selection.
- Added source language details and search mode controls.
