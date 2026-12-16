# Кастомные структуры SteamCore

SteamCore загружает свои структуры из ресурсов мода при открытии мира. Тестовая руина `steamcore:example_ruin` доступна через `/place structure steamcore:example_ruin`. Команда `/place template steamcore:example_ruin` размещает её NBT-шаблон.

Чтобы управлять генерацией, открой настройки SteamCore → **Структуры** или измени `config/steamcore/steamcore.toml` на сервере. По умолчанию тестовая руина отключена. Удали её ID из списка, чтобы включить генерацию. После изменения заново открой мир или перезапусти сервер. Настройка влияет на новые чанки.

```toml
[structures]
disabledStructures = ["steamcore:example_ruin"]
```

| Файл внутри `data/<namespace>/` | За что отвечает |
| --- | --- |
| `structure/<id>.nbt` | Шаблон, экспортированный структурным блоком |
| `worldgen/template_pool/<id>/start.json` | Стартовый пул шаблонов для jigsaw |
| `worldgen/structure/<id>.json` | Биомы, высота и правила размещения |
| `worldgen/structure_set/<id>.json` | Частота генерации и отдельный salt |
| `tags/worldgen/biome/has_structure/<id>.json` | Набор биомов для структуры |

Чтобы изменить встроенную структуру через KubeJS, скопируй нужный файл из [`src/main/resources/data/steamcore`](src/main/resources/data/steamcore) в `kubejs/data/steamcore` с тем же относительным путём. Например, частоту генерации руины можно изменить в `kubejs/data/steamcore/worldgen/structure_set/example_ruin.json`, а постройку заменить файлом `kubejs/data/steamcore/structure/example_ruin.nbt`. В обычном датапаке используй тот же путь внутри `data/steamcore`. Чтобы заменить список биомов целиком, укажи в переопределении тега `"replace": true`. После изменения файлов генерации заново открой мир.

Для новой структуры используй `steamcore:configurable_random_spread` как тип `placement` в её `structure_set`. Укажи полный ID структуры в поле `placement.structure`, чтобы её можно было отключить через `disabledStructures`. Создавай отдельный `structure_set` для каждой структуры с независимой настройкой. Параметры размещения совпадают с ванильным `minecraft:random_spread`.
