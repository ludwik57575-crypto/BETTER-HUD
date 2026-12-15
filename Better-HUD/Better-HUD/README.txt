Better HUD - tylko FPS, ms i kordy. Bez menu.

Uzycie: otworz czat (T), kliknij PRAWYM przyciskiem myszy -> pojawi sie lista
FPS / MS / Kordy. Lewym klikiem wlaczasz/wylaczasz (ON/OFF), klik poza lista ja zamyka.
Ustawienia zapisuja sie w config/betterhud.txt.

Budowanie (JDK 21):
  gradle wrapper --gradle-version 8.12     (raz, jesli nie masz gradlew)
  ./gradlew build
Gotowy plik: build/libs/Better-HUD-0.1.0.jar  -> do folderu mods (Fabric + Fabric API, MC 1.21.4).
Jesli fabric_version sie nie pobiera, popraw go w gradle.properties.
