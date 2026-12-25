#!/usr/bin/env python3
"""Создаёт геометрию модели (CherepGeometry.java), текстуру и пустую структуру для теста.

Запуск из корня репозитория:  python3 tools/gen_model.py   (нужен Pillow)

Оси: u вправо для того, кто смотрит на череп, v вверх, w назад (лицо смотрит в -w).
1 единица = 2 пикселя модели, поэтому все размеры кубов кратны 0.5.
"""
import gzip
import math
import struct
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
JAVA = ROOT / "src/main/java/io/github/kirill98388rgb/lota/client/CherepGeometry.java"
TEXTURE = ROOT / "src/main/resources/assets/lota/textures/entity/cherep.png"
STRUCTURE = ROOT / "src/main/resources/data/lota/structures/empty.nbt"
K = 2

W = (255, 254, 249)
SH = (164, 180, 170)
EYE = (24, 24, 24)
SOCKET = (46, 48, 50)
GREY = (191, 192, 196)
GREY_D = (146, 148, 153)
TAIL = (73, 74, 78)
TAIL_L = (112, 113, 119)

PIVOT = {"head": (0, 4, 0), "body": (0, 0, 0), "wing_l": (-5, 7, 3), "wing_r": (5, 7, 3), "tail": (0, -10, 0)}
# постоянный поворот части вокруг вертикали (крылья отведены назад, петля хвоста тоже)
YAW = {"wing_l": 25, "wing_r": -25, "tail": -40}
# вложенная часть, которую крутит анимация
MOVING = {"wing_l": "wing_l_flap", "wing_r": "wing_r_flap", "tail": "tail_sway"}

# ---------------------------------------------------------------- геометрия
CUBES = []


def box(part, kind, u0, u1, v0, v1, w0, w1):
    CUBES.append(dict(part=part, kind=kind, u=(u0, u1), v=(v0, v1), w=(w0, w1)))


box("head", "dome", -4, 4, 11, 12, -3, 3)
box("head", "dome", -5, 5, 10, 11, -4, 4)
box("head", "skull", -6, 6, 5, 10, -4, 5)
box("head", "face", -6, 6, 9, 10, -5, -4)
for a, b in [(-6, -4.5), (-2.5, 2.5), (4.5, 6)]:
    box("head", "face", a, b, 8.5, 9, -5, -4)
    box("head", "face", a, b, 6, 6.5, -5, -4)
for a, b in [(-6, -5), (-2, 2), (5, 6)]:
    box("head", "face", a, b, 6.5, 8.5, -5, -4)
box("head", "face", -6, 6, 5, 6, -5, -4)
box("head", "jaw", -4, 4, 4, 5, -5, 3)
for s in (-1, 1):
    box("head", "tooth", *sorted((s * 0.25, s * 1.75)), 3, 4, -5, -4)
    box("head", "tooth", *sorted((s * 0.5, s * 1.5)), 2.5, 3, -5, -4)

for s in (-1, 1):  # две сложенные лапки вокруг груди
    box("body", "arm", *sorted((0, s * 5)), 1.5, 3.5, -3.5, 1.5)
    box("body", "arm", *sorted((0, s * 4.5)), 3.5, 4, -3, 1.5)
    box("body", "arm", *sorted((0, s * 4.5)), 1, 1.5, -3, 1.5)
box("body", "plate2", -4, 4, -3, 0.5, -2.5, 1.5)
box("body", "plate3", -3, 3, -5, -3, -2, 1.5)
box("body", "plate4", -2, 2, -7, -5, -1.5, 1.5)
box("body", "shell", -5.5, 5.5, 0, 4, 1.5, 3.5)
box("body", "shell", -4.5, 4.5, -3, 0, 1.5, 3)
box("body", "shell", -3.5, 3.5, -5.5, -3, 1.5, 2.5)
box("body", "shell", -2.5, 2.5, -7, -5.5, 1.5, 2)
for a, v0, v1, w0, w1 in [(1, 2, 3.5, 3.5, 4.5), (1, 0.5, 1.5, 3.5, 4.5),
                          (0.75, -2, -0.5, 3, 4), (0.75, -4.5, -3.5, 2.5, 3)]:
    box("body", "knob", -a, a, v0, v1, w0, w1)
