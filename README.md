# Fit Evolution — compilação online

Projeto Android Kotlin, Android 8.0 ou superior. AGP 8.7.3, Gradle 8.9, JDK 17, SDK 35. Não requer Gradle Wrapper: as plataformas instalam o Gradle explicitamente.

## GitHub Actions (recomendado)
1. Extraia o ZIP. Crie um repositório privado em https://github.com/new.
2. Envie o conteúdo da pasta extraída para a raiz do repositório (não envie o ZIP nem uma pasta externa). Confira settings.gradle, build.gradle, app/, codemagic.yaml e .github/workflows/android.yml. A pasta .github pode estar oculta; se não for enviada, crie o arquivo pelo botão Add file > Create new file, com o caminho completo e o conteúdo do arquivo fornecido.
3. Abra Actions, selecione Gerar APK Fit Evolution e Run workflow. Um push também dispara a compilação. Se necessário, habilite Actions nas configurações do repositório.
4. Abra a execução concluída com sucesso. Em Artifacts, baixe FitEvolution-APK. Extraia esse segundo ZIP para obter app-debug.apk.

## Codemagic (alternativa)
1. Entre em https://codemagic.io/ e conecte o repositório GitHub.
2. Adicione o aplicativo usando a configuração codemagic.yaml na raiz. Selecione o workflow Fit Evolution APK e a branch do projeto.
3. Inicie Start new build. Após sucesso, baixe app-debug.apk em Artifacts. O gatilho push depende da integração/webhook e permissões da conta. Verifique a disponibilidade e limites da máquina Linux na sua conta.

## Instalação
Transfira o APK ao celular, abra-o e permita temporariamente a instalação de apps desconhecidos para o aplicativo usado para abrir o arquivo. Desative a permissão depois.

APK debug para uso pessoal, não para publicação na Play Store. Cada ambiente de CI pode gerar uma chave debug diferente: atualizações podem exigir desinstalação (apaga dados locais). Para atualizações persistentes, configure uma chave de assinatura própria e segura antes de usar dados importantes. Não publique chaves ou senhas no repositório.

## Validação
Arquivos de configuração preparados, mas compilação e execução Android não verificadas neste ambiente. Em caso de falha, envie o log do passo que falhou. O código funcional original foi preservado; não foram adicionadas funcionalidades de treino ou dieta nesta revisão.
