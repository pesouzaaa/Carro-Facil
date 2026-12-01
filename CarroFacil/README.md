# Carro Fácil – Kotlin + XML

Sete Activities nativas: Splash, Login, Cadastro, Pesquisa, Conferir aluguel, Pagamento e Painel do administrador. Não é necessário instalar bibliotecas de interface externas. A Splash abre o Login em 2 segundos; o Login abre o Cadastro; o Cadastro valida os dados e retorna ao Login. O login de cliente abre a pesquisa de veículos; o login do administrador abre o painel de administração.

## Como usar no Android Studio (recomendado)

1. Extraia o ZIP.
2. No Android Studio, crie um projeto **Empty Views Activity** (não Empty Activity/Compose), nome `CarroFacil`, package name `com.example.carrofacil`, linguagem Kotlin, Minimum SDK API 26.
3. Feche o projeto ou aguarde a sincronização. Faça backup se já houver código. Substitua a pasta `app/src/main` do projeto recém-criado pela pasta `app/src/main` deste ZIP. Mantenha os arquivos Gradle e o wrapper que o Android Studio gerou. Confirme que o namespace é `com.example.carrofacil` e que o minSdk é pelo menos 26. Para reproduzir o comportamento das barras do sistema deste exemplo, use targetSdk 34 (projeto acadêmico); SDK mais recente pode exigir tratamento de edge-to-edge/insets. Se houver `MainActivity` antiga, remova-a ou deixe-a sem entrada no manifesto.
4. Sincronize o Gradle e execute `app` em um emulador ou celular Android 8.0 (API 26) ou superior.

O ZIP também inclui os arquivos Gradle de um projeto independente (AGP 8.7.3, Kotlin 2.0.21, Gradle 8.9, JDK 17, compileSdk 35, targetSdk 34). O wrapper binário não está incluído. Para abrir diretamente, use uma instalação local do Gradle 8.9 no Android Studio, ou execute `gradle wrapper --gradle-version 8.9` com Gradle disponível. O primeiro método (criar Empty Views Activity e copiar a pasta) evita essa etapa. Será necessário acesso aos repositórios e SDK instalado.

## Painel do administrador

Ao abrir o app pela primeira vez, a conta de administrador é criada automaticamente:

- E-mail: `admin@carrofacil.com`
- Senha: `Admin1234`

No painel, o administrador vê os clientes cadastrados (pode removê-los) e as reservas confirmadas nesta sessão (pode cancelá-las). As reservas ficam só na memória, então somem ao fechar o app.

## Arquivos

- `SplashActivity.kt` / `activity_splash.xml`
- `LoginActivity.kt` / `activity_login.xml`
- `CadastroActivity.kt` / `activity_cadastro.xml`
- `UsuarioStore.kt`: cadastro e autenticação local, com hash PBKDF2 e salt aleatório; também guarda a conta de administrador.
- `AdminActivity.kt` / `activity_admin.xml`: painel do administrador (clientes e reservas).
- `res/values`: textos, cores, estilos; `res/drawable`: campos, botão e logo vetorial provisória.

## Teste manual (dados fictícios)

1. Abra o app, aguarde a Splash e toque em Cadastre-se.
2. Use um nome de teste, CPF de exemplo `52998224725`, telefone fictício `11999999999`, e-mail `teste@example.com` e senha `Teste1234` (repita a senha). Não use dados pessoais reais.
3. Crie a conta. Entre com o mesmo e-mail e senha. Deve aparecer o diálogo de sucesso.
4. Teste também e-mail inválido, senha curta, CPF inválido, confirmação divergente, e-mail duplicado e senha incorreta.
5. Feche e reabra o aplicativo: o cadastro deve continuar disponível até limpar os dados ou desinstalar.

## Fluxo das telas

Splash → Login → Pesquisa de veículos → Conferir aluguel → Pagamento → Confirmação. O cadastro (Cadastro) é acessado pelo Login.

- **Pesquisa** (`PesquisaActivity`): filtra por período, modelo e categoria; mostra apenas veículos sem sobreposição com reservas confirmadas (RN05).
- **Conferir aluguel** (`ConferirAluguelActivity`): resumo do período e do valor, escolha dos locais e dados do condutor, com validação de CPF, telefone, CNH e idade (RN06).
- **Pagamento** (`PagamentoActivity`): cartão de crédito, débito ou Pix. O gateway é simulado: a reserva só é confirmada após a aprovação (RN01) e a fatura é emitida em seguida (RN07). Cartões com final 0000 são recusados para demonstrar o caso de recusa.
- `Modelos.kt`: catálogo de veículos, modelo de reserva, armazenamento em memória e validação de CPF.

O projeto é um protótipo acadêmico, não um sistema de autenticação pronto para produção. Não há API, recuperação de senha, login remoto, controle de sessão nem armazenamento de CPF/telefone. O hash é calculado de forma síncrona para manter o exemplo simples. A logo e as cores são provisórias. Os arquivos foram revisados estaticamente, mas não compilados nem executados em emulador neste ambiente.
