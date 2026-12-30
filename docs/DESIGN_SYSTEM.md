# DevSurf Design System

Общая дизайн-система DevSurf: концепция, палитра, нотация токенов, типографика, компоненты и правила их применения. Канонический источник токенов — `app/src/main/java/com/opensource/devsurf/ui/Theme.kt`; компоненты — `ui/Components.kt`. Документ синхронизирован с кодом; при изменении кода обновляйте и документ.

## 1. Концепция

**DevSurf — «браузер-инструмент»**: визуальный язык построен вокруг экранов DevTools и обязан ощущаться как профессиональный инструмент разработчика, а не как развлекательный браузер.

Четыре принципа:

1. **Данные важнее декора.** Каждый экран оптимизирован под чтение технической информации (URL, статусы, время ответа, консоль). Декоративные элементы допустимы только там, где они не отнимают место у данных.
2. **Один визуальный язык для Compose и web.** Палитра и нотация суть 1:1 отражение CSS-переменных из `assets/home.html` (`--bg`, `--surface`, `--accent`, …). Домашний экран (web) и нативные экраны (Compose) должны выглядеть как одно приложение.
3. **Техническая моноширинность.** Все данные разработчика (пути, код, заголовки, консоль, номера строк) — `FontFamily.Monospace` + стиль `DS.T.Section`/`bodyMedium`. Проза (названия настроек, подписи) — системный шрифт.
4. **Тёмная тема — основная, светлая — полноценная.** Дизайн исходит из тёмного интерфейса инструментов; светлая тема полностью поддерживается через `MaterialTheme.colorScheme` (не через `if (dark)` в коде экранов).

## 2. Нотация (design tokens)

Токены сгруппированы в объекты `DevSurfColors` и `DS` (файл `ui/Theme.kt`). Правило: **экраны не используют сырые dp/hex** — только токены. Новое значение сначала попадает в токен, потом в экран.

| Группа | Префикс | Содержимое |
|---|---|---|
| Цвета | `DS.C.<Role>` | `DevSurfColors.*` — фоны, текст, акцент, статусы, синтаксис, scrim |
| Отступы | `DS.Space.<xxs..xxl>` | 2 / 4 / 8 / 12 / 16 / 20 / 24 dp |
| Радиусы | `DS.Radius.<xs..pill>` | 8 / 12 / 14 (chip) / 16 (card) / 28 (sheet) dp, pill = 100 |
| Размеры | `DS.Size.<name>` | иконки 16–20 dp, iconButton 34 dp, touch 48 dp, chipHeight 28 dp, cardIcon 34 dp |
| Типографика | `DS.T.*` + `MaterialTheme.typography` | масштаб ниже; `DS.T.Section` — моноширинный стиль секций |

## 3. Палитра (DS.C.*)

### 3.1 Фундамент (тёмная тема — основная)

| Токен | Hex | Назначение |
|---|---|---|
| `DS.C.Bg` | `#25282D` | фон экранов |
| `DS.C.Surface` | `#2E3138` | карточки, sheet-панели, меню |
| `DS.C.Raised` | `#353B43` | вложенные элементы, поля ввода |
| `DS.C.Outline` | `#414A55` | 1px-обводки карточек и полей |
| `DS.C.Text` | `#F4F6F8` | основной текст |
| `DS.C.Muted` | `#A7AFBA` | вторичный текст, подписи |
| `DS.C.Accent` | `#A9D9F4` | primary/активные элементы |
| `DS.C.AccentStrong` | `#78C9F0` | ссылки, выделение, ключевые слова |

### 3.2 Семантические статусы (DS.C.Ok/Warn/Err/Info)

| Токен | Hex | Семантика |
|---|---|---|
| `Success` (Ok) | `#7FD6A3` | успех, 2xx, GET/HEAD |
| `Warning` (Warn) | `#F3B65B` | предупреждения, POST |
| `Danger` (Err) | `#FF6B73` | ошибки, 4xx/5xx, DELETE |
| `Info` | `#7DBAF5` | информация, 3xx, PUT/PATCH |
| `Neutral` | = Muted | pending / неопределённое состояние |

Маппинги HTTP-семантики — только через хелперы `devSurfMethodColor(method)` и `devSurfStatusColor(status)` (Theme.kt:70–85), не инлайнить.

### 3.3 Синтаксические роли (DS.C.Syntax.*) — Elements, редакторы, payload'ы

tag `#F2994A` · attr `#7DBAF5` · value `#7FD6A3` · punct/comment `#8B949E` · keyword = `AccentStrong`.

### 3.4 Маппинг в MaterialTheme

Тёмная схема (`darkColorScheme`, Theme.kt:87–106): `background=Bg`, `surface=Surface`, `surfaceVariant=Raised`, `outline=Outline`, `onBackground/onSurface=Text`, `onSurfaceVariant=Muted`, `primary=Accent`, `secondary=AccentStrong`, `error=Danger`. Светлая схема (Theme.kt:108–125) — самостоятельная палитра (`#F4F7FA` фон, `#176A99` primary и т. д.), не инверсия тёмной. **Экраны берут цвет только через `MaterialTheme.colorScheme`** — прямой `DevSurfColors.X` в Composable допустим лишь для синтаксических/семантических ролей, отсутствующих в M3-схеме.

