from PIL import Image, ImageDraw
import random, os

W, H = 208, 218
rng = random.Random(20261126)
im = Image.new('RGBA', (W, H), (0, 0, 0, 0))
d = ImageDraw.Draw(im)

d.rectangle([0, 0, W - 1, H - 1], fill=(42, 28, 18, 255))
d.rectangle([2, 2, W - 3, H - 3], fill=(82, 54, 34, 255))
d.rectangle([5, 5, W - 6, H - 6], fill=(61, 39, 24, 255))
d.rectangle([7, 7, W - 8, H - 8], fill=(207, 188, 150, 255))
for y in range(3, H - 3, 7):
    shade = (95, 64, 40, 255) if (y // 7) % 2 == 0 else (54, 34, 21, 255)
    d.line([(3, y), (W - 4, y)], fill=shade)
for x in range(4, W - 4, 23):
    d.line([(x, 3), (x, H - 4)], fill=(74, 48, 30, 70))
d.rectangle([5, 5, W - 6, H - 6], outline=(104, 71, 43, 255))
d.rectangle([6, 6, W - 7, H - 7], outline=(34, 22, 14, 255))
d.rectangle([7, 7, W - 8, H - 8], outline=(150, 124, 86, 255))
for x, y in [(5, 5), (W - 9, 5), (5, H - 9), (W - 9, H - 9), (5, H // 2 - 2), (W - 9, H // 2 - 2)]:
    d.rectangle([x, y, x + 3, y + 3], fill=(168, 128, 62, 255))
    d.point((x + 1, y + 1), fill=(226, 190, 112, 255))
    d.point((x + 2, y + 2), fill=(108, 76, 36, 255))

px0, py0, px1, py1 = 8, 8, W - 9, H - 9
for y in range(py0, py1 + 1):
    t = (y - py0) / (py1 - py0)
    base = (int(231 - t * 14), int(218 - t * 18), int(184 - t * 22))
    for x in range(px0, px1 + 1):
        n = rng.randint(-4, 4)
        edge = min(x - px0, px1 - x, y - py0, py1 - y)
        v = 0
        if edge < 10:
            v = -int((10 - edge) * 2.2)
        im.putpixel((x, y), (max(0, min(255, base[0] + n + v)),
                             max(0, min(255, base[1] + n + v)),
                             max(0, min(255, base[2] + n + v)), 255))

cloud = (158, 132, 92, 60)
for cx, cy in [(34, 34), (170, 34), (34, 184), (170, 184)]:
    for i in range(3):
        d.arc([cx - 22 + i * 5, cy - 10 + i * 4, cx + 10 + i * 5, cy + 10 + i * 4], 200, 340, fill=cloud)
    d.arc([cx - 10, cy - 16, cx + 20, cy + 8], 180, 300, fill=cloud)

d.line([(18, 20), (150, 20)], fill=(139, 94, 40, 255))
d.line([(18, 21), (150, 21)], fill=(196, 168, 116, 255))
d.line([(18, 22), (116, 22)], fill=(139, 94, 40, 120))
d.rectangle([160, 10, 169, 19], fill=(142, 46, 36, 255))
d.rectangle([161, 11, 168, 18], outline=(213, 164, 120, 255))
d.line([(163, 13), (166, 13)], fill=(238, 210, 170, 255))
d.line([(164, 15), (166, 15)], fill=(238, 210, 170, 255))
d.line([(16, 111), (192, 111)], fill=(142, 111, 70, 255))
d.line([(16, 112), (192, 112)], fill=(236, 219, 180, 255))


def well(x, y, inner=(188, 169, 131), frame=(104, 76, 46), dark=(78, 54, 32)):
    d.rectangle([x - 2, y - 2, x + 17, y + 17], fill=dark)
    d.rectangle([x - 1, y - 1, x + 16, y + 16], fill=frame)
    d.rectangle([x, y, x + 15, y + 15], fill=inner)
    d.line([(x, y), (x + 15, y)], fill=(150, 128, 92, 255))
    d.line([(x, y), (x, y + 15)], fill=(150, 128, 92, 255))
    d.line([(x, y + 15), (x + 15, y + 15)], fill=(238, 225, 194, 255))
    d.line([(x + 15, y), (x + 15, y + 15)], fill=(238, 225, 194, 255))
    d.rectangle([x + 1, y + 1, x + 14, y + 14], outline=(176, 156, 120, 255))


for i in range(4):
    well(28 + (i % 2) * 22, 36 + (i // 2) * 22)
well(86, 47)
well(156, 36)
well(156, 66)
for row in range(3):
    for col in range(9):
        well(28 + col * 18, 120 + row * 18, inner=(199, 184, 153), frame=(122, 96, 64), dark=(96, 72, 46))
for col in range(9):
    well(28 + col * 18, 178, inner=(199, 184, 153), frame=(122, 96, 64), dark=(96, 72, 46))

d.rectangle([111, 50, 151, 58], fill=(78, 54, 32, 255))
d.rectangle([112, 51, 150, 57], fill=(150, 128, 92, 255))
d.rectangle([113, 52, 149, 56], fill=(66, 47, 33, 255))
d.line([(113, 52), (149, 52)], fill=(40, 28, 20, 255))

fx, fy = 73, 49
d.rectangle([fx + 2, fy + 6, fx + 5, fy + 9], fill=(176, 64, 32, 255))
d.rectangle([fx + 3, fy + 3, fx + 4, fy + 8], fill=(226, 122, 40, 255))
d.rectangle([fx + 3, fy + 1, fx + 4, fy + 4], fill=(246, 196, 78, 255))
d.point((fx + 4, fy + 2), fill=(255, 238, 160, 255))
d.point((fx + 2, fy + 9), fill=(120, 34, 24, 255))

hx, hy = 15, 40
d.line([(hx + 2, hy + 10), (hx + 3, hy + 3)], fill=(86, 110, 62, 255))
d.line([(hx + 3, hy + 6), (hx + 7, hy + 3)], fill=(112, 144, 78, 255))
d.line([(hx + 3, hy + 8), (hx - 1, hy + 6)], fill=(112, 144, 78, 255))
d.rectangle([hx + 2, hy + 10, hx + 3, hy + 11], fill=(70, 84, 46, 255))

gx, gy = 136, 71
d.ellipse([gx, gy, gx + 8, gy + 8], fill=(154, 74, 52, 255))
d.ellipse([gx + 1, gy + 1, gx + 7, gy + 7], fill=(212, 164, 96, 255))
d.point((gx + 3, gy + 3), fill=(250, 236, 182, 255))
d.point((gx + 6, gy + 6), fill=(142, 82, 44, 255))

sx, sy = 182, 196
d.rectangle([sx, sy, sx + 17, sy + 17], fill=(139, 44, 34, 255))
d.rectangle([sx + 1, sy + 1, sx + 16, sy + 16], outline=(210, 162, 120, 255))
d.rectangle([sx + 4, sy + 4, sx + 13, sy + 13], outline=(240, 214, 176, 255))
d.line([(sx + 6, sy + 7), (sx + 11, sy + 7)], fill=(240, 214, 176, 255))
d.line([(sx + 8, sy + 5), (sx + 8, sy + 12)], fill=(240, 214, 176, 255))

for x, y in [(11, 11), (W - 14, 11), (11, H - 14), (W - 14, H - 14)]:
    d.ellipse([x - 1, y - 1, x + 2, y + 2], fill=(120, 88, 46, 255))
    d.point((x, y), fill=(220, 188, 118, 255))

os.makedirs('src/main/resources/assets/wudao/textures/gui', exist_ok=True)
im.save('src/main/resources/assets/wudao/textures/gui/alchemy_furnace_panel.png')
im.resize((W * 3, H * 3), Image.NEAREST).save('vibe_images/alchemy_gui_v2_preview.png')
print('saved', W, H)