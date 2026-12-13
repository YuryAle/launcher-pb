# Launcher PB

Launcher minimalista em preto e branco para Android, feito para usar menos o celular.

- Tela inicial com hora, data e no máximo 8 apps, só texto
- Lista de todos os apps com busca (deslize para cima)
- **Cor por app:** o sistema fica em escala de cinza e só os apps que você escolher abrem coloridos

## Instalar

1. Abra a aba **Releases** deste repositório pelo celular e baixe o `LauncherPB.apk` mais recente.
2. Instale (o Android vai pedir para permitir instalar apps desta fonte).
3. Abra o app, segure o dedo num espaço vazio e toque em **Definir como tela inicial padrão**.

## Liberar a cor por app (uma vez só)

O app precisa da permissão `WRITE_SECURE_SETTINGS` para ligar e desligar a escala de cinza.

**Pelo PC** (com Depuração USB ligada):

```
adb shell pm grant com.yury.launcherpb android.permission.WRITE_SECURE_SETTINGS
```

**Só pelo celular:** instale o **Shizuku** e o **aShell**, inicie o Shizuku por Depuração sem fio e rode no aShell:

```
pm grant com.yury.launcherpb android.permission.WRITE_SECURE_SETTINGS
```

Depois, em **Acessibilidade > Apps instalados**, ative **Launcher PB – cor por app**.
Se aparecer "configuração restrita": Informações do app → ⋮ → **Permitir configurações restritas**.

## Atualizar

Cada envio para a branch `main` gera uma nova versão em Releases. Ela instala por cima da anterior, sem perder nada.
