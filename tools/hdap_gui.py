# The High-Density Access Point screen, on the Wireless Controller panel's own background and widgets
# (gui/rack/wireless_controller.png; switch tabs; hud dots; the list at 10,31 of 8 rows x 14; the summary at 12,148),
# plus the underside display mock and the inventory render. Text uses the repo's 5 x 7 bitmap font (terminal.png),
# trimmed to proportional widths - close to, not identical to, Minecraft's GUI font. A fit checker fails the run on any
# overflow, overlap, or text closer than 3 px to the next text on its line.
import os, sys
from PIL import Image

R = '/home/claude/elrepo/src/main/resources/assets/encodedlogistics/textures/'
ATLAS = Image.open(R + 'font/terminal.png').convert('RGBA')
ROWS = [" !\"#$%&'()*+,-./", "0123456789:;<=>?", "@ABCDEFGHIJKLMNO", "PQRSTUVWXYZ[\\]^_", "`abcdefghijklmno", "pqrstuvwxyz{|}~"]
CW, CH = 6, 10
H = lambda h: tuple(int(h[i:i + 2], 16) for i in (1, 3, 5))
TEXT, MUTED, DIS, ACC, WARN, RED = H('#F0F0F0'), H('#B4B4B4'), H('#7A7A7A'), H('#00D992'), H('#E8C24A'), H('#FF6B6B')
issues = []


def glyph(ch):
    for r, row in enumerate(ROWS):
        c = row.find(ch)
        if c >= 0:
            g = ATLAS.crop((c * CW, r * CH, c * CW + CW, r * CH + CH))
            bb = g.getbbox()
            if ch == ' ':
                return None, 3
            return (g.crop((bb[0], 0, bb[2], CH)) if bb else g), (bb[2] - bb[0] if bb else 3)
    return None, 3


def tw(s):
    return sum(glyph(c)[1] + 1 for c in s) - 1


def text(img, x, y, s, col):
    for ch in s:
        g, w = glyph(ch)
        if g is not None:
            m = g.split()[3]
            layer = Image.new('RGBA', g.size, col + (255,))
            img.paste(layer, (x, y - 1), m)
        x += w + 1


class Canvas:
    def __init__(self, im, name):
        self.im, self.name, self.boxes = im, name, []

    def t(self, x, y, s, col, area, right=None):
        w = tw(s)
        x = right - w if right is not None else x
        b = (x, y, x + w, y + 8)
        if b[0] < area[0] or b[2] > area[2] or b[1] < area[1] or b[3] > area[3]:
            issues.append(f'{self.name}: OVERFLOW {s!r}')
        for ob, os_ in self.boxes:
            if b[0] < ob[2] + 3 and ob[0] < b[2] + 3 and b[1] < ob[3] and ob[1] < b[3]:
                issues.append(f'{self.name}: TOO CLOSE {s!r} / {os_!r}')
        self.boxes.append((b, s))
        text(self.im, x, y, s, col)


def tex(p):
    return Image.open(R + p).convert('RGBA')


def tab(w, active):
    sp = tex('gui/sprites/rack/switch/' + ('tab_active' if active else 'tab_inactive') + '.png')
    return sp.crop((0, 0, w, sp.height))


