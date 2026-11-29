# High-Density Access Point = the Access Point's model stretched: the same 6 x 6 plate, the disc made a rounded
# rectangle 20 px (1.25 blocks) across and 12 px deep (the disc is 12 x 12), 2 px thick, modelled FACING UP like
# models/block/wireless/access_point.json and turned by the same blockstate rotations. Its textures copy the AP's own
# construction and colours exactly (puck_top / puck_side / casing / ap_ring_*), redrawn at the new size at 1 texel per px.
import os, sys, json, shutil
sys.path.insert(0, '/home/claude/elrepo/tools')
from PIL import Image
import el_kit as K

OUT = '/home/claude/hdap/src/main/resources/assets/encodedlogistics/'
RL = lambda p: 'encodedlogistics:' + p
H = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
S = K.S
SW = SH = 32
W, D = 20, 12                       # the body's top, in px (x -2..18, z 2..14)
X0, Z0 = -2, 2


def save(im, p):
    os.makedirs(os.path.dirname(OUT + p), exist_ok=True)
    im.save(OUT + p)


def jd(o, p):
    os.makedirs(os.path.dirname(OUT + p), exist_ok=True)
    json.dump(o, open(OUT + p, 'w'), indent=1)


def px(im, x, y, c):
    im.putpixel((x, y), (S[c] if isinstance(c, int) else tuple(c)) + (255,))


def uv(x0, y0, w, h):
    return [round(x0 * 16 / SW, 4), round(y0 * 16 / SH, 4), round((x0 + w) * 16 / SW, 4), round((y0 + h) * 16 / SH, 4)]


TOP = (0, 0)          # 20 x 12
SIDE_L = (0, 12)      # 20 x 2 (north / south faces)
SIDE_S = (0, 14)      # 12 x 2 (east / west faces)
BOTTOM = (0, 16)      # 20 x 12
RING = (2, 2, 16, 8)   # the inner rectangle on the top (texels): x 2..17, y 2..9


def ring_cells():
    x0, y0, w, h = RING
    runs = [((x, y0), x in (x0 + 1, x0 + w - 2)) for x in range(x0 + 1, x0 + w - 1)]
    runs += [((x, y0 + h - 1), x in (x0 + 1, x0 + w - 2)) for x in range(x0 + 1, x0 + w - 1)]
    runs += [((x0, y), y in (y0 + 1, y0 + h - 2)) for y in range(y0 + 1, y0 + h - 1)]
    runs += [((x0 + w - 1, y), y in (y0 + 1, y0 + h - 2)) for y in range(y0 + 1, y0 + h - 1)]
    return runs                     # ((x, y), is_end): the ends take the glint, as on ap_ring_*


