"""Creature and icon sprites, drawn from simple shapes and outlined automatically."""
from canvas import Sprite

OUTLINE = "#1a1c2c"

CRAB = {"main": "#d94f4f", "dark": "#a3343c", "light": "#f08a7a", "eye": "#f4f4f4", "pupil": "#1a1c2c", "outline": "#4a1323"}
CRAB_ORANGE = {"main": "#e0843f", "dark": "#b05a2b", "light": "#f7b56d", "eye": "#f4f4f4", "pupil": "#1a1c2c", "outline": "#4a2213"}
LOBSTER_BLUE = {"main": "#4f6fd0", "dark": "#33479a", "light": "#8fb0f2", "eye": "#1a1c2c", "pupil": "#1a1c2c", "outline": "#141a3d"}
LOBSTER_RED = {"main": "#c8453f", "dark": "#8f2b33", "light": "#ec7b6a", "eye": "#1a1c2c", "pupil": "#1a1c2c", "outline": "#3d0f1a"}


def crab(p=CRAB, raised=True, claws=(0, 0), snap=(False, False), step=0, blink=False):
    """Front view, claws up. About 27 x 19 before the outline.

    The rest is for animations: how far each claw is lowered, which claws are shut, how far the feet are to the side
    (-1 to 1), and whether the eyes are closed.
    """
    left, right = (crab_half(p, (4 if raised else 8) + claws[i], snap[i], step * way, blink)
                   for i, way in ((0, 1), (1, -1)))
    full = Sprite().merge(left).merge(right.mirrored(13))
    # Smile.
    for x in (12, 13, 14):
        full.put(x, 13, p["dark"])
    return full.outlined(p["outline"])


def crab_half(p, claw_y, snap, step, blink):
    half = Sprite()
    # Shell: wide oval, darker underside, a couple of highlight pixels.
    half.ellipse(13, 12, 8.5, 4, p["main"])
    half.recolor(p["main"], p["dark"], lambda x, y: y >= 14)
    for x, y in ((8, 10), (9, 9), (10, 9), (7, 11)):
        half.put(x, y, p["light"])
    # Spots along the shell rim.
    half.put(6, 13, p["dark"])
    # Arm from the shell up to the claw.
    half.line(6, 11, 4, claw_y + 3, p["main"], thickness=2)
    # Claw: round pincer with an open notch on top.
    half.ellipse(3, claw_y, 2.6, 2.6, p["main"])
    for x, y in ((3, claw_y - 3), (3, claw_y - 2), (4, claw_y - 3), (3, claw_y - 1)):
        if not snap or y == claw_y - 3:
            half.clear(x, y)
    half.put(1, claw_y - 1, p["light"])
    half.put(2, claw_y - 2, p["light"])
    half.recolor(p["main"], p["dark"], lambda x, y: y >= claw_y + 2 and x <= 4)
    # Eye stalks and eyes.
    half.line(11, 8, 11, 6, p["main"])
    for x, y in ((10, 4), (11, 4), (10, 5)):
        half.put(x, y, p["main"] if blink else p["eye"])
    half.put(11, 5, p["pupil"])
    if blink:
        half.put(10, 5, p["pupil"])
    # Legs: three per side, angled down and out.
    for i, (x0, y0, x1, y1) in enumerate(((7, 14, 4, 17), (9, 15, 7, 18), (11, 16, 10, 19))):
        half.line(x0, y0, x1 + (step if i % 2 else -step), y1, p["dark"])
    return half


def lobster(p=LOBSTER_BLUE):
    """Seen from above, facing left: claws spread forward, segmented tail, tail fan. About 41 x 25."""
    half = Sprite()
    cy = 12
    # Carapace.
    half.ellipse(17, cy, 6, 3.4, p["main"], where=lambda x, y: y <= cy)
    for x, y in ((15, 9), (16, 9), (14, 10)):
        half.put(x, y, p["light"])
    half.line(9, cy, 11, cy, p["main"])  # rostrum
    half.put(12, cy - 2, p["eye"])
    # Tail: segments separated by darker seams, then the fan.
    for x, ry in ((24, 2.6), (27, 2.4), (30, 2.2), (33, 2.0)):
        half.ellipse(x, cy, 1.6, ry, p["main"], where=lambda xx, yy: yy <= cy)
        for yy in range(int(cy - ry), cy + 1):
            half.put(x - 1, yy, p["dark"])
    half.put(26, cy - 2, p["light"])
    half.put(29, cy - 2, p["light"])
    for x, y0 in ((36, cy - 1), (37, cy - 2), (38, cy - 3), (39, cy - 4), (40, cy - 3)):
        for y in range(y0, cy + 1):
            half.put(x, y, p["main"] if x < 40 else p["dark"])
    half.put(38, cy - 2, p["dark"])
    # Arm reaching forward and out, then a big claw with an open pincer.
    half.line(12, cy - 3, 9, cy - 6, p["main"], thickness=2)
    half.line(9, cy - 6, 7, cy - 8, p["main"], thickness=2)
    half.ellipse(4, 3, 3.8, 2.4, p["main"])
    for x, y in ((0, 2), (0, 3), (0, 4), (1, 2), (1, 3), (1, 4), (2, 3), (3, 3)):
        half.clear(x, y)
    for x, y in ((3, 1), (4, 1), (5, 1)):
        half.put(x, y, p["light"])
    half.recolor(p["main"], p["dark"], lambda x, y: y >= 5 and x <= 7)
    # Walking legs, angled back.
    for x0 in (15, 17, 19, 21):
        half.line(x0, cy - 3, x0 + 2, cy - 6, p["dark"])
    full = Sprite().merge(half).merge(half.flipped(cy)).outlined(p["outline"])
    # Long thin antennae, drawn after the outline so they stay one pixel wide.
    antenna = Sprite()
    antenna.line(9, cy - 1, -1, cy - 3, p["outline"])
    antenna.line(-1, cy - 3, -9, cy - 7, p["outline"])
    return full.merge(antenna).merge(antenna.flipped(cy))


def starfish(main="#ef7d57", dark="#b13e53"):
    s = Sprite()
    for x, y in ((3, 0), (3, 1), (2, 2), (3, 2), (4, 2), (0, 3), (1, 3), (2, 3), (3, 3), (4, 3), (5, 3), (6, 3),
                 (1, 4), (2, 4), (3, 4), (4, 4), (5, 4), (2, 5), (3, 5), (4, 5), (1, 6), (2, 6), (4, 6), (5, 6), (0, 7), (6, 7)):
        s.put(x, y, main)
    s.put(3, 3, "#ffcd75")
    s.put(1, 6, dark)
    s.put(5, 6, dark)
    return s.outlined("#5d275d")


def shell(main="#f4e1c1", dark="#c9a27a"):
    s = Sprite()
    s.ellipse(3, 3, 3, 2.5, main, where=lambda x, y: y <= 4)
    for x in range(1, 6, 2):
        s.line(3, 5, x, 1, dark)
    s.rect(2, 5, 4, 5, dark)
    return s.outlined("#5a3d2b")