def panel(name, active):
    im = Image.new('RGBA', (176, 168), (0, 0, 0, 0))
    im.alpha_composite(tex('gui/rack/wireless_controller.png').crop((0, 0, 176, 168)))
    c = Canvas(im, name)
    c.t(8, 5, 'High-Density AP  AP04', TEXT, (8, 0, 146, 16))
    for i, label in enumerate(('Clients', 'Settings')):
        x = 8 + i * 53
        im.alpha_composite(tab(52, i == active), (x, 17))
        c.t(x + 26 - tw(label) // 2, 20, label, TEXT if i == active else MUTED, (x + 1, 17, x + 51, 30))
    return im, c


LIST = (10, 31, 166, 31 + 8 * 14)


def clients_tab():
    im, c = panel('clients', 0)
    dot_on, dot_off = tex('gui/sprites/hud/dot_online.png'), tex('gui/sprites/hud/dot_offline.png')
    rows = [('WPORT01', 'Ingress', '42m', True), ('WPORT02', 'Egress', '42m', True), ('WBR01', 'Bridge', '180m', True),
            ('CRUSHER', 'Machine', '16m', True), ('WPORT07', 'Ingress', '310m', True), ('WPORT08', 'Egress', '-', False),
            ('WBR03', 'Bridge', '1.2k', True), ('WPORT11', 'Ingress', '64m', True)]
    for i, (name, kind, dist, ok) in enumerate(rows):
        y = LIST[1] + i * 14
        im.alpha_composite(dot_on if ok else dot_off, (LIST[0] + 2, y + 4))
        c.t(LIST[0] + 10, y + 3, name, TEXT if ok else DIS, LIST)
        c.t(65, y + 3, kind, MUTED, LIST)
        c.t(0, y + 3, dist, MUTED, LIST, right=128)
        c.t(0, y + 3, 'ok' if ok else 'wait', ACC if ok else WARN, LIST, right=152)
    c.t(12, 148, 'Clients 12 / 32', TEXT, (12, 144, 164, 160))
    c.t(0, 148, 'WLC01', MUTED, (12, 144, 164, 160), right=152)
    return im


def settings_tab():
    im, c = panel('settings', 1)
    lines = [('Name', None), ('Controller', 'WLC01'), ('Uplink', 'Network Cable'), ('Clients', '12 / 32'), ('Status', 'Online')]
    for i, (a, b) in enumerate(lines):
        y = 36 + i * 14
        c.t(14, y, a, MUTED, LIST)
        if b:
            c.t(0, y, b, ACC if b == 'Online' else TEXT, LIST, right=152)
    # the name field (the rename the current Access Point already has, in the vanilla edit box look)
    f = Image.new('RGBA', (66, 12), (0, 0, 0, 255))
    for x in range(66):
        f.putpixel((x, 0), (160, 160, 160, 255)); f.putpixel((x, 11), (160, 160, 160, 255))
    for y in range(12):
        f.putpixel((0, y), (160, 160, 160, 255)); f.putpixel((65, y), (160, 160, 160, 255))
    im.alpha_composite(f, (86, 34))
    c.t(90, 36, 'AP04', TEXT, (88, 34, 150, 46))                     # the name, inside its edit box
    return im


def display_mock():
    """The underside display as drawn in game: the static bezel + live text (network name; clients n/32)."""
    d = Image.open('/home/claude/hdap/src/main/resources/assets/encodedlogistics/textures/block/wireless/hd_ap_display.png').convert('RGBA')
    big = d.resize((d.width * 4, d.height * 4), Image.NEAREST)
    line = Image.new('RGBA', (64, 16), (0, 0, 0, 0))
    text(line, 6, 5, 'ELNET01', H('#7CF0B4'))
    line2 = Image.new('RGBA', (64, 16), (0, 0, 0, 0))
    text(line2, 6, 3, '12/32', H('#7CF0B4'))
    big.alpha_composite(line.resize((256, 64), Image.NEAREST), (0, 0))
    big.alpha_composite(line2.resize((256, 64), Image.NEAREST), (0, 64))
    return big


if __name__ == '__main__':
    out = '/home/claude/hdap/previews/'
    a, b = clients_tab(), settings_tab()
    for n, im in (('gui_clients', a), ('gui_settings', b)):
        bg = Image.new('RGBA', im.size, (36, 37, 40, 255)); bg.alpha_composite(im)
        bg.resize((im.width * 3, im.height * 3), Image.NEAREST).save(out + f'hd_ap_{n}.png')
    display_mock().save(out + 'hd_ap_display_mock.png')
    print('ISSUES', len(issues)); print('\n'.join(issues))
    sys.exit(1 if issues else 0)