def sheet():
    im = Image.new('RGBA', (SW, SH), (0, 0, 0, 0))
    # top: puck_top's diagonal bands (step 10 top-left triangle, 9, 8, 7 at the bottom-right), scaled to 20 x 12
    for y in range(D):
        for x in range(W):
            s = x + y
            px(im, TOP[0] + x, TOP[1] + y, 10 if s <= 3 else 9 if s <= 14 else 8 if s <= 25 else 7)
    # the recessed inner rectangle: top / left edges step 6, bottom / right step 5, corners left as the field (rounded)
    x0, y0, w, h = RING
    for x in range(x0 + 1, x0 + w - 1):
        px(im, x, y0, 6); px(im, x, y0 + h - 1, 5)
    for y in range(y0 + 1, y0 + h - 1):
        px(im, x0, y, 6); px(im, x0 + w - 1, y, 5)
    for y in range(y0 + 1, y0 + h - 1):          # inside it: two bands (9 then 8) as on puck_top
        for x in range(x0 + 1, x0 + w - 1):
            px(im, x, y, 9 if (x - x0) + (y - y0) <= 7 else 8)
    cx, cy = x0 + w // 2, y0 + h // 2           # the centre: the dark dot with a step-7 pixel to its left
    px(im, cx, cy, 0); px(im, cx - 1, cy, 7)
    # sides: puck_side's two rows (row 0 step 10; row 1 9 / 8 / 7 in thirds), at the long and short lengths
    for (x0s, y0s, n) in ((SIDE_L[0], SIDE_L[1], W), (SIDE_S[0], SIDE_S[1], D)):
        for x in range(n):
            px(im, x0s + x, y0s, 10)
            px(im, x0s + x, y0s + 1, 9 if x < n * 5 // 16 else 8 if x < n * 11 // 16 else 7)
    # underside: casing's look - a framed dark steel plate with a raised screw in each corner
    K.frame(im, BOTTOM[0], BOTTOM[1], W, D, field=4)
    for (sx, sy) in ((2, 2), (W - 4, 2), (2, D - 4), (W - 4, D - 4)):
        K.raised(im, BOTTOM[0] + sx, BOTTOM[1] + sy, 1)
    return im


# the ring overlays: the AP's own two-tone ring colours (base on the runs, glint at the run ends)
LED = {
    'active': (H('#50C2EC'), H('#A3FFFA')),     # = ap_ring_online
    'idle': (S[10], (255, 255, 255)),            # white: online, no clients
    'linking': (H('#ECC138'), H('#FFE489')),     # = ap_ring_linking (blinks, 2 frames x 10 ticks)
    'full': (H('#BA3B37'), H('#FFA698')),        # = ap_ring_fault's red: at capacity
}


def led_sheet(state, frames=1):
    base, glint = LED[state]
    im = Image.new('RGBA', (SW, SH * frames), (0, 0, 0, 0))
    for (x, y), end in ring_cells():
        im.putpixel((x, y), (glint if end else base) + (255,))       # frame 0 lit; frame 1 (linking) left empty: the blink
    return im


# body: four stepped boxes (as the disc's disc_a..d) give the rounded corners; each samples the sheet at 1:1
BODY = [(-2, 18, 5, 11), (-1, 17, 4, 12), (0, 16, 3, 13), (1, 15, 2, 14)]      # (x0, x1, z0, z1), y 1..3


def elements():
    E = [{'name': 'plate', 'from': [5, 0, 5], 'to': [11, 1, 11], 'faces': {        # the Access Point's plate, unchanged
        'north': {'texture': '#casing', 'uv': [5, 0, 11, 1]}, 'south': {'texture': '#casing', 'uv': [5, 0, 11, 1]},
        'east': {'texture': '#casing', 'uv': [5, 0, 11, 1]}, 'west': {'texture': '#casing', 'uv': [5, 0, 11, 1]},
        'up': {'texture': '#casing', 'uv': [5, 5, 11, 11]}, 'down': {'texture': '#casing', 'uv': [5, 5, 11, 11]}}}]
    for i, (x0, x1, z0, z1) in enumerate(BODY):
        ox, oz, w, d = x0 - X0, z0 - Z0, x1 - x0, z1 - z0
        E.append({'name': f'body_{"abcd"[i]}', 'from': [x0, 1, z0], 'to': [x1, 3, z1], 'faces': {
            'up': {'texture': '#t', 'uv': uv(TOP[0] + ox, TOP[1] + oz, w, d)},
            'down': {'texture': '#t', 'uv': uv(BOTTOM[0] + ox, BOTTOM[1] + oz, w, d)},
            'north': {'texture': '#t', 'uv': uv(SIDE_L[0] + ox, SIDE_L[1], w, 2)},
            'south': {'texture': '#t', 'uv': uv(SIDE_L[0] + ox, SIDE_L[1], w, 2)},
            'east': {'texture': '#t', 'uv': uv(SIDE_S[0] + oz, SIDE_S[1], d, 2)},
            'west': {'texture': '#t', 'uv': uv(SIDE_S[0] + oz, SIDE_S[1], d, 2)}}})
    return E


def ring_element():
    x0, y0, w, h = RING                               # texels on the top -> model x = tx + X0, z = ty + Z0
    return [{'name': 'ring', 'from': [x0 + X0, 3.01, y0 + Z0], 'to': [x0 + X0 + w, 3.01, y0 + Z0 + h],
             'faces': {'up': {'texture': '#ring', 'uv': uv(x0, y0, w, h)}},
             'shade': False, 'neoforge_data': {'block_light': 15, 'sky_light': 15}}]


SHAPES = [[5, 0, 5, 11, 1, 11]] + [[x0, 1, z0, x1, 3, z1] for (x0, x1, z0, z1) in BODY]


def export():
    shutil.rmtree('/home/claude/hdap/src', ignore_errors=True)
    save(sheet(), 'textures/block/wireless/hd_ap.png')
    for st in ('active', 'idle', 'full'):
        save(led_sheet(st), f'textures/block/wireless/hd_ap_ring_{st}.png')
    save(led_sheet('linking', frames=2), 'textures/block/wireless/hd_ap_ring_linking.png')
    open(OUT + 'textures/block/wireless/hd_ap_ring_linking.png.mcmeta', 'w').write(json.dumps({'animation': {'frametime': 10}}, indent=2) + '\n')
    tx = {'t': RL('block/wireless/hd_ap'), 'casing': RL('block/wireless/casing'), 'particle': RL('block/wireless/hd_ap')}
    jd({'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': tx, 'elements': elements()},
       'models/block/wireless/hd_access_point.json')
    for st in LED:
        jd({'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
            'textures': {'ring': RL(f'block/wireless/hd_ap_ring_{st}'), 'particle': RL(f'block/wireless/hd_ap_ring_{st}')},
            'elements': ring_element()}, f'models/block/wireless/hd_access_point_{st}.json')
    # the Access Point's own rotations (blockstates/access_point.json): modelled facing up
    ROT = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}, 'east': {'x': 90, 'y': 90}}
    mp = []
    for fc, r in ROT.items():
        mp.append({'when': {'facing': fc}, 'apply': {'model': RL('block/wireless/hd_access_point'), **r}})
        for st in LED:
            mp.append({'when': {'facing': fc, 'state': st}, 'apply': {'model': RL(f'block/wireless/hd_access_point_{st}'), **r}})
    jd({'multipart': mp}, 'blockstates/hd_access_point.json')
    # item: the Access Point's item treatment (its block model shown with the online ring)
    ap_item = json.load(open('/home/claude/elrepo/src/main/resources/assets/encodedlogistics/models/item/access_point.json'))
    item = json.loads(json.dumps(ap_item).replace('block/wireless/access_point', 'block/wireless/hd_access_point'))
    jd(item, 'models/item/hd_access_point.json')
    ap_items = json.load(open('/home/claude/elrepo/src/main/resources/assets/encodedlogistics/items/access_point.json'))
    s = json.dumps(ap_items).replace('item/access_point', 'item/hd_access_point').replace('block/wireless/access_point_online', 'block/wireless/hd_access_point_active')
    jd(json.loads(s), 'items/hd_access_point.json')
    os.makedirs('/home/claude/hdap/shapes', exist_ok=True)
    json.dump({'hd_access_point (modelled facing up; turn as WirelessShapes.fromUp does)': SHAPES},
              open('/home/claude/hdap/shapes/collision_shapes.json', 'w'), indent=1)


if __name__ == '__main__':
    export()
    print('hd_ap.png', K.check(Image.open(OUT + 'textures/block/wireless/hd_ap.png').convert('RGBA')) or 'OK')
    print(json.load(open(OUT + 'items/hd_access_point.json')))
