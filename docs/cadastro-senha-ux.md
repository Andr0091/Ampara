# Cadastro — senha e organização

18/10/2026. Alteração restrita à interface do Cadastro.

- Ícones existentes de olho dentro de Senha e Confirmar senha, com visibilidade
  independente, inicialmente oculta e descrições Mostrar/Ocultar acessíveis.
- Força indicativa aparece somente com conteúdo: fraca em vermelho, média em
  laranja e forte em verde, com texto e barra para não depender somente de cor.
- Regra existente preservada: 12–1024 caracteres não brancos = admissível (média);
  16 ou mais e três categorias = indicação forte. A estimativa não mede resistência
  real nem consulta listas de senhas comprometidas. Fraca impede submissão;
  média/forte permitem, respeitando nome, e-mail, confirmação e Termos.
- Removida linha permanente de intervalo; dica curta de frase longa/letras/números/
  símbolos. Mínimo explicado apenas ao digitar senha curta; símbolos não obrigatórios.
- Formulário centralizado, largura máxima 480 dp, cabeçalho central e rodapé
  na mesma rolagem; proteção de teclado e campos preservados ao ler Termos.
- Sem alteração de autenticação, PBKDF2, Room, Supabase ou dados.

Referências: [Material — campos e visibilidade](https://m2.material.io/design/components/text-fields.html)
e [NIST — comprimento e boas senhas](https://www.nist.gov/cybersecurity-and-privacy/how-do-i-create-good-password).

Arquivos: `TelaDeCadastro.kt` e testes dirigidos `SegundaPassagemUiTest.kt`.
Validação: build debug/app de testes aprovado, 85 JVM sem falhas e três testes
Android aprovados no SDK isolado API35. Teste novo confirmou indicador inicialmente
ausente, dois controles de visibilidade, bloqueio de fraca e callbacks de média/forte;
regressão dos Termos e do onboarding também aprovada. Testes não criam contas.
`git diff --check` aprovado. Logs em `.gradle/cadastro-ux/`.
