from PIL import Image, ImageDraw
import math, os

ITEM = 'src/main/resources/assets/wudao/textures/item'

BOWS = {
    'fan_tie': dict(e1=(11, 4), e2=(10, 28), pull=(2, 5, 8), string=(200, 195, 195), dark=(55, 55, 60),
                    remove=((200, 195, 195),)),
    'jing_gang': dict(e1=(5, 5), e2=(27, 27), pull=(2, 5, 8), string=(221, 231, 240), dark=(40, 45, 60),
                      remove=((233, 245, 249), (205, 211, 227), (221, 231, 240), (211, 220, 229),
                              (183, 192, 205), (132, 138, 151))),
    'xuan_tie': dict(e1=(3, 7), e2=(18, 28), pull=(1.5, 4, 6.5), string=(226, 215, 199), dark=(55, 35, 20),
                     remove=((226, 215, 199),)),
    'han_tie': dict(e1=(8, 6), e2=(20, 28), pull=(1.5, 4, 6.5), string=(188, 175, 175), dark=(40, 30, 30),
                    remove=((188, 175, 175), (203, 187, 179), (219, 208, 178))),
    'yun_tie': dict(e1=(5, 7), e2=(26, 24), pull=(1.5, 4, 6.5), string=(226, 215, 199), dark=(50, 30, 20),
                    remove=((226, 215, 199),)),
}

CROSSBOWS = {
    'fan_tie': dict(e1=(13, 7), e2=(48, 43), rear=(10, 46), front=(36, 13), latch=10, bolt=32,
                    string=(223, 210, 173), dark=(40, 30, 20),
                    remove=((163, 146, 119), (213, 197, 161), (223, 210, 173))),
    'jing_gang': dict(e1=(9, 6), e2=(43, 45), rear=(9, 46), front=(35, 13), latch=10, bolt=32,
                      string=(221, 211, 179), dark=(45, 35, 20),
                      remove=((138, 127, 110), (221, 211, 179), (207, 198, 169))),
    'xuan_tie': dict(e1=(9, 6), e2=(43, 45), rear=(9, 46), front=(35, 13), latch=10, bolt=32,
                     string=(174, 128, 210), dark=(20, 12, 26),
                     remove=((174, 128, 210), (130, 88, 160))),
    'han_tie': dict(e1=(9, 6), e2=(43, 45), rear=(9, 46), front=(35, 13), latch=10, bolt=32,
                    string=(190, 232, 248), dark=(16, 34, 50),
                    remove=((190, 232, 248), (136, 192, 220))),
    'yun_tie': dict(e1=(18, 10), e2=(54, 44), rear=(10, 46), front=(40, 14), latch=10, bolt=32,
                    string=(251, 246, 220), dark=(40, 20, 15),
                    remove=((193, 108, 66), (197, 63, 38), (212, 135, 82), (219, 161, 95),
                            (238, 203, 142), (248, 219, 155), (254, 239, 153), (251, 246, 220))),
}

PALETTE = {
    'outline': (32, 24, 15),
    'shaft_dark': (73, 44, 17),
    'shaft': (137, 103, 39),
    'shaft_light': (178, 144, 80),
    'head_outline': (55, 55, 55),
    'head': (236, 236, 236),
    'head_shade': (154, 154, 154),
    'feather': (255, 255, 255),
    'feather_shade': (183, 183, 183),
    'feather_outline': (78, 78, 78),
}



VANILLA_ARROW = 'vibe_images/vanilla_ref/arrow.png'
_VANILLA_NOCK = (3, 13)
_VANILLA_TIP = (13, 2)
_arrow_cache = {}


def load_vanilla_arrow():
    if os.path.exists(VANILLA_ARROW):
        return Image.open(VANILLA_ARROW).convert('RGBA')
    import zipfile, io
    jar = 'build/moddev/artifacts/neoforge-21.1.249-client-extra-aka-minecraft-resources.jar'
    with zipfile.ZipFile(jar) as z:
        return Image.open(io.BytesIO(z.read('assets/minecraft/textures/item/arrow.png'))).convert('RGBA')