for k in range(6):  # сцепленные пальчики
    u0, v0 = -1.5 + 0.5 * k, 1 if k % 2 == 0 else 0.5
    box("body", "finger", u0, u0 + 0.5, v0, v0 + 1, -4, -3)
box("body", "collar", -2, 2, -8, -7, -2, 2)
box("body", "collar", -1.75, 1.75, -9, -8, -1.75, 1.75)
box("body", "collar", -1.5, 1.5, -10, -9, -1.5, 1.5)

# крыло: (|u| от, до, y от, до), y считается вниз от макушки крыла
WING = [(14, 15, 0, 2), (13, 14, 0, 3), (12, 13, 0, 4), (11, 12, 1, 5),
        (9, 11, 1, 6), (7, 9, 2, 8), (6, 7, 2, 9), (5, 6, 3, 9)]
for a, b, y0, y1 in WING:
    box("wing_l", "wing", -b, -a, 13 - y1, 13 - y0, 2.5, 3.5)
    box("wing_r", "wing", a, b, 13 - y1, 13 - y0, 2.5, 3.5)

# хвост: гладкая кривая, разложенная на пиксели по 0.5 единицы (x вправо, y вниз)
CELL = 0.5
CURVE = [(0, 22.6), (0, 24.3), (0.4, 26.5), (1.4, 28.1), (2.9, 28.8), (4.5, 28.4), (5.8, 27.2), (6.4, 25.5),
         (6.0, 23.9), (4.9, 23.0), (3.6, 23.1), (2.6, 24.0), (2.4, 25.4), (3.0, 26.6), (4.2, 27.2),
         (5.6, 27.1), (7.2, 26.3)]


def spline(pts, n=20):
    pts = [pts[0]] + pts + [pts[-1]]
    for p0, p1, p2, p3 in zip(pts, pts[1:], pts[2:], pts[3:]):
        for k in range(n):
            t = k / n
            yield tuple(0.5 * (2 * p1[d] + (p2[d] - p0[d]) * t + (2 * p0[d] - 5 * p1[d] + 4 * p2[d] - p3[d]) * t * t
                               + (3 * p1[d] - p0[d] - 3 * p2[d] + p3[d]) * t ** 3) for d in (0, 1))


SAMPLES = list(spline(CURVE))
TAIL_CELLS = {(i, j) for i in range(-3, 18) for j in range(44, 62)
              if min(math.hypot((i + .5) * CELL - x, (j + .5) * CELL - y) for x, y in SAMPLES) <= 0.48}
# сердечко на конце, остриё смотрит влево, к хвосту
HEART = [(0,), (-1, 0, 1), (-2, -1, 0, 1, 2), (-3, -2, -1, 0, 1, 2, 3), (-3, -2, -1, 0, 1, 2, 3),
         (-3, -2, -1, 1, 2, 3), (-2, -1, 1, 2)]
HEART_CELLS = {(14 + col, 52 + row) for col, rows in enumerate(HEART) for row in rows}
TAIL_CELLS -= HEART_CELLS


def rects(cells):
    left = set(cells)
    for i, j in sorted(cells, key=lambda c: (c[1], c[0])):
        if (i, j) not in left:
            continue
        w = h = 1
        while (i + w, j) in left:
            w += 1
        while all((i + k, j + h) in left for k in range(w)):
            h += 1
        left -= {(i + dx, j + dy) for dx in range(w) for dy in range(h)}
        yield i, j, w, h


