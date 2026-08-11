Agent Builder — Minecraft Java 26.2

Это стартовый Fabric-проект. Он добавляет команды:
  /agent spawn
  /agent name Макс
  /agent build house
  /agent build tower
  /agent stop
  /agent come
  /agent stats

ВАЖНО:
Это первый прототип: команды строительства уже создают постройки напрямую в мире.
Полноценная физическая копия игрока, ходьба к блокам, инвентарь, обучение по образцу и голосовой ввод пока не реализованы.

Сборка:
1. Установи JDK 25.
2. Установи Gradle или используй Gradle wrapper.
3. В папке проекта запусти: gradle build
4. Готовый JAR появится в build/libs/
5. Положи JAR в .minecraft/mods вместе с Fabric Loader/Fabric API для 26.2.

После запуска мира:
  /agent name Макс
  /agent spawn
  /agent build house
