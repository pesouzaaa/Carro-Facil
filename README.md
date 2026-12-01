# Carro Fácil

**Alugue um carro de forma simples e rápida.**

Aplicativo Android de locação de veículos, desenvolvido como projeto acadêmico da disciplina IES III no curso de Análise e Desenvolvimento de Sistemas. O cliente cria a conta, escolhe o período, encontra um carro disponível, informa os dados do condutor e paga. O administrador acompanha os clientes cadastrados e as reservas confirmadas.

> Este repositório é um **protótipo funcional**. O pagamento é simulado e as reservas ficam só na memória do app. Veja [Limitações](#limitações).

---

## Sumário

- [Funcionalidades](#funcionalidades)
- [Fluxo do aplicativo](#fluxo-do-aplicativo)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Como testar](#como-testar)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Requisitos atendidos](#requisitos-atendidos)
- [Limitações](#limitações)
- [Equipe](#equipe)

---

## Funcionalidades

### Cliente

- **Cadastro**: nome completo, CPF (com validação dos dígitos verificadores), telefone com DDD, e-mail e senha com no mínimo 8 caracteres. O app não aceita e-mail repetido.
- **Login** com e-mail e senha.
- **Pesquisa de veículos** por período de retirada e devolução, nome do modelo e categoria (Econômico, SUV ou Luxo). Só aparecem os carros livres no período escolhido.
- **Conferência do aluguel**: resumo com veículo, período, número de diárias e valor total, mais a escolha dos locais de retirada e devolução.
- **Dados do condutor**: CPF, data de nascimento (mínimo de 18 anos), telefone, número da CNH (11 dígitos), categoria e validade da CNH. A CNH precisa estar válida até o fim do aluguel.
- **Pagamento** por cartão de crédito, cartão de débito ou Pix, com um gateway simulado.
- **Confirmação** com código da reserva (`CF######`) e número da fatura (`FAT-######`).

### Administrador

- Lista os clientes cadastrados e permite **remover** uma conta.
- Lista as reservas confirmadas e permite **cancelar** uma reserva.

### Regras de negócio aplicadas

| Regra | Como funciona no app |
| --- | --- |
| Diárias | Retirada e devolução no mesmo dia contam como 1 diária |
| Datas | A retirada não pode ser no passado, e a devolução não pode ser antes da retirada |
| Sem sobreposição (RN05) | Um veículo não pode ter duas reservas confirmadas em períodos que se cruzam. A disponibilidade é checada de novo antes de cobrar |
| Pagamento aprovado (RN01) | A reserva só é confirmada depois que o pagamento é aprovado. Se for recusado, o carro continua livre |
| Condutor (RN06) | Exige maioridade e CNH válida até a data de devolução |
| Fatura (RN07) | É emitida automaticamente após a aprovação do pagamento |
| Dados do cartão (RNF01) | Não são guardados e são apagados da tela após a confirmação |

---

## Fluxo do aplicativo

```mermaid
flowchart LR
    S[Splash] --> L[Login]
    L -->|Cadastre-se| C[Cadastro]
    C -->|conta criada| L
    L -->|cliente| P[Pesquisa de veículos]
    L -->|administrador| A[Painel do administrador]
    P -->|Alugar| CA[Conferir aluguel<br/>e dados do condutor]
    CA -->|Ir para pagamento| PG[Pagamento]
    PG -->|aprovado| OK[Reserva confirmada]
    PG -->|recusado| PG
    OK -->|Voltar à pesquisa| P
```

---

## Tecnologias

| Item | Versão |
| --- | --- |
| Linguagem | Kotlin 2.0.21 |
| Android Gradle Plugin | 8.7.3 |
| Gradle (wrapper) | 8.9 |
| JDK | 17 |
| `compileSdk` / `targetSdk` | 35 / 34 |
| `minSdk` | 26 (Android 8.0) |

O app usa só a API nativa do Android (`Activity`, layouts XML e `SharedPreferences`), sem bibliotecas externas.

**Segurança das senhas:** as contas ficam no `SharedPreferences`. O app nunca grava a senha em si, só um hash **PBKDF2-HMAC-SHA256** com salt aleatório de 16 bytes e 210.000 iterações. A comparação é feita em tempo constante.

---

## Como executar

### Pelo Android Studio

1. Clone o repositório:
   ```bash
   git clone https://github.com/pesouzaaa/Carro-Facil.git
   ```
2. No Android Studio, abra a pasta **`CarroFacil`** (não a raiz do repositório).
3. Aguarde a sincronização do Gradle. O Android Studio cria o `local.properties` com o caminho do seu Android SDK.
4. Escolha um emulador ou celular com Android 8.0 ou superior e clique em **Run**.

### Pela linha de comando

Com o Android SDK instalado e a variável `ANDROID_HOME` configurada:

```bash
cd CarroFacil
chmod +x gradlew            # só no Linux/macOS
./gradlew assembleDebug     # no Windows: gradlew.bat assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## Como testar

### Conta de administrador

O app cria esta conta automaticamente na primeira vez que a tela de login abre:

| E-mail | Senha |
| --- | --- |
| `admin@carrofacil.com` | `Admin1234` |

> Credencial fixa no código, só para demonstração.

### Pagamento simulado

| Forma de pagamento | Resultado |
| --- | --- |
| Pix | Sempre aprovado |
| Cartão com final **0000** | Recusado |
| Qualquer outro cartão válido | Aprovado |

O cartão precisa ter de 13 a 19 dígitos, validade futura no formato MM/AA e CVV de 3 ou 4 dígitos. O processamento leva cerca de 1,5 segundo.

### Roteiro rápido

1. Crie uma conta de cliente (use um CPF válido) e faça login.
2. Escolha as datas, filtre por categoria e toque em **Alugar**.
3. Preencha os dados do condutor e vá para o pagamento.
4. Pague com Pix e anote o código da reserva.
5. Saia e entre como administrador: a reserva aparece no painel.
6. Faça uma nova pesquisa para o mesmo período: o carro reservado não aparece mais.

### Catálogo de demonstração

São 9 veículos em 3 unidades (Centro, Zona Sul e Aeroporto):

| Categoria | Modelos | Diária |
| --- | --- | --- |
| Econômico | Fiat Mobi, Chevrolet Onix, Hyundai HB20 | R$ 89,90 a R$ 109,90 |
| SUV | Jeep Renegade, Hyundai Creta, Toyota Corolla Cross | R$ 219,90 a R$ 259,90 |
| Luxo | Volvo XC60, BMW X1, Mercedes-Benz C200 | R$ 459,90 a R$ 529,90 |

---

## Estrutura do projeto

```
CarroFacil/
├── build.gradle.kts, settings.gradle.kts, gradle.properties
├── gradlew, gradlew.bat, gradle/wrapper/
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/carrofacil/
        │   ├── SplashActivity.kt           # abertura (2 s) e ida para o login
        │   ├── LoginActivity.kt            # login e direcionamento cliente/admin
        │   ├── CadastroActivity.kt         # cadastro de cliente
        │   ├── PesquisaActivity.kt         # pesquisa por período, modelo e categoria
        │   ├── ConferirAluguelActivity.kt  # resumo, locais e dados do condutor
        │   ├── PagamentoActivity.kt        # pagamento simulado e confirmação
        │   ├── AdminActivity.kt            # painel do administrador
        │   ├── UsuarioStore.kt             # contas no SharedPreferences (hash PBKDF2)
        │   └── Modelos.kt                  # Veiculo, Reserva, Catalogo, ReservaStore, Validacao
        └── res/
            ├── layout/                     # uma tela por Activity
            ├── layout-land/                # cadastro em modo paisagem
            ├── drawable/                   # ícones e fundos
            └── values/                     # textos, cores e estilos
```

---

## Requisitos atendidos

A numeração segue o documento do projeto (versão 1.06).

| Requisito | Situação no protótipo |
| --- | --- |
| RF01 – Cadastrar Cliente | ✅ Nome, CPF, telefone, e-mail e senha (sem endereço e data de nascimento) |
| RF02 – Realizar Login | ✅ Por e-mail e senha. Login com Google ainda não foi feito |
| RF03 – Consultar Veículos | ✅ Filtro por categoria e modelo. Faltam os filtros de preço e geolocalização |
| RF04 – Consultar Disponibilidade | ✅ Calendário nativo e checagem de conflito de datas |
| RF05 – Realizar Reserva | ✅ Período, locais e dados do condutor (sem horário) |
| RF06 – Processar Pagamento | ✅ Crédito, débito e Pix, com gateway simulado |
| RF11 – Gerenciar Reservas | 🟡 O administrador lista e cancela. O cliente ainda não altera nem cancela |
| RF07 a RF10, RF12 a RF15 | ⏳ Previstos no documento, ainda não implementados |
| RN01, RN05, RN07 | ✅ Implementadas |
| RN06 – Validação do Condutor | 🟡 Valida a CNH, mas ainda não compara a categoria da CNH com o veículo |
| RNF01 – Segurança | ✅ Os dados do cartão não são guardados |
| RNF12 – Segurança da Informação | 🟡 Senha com hash PBKDF2. Não há back-end nem comunicação em rede |

---

## Limitações

- **Reservas em memória:** as reservas confirmadas são apagadas quando o app é fechado. Só as contas ficam salvas no aparelho.
- **Sem back-end:** não há servidor nem banco de dados relacional. Previsto no RNF07.
- **Gateway simulado:** nenhuma cobrança real é feita.
- **Sem integrações externas:** ainda não há login com Google, Google Pay nem envio de e-mail de confirmação.
- **Catálogo fixo:** os veículos estão no código (`Catalogo` em `Modelos.kt`), sem tela de cadastro de veículos.

---

## Equipe

| Integrante | Papel no projeto |
| --- | --- |
| Renato Bertoni Lardosa Santos | Gerente de Projetos e Analista de Requisitos |
| Kaique dos Prazeres de Araújo | Engenheiro de Software e Analista de Sistemas |
| Lucas Lacerda Pereira | Designer (UX/UI) |
| Pedro Henrique Alves de Souza | Analista de Testes / QA |

São Paulo, 2026.
