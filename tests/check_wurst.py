#!/usr/bin/env python3
"""Static Wurst branding, artwork, Mojo controls and safe migration regressions."""
import hashlib
import json
import re
import struct
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = ROOT / "TurtleLauncher/src/main"
RES = MAIN / "res"
JAVA = MAIN / "java"
ANDROID = "{http://schemas.android.com/apk/res/android}"


def strings(folder="values"):
    return {node.get("name"): "".join(node.itertext()) for file in (RES / folder).glob("*.xml")
            for node in ET.parse(file).getroot().iter("string") if node.get("name")}


def view_ids(path):
    return {node.get(ANDROID + "id").split("/")[-1]
            for node in ET.parse(path).getroot().iter() if node.get(ANDROID + "id")}


props = dict(line.split("=", 1) for line in (ROOT / "TurtleLauncher/gradle.properties").read_text().splitlines() if "=" in line)
assert props["launcher_name"] == "WurstLauncher" and props["launcher_app_name"] == "Wurst Launcher"
assert int(props["launcher_version_code"]) > 400000
manifest = ET.parse(MAIN / "AndroidManifest.xml").getroot()
assert manifest.get("package", "com.endiq.turtlelauncher") == "com.endiq.turtlelauncher"
application = manifest.find("application")
assert application.get(ANDROID + "label") == "Wurst Launcher"
assert application.get(ANDROID + "icon") == "@mipmap/ic_launcher"
assert application.get(ANDROID + "roundIcon") == "@mipmap/ic_launcher_round"
aliases = application.findall("activity-alias")
assert 1 < len(aliases) < 4000
assert all(alias.get(ANDROID + "label") == "Wurst Launcher" for alias in aliases)
assert sum(alias.get(ANDROID + "enabled") == "true" for alias in aliases) == 1
assert not any("variant_" in alias.get(ANDROID + "name", "") for alias in aliases)
for key in ("ic_launcher", "ic_launcher_round"):
    adaptive = ET.parse(RES / "mipmap-anydpi-v26" / f"{key}.xml").getroot()
    assert adaptive.find("foreground").get(ANDROID + "drawable") == "@drawable/wurst_foreground"
    assert adaptive.find("background").get(ANDROID + "drawable") == "@drawable/wurst_background"
    assert adaptive.find("monochrome").get(ANDROID + "drawable") == "@drawable/wurst_monochrome"
    for density, size in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        data = (RES / f"mipmap-{density}" / f"{key}.png").read_bytes()
        assert data[:8] == b"\x89PNG\r\n\x1a\n" and struct.unpack_from(">II", data, 16) == (size, size)
for name in ("wurst_mark", "wurst_foreground", "wurst_background", "wurst_monochrome", "wurst_notification"):
    assert ET.parse(RES / "drawable" / f"{name}.xml").getroot().tag == "vector"

english = strings()
assert english["main_top_bar_title"] == "Wurst Launcher"
assert english["artwork_ic_turtle_full"] == "Wurst logo"
assert "Wurst" in english["main_wurst_hero_subtitle"]
assert "Wurst" in english["custom_logo_default"]
for locale in ("es", "ja", "ru", "pt-rBR", "zh-rCN", "zh-rTW"):
    translated = strings(f"values-{locale}")
    assert translated["main_top_bar_title"] == "Wurst Launcher"
    for key in ("main_top_bar_subtitle", "main_wurst_hero_title", "main_wurst_hero_subtitle", "main_wurst_console", "main_rail_about", "main_rail_controls", "main_rail_install", "main_rail_logs", "main_rail_modpacks"):
        assert translated.get(key), (locale, key)
    assert "Turtle" not in translated["settings_row_about_desc"]

home = RES / "layout/fragment_launcher.xml"
home_ids = view_ids(home)
main = (JAVA / "net/endiq/launcher/fragments/MainMenuFragment.java").read_text()
for field in set(re.findall(r"(?<![\w.])binding\.([a-z][A-Za-z0-9_]*)", main)) - {"getRoot"}:
    snake = re.sub(r"(?<!^)(?=[A-Z])", "_", field).lower()
    assert snake in home_ids, (field, snake)
assert {"wurst_header_logo", "wurst_hero_logo", "wurst_console_art"} <= home_ids
assert home.read_text().count("@drawable/wurst_mark") == 3
about = RES / "layout/fragment_about_info_page.xml"
assert ET.parse(about).getroot().find(".//TextView[@{0}id='@+id/title']".format(ANDROID)).get(ANDROID + "text") == "@string/main_top_bar_title"
assert (RES / "layout/activity_splash.xml").read_text().count("@drawable/wurst_mark") == 1

