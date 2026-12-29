"""Tiny pixel-art toolkit: sprites are dicts of (x, y) -> colour, drawn at 1 px per pixel and
scaled up with nearest-neighbour at the very end so every image stays crisp."""
from PIL import Image

import font as fonts


def hex_rgba(value, alpha=255):
    value = value.lstrip("#")
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4)) + (alpha,)


class Sprite:
    def __init__(self):
        self.pixels = {}

    def put(self, x, y, color):
        self.pixels[(int(x), int(y))] = color

    def clear(self, x, y):
        self.pixels.pop((int(x), int(y)), None)

    def rect(self, x0, y0, x1, y1, color):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.put(x, y, color)

    def ellipse(self, cx, cy, rx, ry, color, where=None):
        """Filled ellipse on the pixel grid. `where(x, y)` can restrict which pixels are painted."""
        for y in range(int(cy - ry) - 1, int(cy + ry) + 2):
            for x in range(int(cx - rx) - 1, int(cx + rx) + 2):
                dx = (x - cx) / (rx + 0.5)
                dy = (y - cy) / (ry + 0.5)
                if dx * dx + dy * dy <= 1.0 and (where is None or where(x, y)):
                    self.put(x, y, color)

    def line(self, x0, y0, x1, y1, color, thickness=1):
        steps = max(abs(x1 - x0), abs(y1 - y0), 1)
        for i in range(steps + 1):
            x = round(x0 + (x1 - x0) * i / steps)
            y = round(y0 + (y1 - y0) * i / steps)
            for t in range(thickness):
                self.put(x + (t if abs(y1 - y0) > abs(x1 - x0) else 0), y + (0 if abs(y1 - y0) > abs(x1 - x0) else t), color)

    def recolor(self, color, new_color, where):
        for (x, y), c in list(self.pixels.items()):
            if c == color and where(x, y):
                self.pixels[(x, y)] = new_color

    def mirrored(self, axis_x):
        """Copy of the sprite with every pixel mirrored around the column axis_x (inclusive center)."""
        out = Sprite()
        for (x, y), c in self.pixels.items():
            out.put(2 * axis_x - x, y, c)
        return out

    def flipped(self, axis_y):
        """Copy of the sprite mirrored around the row axis_y."""
        out = Sprite()
        for (x, y), c in self.pixels.items():
            out.put(x, 2 * axis_y - y, c)
        return out

    def merge(self, other, dx=0, dy=0):
        for (x, y), c in other.pixels.items():
            self.put(x + dx, y + dy, c)
        return self

    def outlined(self, color, diagonal=False):
        out = Sprite()
        offsets = [(-1, 0), (1, 0), (0, -1), (0, 1)]
        if diagonal:
            offsets += [(-1, -1), (1, -1), (-1, 1), (1, 1)]
        for (x, y) in self.pixels:
            for dx, dy in offsets:
                if (x + dx, y + dy) not in self.pixels:
                    out.put(x + dx, y + dy, color)
        out.merge(self)
        return out

    def shadowed(self, color, dx=1, dy=1):
        out = Sprite()
        for (x, y) in self.pixels:
            out.put(x + dx, y + dy, color)
        out.merge(self)
        return out

    def bounds(self):
        xs = [p[0] for p in self.pixels]
        ys = [p[1] for p in self.pixels]
        return min(xs), min(ys), max(xs), max(ys)

    def normalized(self):
        x0, y0, _, _ = self.bounds()
        out = Sprite()
        for (x, y), c in self.pixels.items():
            out.put(x - x0, y - y0, c)
        return out

    def size(self):
        x0, y0, x1, y1 = self.bounds()
        return x1 - x0 + 1, y1 - y0 + 1

    def scaled(self, factor):
        out = Sprite()
        for (x, y), c in self.pixels.items():
            for sy in range(factor):
                for sx in range(factor):
                    out.put(x * factor + sx, y * factor + sy, c)
        return out


def text_sprite(text, color, font=fonts.REGULAR, scale=1, spacing=1, fill=None):
    """Text as a sprite. `fill(x, y, height)` may return a colour per pixel (for gradients)."""
    width, height, pixels = fonts.text_mask(text, font, spacing)
    sprite = Sprite()
    for (x, y) in pixels:
        c = fill(x, y, height) if fill else color
        for sy in range(scale):
            for sx in range(scale):
                sprite.put(x * scale + sx, y * scale + sy, c)
    return sprite


def save_gif(frames, path, scale, delay):
    """Saves RGBA images as an endless GIF, scaled up, in exactly the colours they have."""
    colors = sorted({c for f in frames for _, c in f.getcolors(f.width * f.height) if c[3]})
    if len(colors) > 255:
        raise ValueError(f"{len(colors)} colours do not fit in a GIF")
    # 0 is see-through: the corners, and in later frames also whatever did not change.
    index = {c: i + 1 for i, c in enumerate(colors)}
    indexed = [[index.get(p, 0) for p in zip(*[iter(f.tobytes())] * 4)] for f in frames]
    out = []
    for i, pixels in enumerate(indexed):
        if i:
            pixels = [0 if p == before else p for p, before in zip(pixels, indexed[i - 1])]
        image = Image.frombytes("P", frames[i].size, bytes(pixels))
        image.putpalette([0, 0, 0] + [v for c in colors for v in c[:3]])
        out.append(image.resize((image.width * scale, image.height * scale), Image.NEAREST))
    out[0].save(path, save_all=True, append_images=out[1:], duration=delay, loop=0, transparency=0, disposal=1,
                optimize=False)


class Canvas:
    def __init__(self, width, height, background=None):
        self.width, self.height = width, height
        self.image = Image.new("RGBA", (width, height), hex_rgba(background) if background else (0, 0, 0, 0))
        self.px = self.image.load()

    def put(self, x, y, color):
        if 0 <= x < self.width and 0 <= y < self.height:
            self.px[x, y] = hex_rgba(color) if isinstance(color, str) else color

    def get(self, x, y):
        return self.px[x, y]

    def rect(self, x0, y0, x1, y1, color):
        for y in range(max(0, y0), min(self.height, y1 + 1)):
            for x in range(max(0, x0), min(self.width, x1 + 1)):
                self.put(x, y, color)

    def blit(self, sprite, x, y):
        sx0, sy0, _, _ = sprite.bounds()
        for (px, py), c in sprite.pixels.items():
            self.put(x + px - sx0, y + py - sy0, c)

    def blit_image(self, image, x, y, scale=1):
        image = image.convert("RGBA")
        for iy in range(image.height):
            for ix in range(image.width):
                c = image.getpixel((ix, iy))
                if c[3] > 0:
                    for sy in range(scale):
                        for sx in range(scale):
                            self.put(x + ix * scale + sx, y + iy * scale + sy, c)

    def place(self, sprite, x, y):
        """Like blit, but (x, y) is where the sprite's own (0, 0) goes. For sprites that change shape while they move."""
        for (px, py), c in sprite.pixels.items():
            self.put(x + px, y + py, c)

    def save(self, path, scale):
        self.image.resize((self.width * scale, self.height * scale), Image.NEAREST).save(path, optimize=True)
