#!/usr/bin/env python3
"""Generate Wurst's Mojo-style default layout in the launcher's v8 control format."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "TurtleLauncher/src/main/assets/default.json"
EDGE = 10
GAP = 4
CELL = 50
SMALL = 28
def color(value):
    return value if value < 0x80000000 else value - 0x100000000


BG = color(0x4D000000)
WHITE = color(0x80FFF4E8)
ORANGE = color(0xFFFF6B35)
AMBER = color(0xB3FFBF69)


def dp(value):
    return f"(px({value}) / 100 * ${{preferred_scale}})"


def add(*terms):
    return " + ".join(terms)


def subtract(first, *terms):
    return first + "".join(f" - {term}" for term in terms)


def left(column):
    return add(dp(EDGE), f"{column} * {dp(CELL + GAP)}") if column else dp(EDGE)


def right(column):
    return subtract("${screen_width}", dp(EDGE), dp(CELL), f"{column} * {dp(CELL + GAP)}") if column else subtract("${screen_width}", dp(EDGE), dp(CELL))


def bottom(row):
    return subtract("${screen_height}", dp(EDGE), dp(CELL), f"{row} * {dp(CELL + GAP)}") if row else subtract("${screen_height}", dp(EDGE), dp(CELL))


def top(column, width=52, gap=6):
    return add(dp(EDGE), f"{column} * {dp(width + gap)}") if column else dp(EDGE)


def button(name, keys, x, y, width=CELL, height=CELL, game=True, menu=False,
           toggle=False, swipe=False, passthrough=False, stroke=WHITE, radius=0):
    return {
        "bgColor": BG, "cornerRadius": radius, "displayInGame": game, "displayInMenu": menu,
        "dynamicX": x, "dynamicY": y, "height": height, "isSwipeable": swipe,
        "isToggle": toggle, "keycodes": [*keys, *([0] * (4 - len(keys)))], "name": name,
        "opacity": 1.0, "passThruEnabled": passthrough, "strokeColor": stroke,
        "strokeWidth": 1.0, "width": width,
    }


def drawer(name, x, y, orientation, children, width=52, height=32):
    return {"buttonProperties": children, "orientation": orientation,
            "properties": button(name, [], x, y, width, height, stroke=AMBER, radius=24)}


controls = [
    # Mojo's top utility strip and a genuine Escape key (not Chat).
    button("Debug", [292], top(0), dp(EDGE), 52, 30, stroke=AMBER, radius=24),
    button("Chat", [84], top(1), dp(EDGE), 52, 30, menu=True, stroke=AMBER, radius=24),
    button("Tab", [258], top(2), dp(EDGE), 52, 30, stroke=AMBER, radius=24),
    button("3rd", [294], top(3), dp(EDGE), 52, 30, stroke=AMBER, radius=24),
    button("Keyboard", [-1], top(4), dp(EDGE), 72, 30, menu=True, stroke=AMBER, radius=24),
    button("Esc", [256], subtract("${screen_width}", dp(EDGE), dp(52), dp(58)), dp(EDGE), 52, 30, menu=True, stroke=AMBER, radius=24),
    button("Mouse", [-5], subtract("${screen_width}", dp(EDGE), dp(52)), dp(EDGE), 52, 30, menu=True, stroke=AMBER, radius=24),
    # The classic Mojo 3x3 movement cluster: PRI/SEC flank forward; sneak is centered.
    button("PRI", [-3], left(0), bottom(2), menu=True, swipe=True, stroke=ORANGE),
    button("▲", [87], left(1), bottom(2), swipe=True),
    button("SEC", [-4], left(2), bottom(2), menu=True, swipe=True, stroke=ORANGE),
    button("◀", [65], left(0), bottom(1), swipe=True),
    button("◇", [340], left(1), bottom(1), toggle=True, stroke=AMBER),
    button("▶", [68], left(2), bottom(1), swipe=True),
    button("GUI", [-2], left(0), bottom(0), menu=True, stroke=AMBER),
    button("▼", [83], left(1), bottom(0), swipe=True),
    button("Inv", [69], left(2), bottom(0), menu=True, stroke=AMBER),
    button("⬛", [32], right(0), bottom(0), swipe=True, stroke=ORANGE),
]

# Keep the old default's utility/hotbar access without crowding the Mojo core.
more = drawer("More", subtract("${screen_width}", dp(EDGE), dp(52), dp(58)), subtract("${screen_height}", dp(EDGE), dp(32)), "UP", [
    button("Sprint", [341], "0", "0", 52, 32, swipe=True, stroke=AMBER, radius=24),
    button("Drop", [81], "0", "0", 52, 32, stroke=AMBER, radius=24),
    button("Swap", [70], "0", "0", 52, 32, stroke=AMBER, radius=24),
    button("Pick", [-6], "0", "0", 52, 32, stroke=AMBER, radius=24),
])
slots = drawer("1-9", subtract("${screen_width} / 2", f"4 * {dp(SMALL)}", "${margin} * 4"), dp(46), "RIGHT", [
    button(str(i), [48 + i], "0", "0", SMALL, SMALL, stroke=AMBER, radius=24) for i in range(1, 10)
], SMALL, SMALL)

layout = {
    "mControlDataList": controls,
    "mControlInfoDataList": {"author": "Wurst Launcher", "desc": "Mojo-style cross D-pad, square controls and optional utility drawers.", "name": "Mojo", "version": "1"},
    "mDrawerDataList": [more, slots],
    "mJoystickDataList": [],
    "scaledAt": 100.0,
    "version": 8,
}
ROOT.write_text(json.dumps(layout, ensure_ascii=False, indent=2) + "\n")