def vanilla_arrow_sprite(direction, length):
    key = (round(direction[0], 3), round(direction[1], 3), round(length, 1))
    if key in _arrow_cache:
        return _arrow_cache[key]
    ref = load_vanilla_arrow()
    high = 12
    im = ref.resize((ref.width * high, ref.height * high), Image.NEAREST)
    canvas = Image.new('RGBA', (im.width * 3, im.height * 3), (0, 0, 0, 0))
    cx, cy = canvas.width // 2, canvas.height // 2
    canvas.alpha_composite(im, (cx - _VANILLA_NOCK[0] * high, cy - _VANILLA_NOCK[1] * high))
    base_angle = math.degrees(math.atan2(_VANILLA_TIP[1] - _VANILLA_NOCK[1],
                                          _VANILLA_TIP[0] - _VANILLA_NOCK[0]))
    desired = math.degrees(math.atan2(direction[1], direction[0]))
    rotated = canvas.rotate(base_angle - desired, resample=Image.NEAREST, center=(cx, cy), expand=False)
    base_len = math.hypot(_VANILLA_TIP[0] - _VANILLA_NOCK[0], _VANILLA_TIP[1] - _VANILLA_NOCK[1])
    half = int(base_len * high * 1.15)
    crop = rotated.crop((cx - half, cy - half, cx + half, cy + half))
    f = length / (base_len * high)
    sprite = crop.resize((max(1, int(crop.width * f)), max(1, int(crop.height * f))), Image.NEAREST)
    _arrow_cache[key] = sprite
    return sprite


