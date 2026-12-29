"""16 x 16 pixel icons for section headers and badges. Generic symbols, not copies of anyone's logo.

The parameters with a default are for animations, and so are the functions at the end."""
import math

from canvas import Sprite

OUTLINE = "#1a1c2c"


def _from_rows(rows, palette):
    s = Sprite()
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key != ".":
                s.put(x, y, palette[key])
    return s


def star():
    s = Sprite()
    rows = [
        ".......#.......",
        "......###......",
        "......###......",
        ".....##o##.....",
        "###########ooo#",
        ".###########o#.",
        "..#########o#..",
        "...#######o#...",
        "...#########...",
        "..#####.#####..",
        "..####...####..",
        ".###.......###.",
    ]
    s = _from_rows(rows, {"#": "#ffcd75", "o": "#f2a93b"})
    s.put(6, 4, "#fff3b0")
    s.put(5, 5, "#fff3b0")
    return s.outlined(OUTLINE)


def gear(turn=0):
    """`turn` is in teeth: at 1 every tooth is where the next one was."""
    s = Sprite()
    s.ellipse(7, 7, 5, 5, "#8b93af")
    if turn % 1:
        for x in range(15):
            for y in range(15):
                angle = math.atan2(y - 7, x - 7) - turn * math.tau / 8
                tooth = abs((angle * 8 / math.tau + 0.5) % 1 - 0.5)
                if math.hypot(x - 7, y - 7) < 7.8 and tooth < 0.27:
                    s.put(x, y, "#8b93af")
    else:
        for x, y in ((7, 0), (7, 14), (0, 7), (14, 7), (2, 2), (12, 2), (2, 12), (12, 12)):
            s.rect(x - 1 if x not in (0, 14) else x, y - 1 if y not in (0, 14) else y,
                   x + 1 if x not in (0, 14) else x, y + 1 if y not in (0, 14) else y, "#8b93af")
    s.recolor("#8b93af", "#565c75", lambda x, y: x + y >= 15)
    s.ellipse(7, 7, 2, 2, "#1d2b53")
    s.put(5, 4, "#c2c6d9")
    s.put(4, 5, "#c2c6d9")
    return s.outlined(OUTLINE)


def potion(tilt=0, bubbles=()):
    """`tilt` moves the light side of the surface, and `bubbles` are the (x, y) of bubbles in the liquid."""
    rows = [
        ".....###.....",
        ".....#w#.....",
        "......#......",
        ".....#c#.....",
        "....#ccc#....",
        "...#cwcbb#...",
        "..#cwbbbbb#..",
        "..#wbbbbbb#..",
        "..#bbbbbbb#..",
        "..#bbbbbdb#..",
        "...#bbbdb#...",
        "....#####....",
    ]
    s = _from_rows(rows, {"#": "#1d2b53", "w": "#f4f4f4", "c": "#a8d9f0", "b": "#41a6f6", "d": "#29366f"})
    if tilt:
        s.put(7 if tilt > 0 else 6, 5, "#a8d9f0" if tilt > 0 else "#41a6f6")
        s.put(5 if tilt > 0 else 4, 6, "#a8d9f0" if tilt > 0 else "#41a6f6")
    for x, y in bubbles:
        s.put(x, y, "#a8d9f0")
    return s.outlined(OUTLINE)


def arrow(color="#38b764", dark="#257179", drop=0):
    """`drop` is how many pixels the arrow is closer to its tray. The tray lights up when it lands, at 1."""
    rows = [
        "....####....",
        "....#oo#....",
        "....#oo#....",
        "....#oo#....",
        "#####oo#####",
        ".#oooooooo#.",
        "..#oooooo#..",
        "...#oooo#...",
        "....#oo#....",
        ".....##.....",
        "............",
        "############",
        "#dddddddddd#",
        "############",
    ]
    if drop > 0:
        rows = [rows[10]] * drop + rows[:11 - drop] + rows[11:]
        dark = color
    return _from_rows(rows, {"#": OUTLINE, "o": color, "d": dark})


def heart(beat=False):
    rows = [
        "..##...##..",
        ".#ll#.#oo#.",
        "#lloo#oooo#",
        "#loooooooo#",
        "#ooooooooo#",
        ".#ooooooo#.",
        "..#ooooo#..",
        "...#ooo#...",
        "....#o#....",
        ".....#.....",
    ] if beat else [
        ".##...##.",
        "#ll#.#oo#",
        "#loo#ooo#",
        "#ooooooo#",
        ".#ooooo#.",
        "..#ooo#..",
        "...#o#...",
        "....#....",
    ]
    return _from_rows(rows, {"#": OUTLINE, "o": "#e04f5f", "l": "#ff9aa2"}).scaled(1)


def jar():
    rows = [
        "..########..",
        "..#tttttt#..",
        "..#dddddd#..",
        ".#gggggggg#.",
        "#gwgggggggg#",
        "#gwgggggggg#",
        "#gmmmmmmmmg#",
        "#gwmmmmlmmg#",
        "#gmmmmmmmmg#",
        "#gmmmlmmmmg#",
        ".#gggggggg#.",
        "..########..",
    ]
    return _from_rows(rows, {"#": OUTLINE, "t": "#f2d398", "d": "#d9a066", "g": "#a8d9f0", "w": "#f4f4f4",
                             "m": "#38b764", "l": "#a7f070"})


