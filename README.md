# Задание 3 — алгоритм Ву (Xiaolin Wu) на Java

Реализация рисования отрезка алгоритмом Ву с:
- антиалиасингом (2 пикселя по толщине на каждом шаге),
- интерполяцией цвета вдоль отрезка от `c0` к `c1`,
- альфа-смешиванием в `BufferedImage`.

## API

Главный метод:
- `WuLineDrawer.drawLineWu(BufferedImage img, double x0, double y0, ColorRGB c0, double x1, double y1, ColorRGB c1)`

Цвет:
- `ColorRGB` хранит `r,g,b` в диапазоне **0..1**
- удобно создавать через `ColorRGB.from255(r,g,b)`

## Как запустить демо

Демо создаёт `out/wu_demo.png`.

```fish
cd /home/strunder/Документы/artem/task
mkdir -p out/classes
javac -d out/classes (find src/main/java -name '*.java')
java -cp out/classes linewu.Demo
```

Если хотите встроить это в свой проект/GUI — можно использовать только `WuLineDrawer` + `PixelBlender`.

## Примечания

- Реализован «классический» Wu line drawing с перестановкой осей при `steep`.
- Интерполяция цвета делается по параметру $t \in [0,1]$ вдоль основного шага алгоритма.
- Смешивание — SRC_OVER (Porter–Duff).
