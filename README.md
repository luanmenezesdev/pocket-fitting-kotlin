# Pocket Fitting

Experimente cinco bolsas em realidade aumentada e simule a compra da sua favorita. A vitrine, os modelos e o rastreamento funcionam offline.

## Experimentar no celular

1. Imprima o [marcador Hiro](docs/hiro.png) ou abra a imagem em outra tela. Deixe uma margem branca ao redor do quadrado preto.
2. Na vitrine, toque em **Pocket Fitting** em uma das bolsas e permita o acesso à câmera.
3. Enquadre o marcador inteiro com a câmera traseira. Arraste um dedo para girar a bolsa ou use dois dedos para ajustar o tamanho.
4. Após 20 segundos no provador, **Gostou? Compre agora** abre o checkout da bolsa selecionada. A confirmação da compra simulada volta à vitrine.

## Compilar e instalar

Abra o projeto no Android Studio com o SDK Android 36 instalado. No PowerShell, execute `.\gradlew.bat assembleDebug`. O APK fica em `app/build/outputs/apk/debug/app-debug.apk`. Com o celular conectado via ADB, execute `.\gradlew.bat installDebug`.

O aplicativo requer Android 7.0 ou superior. O provador usa a câmera e o Android System WebView com WebGL 2. As telas e permissões são gerenciadas em Kotlin. A cena usa A-Frame 1.6.0 e AR.js 3.4.7 incluídos no APK, com as licenças em `app/src/main/assets/ar`.