def swatch(plus=False):
    rows = [
        "############",
        "#aabbaabbaa#",
        "#abbaabbaab#",
        "#bbaabbaabb#",
        "#baabbaabba#",
        "#aabbaabbaa#",
        "#abbaabbaab#",
        "#bbaabbaabb#",
        "#baabbaabba#",
        "#aabbaabbaa#",
        "############",
    ]
    s = _from_rows(rows, {"#": "#5a3d2b", "a": "#efdcb5", "b": "#c9a77a"})
    if plus:
        for x, y in ((10, 9), (10, 10), (10, 11), (9, 10), (11, 10)):
            s.put(x + 1, y + 1, "#38b764")
    return s.outlined(OUTLINE)


def anvil(body="#6b7394", light="#a3abc9", spark=None):
    rows = [
        "############",
        "#llllllllll#",
        "#bbbbbbbbbb#",
        ".##bbbbbb##.",
        "...#bbbb#...",
        "...#bbbb#...",
        "..#bbbbbb#..",
        ".#bbbbbbbb#.",
        ".##########.",
    ]
    s = _from_rows(rows, {"#": OUTLINE, "l": light, "b": body})
    if spark:
        for x, y in ((12, -3), (11, -2), (12, -2), (13, -2), (12, -1)):
            s.put(x, y, spark)
        s = s.outlined(OUTLINE)
    return s


def code():
    """A "</>" sign."""
    rows = [
        "...#........##...#...",
        "..##.......##....##..",
        ".##.......##......##.",
        "##.......##........##",
        ".##.....##........##.",
        "..##...##........##..",
        "...#..##.........#...",
    ]
    s = Sprite()
    for y, row in enumerate(rows):
        for x, key in enumerate(row):
            if key == "#":
                s.put(x, y, "#f4f4f4")
    return s.outlined(OUTLINE)


def bucket(content="#d94f4f"):
    rows = [
        ".##########.",
        "#hwwwwwwwwh#",
        "#hccccccch.#",
        ".#hcccccch#.",
        ".#hwccccch#.",
        ".#hwwwwwwh#.",
        "..#hwwwwh#..",
        "..########..",
    ]
    return _from_rows(rows, {"#": OUTLINE, "h": "#8b93af", "w": "#c2c6d9", "c": content})


# ---------------------------------------------------------------- movement for the item textures

def glint(sprite, at):
    """A shine over a sprite, from the top left. `at` is where it is, counted in pixels along both sides."""
    x0, y0, _, _ = sprite.bounds()
    out = Sprite().merge(sprite)
    for (x, y), color in sprite.pixels.items():
        away = at - (x - x0) - (y - y0)
        if color != OUTLINE and 0 <= away < 3:
            out.put(x, y, "#ffffff" if away == 1 else "#fff3b0")
    return out


def bucket_mob(sprite, down=0, claw=0):
    """The bucket with a crab or lobster in it. It sinks `down` pixels, and its right claw is `claw` pixels lower."""
    out, mob = Sprite(), Sprite()
    for (x, y), color in sprite.pixels.items():
        r, g, b = (int(color[i:i + 2], 16) for i in (1, 3, 5))
        eye = r == g == b and (r == 0 or y < 5 and r > 100)
        (mob if eye or r > g + 20 and r > b else out).put(x, y, color)
        if (x, y) in mob.pixels and (2 <= y <= 3 and 5 <= x <= 10 or 4 <= y <= 6 and 4 <= x <= 11):
            out.put(x, y, "#353535" if y < 4 else "#345fda")  # what is behind it: the rim, and the water
    for (x, y), color in mob.pixels.items():
        to = y + (claw if x >= 12 else down)
        front = out.pixels.get((x, to)) not in (None, "#234fcc", "#345fda", "#446fe9") and to > 4
        if (down or claw) and (front or to > 6):
            continue
        out.put(x, to, color)
    return out


def claw(sprite, shut=0):
    """The claw item, open (0), halfway (1) or shut (2)."""
    rows = [{}, {
        4: ".....aefdb......",
        5: ".....affa.b.....",
        6: "....afdfaacb....",
        7: "....acfeffeb....",
        8: "....aeefcfb.....",
        9: ".....acfdb......",
    }, {
        4: ".....aefdbb.....",
        5: ".....affaacb....",
        6: "....afdfafeb....",
        7: "....acfefdb.....",
        8: "....aeefcfb.....",
        9: ".....acfdb......",
    }][shut]
    palette = {"a": "#4c1f1f", "b": "#5e2626", "c": "#bf4e4e", "d": "#c85252", "e": "#d96060", "f": "#dc5959"}
    out = Sprite()
    for (x, y), color in sprite.pixels.items():
        if y not in rows:
            out.put(x, y, color)
    for y, row in rows.items():
        out.merge(_from_rows([row], palette), 0, y)
    return out


def steam(sprite, frame, wisps=((3, 1), (7, 12))):
    """Steam that curls up from something hot. Every wisp is an (x, frame on which it starts)."""
    out = Sprite().merge(sprite)
    for x, start in wisps:
        age = (frame - start) // 2
        for i in range(5):
            y = 6 - age + i
            if age >= 0 and 1 <= y <= 5:
                out.put(x + (0, 1, 1, 0)[(y + start) % 4], y, "#8ba5e0" if i in (0, 4) or y < 2 else "#dfe8fb")
    return out
