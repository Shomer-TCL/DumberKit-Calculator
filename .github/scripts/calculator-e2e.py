#!/usr/bin/env python3
"""Test Calculator through its launcher, keypad and rendered Android UI."""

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


def key(keycode):
    adb("shell", "input", "keyevent", f"KEYCODE_{keycode}")


def main():
    if adb("shell", "getprop", "ro.kernel.qemu") != "1":
        raise RuntimeError("This test installs onto a disposable Android emulator only.")

    apks = list(Path("app/build/outputs/apk/foss/debug").glob("*.apk"))
    if len(apks) != 1:
        raise AssertionError(f"Expected one FOSS debug APK, got {apks!r}")
    if "Success" not in adb("install", str(apks[0])):
        raise AssertionError("Installing the FOSS debug APK did not succeed.")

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

    # One short star press enters +. D-pad OK evaluates the visible expression.
    for code in ("2", "STAR", "3"):
        key(code)
    wait_for_view("expression", "2+3")
    key("DPAD_CENTER")
    wait_for_view("expression", "5")
    wait_for_view("history_result", "=5")

    # The app switches to Converter and Settings and returns to its result.
    key("DPAD_RIGHT")
    wait_for_view("unit_type_label")
    key("DPAD_RIGHT")
    wait_for_view("settings_color_customization_label")
    key("BACK")
    wait_for_view("expression", "5")
    print("Calculator launched, evaluated 2 + 3 = 5, showed history, and navigated all three tabs.")


if __name__ == "__main__":
    main()