## 4. Типографика (DS.T.*)

База — Material 3, переопределение в `devSurfTypography` (Theme.kt:131–145): заголовки компактные, полужирные (titleLarge 20sp SemiBold, titleMedium 16sp SemiBold, titleSmall 14sp SemiBold); текст 15/14/12sp; подписи 13/12/11sp. Технические секции — `DS.T.Section` (`DevSurfSectionStyle`): 13sp Medium Monospace, letterSpacing 0.3sp — заголовки вида `// Section` (`DevSurfSectionLabel`, Components.kt:119). Все тексты — в `sp` (масштабирование системного шрифта). Экраны читают стиль через `MaterialTheme.typography.*`.

## 5. Компоненты

| Компонент | Токен/файл | Описание |
|---|---|---|
| `ScreenScaffold` | Components.kt:99 | общий каркас экрана: TopAppBar с title (+ опц. двухстрочный subtitle), back, actions |
| `DevSurfChip` | Components.kt:148 | pill-чип: методы/статусы/фильтры консоли; `selected` = 16% тонировка роли + 85% обводка; `trailing` — счётчик |
| `DevSurfEmptyState` | Components.kt:164 | иконка в тонированном квадрате (56dp, Radius.card) + title + hint — для пустых состояний |
| `DevSurfIconButton` | Components.kt:130 | квадратная кнопка 48dp (radius 14dp), состояния selected/accent/disabled |
| `SettingItem` / `SettingToggle` | Components.kt:209/224 | строки настроек: иконка 34dp в квадрате, min height 62dp, divider 28% outline |
| `DevSurfSectionLabel` / `Section` | Components.kt:119/123 | моноширинные заголовки секций `// label` |
| `devSurfFieldColors` / `devSurfSwitchColors` | Components.kt:179/193 | единые цвета TextField (Raised-контейнер) и Switch |
| Диалоги | Components.kt:240–247 | единый радиус `DS.Radius.card`, containerColor = surface |
| `DevToolsEditor` | Components.kt:252 | редактор кода: номера строк, подсветка (`SyntaxTransformation`), защита от >2MB ввода |

## 6. Движение (motion)

- **Scrim меню**: плавное появление ~180 мс (`MenuScrim`, ComposeApp.kt) вместо резкой заливки; исчезновение мгновенное (жест важнее анимации).
- **Оверлеи**: `AnimatedContent` с `fadeIn togetherWith fadeOut` (ComposeApp.kt).
- **Открытие меню**: контент DropdownMenu компонуется только в открытом состоянии (`if (menu)`, Chrome.kt) — анимация открытия не стартует до готовности контента, из-за чего и исчезла «прерывистость».
- Без задержек >200 мс и цепочек анимаций: инструментальные экраны должны отвечать мгновенно.

## 7. Доступность и поведение

- Целевые размеры: вся кликабельная область ≥ `DS.Size.touch` (48dp); иконки внутри — 16–22dp.
- Все иконки — с локализованным contentDescription (en+ru) или `null` для декоративных.
- Контраст: Text/Muted на Bg/Surface ≥ 4.5:1; статусные цвета применяются на тонированных поверхностях (16%), а не как цвет текста на фоне.
- Скролл: вертикальный контент — `verticalScroll`/`LazyColumn` внутри Sheet обязан иметь `Modifier.weight(1f)`/`fillMaxSize()` у области прокрутки (урок вкладки Storage в DevTools, StoragePanel.kt).
- WebView-страницы: swipe между вкладками отключён (`userScrollEnabled = false`) — жест не отнимается у страницы; pull-to-refresh только при вертикально-доминантном жесте (WV.kt).

## 8. Чек-лист нового экрана

1. Каркас — `ScreenScaffold` (не собственный Scaffold).
2. Отступы/радиусы/размеры — только `DS.*`.
3. Цвета — только `MaterialTheme.colorScheme.*` (+ семантические хелперы для HTTP/статусов).
4. Пустые состояния — `DevSurfEmptyState`; первичные действия в тулбаре, вторичные — в kebab-меню.
5. Чипы и фильтры — `DevSurfChip` со счётчиками; статусы — через `devSurfMethodColor`/`devSurfStatusColor`.
6. Технические данные — Monospace; таблицы Network — колонки method/status с семантическими цветами.
7. Диалоги — общие `ConfirmationDialog`/`SelectionDialog`/`TextDialog`.
8. Тексты — только строковые ресурсы (`R.string.*`), en+ru; contentDescription у каждой иконки.
9. Скроллируемая область — `weight(1f)` + список занимает всё свободное место.
10. Скриншот-тест: экран попадает в `DesignScreenshotTest.kt` (тёмная и светлая темы).
