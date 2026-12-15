"""16 x 16 pixel icons for section headers and badges. Generic symbols, not copies of anyone's logo."""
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


def gear():
    s = Sprite()
    s.ellipse(7, 7, 5, 5, "#8b93af")
    for x, y in ((7, 0), (7, 14), (0, 7), (14, 7), (2, 2), (12, 2), (2, 12), (12, 12)):
        s.rect(x - 1 if x not in (0, 14) else x, y - 1 if y not in (0, 14) else y,
               x + 1 if x not in (0, 14) else x, y + 1 if y not in (0, 14) else y, "#8b93af")
    s.recolor("#8b93af", "#565c75", lambda x, y: x + y >= 15)
    s.ellipse(7, 7, 2, 2, "#1d2b53")
    s.put(5, 4, "#c2c6d9")
    s.put(4, 5, "#c2c6d9")
    return s.outlined(OUTLINE)


def potion():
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
    return _from_rows(rows, {"#": "#1d2b53", "w": "#f4f4f4", "c": "#a8d9f0", "b": "#41a6f6", "d": "#29366f"}).outlined(OUTLINE)


def arrow(color="#38b764", dark="#257179"):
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
    return _from_rows(rows, {"#": OUTLINE, "o": color, "d": dark})


def heart():
    rows = [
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
