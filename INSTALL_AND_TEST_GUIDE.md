# Trim Ascension v1.0.0 — Установка и тестирование

---

## ЧАСТЬ 1: УСТАНОВКА

### Шаг 1: Установи Fabric Loader

1. Перейди на https://fabricmc.net/use/installer/
2. Скачай **Fabric Installer** (Universal/.jar)
3. Запусти скачанный файл
4. В установщике выбери:
   - **Client**
   - **Minecraft Version:** `1.21.4`
   - **Loader Version:** `0.16.10` (или последняя)
5. Нажми **Install**
6. Закрой установщик

### Шаг 2: Установи Fabric API

1. Перейди на https://modrinth.com/mod/fabric-api/versions?g=1.21.4
2. Скачай последнюю версию Fabric API для **1.21.4**
3. Найди папку mods:
   - **macOS:** `~/Library/Application Support/minecraft/mods/`
     - Открой Finder → нажми `Cmd + Shift + G` → вставь путь
   - **Windows:** `%APPDATA%\.minecraft\mods\`
   - **Linux:** `~/.minecraft/mods/`
4. Если папки `mods` нет — создай её
5. Положи скачанный `fabric-api-*.jar` в папку `mods`

### Шаг 3: Установи Trim Ascension

1. JAR файл мода находится здесь:
   ```
   /Users/apetrochenko/Downloads/minecraft mod/TrimAscension/build/libs/trim-ascension-1.0.0.jar
   ```
2. Скопируй `trim-ascension-1.0.0.jar` в папку `mods` (туда же куда Fabric API)

### Шаг 4: Запусти Minecraft

1. Открой **Minecraft Launcher**
2. Внизу слева выбери профиль **fabric-loader-1.21.4**
3. Нажми **Play**
4. Дождись загрузки
5. Если мод установлен правильно — на экране модов (Mods) будет "Trim Ascension"

---

## ЧАСТЬ 2: СОЗДАНИЕ МИРА ДЛЯ ТЕСТИРОВАНИЯ

1. Нажми **Singleplayer** → **Create New World**
2. Название: `TrimAscension Test`
3. Режим: **Creative**
4. Нажми **More World Options...**
5. Включи **Allow Cheats: ON**
6. Создай мир

---

## ЧАСТЬ 3: ТЕСТИРОВАНИЕ

### ТЕСТ 1: Проверка загрузки мода

1. Нажми `T` чтобы открыть чат
2. Напиши `/trimascension` и нажми Tab
3. Должны появиться подсказки: `boss`, `bossstatus`, `bossreset`, `lore`
4. Если появились — мод работает!

---

### ТЕСТ 2: Пассивные способности (цвета)

Надень полный комплект брони с одинаковым материалом трима. Вставляй в чат по одной команде:

**Redstone (блок редстоуна под ногами):**
```
/give @s diamond_helmet[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_chestplate[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_leggings[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_boots[trim={pattern:"eye",material:"redstone"}]
```
- Надень всё → под ногами должен появляться блок редстоуна
- Сними один элемент → эффект должен пропасть

**Netherite (Fire Resistance + хождение по лаве):**
```
/give @s diamond_helmet[trim={pattern:"eye",material:"netherite"}]
/give @s diamond_chestplate[trim={pattern:"eye",material:"netherite"}]
/give @s diamond_leggings[trim={pattern:"eye",material:"netherite"}]
/give @s diamond_boots[trim={pattern:"eye",material:"netherite"}]
```
- Надень всё → появится иконка Fire Resistance
- Найди лаву → должны появляться блоки магмы для хождения

**Amethyst (уклонение + быстрый перл):**
```
/give @s diamond_helmet[trim={pattern:"eye",material:"amethyst"}]
/give @s diamond_chestplate[trim={pattern:"eye",material:"amethyst"}]
/give @s diamond_leggings[trim={pattern:"eye",material:"amethyst"}]
/give @s diamond_boots[trim={pattern:"eye",material:"amethyst"}]
```
- Надень → кинь эндер-перл → кулдаун должен быть почти мгновенный
- Попроси моба ударить тебя → 20% шанс уклонения (частицы enchant)

**Resin (иммунитет к яду + замедление врагов):**
```
/give @s diamond_helmet[trim={pattern:"eye",material:"resin"}]
/give @s diamond_chestplate[trim={pattern:"eye",material:"resin"}]
/give @s diamond_leggings[trim={pattern:"eye",material:"resin"}]
/give @s diamond_boots[trim={pattern:"eye",material:"resin"}]
```
- Заспавни моба рядом: `/summon zombie ~ ~ ~3`
- Моб должен получить замедление
- Дай себе яд: `/effect give @s poison 10 1` → яд должен мгновенно сниматься

**Другие цвета для быстрого теста:**
```
lapis     — Night Vision (фиолетовые глаза)
emerald   — Regeneration (сердечки)
gold      — Luck (иконка удачи)
iron      — Resistance (иконка щита)
copper    — Speed (иконка скорости, нарастает)
```

---

### ТЕСТ 3: Активные способности (тримы)

Важно: паттерн трима должен быть одинаковый на всех 4 элементах!

**Eye — Laser Beam (лазер на 20 блоков):**
```
/give @s diamond_helmet[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_chestplate[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_leggings[trim={pattern:"eye",material:"redstone"}]
/give @s diamond_boots[trim={pattern:"eye",material:"redstone"}]
```
1. Надень всю броню
2. Заспавни мобов впереди: `/summon zombie ~ ~ ~10`
3. Посмотри на моба и нажми **R**
4. Должен появиться луч из частиц + моб получит урон + звук Guardian
5. Нажми R снова → должно показать "on cooldown" в action bar

**Flow — Temporal Field (замедление времени):**
```
/give @s diamond_helmet[trim={pattern:"flow",material:"redstone"}]
/give @s diamond_chestplate[trim={pattern:"flow",material:"redstone"}]
/give @s diamond_leggings[trim={pattern:"flow",material:"redstone"}]
/give @s diamond_boots[trim={pattern:"flow",material:"redstone"}]
```
1. Заспавни мобов вокруг: `/summon zombie ~ ~ ~5` (несколько раз)
2. Нажми **R**
3. Все мобы в радиусе 8 блоков должны замедлиться
4. Стрелы в полёте тоже остановятся
5. Фиолетовые частицы вокруг
6. Кулдаун 25 секунд (HUD покажет полоску)

**Bolt — Overdrive Dash (рывок с молнией):**
```
/give @s diamond_helmet[trim={pattern:"bolt",material:"copper"}]
/give @s diamond_chestplate[trim={pattern:"bolt",material:"copper"}]
/give @s diamond_leggings[trim={pattern:"bolt",material:"copper"}]
/give @s diamond_boots[trim={pattern:"bolt",material:"copper"}]
```
1. Нажми **R**
2. Телепорт на 10 блоков вперёд + молния на месте приземления
3. Мобы на пути получают урон

**Sentry — Guardian Shield (щит):**
```
/give @s diamond_helmet[trim={pattern:"sentry",material:"iron"}]
/give @s diamond_chestplate[trim={pattern:"sentry",material:"iron"}]
/give @s diamond_leggings[trim={pattern:"sentry",material:"iron"}]
/give @s diamond_boots[trim={pattern:"sentry",material:"iron"}]
```
1. Нажми **R**
2. Resistance IV на 5 секунд (почти неуязвимость)
3. Частицы Enchant вокруг

**Silence — Invisibility Phase (невидимость):**
```
/give @s diamond_helmet[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_chestplate[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_leggings[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_boots[trim={pattern:"silence",material:"amethyst"}]
```
1. Нажми **R**
2. Невидимость + Speed I на 10 секунд

**Host — Fire Nova (огненный взрыв):**
```
/give @s diamond_helmet[trim={pattern:"host",material:"gold"}]
/give @s diamond_chestplate[trim={pattern:"host",material:"gold"}]
/give @s diamond_leggings[trim={pattern:"host",material:"gold"}]
/give @s diamond_boots[trim={pattern:"host",material:"gold"}]
```
1. Заспавни мобов рядом
2. Нажми **R**
3. Все мобы в радиусе загорятся + получат урон
4. Кольцо огненных частиц

---

### ТЕСТ 4: Cooldown HUD

1. Надень любой полный трим-сет
2. Нажми **R**
3. Над хотбаром должна появиться:
   - Фиолетовая полоска кулдауна
   - Название способности + оставшееся время (например "Temporal Field - 25s")
4. Полоска уменьшается по мере истечения кулдауна
5. Когда кулдаун кончился — полоска исчезает

---

### ТЕСТ 5: Система перегрева (Overheat)

1. Надень трим с коротким кулдауном (например Eye — 10 сек)
2. Активируй способность **4 раза подряд** (быстро нажимай R каждые 10 секунд)
3. На 4-й раз в чате должно появиться: "Your power overheats!"
4. Получишь Mining Fatigue + Slowness + Weakness на 10 секунд

---

### ТЕСТ 6: Комбо-классы

**Silent Assassin (amethyst + silence):**
```
/give @s diamond_helmet[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_chestplate[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_leggings[trim={pattern:"silence",material:"amethyst"}]
/give @s diamond_boots[trim={pattern:"silence",material:"amethyst"}]
```
1. Надень → получишь Speed II постоянно
2. Зайди в тёмное место (пещера) → станешь невидимым
3. Выйди на свет → получишь Weakness (drawback)
4. Подкрадись к мобу СЗАДИ и ударь → повышенный урон + частицы крита

**Infernal Berserker (gold + host):**
```
/give @s diamond_helmet[trim={pattern:"host",material:"gold"}]
/give @s diamond_chestplate[trim={pattern:"host",material:"gold"}]
/give @s diamond_leggings[trim={pattern:"host",material:"gold"}]
/give @s diamond_boots[trim={pattern:"host",material:"gold"}]
```
1. Надень → Fire Resistance + Strength I + постоянный голод (drawback)
2. Урони своё HP ниже 50%: `/effect give @s instant_damage 1 0`
3. Strength должен вырасти до II
4. Ниже 25% HP → Strength III

---

### ТЕСТ 7: Боссы

**Заспавнить босса:**
```
/trimascension boss eye
```
- Появится "The Watcher" (огромный Guardian с 300 HP, светится)
- Убей его (в креативе — несколько ударов мечом)
- Должен дропнуться **Eye Armor Trim Smithing Template**
- В чат придёт сообщение о победе

**Проверить что босс заблокирован:**
```
/trimascension boss eye
```
- Должно показать: "This boss has already been defeated"

**Проверить статус всех боссов:**
```
/trimascension bossstatus
```

**Сбросить лок босса (для повторного теста):**
```
/trimascension bossreset eye
```

**Протестируй всех 6 боссов:**
```
/trimascension boss eye
/trimascension boss sentry
/trimascension boss silence
/trimascension boss host
/trimascension boss bolt
/trimascension boss flow
```

---

### ТЕСТ 8: Лор-книги

```
/trimascension lore eye
/trimascension lore flow
/trimascension lore bolt
```
- Должна появиться Written Book в инвентаре
- Открой книгу → прочитай историю босса

---

### ТЕСТ 9: Предметы и крафт

1. Нажми `E` → перейди в Creative tab **"Trim Ascension"**
2. Там должно быть 6 Trim Maps: Eye, Sentry, Silence, Host, Bolt, Flow
3. Возьми одну → кликни правой кнопкой → должны показаться координаты в чате

**Тест крафта (переключись в Survival):**
```
/gamemode survival
```
4. Дай себе материалы:
```
/give @s diamond 64
/give @s map 1
/give @s end_stone 64
```
5. Открой верстак и сложи:
```
Diamond  | End Stone | Diamond
Diamond  | Map       | Diamond
Diamond  | End Stone | Diamond
```
6. Должна скрафтиться **Eye Trim Map**

---

### ТЕСТ 10: Дублирование тримов

1. Дай себе трим-шаблон:
```
/give @s eye_armor_trim_smithing_template
/give @s diamond 64
/give @s end_stone 64
```
2. В верстаке:
```
Diamond  | Diamond                         | Diamond
Diamond  | Eye Armor Trim Smithing Template | Diamond
Diamond  | End Stone                        | Diamond
```
3. Должно получиться **2 Eye Armor Trim Smithing Template**

---

## ЧЕКЛИСТ (отмечай галочки)

```
[ ] Мод загружается без ошибок
[ ] Команда /trimascension работает
[ ] Redstone пассивка — блок под ногами
[ ] Netherite пассивка — Fire Resistance + лава
[ ] Amethyst пассивка — уклонение + быстрый перл
[ ] Resin пассивка — иммунитет к яду + замедление
[ ] Eye активная — лазер при нажатии R
[ ] Flow активная — замедление всего вокруг
[ ] Bolt активная — рывок с молнией
[ ] Sentry активная — щит Resistance IV
[ ] Silence активная — невидимость
[ ] Host активная — огненный взрыв
[ ] Cooldown HUD — полоска над хотбаром
[ ] Кулдаун блокирует повторную активацию
[ ] Overheat срабатывает после 4 использований
[ ] Silent Assassin комбо — инвиз в темноте + backstab
[ ] Infernal Berserker комбо — Strength масштабируется
[ ] Босс спавнится через команду
[ ] Босс дропает трим при убийстве
[ ] Босс блокируется после убийства
[ ] /trimascension bossreset работает
[ ] Лор-книги выдаются через /trimascension lore
[ ] Trim Maps в creative tab
[ ] Крафт Trim Map работает
[ ] Дублирование трима работает
```

---

## ЕСЛИ ЧТО-ТО НЕ РАБОТАЕТ

1. Проверь что Fabric API установлен (без него мод не загрузится)
2. Проверь версию Minecraft — должна быть **1.21.4**
3. Посмотри логи: `.minecraft/logs/latest.log` — найди строку "Trim Ascension loaded!"
4. Если крашит — скопируй crash report и покажи мне