for kind, cells, d in (("tail", TAIL_CELLS, 0.5), ("heart", HEART_CELLS, 0.75)):
    for i, j, w, h in rects(cells):
        box("tail", kind, i * CELL, (i + w) * CELL, 13 - (j + h) * CELL, 13 - j * CELL, -d, d)


def tail_filled(u, v):
    cell = (math.floor(u / CELL), math.floor((13 - v) / CELL))
    return cell in TAIL_CELLS or cell in HEART_CELLS


# ---------------------------------------------------------------- раскраска
NORMAL = {"front": (0, 0, -1), "back": (0, 0, 1), "right": (1, 0, 0), "left": (-1, 0, 0),
          "top": (0, 1, 0), "bottom": (0, -1, 0)}
SIDES = ("front", "back", "left", "right")


def in_eye(u, v):
    a = abs(u)
    return (2.5 < a < 4.5 and 6 < v < 9) or (2 < a < 5 and 6.5 < v < 8.5)


def in_wing(a, y):
    return any(c0 < a < c1 and y0 < y < y1 for c0, c1, y0, y1 in WING)


def paint(c, face, u, v, w, i, j, nx, ny):
    part, kind = c["part"], c["kind"]
    bottom_row = face in SIDES and j == ny - 1
    top_row = face in SIDES and j == 0
    hatch = (int(math.floor(u * 2)) + int(math.floor(v * 2))) % 3 == 0

    if part == "head":
        if kind == "skull" and face == "front":
            return EYE if in_eye(u, v) else W
        n = NORMAL[face]
        if kind == "face" and face not in ("front", "back") and in_eye(u + n[0] * 0.2, v + n[1] * 0.2):
            return SOCKET
        if kind == "tooth":
            if face == "front":
                if v < 3:
                    return (196, 207, 199)
                return W if abs(abs(u) - 1) < 0.25 else (238, 241, 236)
            return SH if face == "bottom" else W
        if face == "bottom":
            return SH
        if face == "front":
            a = abs(u)
            if kind == "face" and 0.5 < a < 1.0 and 5 < v < 6:
                return EYE
            if kind == "face" and a < 2 and 6.5 < v < 7.5 and hatch:
                return (158, 165, 161)
            if kind == "face" and any(in_eye(u + du, v + dv) for du, dv in ((.5, 0), (-.5, 0), (0, .5), (0, -.5))):
                return (196, 202, 198)
            if kind == "face" and a > 3.5 and v < 5.5:
                return SH
            if kind == "jaw" and bottom_row:
                return SH
            return W
        if face in SIDES:
            if kind == "jaw" and bottom_row:
                return SH
            if kind == "skull" and v < 5.5:
                return SH
            if kind == "skull" and face in ("left", "right") and w < -1 and 5.5 < v < 6.5 and hatch:
                return (185, 192, 188)
        return W

    if part == "body":
        if kind.startswith("plate"):
            if face == "bottom" or bottom_row:
                return SH
            if face == "front" and top_row:
                return (222, 227, 222)
            return W
        if kind == "shell":
            return GREY_D if (face == "bottom" or bottom_row) else GREY
        if kind == "knob":
            return (184, 186, 190) if (face == "bottom" or bottom_row) else (230, 232, 232)
        if kind == "collar":
            ring = min(2, max(0, int(-7 - v)))
            if bottom_row or face == "bottom":
                return (108, 110, 115)
            return [GREY, (172, 173, 178), (154, 155, 160)][ring]
        if kind == "arm":
            if face == "bottom" or (bottom_row and c["v"][0] <= 1):
                return SH
            if face == "front" and abs(u) < 0.65:
                return (150, 165, 155)  # щель между лапками
            if face == "front" and abs(u) < 2 and v > 2.5:
                return (176, 189, 180)  # тень под зубами, чтобы они читались
            if face == "front" and 3.2 < abs(u) < 4.8 and 2.5 < v < 3.5 and hatch:
                return (170, 181, 175)
            return W
        if kind == "finger":
            if face == "bottom" or (face == "front" and bottom_row):
                return (170, 180, 174)
            return (204, 211, 206) if int((u + 1.5) // 0.5) % 2 else W

    if part.startswith("wing"):
        a, y = abs(u), 13 - v
        if face in ("front", "back"):
            if not in_wing(a, y + 0.5):
                return SH  # кончики перьев снизу
            if a % 1 < 0.5 and not in_wing(a, y + 2.0):
                return (196, 206, 199)  # разделители перьев
            if 6 < a < 13.5 and 0 <= y - (0.3 * (15 - a) + 1.5) < 0.5:
                return (212, 220, 214)  # второй ряд перьев
            return W
        return SH if face == "bottom" else (236, 238, 233)

    if part == "tail":
        if kind == "heart" and face == "front" and 9 < u < 10 and 25 < 13 - v < 25.5:
            return (160, 161, 168)
        if face == "top" or (face == "front" and not tail_filled(u, v + 0.5)):
            return TAIL_L
        return TAIL
    return W


# ---------------------------------------------------------------- развёртка (как в ModelPart.Cube)
def size_px(c):
    out = []
    for axis in "uvw":
        value = (c[axis][1] - c[axis][0]) * K
        assert abs(value - round(value)) < 1e-6 and value > 0, c
        out.append(int(round(value)))
    return out


def unwrap(c):
    """Текстура одного куба: шесть граней в стандартной «box UV» раскладке."""
    dx, dy, dz = size_px(c)
    (u0, u1), (v0, v1), (w0, w1) = c["u"], c["v"], c["w"]
    img = Image.new("RGBA", (2 * (dz + dx), dz + dy), (0, 0, 0, 0))
    faces = {
        # грань: (x, y, ширина, высота, функция «пиксель -> точка модели»)
        "top": (dz, 0, dx, dz, lambda a, b: (u0 + a, v1, w1 - b)),
        "bottom": (dz + dx, 0, dx, dz, lambda a, b: (u0 + a, v0, w1 - b)),
        "left": (0, dz, dz, dy, lambda a, b: (u0, v1 - b, w1 - a)),
        "front": (dz, dz, dx, dy, lambda a, b: (u0 + a, v1 - b, w0)),
        "right": (dz + dx, dz, dz, dy, lambda a, b: (u1, v1 - b, w0 + a)),
        "back": (2 * dz + dx, dz, dx, dy, lambda a, b: (u1 - a, v1 - b, w1)),
    }
    for face, (x, y, nx, ny, point) in faces.items():
        for j in range(ny):
            for i in range(nx):
                p = point((i + .5) / K, (j + .5) / K)
                img.putpixel((x + i, y + j), paint(c, face, *p, i, j, nx, ny) + (255,))
    return img


def pack():
    images = [unwrap(c) for c in CUBES]
    order = sorted(range(len(CUBES)), key=lambda n: (-images[n].height, -images[n].width, n))
    for size in (64, 128, 256):
        x = y = row = 0
        places = {}
        for n in order:
            w, h = images[n].width + 1, images[n].height + 1
            if x + w > size:
                x, y, row = 0, y + row, 0
            if x + w > size or y + h > size:
                break
            places[n] = (x, y)
            x, row = x + w, max(row, h)
        if len(places) == len(CUBES):
            break
    else:
        raise SystemExit("текстура не помещается в 256x256")
    atlas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    for n, (x, y) in places.items():
        atlas.paste(images[n], (x, y))
    # расширяем цвета на 1 пиксель в пустоту, чтобы на стыках не было щелей
    src = atlas.load()
    out = atlas.copy()
    dst = out.load()
    for y in range(size):
        for x in range(size):
            if src[x, y][3] == 0:
                for ox, oy in ((-1, 0), (1, 0), (0, -1), (0, 1)):
                    if 0 <= x + ox < size and 0 <= y + oy < size and src[x + ox, y + oy][3]:
                        dst[x, y] = src[x + ox, y + oy]
                        break
    return out, places


# ---------------------------------------------------------------- Java
VMIN = min(c["v"][0] for c in CUBES)
ORIGIN_Y = 24 + K * VMIN  # ось Y модели смотрит вниз, самая нижняя точка стоит на y = 24


def f(x):
    return repr(round(float(x), 5) + 0.0) + "F"


def cube_lines(part, places):
    pu, pv, pw = PIVOT[part]
    lines = []
    for n, c in enumerate(CUBES):
        if c["part"] != part:
            continue
        dx, dy, dz = size_px(c)
        x, y, z = K * (c["u"][0] - pu), K * (pv - c["v"][1]), K * (c["w"][0] - pw)
        tx, ty = places[n]
        lines.append(f"                .texOffs({tx}, {ty}).addBox({f(x)}, {f(y)}, {f(z)}, {f(dx)}, {f(dy)}, {f(dz)})")
    return "\n".join(lines)


def java(atlas, places):
    blocks = []
    for part, (pu, pv, pw) in PIVOT.items():
        offset = f"{f(K * pu)}, {f(-K * pv)}, {f(K * pw)}"
        if part in YAW:
            var = part.replace("_l", "Left").replace("_r", "Right")
            blocks.append(
                f'        PartDefinition {var} = mob.addOrReplaceChild("{part}", CubeListBuilder.create(),\n'
                f"                PartPose.offsetAndRotation({offset}, 0.0F, {f(math.radians(YAW[part]))}, 0.0F));\n"
                f'        {var}.addOrReplaceChild("{MOVING[part]}", CubeListBuilder.create()\n'
                f"{cube_lines(part, places)},\n                PartPose.ZERO);")
        else:
            blocks.append(
                f'        mob.addOrReplaceChild("{part}", CubeListBuilder.create()\n'
                f"{cube_lines(part, places)},\n                PartPose.offset({offset}));")
    body = "\n\n".join(blocks)
    return f"""package io.github.kirill98388rgb.lota.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Геометрия крылатого черепа. Файл создаётся скриптом tools/gen_model.py, руками не редактировать. */
final class CherepGeometry {{
    /** Высота начала координат модели в пикселях (ось Y модели направлена вниз). */
    static final float ORIGIN_Y = {f(ORIGIN_Y)};

    private CherepGeometry() {{
    }}

    static LayerDefinition createLayer() {{
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition mob = mesh.getRoot().addOrReplaceChild("mob", CubeListBuilder.create(),
                PartPose.offset(0.0F, ORIGIN_Y, 0.0F));

{body}

        return LayerDefinition.create(mesh, {atlas.width}, {atlas.height});
    }}
}}
"""


# ---------------------------------------------------------------- пустая площадка для автотеста
def empty_structure(path, size=7):
    def name(text):
        data = text.encode()
        return struct.pack(">H", len(data)) + data

    nbt = b"\x0a" + name("")
    nbt += b"\x03" + name("DataVersion") + struct.pack(">i", 3465)  # 1.20.1
    nbt += b"\x09" + name("size") + b"\x03" + struct.pack(">iiii", 3, size, size, size)
    for key in ("entities", "blocks", "palette"):
        nbt += b"\x09" + name(key) + b"\x0a" + struct.pack(">i", 0)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(gzip.compress(nbt + b"\x00", mtime=0))


def main():
    atlas, places = pack()
    TEXTURE.parent.mkdir(parents=True, exist_ok=True)
    atlas.save(TEXTURE)
    JAVA.parent.mkdir(parents=True, exist_ok=True)
    JAVA.write_text(java(atlas, places), encoding="utf-8")
    empty_structure(STRUCTURE)
    print(f"кубов: {len(CUBES)}, текстура {atlas.width}x{atlas.height}, ORIGIN_Y={ORIGIN_Y}")


if __name__ == "__main__":
    main()
