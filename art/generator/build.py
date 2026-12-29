"""Builds every image for the README and the CurseForge page, plus the in-game mod icon.

Run from the repository root:  python3 art/generator/build.py
Output: docs/images/*.png, docs/images/*.gif and shared/resources/crustaceans.png

What moves is drawn frame by frame. Frame 0 is the still picture: it is the PNG, and the first frame of the GIF.
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import font as fonts  # noqa: E402
import icons  # noqa: E402
import sprites  # noqa: E402
from canvas import Canvas, Sprite, save_gif, text_sprite  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
OUT = os.path.join(ROOT, "docs", "images")
TEXTURES = os.path.join(ROOT, "shared", "resources", "assets", "crustaceans", "textures", "item")

OUTLINE = "#1a1c2c"
NAVY = "#1d2b53"
NAVY_LIGHT = "#29366f"
WHITE = "#f4f4f4"
GOLD = "#ffcd75"
GOLD_DARK = "#f2a93b"
SKY = ["#2f7fd0", "#3a8edb", "#479ee3", "#56aeea", "#66bdf0", "#78ccf4", "#8cd9f7", "#a3e4f9"]
SEA = ["#3c8fd8", "#3580c9", "#2e71b9", "#2763a8"]
SAND = "#f2d398"
SAND_DARK = "#e0b878"
SAND_WET = "#d9a96a"

FRAME_MS = 80


def sway(frame, frames, times=1, phase=0.0):
    """A sine wave that fits `times` whole periods into the loop. It is 0 on frame 0, also when `phase` shifts it."""
    return math.sin((frame / frames * times + phase) * math.tau) - math.sin(phase * math.tau)


def save_moving(draw, name, scale, frames):
    """Saves the PNG, which is frame 0, and the GIF of the whole loop."""
    pictures = [draw(frame) for frame in range(frames)]
    pictures[0].save(os.path.join(OUT, name + ".png"), scale)
    save_gif([c.image for c in pictures], os.path.join(OUT, name + ".gif"), scale, FRAME_MS)


def title_fill(x, y, height):
    """White top, gold bottom: the two-tone title look."""
    if y <= 2:
        return WHITE
    if y <= 4:
        return "#ffe08a"
    return GOLD_DARK


def outlined_text(text, color, scale=1, font=fonts.REGULAR, fill=None, shadow=NAVY, shadow_offset=1):
    s = text_sprite(text, color, font, scale, fill=fill).outlined(OUTLINE, diagonal=True)
    if shadow:
        s = s.shadowed(shadow, 0, shadow_offset)
    return s


def gradient_bands(canvas, x0, y0, x1, y1, colors):
    """Vertical banded gradient with a checker dither row between bands (classic pixel-art sky)."""
    height = y1 - y0 + 1
    for y in range(y0, y1 + 1):
        t = (y - y0) / max(1, height - 1) * (len(colors) - 1)
        band = int(t)
        frac = t - band
        for x in range(x0, x1 + 1):
            c = colors[band]
            if band + 1 < len(colors) and frac > 0.75 and (x + y) % 2 == 0:
                c = colors[band + 1]
            canvas.put(x, y, c)


def cloud(width):
    s = Sprite()
    s.ellipse(width * 0.3, 4, width * 0.22, 3, WHITE)
    s.ellipse(width * 0.55, 3, width * 0.25, 4, WHITE)
    s.ellipse(width * 0.78, 5, width * 0.18, 2.5, WHITE)
    s.rect(int(width * 0.12), 5, int(width * 0.92), 7, WHITE)
    s.recolor(WHITE, "#cfe8f7", lambda x, y: y >= 7)
    return s


def sun(radius, turn=0):
    s = Sprite()
    s.ellipse(radius + 2, radius + 2, radius + 2, radius + 2, "#ffe9a6", where=lambda x, y: (x + y) % 2 == turn)
    s.ellipse(radius + 2, radius + 2, radius, radius, "#ffd75e")
    s.ellipse(radius + 1, radius + 1, radius - 3, radius - 3, "#fff3b0")
    return s


def bubble(size):
    s = Sprite()
    if size == 1:
        s.put(0, 0, "#a3e4f9")
        return s
    s.ellipse(size, size, size, size, "#a3e4f9")
    s.ellipse(size, size, size - 1, size - 1, "#5cb5ec") if size > 1 else None
    s.put(size - 1, size - 1, WHITE)
    return s


def rising_bubble(canvas, frame, frames, x, y, size, top, bottom):
    """A bubble that starts small at the bottom, rises to the top and pops there. It is at (x, y) on frame 0."""
    way = bottom - top + 3  # the last steps are the pop, and the wait after it
    up = (bottom - y + frame * way // frames) % way
    now = bottom - up
    if size == 1:
        if now >= top:
            canvas.blit(bubble(1), x, now)
    elif now < top:
        if now == top - 1:
            for dx, dy in ((0, 1), (4, 1), (1, 4), (3, 4)):
                canvas.put(x + dx, top + dy - 1, "#a3e4f9")
    elif up < 2:
        canvas.put(x + 2, now + 2, "#a3e4f9")
    elif up < 5:
        for dx, dy in ((0, -1), (-1, 0), (1, 0), (0, 1)):
            canvas.put(x + 2 + dx, now + 2 + dy, "#a3e4f9")
    else:
        canvas.blit(bubble(size), x, now)


def rounded_panel(canvas, x0, y0, x1, y1, fill, border=OUTLINE, radius=2, highlight=None):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            dx = max(x0 + radius - x, 0, x - (x1 - radius))
            dy = max(y0 + radius - y, 0, y - (y1 - radius))
            if dx * dx + dy * dy > radius * radius:
                continue
            edge = (dx + 1) ** 2 + dy ** 2 > radius * radius or dx ** 2 + (dy + 1) ** 2 > radius * radius \
                if (dx or dy) else x in (x0, x1) or y in (y0, y1)
            if edge:
                canvas.put(x, y, border)
            else:
                canvas.put(x, y, fill(x, y) if callable(fill) else fill)
    if highlight:
        for x in range(x0 + radius + 1, x1 - radius):
            canvas.put(x, y0 + 1, highlight)


def item_icon(name):
    from PIL import Image
    return Image.open(os.path.join(TEXTURES, name + ".png"))


# ---------------------------------------------------------------- icon

ICON_FRAMES = 24
# How far a claw is down while the crab waves, and when the other one snaps. Both go twice per loop.
WAVE = (0, 0, 1, 2, 2, 1, 0, 0, 0, 0, 0, 0)
SNAP = (8, 10)


def draw_icon(frame=0):
    """The icon. Frame 0 is the still one, the others are only for icon.gif."""
    size = 40
    swing = math.sin(frame / ICON_FRAMES * math.tau)
    ripple = (0, 1, 2, 1)[frame // 6]
    wash = 1 if 9 <= frame < 17 else 0  # the foam comes up the beach once, and leaves the sand wet
    wet = 2 if 9 <= frame < 21 else 1
    c = Canvas(size, size)
    rnd = random.Random(7)

    def fill(x, y):
        if y <= 20:
            return SKY[min(len(SKY) - 1, 2 + y // 4)]
        if y <= 27:
            return SEA[min(len(SEA) - 1, (y - 21) // 2)]
        return SAND
    rounded_panel(c, 0, 0, size - 1, size - 1, fill, radius=5)
    c.blit(sun(4, frame // 6 % 2), 27, 3)
    c.blit(cloud(12), 4 + (1 if 6 <= frame < 18 else 0), 5)
    for x in range(2, size - 2):  # wave highlights and foam
        if ((x + ripple) // 3) % 3 == 0:
            c.put(x, 23, "#8cd9f7")
        if wash:
            c.put(x, 28, SEA[-1])
        for y in range(28 + wash, 28 + wet):
            c.put(x, y + 1, SAND_WET)
        c.put(x, 28 + wash, WHITE if ((x - ripple) // 2) % 3 else "#cfe8f7")
    for _ in range(18):
        x, y = rnd.randint(3, size - 4), rnd.randint(31, size - 3)
        c.put(x, y, SAND_DARK)
    beat = frame % 12
    crab = sprites.crab(claws=(WAVE[beat], WAVE[(beat + 6) % 12]), snap=(beat in SNAP, (beat + 6) % 12 in SNAP),
                        step=(0, 1, 0, -1)[frame // 2 % 4], blink=frame in (15, 16))
    # It scuttles to the right and back, with its feet always on the same row.
    x0, _, x1, y1 = crab.bounds()
    rest = (size - sprites.crab().size()[0]) // 2 - sprites.crab().bounds()[0]
    c.blit(crab, rest + x0 + round(2 * swing), size - crab.size()[1] - 3)
    return c


def build_icon():
    save_moving(draw_icon, "icon", 10, ICON_FRAMES)
    draw_icon().save(os.path.join(ROOT, "shared", "resources", "crustaceans.png"), 4)


# ---------------------------------------------------------------- banner

BANNER_FRAMES = 48
# How far the orange crab is from its place, per frame: it walks to the starfish, snaps at it, and walks back.
STROLL = [0] * 6 + [i * 18 // 15 for i in range(1, 16)] + [18] * 9 + [18 - i * 18 // 15 for i in range(1, 16)] + [0] * 3


def tide(x, frame):
    """How many pixels the water is up the beach at column x. Every wave comes in from the left. 0 on frame 0."""
    now = frame - 3 - x * 14 // 320
    return (0, 1, 1, 2, 2, 3, 3, 3, 3, 3, 2, 2, 2, 1, 1, 1)[now] if 0 <= now < 16 else 0


def draw_banner(frame=0):
    """The banner. Frame 0 is the still one, the others are only for banner.gif."""
    w, h = 320, 128
    c = Canvas(w, h)
    rnd = random.Random(42)
    horizon = 78

    def wave(times=1, phase=0.0):
        return sway(frame, BANNER_FRAMES, times, phase)
    gradient_bands(c, 0, 0, w - 1, horizon - 1, SKY)
    c.blit(sun(12, frame // 8 % 2), 285, 5)
    for x, y, cw, drift in ((3, 8, 32, 5), (6, 44, 20, 3), (284, 44, 30, -4)):
        c.blit(cloud(cw), x + round(drift * (0.5 - 0.5 * math.cos(frame / BANNER_FRAMES * math.tau))), y)
    # Sea with wave highlights. Each of them drifts a little.
    gradient_bands(c, 0, horizon, w - 1, h - 1, SEA)
    c.rect(0, horizon, w - 1, horizon, "#8cd9f7")
    for number in range(70):
        x, y = rnd.randint(0, w - 6), rnd.randint(horizon + 2, horizon + 20)
        length = rnd.randint(2, 5)
        for i in range(length):
            c.put(x + i + round(1.6 * wave(1, number * 0.37)), y, "#5cb5ec" if y > horizon + 8 else "#8cd9f7")
    jumping_fish(c, frame - 24, 153, horizon + 9)
    # Beach: sand rising towards the left, with foam along the water line.
    for x in range(w):
        shore = int(104 - 14 * max(0.0, (150 - x) / 150) + 3 * ((x // 23) % 2))
        water = shore + tide(x, frame)
        wet = max(shore + tide(x, max(0, frame - ago)) for ago in range(9))  # the sand stays wet for a while
        for y in range(water, h):
            c.put(x, y, SAND)
        c.put(x, water, WHITE if ((x + frame // 4) // 3) % 4 else "#cfe8f7")
        c.put(x, water - 1, "#cfe8f7" if ((x - frame * 15 // BANNER_FRAMES) // 5) % 3 == 0 else c.get(x, water - 1))
        for y in range(water, wet + 1):
            c.put(x, y + 1, SAND_WET)
    for _ in range(140):
        x, y = rnd.randint(0, w - 1), rnd.randint(100, h - 1)
        if c.get(x, y)[:3] == (0xf2, 0xd3, 0x98):
            c.put(x, y, SAND_DARK)
    draw_creatures(c, frame, wave)
    for x, y, size in ((196, 84, 2), (202, 92, 1), (186, 88, 1)):
        rising_bubble(c, frame, BANNER_FRAMES, x, y, size, horizon + 3, 99)
    draw_banner_text(c)
    return c


def jumping_fish(canvas, frame, x, y):
    """A fish that jumps out of the sea at (x, y) and dives back in, in 14 frames, and the splashes it makes."""
    for start, sx in ((0, x + 3), (13, x + 25)):
        age = frame - start
        if 0 <= age < 5:
            for dx in (-2, 0, 2):
                canvas.put(sx + dx * (2 + age) // 2, y - (1, 3, 4, 3, 1)[age] - (dx == 0), WHITE)
            canvas.rect(sx - 2 - age, y, sx + 2 + age, y, "#8cd9f7")
    if 0 <= frame < 14:
        up = round(13 * (1 - ((frame - 6.5) / 6.5) ** 2))
        for (px, py), color in sprites.fish(1 if frame < 5 else -1 if frame > 8 else 0).pixels.items():
            if py + 2 < up:  # the rest is still under water
                canvas.put(x + px + round(frame * 1.6), y - up + py + 2, color)


def draw_creatures(c, frame, wave):
    """The creatures and beach props. They walk, wave and snap, each in its own time."""
    def stand(sprite, still, x, y, scale=1):
        """Puts a sprite where its still version has its top left corner at (x, y)."""
        x0, y0, _, _ = still.bounds()
        c.place(sprite.scaled(scale), x - x0 * scale, y - y0 * scale)

    beat = frame % 24 // 2
    walk = 3 * wave()
    crab = sprites.crab(claws=(WAVE[beat], WAVE[(beat + 6) % 12]), snap=(beat in SNAP, (beat + 6) % 12 in SNAP),
                        step=(0, 1, 0, -1)[frame // 2 % 4], blink=frame in (20, 21, 41, 42))
    stand(crab, sprites.crab(), 12 + 2 * round(walk), 72, 2)

    walks = STROLL[frame] != STROLL[frame - 1] or STROLL[frame] != STROLL[(frame + 1) % BANNER_FRAMES]
    greets = frame in (22, 23, 26, 27)
    crab = sprites.crab(sprites.CRAB_ORANGE, snap=(frame in (3, 4), greets),
                        step=(0, 1, 0, -1)[frame % 4] if walks else 0, blink=frame in (24, 25, 44, 45))
    stand(crab, sprites.crab(), 84 + STROLL[frame], 104)

    lobster = sprites.lobster(claws=(round(0.5 + 0.5 * wave(2, 0.75)), round(0.5 + 0.5 * wave(2, 0.25))),
                              snap=(frame in (9, 10, 13, 14), frame in (31, 32, 35, 36)),
                              step=(0, 1, 0, -1)[frame // 3 % 4], fan=1 if frame % 24 in (16, 17, 20, 21) else 0,
                              feel=round(1.4 * wave(2)))
    stand(lobster, sprites.lobster(), 212, 74, 2)

    stand(sprites.starfish(wave=(1, -1)[frame // 3 % 2] if 27 <= frame < 39 else 0), sprites.starfish(), 140, 114)
    c.blit(sprites.shell(), 196, 118)


def draw_banner_text(c):
    # Title and subtitles.
    w = c.width
    title = outlined_text("CRUSTACEANS", WHITE, scale=3, fill=title_fill, shadow_offset=2)
    tw, th = title.size()
    c.blit(title, (w - tw) // 2, 6)
    for text, color, y in (("Crabs on the beach. Lobsters on the sea floor.", WHITE, 36),
                           ("Catch them, cook them, brew with them!", GOLD, 46)):
        line = outlined_text(text, color)
        lw, _ = line.size()
        c.blit(line, (w - lw) // 2, y)
    # Loader and version pills.
    pills = ["FABRIC", "FORGE", "NEOFORGE", "1.20.1 · 1.21.1 · 26.1-26.4"]
    widths = [fonts.text_width(p) + 10 for p in pills]
    x = (w - (sum(widths) + 4 * (len(pills) - 1))) // 2
    for text, pw in zip(pills, widths):
        rounded_panel(c, x, 59, x + pw - 1, 70, NAVY, radius=3, highlight=NAVY_LIGHT)
        c.blit(text_sprite(text, WHITE if text[0].isalpha() else GOLD), x + 5, 62)
        x += pw + 4


def build_banner():
    save_moving(draw_banner, "banner", 4, BANNER_FRAMES)


# ---------------------------------------------------------------- shared pieces

DEEP = ["#1d2b53", "#1f3160", "#22386d", "#253f7a"]
SCALE = 4
HEADER_FRAMES = 24


def icon_sprite(name):
    """An icon by name: an item texture of the mod, or a drawn icon from icons.py."""
    path = os.path.join(TEXTURES, name + ".png")
    if os.path.exists(path):
        from PIL import Image
        image = Image.open(path).convert("RGBA")
        s = Sprite()
        for y in range(image.height):
            for x in range(image.width):
                r, g, b, a = image.getpixel((x, y))
                if a > 0:
                    s.put(x, y, "#%02x%02x%02x" % (r, g, b))
        return s
    factory = {
        "star": icons.star, "gear": icons.gear, "potion": icons.potion, "heart": icons.heart,
        "jar": icons.jar, "code": icons.code, "bucket": icons.bucket,
        "fabric": icons.swatch, "fabric_api": lambda: icons.swatch(plus=True),
        "forge": icons.anvil, "neoforge": lambda: icons.anvil("#d9733f", "#f7b56d", "#ffcd75"),
        "download": icons.arrow, "download_orange": lambda: icons.arrow("#ef7d57", "#b13e53"),
        "crab": lambda: sprites.crab(), "lobster": lambda: sprites.lobster(),
    }[name]
    return factory()


def icon_tile(canvas, x0, y0, w, h, icon, still=None):
    """A tile with an icon in the middle. A moving icon is placed like its `still` version."""
    def fill(x, y):
        return "#3b5dc9" if (y - y0) < h // 2 else "#29366f"
    rounded_panel(canvas, x0, y0, x0 + w - 1, y0 + h - 1, fill, radius=2, highlight="#5d7ee0")
    still = still or icon
    iw, ih = still.size()
    left, top, _, _ = still.bounds()
    canvas.place(icon, x0 + (w - iw) // 2 - left, y0 + (h - ih) // 2 - top)


def sea_panel(canvas, x0, y0, x1, y1, seed, frame=0):
    """Rounded deep-sea panel with wave dashes and a few bubbles, used by headers and cards."""
    rnd = random.Random(seed)
    height = y1 - y0

    def fill(x, y):
        t = (y - y0) / max(1, height)
        band = DEEP[min(len(DEEP) - 1, int(t * len(DEEP)))]
        return band
    rounded_panel(canvas, x0, y0, x1, y1, fill, radius=3, highlight="#3b5dc9")
    for number in range((x1 - x0) // 14):
        x, y = rnd.randint(x0 + 4, x1 - 8), rnd.randint(y0 + 4, y1 - 3)
        x += round(1.6 * sway(frame, HEADER_FRAMES, 1, number * 0.37))
        for i in range(rnd.randint(2, 4)):
            canvas.put(x + i, y, "#2e4a8c")


# ---------------------------------------------------------------- section headers

HEADERS = {
    "about": ("About", "crab_bucket"),
    "features": ("Features", "star"),
    "creatures": ("Creatures", "claw"),
    "items": ("Items & food", "cooked_crab"),
    "brewing": ("Brewing", "potion"),
    "configuration": ("Configuration", "gear"),
    "installation": ("Installation", "download"),
    "changelog": ("Changelog", "lobster_bucket"),
    "links": ("Links", "heart"),
}


def moving_icon(name, frame):
    """The icon of a header on this frame. Every one of them moves in its own way."""
    icon = icon_sprite(name)
    if name in ("crab_bucket", "lobster_bucket"):  # ducks into the water, and waves
        return icons.bucket_mob(icon, 1 if 7 <= frame < 17 else 0, 1 if frame in (3, 4, 9, 10, 11, 15, 16, 21, 22) else 0)
    if name == "star":
        return icons.glint(icon, frame * 2 - 6)
    if name == "claw":  # snaps twice
        return icons.claw(icon, {4: 1, 5: 2, 6: 2, 7: 1, 10: 1, 11: 2, 12: 2, 13: 1}.get(frame, 0))
    if name == "cooked_crab":
        return icons.steam(icon, frame)
    if name == "potion":
        return icons.potion((0, 1, 0, -1)[frame // 3 % 4], [(x, 10 - (frame - start) // 2) for x, start in ((5, 2), (7, 9), (5, 14))
                                                           if 0 <= frame - start < 8])
    if name == "gear":
        return icons.gear(frame // 3 / 8)
    if name == "download":
        return icons.arrow(drop=1 if frame % 12 in (5, 6, 7) else 0)
    if name == "heart":
        return icons.heart(beat=frame in (6, 7, 11, 12))
    return icon


def draw_header(key, frame=0):
    title, icon = HEADERS[key]
    w, h = 200, 24
    c = Canvas(w, h)
    sea_panel(c, 0, 0, w - 1, h - 1, seed=sum(map(ord, key)), frame=frame)
    icon_tile(c, 3, 3, 18, 18, moving_icon(icon, frame), icon_sprite(icon))
    text = outlined_text(title.upper(), WHITE, scale=2, fill=title_fill)
    tw, th = text.size()
    c.blit(text, 27, (h - th) // 2)
    # Tail of bubbles on the right.
    for bx, by, size, bottom in ((w - 14, 6, 2, 13), (w - 22, 13, 1, 20), (w - 9, 15, 1, 20)):
        rising_bubble(c, frame, HEADER_FRAMES, bx, by, size, 3, bottom)
    return c


def build_headers():
    for key in HEADERS:
        save_moving(lambda frame, key=key: draw_header(key, frame), "header-" + key, SCALE, HEADER_FRAMES)


# ---------------------------------------------------------------- two-part badges

BADGES = {
    "minecraft": ("MINECRAFT", "1.20.1 \u00b7 1.21.1 \u00b7 26.1 - 26.4", "#38b764", "#1a1c2c"),
    "loaders": ("LOADERS", "FABRIC \u00b7 FORGE \u00b7 NEOFORGE", "#ffcd75", "#1a1c2c"),
    "license": ("LICENSE", "MIT", "#8b5cc9", WHITE),
    "requires-balm": ("REQUIRES", "BALM", "#41a6f6", "#1a1c2c"),
}


def build_badges():
    h = 13
    for key, (label, value, color, value_text) in BADGES.items():
        lw = fonts.text_width(label) + 10
        vw = fonts.text_width(value) + 10
        w = lw + vw
        c = Canvas(w, h)
        dark = _shade(color)

        def fill(x, y, lw=lw, color=color, dark=dark):
            if x < lw:
                return NAVY if y < h - 3 else "#141c3d"
            return color if y < h - 3 else dark
        rounded_panel(c, 0, 0, w - 1, h - 1, fill, radius=2)
        for x in range(2, w - 2):
            c.put(x, 1, NAVY_LIGHT if x < lw else _tint(color))
        for y in range(1, h - 1):
            c.put(lw, y, OUTLINE)
        c.blit(text_sprite(label, WHITE), 5, 3)
        c.blit(text_sprite(value, value_text), lw + 5, 3)
        c.save(os.path.join(OUT, "badge-" + key + ".png"), 2)


def _shade(color, factor=0.72):
    r, g, b = (int(color[i:i + 2], 16) for i in (1, 3, 5))
    return "#%02x%02x%02x" % (int(r * factor), int(g * factor), int(b * factor))


def _tint(color, factor=0.45):
    r, g, b = (int(color[i:i + 2], 16) for i in (1, 3, 5))
    return "#%02x%02x%02x" % (int(r + (255 - r) * factor), int(g + (255 - g) * factor), int(b + (255 - b) * factor))


# ---------------------------------------------------------------- big cards

CARDS = {
    "curseforge": ("DOWNLOAD ON", "CurseForge", "download_orange"),
    "balm": ("REQUIRES", "Balm", "jar"),
    "fabric-api": ("REQUIRES ON FABRIC", "Fabric API", "fabric_api"),
    "github": ("SOURCE CODE", "GitHub", "code"),
}


def build_cards():
    tile_w = max(20, max(icon_sprite(icon).size()[0] + 4 for _, _, icon in CARDS.values()))
    text_w = max(max(fonts.text_width(label, fonts.TINY), fonts.text_width(name) + 2) for label, name, _ in CARDS.values())
    w, h = 3 + tile_w + 5 + text_w + 7, 26
    for key, (label, name, icon) in CARDS.items():
        c = Canvas(w, h)
        sea_panel(c, 0, 0, w - 1, h - 1, seed=len(key) * 31)
        sprite = icon_sprite(icon)
        icon_tile(c, 3, 3, tile_w, 20, sprite)
        x = 3 + tile_w + 5
        c.blit(text_sprite(label, GOLD, fonts.TINY), x, 6)
        c.blit(outlined_text(name, WHITE, shadow=None), x - 1, 12)
        c.save(os.path.join(OUT, "card-" + key + ".png"), SCALE)


# ---------------------------------------------------------------- small pills

PILLS = {
    "runs-on-fabric": ("RUNS ON", "Fabric", "fabric"),
    "runs-on-forge": ("RUNS ON", "Forge", "forge"),
    "runs-on-neoforge": ("RUNS ON", "NeoForge", "neoforge"),
    "requires-balm": ("REQUIRES", "Balm", "jar"),
    "requires-fabric-api": ("ON FABRIC", "Fabric API", "fabric_api"),
    "source-github": ("SOURCE ON", "GitHub", "code"),
}


def build_pills():
    h = 17
    for key, (label, name, icon) in PILLS.items():
        sprite = icon_sprite(icon)
        iw, ih = sprite.size()
        label_w = fonts.text_width(label, fonts.TINY)
        w = 4 + iw + 4 + label_w + 4 + fonts.text_width(name) + 6
        c = Canvas(w, h)
        rounded_panel(c, 0, 0, w - 1, h - 1, NAVY, radius=3, highlight=NAVY_LIGHT)
        c.blit(sprite, 4, (h - ih) // 2)
        x = 4 + iw + 4
        c.blit(text_sprite(label, GOLD, fonts.TINY), x, 7)
        c.blit(text_sprite(name, WHITE), x + label_w + 4, 5)
        c.save(os.path.join(OUT, "pill-" + key + ".png"), 2)


# ---------------------------------------------------------------- item icons for the item tables

def build_item_icons():
    from PIL import Image
    out = os.path.join(OUT, "items")
    os.makedirs(out, exist_ok=True)
    for name in sorted(os.listdir(TEXTURES)):
        if name.endswith(".png"):
            image = Image.open(os.path.join(TEXTURES, name)).convert("RGBA")
            image.resize((image.width * 4, image.height * 4), Image.NEAREST).save(os.path.join(out, name))


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    build_icon()
    build_banner()
    build_headers()
    build_badges()
    build_cards()
    build_pills()
    build_item_icons()
    print("written to", OUT)
