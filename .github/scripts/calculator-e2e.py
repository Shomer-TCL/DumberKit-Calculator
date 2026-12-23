#!/usr/bin/env python3
"""Test Calculator through its launcher, keypad and rendered Android UI."""

import os
from pathlib import Path
import re
import subprocess
import time
import xml.etree.ElementTree as ET

PACKAGE = "com.shomer.calculator"
DEVICE_XML = "/data/local/tmp/shomer-calculator-e2e.xml"


def adb(*args):
    return subprocess.run(
        ["adb", *args], check=True, text=True, stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT, timeout=40,
    ).stdout.strip()


def wait_for_view(resource, expected_text=None):
    """Wait for the app's own visible node, not for an activity process alone."""
    last_state = "no UI dump"
    for _ in range(6):
        try:
            adb("shell", "rm", "-f", DEVICE_XML)
            adb("shell", "uiautomator", "dump", DEVICE_XML)
            xml = adb("exec-out", "cat", DEVICE_XML)
            last_state = []
            for node in ET.fromstring(xml).iter("node"):
                if node.get("package") != PACKAGE:
                    continue
                name = node.get("resource-id", "").rsplit("/", 1)[-1]
                if name != resource:
                    continue
                shown = "".join(node.get("text", "").split())
                last_state.append(shown)
                if expected_text is None or shown == expected_text:
                    return
        except (subprocess.SubprocessError, ET.ParseError) as error:
            last_state = str(error)
        time.sleep(0.7)
    raise AssertionError(
        f"Expected visible {PACKAGE}:{resource} text {expected_text!r}; observed {last_state!r}"
    )


def key(*keycodes):
    for keycode in keycodes:
        adb("shell", "input", "keyevent", f"KEYCODE_{keycode}")


def hold(keycode):
    adb("shell", "input", "keyevent", "--longpress", f"KEYCODE_{keycode}")


def shot(name):
    folder = Path(os.environ.get("SHOTS", "shots"))
    folder.mkdir(parents=True, exist_ok=True)
    time.sleep(0.8)
    picture = subprocess.run(["adb", "exec-out", "screencap", "-p"], check=True, stdout=subprocess.PIPE, timeout=40)
    (folder / f"{name}.png").write_bytes(picture.stdout)


def shown():
    adb("shell", "rm", "-f", DEVICE_XML)
    adb("shell", "uiautomator", "dump", DEVICE_XML)
    nodes = ET.fromstring(adb("exec-out", "cat", DEVICE_XML)).iter("node")
    return [node.get("text") for node in nodes if node.get("text") and node.get("package") == PACKAGE]


def soft_keys(left, center, right):
    for resource, text in (("soft_key_left", left), ("soft_key_center", center), ("soft_key_right", right)):
        wait_for_view(resource, text)


def menu(entry):
    """The left soft key, then the arrows to the entry and OK."""
    key("SOFT_LEFT")
    time.sleep(1)
    entries = shown()
    if entry not in entries:
        raise AssertionError(f"No {entry!r} in the menu: {entries}")
    # a menu opened by a key has its first entry selected
    key(*["DPAD_DOWN"] * entries.index(entry), "DPAD_CENTER")
    time.sleep(1)