def paste_vanilla_arrow(im, nock, direction, length):
    sprite = vanilla_arrow_sprite(direction, length)
    im.alpha_composite(sprite, (round(nock[0]) - sprite.width // 2, round(nock[1]) - sprite.height // 2))


BOLT_PALETTE = {
    'outline': (22, 18, 16),
    'shaft_dark': (45, 29, 22),
    'shaft': (92, 60, 39),
    'shaft_light': (143, 100, 64),
    'head_outline': (48, 50, 55),
    'head': (224, 228, 232),
    'head_shade': (145, 150, 158),
    'feather': (242, 239, 230),
    'feather_shade': (168, 160, 150),
    'feather_outline': (60, 55, 50),
}


def seg_dist(px, py, x1, y1, x2, y2):
    dx, dy = x2 - x1, y2 - y1
    ll = dx * dx + dy * dy
    t = 0 if ll == 0 else max(0.0, min(1.0, ((px - x1) * dx + (py - y1) * dy) / ll))
    return math.hypot(px - (x1 + t * dx), py - (y1 + t * dy)), t


def close(c, palette, tol):
    return any(sum((a - b) ** 2 for a, b in zip(c[:3], p)) <= tol * tol for p in palette)


def strip_old_string(im, e1, e2, palette, tol=48, skip=0.12, radius=1.9):
    px = im.load()
    w, h = im.size
    minx = max(0, int(min(e1[0], e2[0]) - 3))
    maxx = min(w - 1, int(max(e1[0], e2[0]) + 3))
    miny = max(0, int(min(e1[1], e2[1]) - 3))
    maxy = min(h - 1, int(max(e1[1], e2[1]) + 3))
    for y in range(miny, maxy + 1):
        for x in range(minx, maxx + 1):
            c = px[x, y]
            if c[3] == 0:
                continue
            d, t = seg_dist(x, y, e1[0], e1[1], e2[0], e2[1])
            if d <= radius and skip <= t <= 1 - skip and close(c, palette, tol):
                px[x, y] = (0, 0, 0, 0)


def point(base, d, p, u, v):
    return (base[0] + d[0] * u + p[0] * v, base[1] + d[1] * u + p[1] * v)


def poly(draw, pts, fill, outline=None):
    draw.polygon([(round(x), round(y)) for x, y in pts], fill=fill, outline=outline)


def draw_arrow(im, nock, d, length, scale, palette):
    # d points from nock to tip, p is its perpendicular
    p = (-d[1], d[0])
    draw = ImageDraw.Draw(im)
    small = scale < 2
    core = 0.75 if small else 1.9
    rim = core + (0.75 if small else 1.4)
    head_len = 6.2 if small else 11.0
    fletch_len = 6.6 if small else 11.5
    vane = 5.0 if small else 8.8
    head_vane = 3.6 if small else 6.8

    # shaft, with an outline
    shaft_end = length - head_len * 0.6
    poly(draw, [point(nock, d, p, 0.3, -rim), point(nock, d, p, shaft_end, -rim),
                point(nock, d, p, shaft_end, rim), point(nock, d, p, 0.3, rim)], palette['outline'])
    poly(draw, [point(nock, d, p, 0.3, -core), point(nock, d, p, shaft_end, -core),
                point(nock, d, p, shaft_end, core), point(nock, d, p, 0.3, core)], palette['shaft'])
    poly(draw, [point(nock, d, p, 1.0, -core), point(nock, d, p, shaft_end, -core),
                point(nock, d, p, shaft_end, -core * 0.25), point(nock, d, p, 1.0, -core * 0.25)],
         palette['shaft_light'])

    # fletching: two swept feather barbs on each side, drawn over the shaft
    for s in (-1, 1):
        barbs = [(1.2, 0.8, 2.2, vane * 0.72, 3.9, vane * 0.82, 4.5, 1.0),
                 (3.7, 0.8, 4.7, vane * 0.62, fletch_len, vane * 0.68, fletch_len - 0.4, 1.0)]
        for u1, v1, u2, v2, u3, v3, u4, v4 in barbs:
            outer = [point(nock, d, p, u1 - 0.3, s * v1),
                     point(nock, d, p, u2 - 0.2, s * (v2 + 0.8)),
                     point(nock, d, p, u3, s * (v3 + 0.8)),
                     point(nock, d, p, u4 + 0.4, s * v4),
                     point(nock, d, p, u3 - 0.2, s * (v3 - 0.2)),
                     point(nock, d, p, u2, s * (v2 - 0.3))]
            poly(draw, outer, palette['feather_outline'])
            inner = [point(nock, d, p, u1 + 0.1, s * (v1 + 0.25)),
                     point(nock, d, p, u2, s * v2),
                     point(nock, d, p, u3 - 0.35, s * v3),
                     point(nock, d, p, u4, s * (v4 + 0.25)),
                     point(nock, d, p, u3 - 0.5, s * (v3 - 0.25))]
            poly(draw, inner, palette['feather'])
            shade = [point(nock, d, p, u2, s * v2),
                     point(nock, d, p, u3 - 0.35, s * v3),
                     point(nock, d, p, u4, s * (v4 + 0.25)),
                     point(nock, d, p, u3 - 0.8, s * (v3 - 0.45))]
            poly(draw, shade, palette['feather_shade'])

    # binding thread at the feather roots
    poly(draw, [point(nock, d, p, 1.3, -rim - 0.2), point(nock, d, p, 2.5, -rim - 0.2),
                point(nock, d, p, 2.5, rim + 0.2), point(nock, d, p, 1.3, rim + 0.2)],
         palette['feather_outline'])

    # nock notch
    poly(draw, [point(nock, d, p, -1.1, -core), point(nock, d, p, 0.9, -core * 0.35),
                point(nock, d, p, 0.9, core * 0.35), point(nock, d, p, -1.1, core)], palette['outline'])

    # steel head
    base_u = length - head_len
    poly(draw, [point(nock, d, p, base_u, -head_vane), point(nock, d, p, base_u + head_len * 0.3, -head_vane * 0.72),
                point(nock, d, p, length, 0), point(nock, d, p, base_u + head_len * 0.3, head_vane * 0.72),
                point(nock, d, p, base_u, head_vane)], palette['head_outline'])
    poly(draw, [point(nock, d, p, base_u + 0.9, -head_vane * 0.72),
                point(nock, d, p, base_u + head_len * 0.38, -head_vane * 0.5),
                point(nock, d, p, length - 0.8, 0), point(nock, d, p, base_u + head_len * 0.36, head_vane * 0.16),
                point(nock, d, p, base_u + 0.9, head_vane * 0.35)], palette['head'])
    poly(draw, [point(nock, d, p, base_u + 0.9, head_vane * 0.15),
                point(nock, d, p, length - 0.8, 0),
                point(nock, d, p, base_u + head_len * 0.33, head_vane * 0.55),
                point(nock, d, p, base_u + 0.9, head_vane * 0.65)], palette['head_shade'])
    # socket
    poly(draw, [point(nock, d, p, base_u - 0.3, -rim), point(nock, d, p, base_u + 1.0, -rim),
                point(nock, d, p, base_u + 1.0, rim), point(nock, d, p, base_u - 0.3, rim)],
         palette['head_outline'])


def draw_string(im, e1, e2, apex, light, dark):
    draw = ImageDraw.Draw(im)
    if im.width >= 64:
        draw.line([e1, apex], fill=dark, width=2)
        draw.line([apex, e2], fill=dark, width=2)
        draw.line([e1, apex], fill=light, width=1)
        draw.line([apex, e2], fill=light, width=1)
    else:
        draw.line([e1, apex], fill=dark, width=2)
        draw.line([apex, e2], fill=dark, width=2)
        draw.line([e1, apex], fill=light, width=1)
        draw.line([apex, e2], fill=light, width=1)


def normalize(v):
    l = math.hypot(*v)
    return (v[0] / l, v[1] / l)


def draw_bolt(im, nock, d, length=32.0):
    p = (-d[1], d[0])
    dr = ImageDraw.Draw(im)
    outline = (26, 20, 16, 255)
    wood = (92, 58, 34, 255)
    wood_hi = (142, 98, 55, 255)
    head_dark = (55, 57, 64, 255)
    head = (218, 224, 230, 255)
    head_sh = (145, 150, 158, 255)
    feather = (242, 239, 228, 255)
    feather_sh = (180, 174, 162, 255)
    feather_out = (62, 55, 46, 255)
    core = 1.1
    rim = 2.1
    shaft_end = length - 7.0

    def poly(pts, fill):
        dr.polygon([(round(x), round(y)) for x, y in pts], fill=fill)

    poly([point(nock, d, p, 0.5, -rim), point(nock, d, p, shaft_end, -rim),
          point(nock, d, p, shaft_end, rim), point(nock, d, p, 0.5, rim)], outline)
    poly([point(nock, d, p, 0.8, -core), point(nock, d, p, shaft_end, -core),
          point(nock, d, p, shaft_end, core), point(nock, d, p, 0.8, core)], wood)
    poly([point(nock, d, p, 1.2, -core), point(nock, d, p, shaft_end, -core),
          point(nock, d, p, shaft_end, -0.15), point(nock, d, p, 1.2, -0.15)], wood_hi)

    for s in (-1, 1):
        for u1, u2, u3, vmax in [(0.8, 3.5, 7.0, 5.3), (3.8, 6.5, 10.8, 4.8)]:
            outer = [point(nock, d, p, u1, s * 0.8), point(nock, d, p, u2, s * (vmax * 0.55)),
                     point(nock, d, p, u3, s * vmax), point(nock, d, p, u3 - 0.5, s * 1.0),
                     point(nock, d, p, u2, s * 0.8)]
            poly(outer, feather_out)
            inner = [point(nock, d, p, u1 + 0.5, s * 1.0), point(nock, d, p, u2 - 0.1, s * (vmax * 0.5)),
                     point(nock, d, p, u3 - 0.6, s * (vmax - 0.8)), point(nock, d, p, u3 - 1.0, s * 1.2),
                     point(nock, d, p, u2 - 0.2, s * 1.0)]
            poly(inner, feather)
            shade = [point(nock, d, p, u2, s * (vmax * 0.5)), point(nock, d, p, u3 - 0.6, s * (vmax - 0.8)),
                     point(nock, d, p, u3 - 0.9, s * (vmax - 1.6)), point(nock, d, p, u2 - 0.4, s * 1.1)]
            poly(shade, feather_sh)

    base_u = length - 8.0
    poly([point(nock, d, p, base_u, -4.1), point(nock, d, p, base_u + 2.4, -3.1),
          point(nock, d, p, length, 0), point(nock, d, p, base_u + 2.4, 3.1),
          point(nock, d, p, base_u, 4.1)], head_dark)
    poly([point(nock, d, p, base_u + 0.9, -3.2), point(nock, d, p, base_u + 3.0, -2.2),
          point(nock, d, p, length - 0.7, 0), point(nock, d, p, base_u + 2.8, 1.0),
          point(nock, d, p, base_u + 0.9, 2.2)], head)
    poly([point(nock, d, p, base_u + 0.9, 0.2), point(nock, d, p, length - 0.7, 0),
          point(nock, d, p, base_u + 2.6, 2.1), point(nock, d, p, base_u + 0.9, 3.0)], head_sh)
    poly([point(nock, d, p, base_u - 0.6, -rim), point(nock, d, p, base_u + 0.5, -rim),
          point(nock, d, p, base_u + 0.5, rim), point(nock, d, p, base_u - 0.6, rim)], head_dark)
    poly([point(nock, d, p, 1.8, -rim - 0.3), point(nock, d, p, 3.0, -rim - 0.3),
          point(nock, d, p, 3.0, rim + 0.3), point(nock, d, p, 1.8, rim + 0.3)], (140, 54, 38, 255))


def _lerp_stops(t, stops):
    for i in range(len(stops) - 1):
        a, ca = stops[i]
        b, cb = stops[i + 1]
        if t <= b:
            f = (t - a) / max(1e-6, b - a)
            return tuple(round(ca[k] + (cb[k] - ca[k]) * f) for k in range(3))
    return stops[-1][1]


def meteor_recolor(im):
    out = im.copy()
    src = im.load()
    dst = out.load()
    iron = [(0.0, (24, 16, 14)), (0.18, (52, 30, 25)), (0.38, (86, 40, 32)),
            (0.58, (130, 54, 40)), (0.78, (190, 92, 58)), (1.0, (246, 168, 98))]
    gold = [(0.0, (26, 18, 14)), (0.20, (55, 36, 24)), (0.40, (95, 60, 32)),
            (0.60, (142, 94, 44)), (0.78, (196, 140, 62)), (0.92, (228, 180, 92)),
            (1.0, (252, 235, 178))]
    for y in range(out.height):
        for x in range(out.width):
            r, g, b, a = src[x, y]
            if a == 0:
                continue
            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0
            stops = iron if b > r + 12 else gold
            rr, gg, bb = _lerp_stops(lum, stops)
            dst[x, y] = (rr, gg, bb, a)
    return out


def make_bows():
    for tier, data in BOWS.items():
        base = Image.open(f'{ITEM}/weapon_{tier}_bow.png').convert('RGBA')
        e1, e2 = data['e1'], data['e2']
        strip_old_string(base, e1, e2, data['remove'], tol=52)
        base = base.resize((base.width * 2, base.height * 2), Image.NEAREST)
        e1 = (e1[0] * 2, e1[1] * 2)
        e2 = (e2[0] * 2, e2[1] * 2)
        cx, cy = (e1[0] + e2[0]) / 2, (e1[1] + e2[1]) / 2
        d = normalize((e2[1] - e1[1], -(e2[0] - e1[0])))
        for stage, pull in enumerate(data['pull']):
            im = base.copy()
            pull *= 2
            nock = (cx - d[0] * pull, cy - d[1] * pull)
            draw_string(im, e1, e2, nock, data['string'], data['dark'])
            paste_vanilla_arrow(im, nock, d, 32.0)
            im.save(f'{ITEM}/weapon_{tier}_bow_pulling_{stage}.png')


def make_crossbows():
    for tier, data in CROSSBOWS.items():
        if tier == 'yun_tie':
            continue
        base = Image.open(f'{ITEM}/weapon_{tier}_crossbow.png').convert('RGBA')
        e1, e2 = data['e1'], data['e2']
        strip_old_string(base, e1, e2, data['remove'], tol=52, radius=2.0)
        cx, cy = (e1[0] + e2[0]) / 2, (e1[1] + e2[1]) / 2
        axis = normalize((data['front'][0] - data['rear'][0], data['front'][1] - data['rear'][1]))
        vx, vy = cx - data['rear'][0], cy - data['rear'][1]
        proj = vx * axis[0] + vy * axis[1]
        pivot = (data['rear'][0] + axis[0] * proj, data['rear'][1] + axis[1] * proj)
        latch = (data['rear'][0] + axis[0] * data['latch'], data['rear'][1] + axis[1] * data['latch'])
        stages = [0.22, 0.62, 1.0]
        for stage, f in enumerate(stages):
            im = base.copy()
            apex = (pivot[0] + (latch[0] - pivot[0]) * f, pivot[1] + (latch[1] - pivot[1]) * f)
            draw_string(im, e1, e2, apex, data['string'], data['dark'])
            draw_bolt(im, apex, axis, data['bolt'])
            im.save(f'{ITEM}/weapon_{tier}_crossbow_pulling_{stage}.png')
        im = base.copy()
        draw_string(im, e1, e2, latch, data['string'], data['dark'])
        draw_bolt(im, latch, axis, data['bolt'])
        im.save(f'{ITEM}/weapon_{tier}_crossbow_charged.png')

    # 陨铁弩改为精钢弩同轮廓换色，拉弓帧同步换色
    backup = 'vibe_images/crossbow_backup'
    os.makedirs(backup, exist_ok=True)
    for name in ['weapon_yun_tie_crossbow.png', 'weapon_yun_tie_crossbow_pulling_0.png',
                 'weapon_yun_tie_crossbow_pulling_1.png', 'weapon_yun_tie_crossbow_pulling_2.png',
                 'weapon_yun_tie_crossbow_charged.png']:
        src = f'{ITEM}/{name}'
        dst = f'{backup}/{name.replace(".png", "_old.png")}'
        if os.path.exists(src) and not os.path.exists(dst):
            Image.open(src).save(dst)
    jing_base = Image.open(f'{ITEM}/weapon_jing_gang_crossbow.png').convert('RGBA')
    meteor_recolor(jing_base).save(f'{ITEM}/weapon_yun_tie_crossbow.png')
    for suffix in ['_pulling_0', '_pulling_1', '_pulling_2', '_charged']:
        src = Image.open(f'{ITEM}/weapon_jing_gang_crossbow{suffix}.png').convert('RGBA')
        meteor_recolor(src).save(f'{ITEM}/weapon_yun_tie_crossbow{suffix}.png')


def previews():
    names = []
    for tier in BOWS:
        names.append([f'weapon_{tier}_bow_pulling_{i}' for i in range(3)])
    for tier in CROSSBOWS:
        names.append([f'weapon_{tier}_crossbow_pulling_{i}' for i in range(3)] +
                     [f'weapon_{tier}_crossbow_charged'])
    rows = []
    for group in names:
        ims = [Image.open(f'{ITEM}/{n}.png').convert('RGBA') for n in group]
        scale = 8 if ims[0].width == 32 else 5
        ims = [im.resize((im.width * scale, im.height * scale), Image.NEAREST) for im in ims]
        w = sum(i.width for i in ims) + 16 * (len(ims) - 1)
        h = max(i.height for i in ims)
        row = Image.new('RGBA', (w, h), (28, 28, 32, 255))
        x = 0
        for im in ims:
            row.alpha_composite(im, (x, 0))
            x += im.width + 16
        rows.append(row)
    W = max(r.width for r in rows)
    H = sum(r.height for r in rows) + 16 * (len(rows) - 1)
    out = Image.new('RGBA', (W, H), (28, 28, 32, 255))
    y = 0
    for r in rows:
        out.alpha_composite(r, (0, y))
        y += r.height + 16
    out.save('vibe_images/pull_states_new.png')


if __name__ == '__main__':
    make_bows()
    make_crossbows()
    previews()
    print('generated')