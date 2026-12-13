#!/usr/bin/env python3
"""Validate mod assets, JSON schemas, and built JAR contents for Spirits and Stills."""

import argparse
import glob
import json
import os
import re
import struct
import sys
import zipfile


REQUIRED_EFFECT_ICONS = [
    "tipsy",
    "hangover",
    "alcohol_poisoning",
    "cirrhosis",
    "detox",
    "liquid_courage",
    "full_stomach",
    "good_company",
    "ethanol_soaked",
]

REQUIRED_BOSS_TEXTURES = [
    "ferment_slime.png",
    "spirit_wraith.png",
    "cask_warden.png",
]

REQUIRED_JAR_CLASSES = [
    "fabric.mod.json",
    "com/spiritsandstills/SpiritsAndStillsMod.class",
    "com/spiritsandstills/client/SpiritsAndStillsClient.class",
    "com/spiritsandstills/client/DrunkChaosClientHandler.class",
    "com/spiritsandstills/client/renderer/CaskWardenRenderState.class",
    "com/spiritsandstills/client/renderer/CaskWardenRenderer.class",
    "com/spiritsandstills/client/renderer/CaskWardenModel.class",
    "com/spiritsandstills/client/renderer/FermentSlimeModel.class",
    "com/spiritsandstills/client/renderer/SpiritWraithModel.class",
    "com/spiritsandstills/client/renderer/ModModelLayers.class",
]


def read_mod_version(repo_root: str) -> str:
    props_path = os.path.join(repo_root, "gradle.properties")
    with open(props_path, "r", encoding="utf-8") as f:
        text = f.read()
    m = re.search(r"(?m)^version\s*=\s*([^\s#]+)", text)
    if not m:
        raise RuntimeError("Could not find 'version=' in gradle.properties")
    return m.group(1)


def validate_assets(repo_root: str) -> None:
    src_root = os.path.join(repo_root, "src")
    json_files = sorted(glob.glob(os.path.join(src_root, "**", "*.json"), recursive=True))
    if not json_files:
        raise RuntimeError("No JSON files found under src/")

    for path in json_files:
        with open(path, "r", encoding="utf-8") as f:
            json.load(f)

    mod_meta_path = os.path.join(repo_root, "src/main/resources/fabric.mod.json")
    with open(mod_meta_path, "r", encoding="utf-8") as f:
        mod_meta = json.load(f)
    if mod_meta.get("id") != "spirits_and_stills":
        raise RuntimeError(f"Unexpected mod id in fabric.mod.json: {mod_meta.get('id')}")
    if "minecraft" not in mod_meta.get("depends", {}):
        raise RuntimeError("Missing 'minecraft' dependency in fabric.mod.json")

    dim_type_path = os.path.join(
        repo_root, "src/main/resources/data/spirits_and_stills/dimension_type/fermentia.json"
    )
    with open(dim_type_path, "r", encoding="utf-8") as f:
        dim_type = json.load(f)
    if dim_type.get("attributes", {}).get("minecraft:gameplay/water_evaporates") is not True:
        raise RuntimeError("fermentia dimension_type must set 'minecraft:gameplay/water_evaporates': true")

    noise_path = os.path.join(
        repo_root,
        "src/main/resources/data/spirits_and_stills/worldgen/noise_settings/fermentia.json",
    )
    with open(noise_path, "r", encoding="utf-8") as f:
        noise = json.load(f)
    default_fluid = noise.get("default_fluid")
    fluid_name = default_fluid.get("Name") if isinstance(default_fluid, dict) else default_fluid
    if fluid_name != "spirits_and_stills:liquid_alcohol":
        raise RuntimeError(
            f"fermentia default_fluid must be 'spirits_and_stills:liquid_alcohol', got {fluid_name!r}"
        )

    for eff in REQUIRED_EFFECT_ICONS:
        tex = os.path.join(
            repo_root, f"src/main/resources/assets/spirits_and_stills/textures/mob_effect/{eff}.png"
        )
        if not os.path.isfile(tex):
            raise RuntimeError(f"Missing status icon: {tex}")
        with open(tex, "rb") as f:
            header = f.read(24)
        if len(header) < 24 or header[:8] != b"\x89PNG\r\n\x1a\n":
            raise RuntimeError(f"Invalid PNG signature: {tex}")
        w, h = struct.unpack("!II", header[16:24])
        if (w, h) != (18, 18):
            raise RuntimeError(f"Expected 18x18 icon for {tex}, got {w}x{h}")

    for tex_name in REQUIRED_BOSS_TEXTURES:
        tex = os.path.join(
            repo_root, f"src/main/resources/assets/spirits_and_stills/textures/entity/{tex_name}"
        )
        if not os.path.isfile(tex):
            raise RuntimeError(f"Missing boss texture: {tex}")

    print(
        f"Validated {len(json_files)} JSON files, "
        f"{len(REQUIRED_EFFECT_ICONS)} 18x18 status icons, and "
        f"{len(REQUIRED_BOSS_TEXTURES)} boss textures."
    )


def validate_jar(repo_root: str) -> None:
    version = read_mod_version(repo_root)
    jar_path = os.path.join(repo_root, "build", "libs", f"spirits_and_stills-{version}.jar")
    sources_jar_path = os.path.join(
        repo_root, "build", "libs", f"spirits_and_stills-{version}-sources.jar"
    )

    if not os.path.isfile(jar_path):
        raise RuntimeError(f"Missing mod JAR: {jar_path}")
    if not os.path.isfile(sources_jar_path):
        raise RuntimeError(f"Missing sources JAR: {sources_jar_path}")

    required_entries = REQUIRED_JAR_CLASSES + [
        f"assets/spirits_and_stills/textures/entity/{name}" for name in REQUIRED_BOSS_TEXTURES
    ]
    with zipfile.ZipFile(jar_path, "r") as zf:
        names = set(zf.namelist())
        for entry in required_entries:
            if entry not in names:
                raise RuntimeError(f"Missing JAR entry '{entry}' in {jar_path}")
        mod_meta = json.loads(zf.read("fabric.mod.json").decode("utf-8"))
        if mod_meta.get("version") != version:
            raise RuntimeError(
                f"JAR fabric.mod.json version '{mod_meta.get('version')}' != '{version}'"
            )

    print(f"Verified {jar_path} and {sources_jar_path} (version {version})")


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify Spirits and Stills assets and JAR.")
    parser.add_argument("--assets", action="store_true", help="Validate JSON resources and PNG assets")
    parser.add_argument("--jar", action="store_true", help="Validate packaged mod and sources JARs")
    args = parser.parse_args()

    run_assets = args.assets or (not args.assets and not args.jar)
    run_jar = args.jar or (not args.assets and not args.jar)
    repo_root = os.getcwd()

    if run_assets:
        validate_assets(repo_root)
    if run_jar:
        validate_jar(repo_root)
    return 0


if __name__ == "__main__":
    sys.exit(main())