layout = json.loads((MAIN / "assets/default.json").read_text())
assert layout["version"] == 8 and layout["mControlInfoDataList"]["author"] == "Wurst Launcher"
assert layout["mControlInfoDataList"]["name"] == "Mojo"
buttons = layout["mControlDataList"]
by_name = {button["name"]: button for button in buttons}
for name, key in {"▲": 87, "◀": 65, "▼": 83, "▶": 68, "◇": 340, "⬛": 32, "PRI": -3, "SEC": -4, "GUI": -2, "Mouse": -5, "Keyboard": -1, "Esc": 256, "Chat": 84, "Inv": 69, "Tab": 258, "Debug": 292, "3rd": 294}.items():
    assert by_name[name]["keycodes"] == [key, 0, 0, 0], name
for name in ("▲", "◀", "▼", "▶", "◇", "⬛", "PRI", "SEC", "GUI", "Inv"):
    assert by_name[name]["width"] == by_name[name]["height"] == 50
    assert by_name[name]["cornerRadius"] == 0
assert by_name["◇"]["isToggle"] and by_name["⬛"]["isSwipeable"]
assert by_name["Esc"]["keycodes"][0] != by_name["Chat"]["keycodes"][0]
assert not layout["mJoystickDataList"]
assert {drawer["properties"]["name"] for drawer in layout["mDrawerDataList"]} == {"More", "1-9"}
assert [button["keycodes"][0] for button in layout["mDrawerDataList"][1]["buttonProperties"]] == list(range(49, 58))
for drawer in layout["mDrawerDataList"]:
    assert drawer["orientation"] in {"UP", "RIGHT"}
for button in buttons + [d["properties"] for d in layout["mDrawerDataList"]] + [b for d in layout["mDrawerDataList"] for b in d["buttonProperties"]]:
    assert len(button["keycodes"]) == 4
    assert -2**31 <= button["bgColor"] < 2**31 and -2**31 <= button["strokeColor"] < 2**31
    assert button["width"] > 0 and button["height"] > 0
    assert isinstance(button["dynamicX"], str) and isinstance(button["dynamicY"], str)
legacy = MAIN / "assets/turtle_control_presets/legacy-default.json"
assert hashlib.sha256(legacy.read_bytes()).hexdigest() == "2a752384cb652c57bf5354c25509b0f7a6763cc054aa0aca480851464e0eac69"
copy = (JAVA / "com/endiq/turtlelauncher/utils/CopyDefaultFromAssets.kt").read_text()
assert "isLegacyDefault(context, defaultFile)" in copy and "defaultFile.copyTo(backup, overwrite = false)" in copy
assert "StandardCopyOption.REPLACE_EXISTING" in copy and "Wurst-Mojo.json" in copy
assert "copy.remove(\"scaledAt\")" in copy and "remove(\"fileName\")" in copy
paths = (JAVA / "com/endiq/turtlelauncher/utils/path/PathManager.kt").read_text()
assert 'LEGACY_GAME_FOLDER = "TurtleLauncher"' in paths and 'games/$LEGACY_GAME_FOLDER' in paths
versions = (JAVA / "com/endiq/turtlelauncher/feature/version/VersionsManager.kt").read_text()
metadata = (JAVA / "com/endiq/turtlelauncher/feature/version/VersionMetadataPath.kt").read_text()
assert "VersionMetadataPath.resolve(folder, InfoDistributor.LAUNCHER_NAME)" in versions
assert 'LEGACY_FOLDER = "TurtleLauncher"' in metadata and 'if (legacy.isDirectory) legacy else current' in metadata
settings = (JAVA / "com/endiq/turtlelauncher/setting/AllSettings.kt").read_text()
assert re.search(r'@JvmStatic val selectedLogo\s*= StringSettingUnit\("selected_logo", ""\)', settings)
assert '0018-original-moonrise-stars.png' not in settings
assert 'getSelectedLogo().getValue()' in main
assert 'minSdk = 26' in (ROOT / 'TurtleLauncher/build.gradle.kts').read_text()

workflow = (ROOT / ".github/workflows/build.yml").read_text()
assert "WurstLauncher-release-apk" in workflow and "WurstLauncher-4.apk" in workflow
assert "arena-apk-wurst" in workflow and "${{ github.sha }}" in workflow
readme = (ROOT / "README.md").read_text()
assert "WurstLauncher-4.apk" in readme and "arena-apk-wurst" in readme and "Starling" in readme
assert "TurtleLauncher project" in readme and "1.jpg" not in readme
for path in re.findall(r'(?:src|href)="([^"]+)"', readme):
    if not path.startswith(("http", "#")):
        assert (ROOT / path).exists(), path
print(f"Wurst branding, {len(aliases)} launcher aliases, original artwork, localized UI, Mojo controls and safe migration passed")