def walk():
    """Every key of the calculator and every screen, at the phone's screen size."""
    soft_keys("Menu", "=", "Clear")
    shot("01-empty")

    minus, times, divide = "−", "×", "÷"
    for presses, typed, result in (
        (("2", "DPAD_UP", "3"), "2+3", "5"),
        (("9", "DPAD_DOWN", "4"), f"9{minus}4", "5"),
        (("6", "DPAD_RIGHT", "7"), f"6{times}7", "42"),
        (("8", "DPAD_LEFT", "2"), f"8{divide}2", "4"),
        (("1", "STAR", "5", "DPAD_UP", "2", "STAR", "2", "5"), "1.5+2.25", "3.75"),
        (("6", "DPAD_RIGHT", "2", "POUND"), f"6{times}{minus}2", f"{minus}12"),
    ):
        key(*presses)
        wait_for_view("expression", typed)
        key("DPAD_CENTER")
        wait_for_view("expression", result)
        wait_for_view("history_result", "=" + result)
        print("PASS:", typed, "=", result, flush=True)
    shot("02-result")
    key("DPAD_UP", "DPAD_LEFT")
    wait_for_view("expression", f"{minus}12{divide}")
    key("DPAD_CENTER")
    shot("03-incomplete")
    key("SOFT_RIGHT")
    wait_for_view("expression", "0")
    print("PASS: a second arrow replaces the operator, the right soft key clears", flush=True)

    key("7", "7")
    menu("History")
    soft_keys("Menu", "Use", "Back")
    wait_for_view("expression", f"6{times}{minus}2")
    key("DPAD_UP")
    shot("04-history")
    key("SOFT_RIGHT")
    wait_for_view("expression", "77")
    key("SOFT_RIGHT", "DPAD_UP", "DPAD_UP", "DPAD_CENTER")
    soft_keys("Menu", "=", "Clear")
    wait_for_view("expression", "1.5+2.25")
    key("SOFT_RIGHT")
    print("PASS: history from the menu and with up, Back returns to the draft, OK takes the entry", flush=True)

    key("4", "9")
    hold("POUND")
    soft_keys("", "Insert", "Close")
    shot("05-symbols")
    key("SOFT_RIGHT")
    soft_keys("Menu", "=", "Clear")
    wait_for_view("expression", "49")
    key("SOFT_LEFT")
    shot("06-menu")
    key("SOFT_RIGHT")
    time.sleep(1)
    wait_for_view("expression", "49")
    print("PASS: the symbols and the menu close with the right soft key, nothing typed is lost", flush=True)

    menu("Unit converter")
    wait_for_view("unit_type_label")
    key("DPAD_RIGHT", "DPAD_LEFT", "DPAD_LEFT")
    soft_keys("Menu", "Open", "Back")
    shot("07-converter-list")
    key("DPAD_CENTER")
    soft_keys("Menu", "Units", "Clear")
    key("1", "STAR", "5")
    shot("08-converter")
    if not any(text.startswith("1.5") for text in shown()):
        raise AssertionError(f"* is not the decimal point in the converter: {shown()}")
    key("DPAD_CENTER")
    shot("09-units")
    key("BACK", "SOFT_LEFT")
    shot("10-converter-menu")
    key("SOFT_LEFT", "SOFT_RIGHT", "BACK")
    soft_keys("Menu", "Open", "Back")
    menu("Settings")
    wait_for_view("settings_color_customization_label")
    soft_keys("Menu", "Select", "Back")
    shot("11-settings")
    key("SOFT_LEFT")
    shot("12-settings-menu")
    key("SOFT_LEFT", "SOFT_RIGHT")
    wait_for_view("expression", "49")
    print("PASS: converter and settings from the menu, the right soft key returns to the calculator", flush=True)

    night = "yes" if "no" in adb("shell", "cmd", "uimode", "night") else "no"
    adb("shell", "cmd", "uimode", "night", night)
    time.sleep(3)
    shot("13-other-theme")
    hold("POUND")
    shot("14-other-theme-symbols")
    print("Calculator walked through by keys only.")


def main():
    if adb("shell", "getprop", "ro.kernel.qemu") != "1":
        raise RuntimeError("This test installs onto a disposable Android emulator only.")

    apks = list(Path("app/build/outputs/apk/foss/debug").glob("*.apk"))
    if len(apks) != 1:
        raise AssertionError(f"Expected one FOSS debug APK, got {apks!r}")
    if "Success" not in adb("install", str(apks[0])):
        raise AssertionError("Installing the FOSS debug APK did not succeed.")

    adb("shell", "wm", "size", "240x320")
    adb("shell", "wm", "density", "160")
    time.sleep(3)
    adb("shell", "wm", "dismiss-keyguard")
    launcher_query = adb(
        "shell", "cmd", "package", "query-activities", "--brief", "--query-flags", "0",
        "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", PACKAGE,
    )
    launchers = [line.strip() for line in launcher_query.splitlines() if line.strip().startswith(PACKAGE + "/")]
    if len(launchers) != 1:
        raise AssertionError(f"Expected one enabled launcher alias; got {launcher_query}")
    print(f"Launcher resolved: {launchers[0]}", flush=True)
    launch = adb(
        "shell", "am", "start", "-W", "-a", "android.intent.action.MAIN",
        "-c", "android.intent.category.LAUNCHER", "-n", launchers[0],
    )
    if not re.search(r"(?m)^Status: ok$", launch):
        raise AssertionError(f"Could not launch {PACKAGE}: {launch}")
    wait_for_view("expression", "0")

    walk()


if __name__ == "__main__":
    main()

