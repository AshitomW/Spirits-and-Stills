#!/usr/bin/env python3
"""Automated Semantic Versioning and release-notes generator for Spirits and Stills."""

import argparse
import datetime as dt
import os
import re
import subprocess
import sys
from typing import List, Optional, Tuple


SEMVER_RE = re.compile(r"^(\d+)\.(\d+)\.(\d+)$")
TAG_RE = re.compile(r"^v(\d+)\.(\d+)\.(\d+)$")
BREAKING_SUBJECT_RE = re.compile(r"^[a-zA-Z]+(\([^)]+\))?!:")
FEAT_RE = re.compile(r"^feat(\([^)]+\))?:")
FIX_RE = re.compile(r"^fix(\([^)]+\))?:")
PERF_RE = re.compile(r"^perf(\([^)]+\))?:")

REQUIREMENTS_BLOCK = (
    "### Requirements\n"
    "- **Minecraft:** `26.3`\n"
    "- **Fabric Loader:** `>=0.20.1`\n"
    "- **Fabric API:** `0.169.0+26.3`\n"
    "- **Java:** `25`\n"
)


def parse_semver(version_str: str) -> Tuple[int, int, int]:
    m = SEMVER_RE.match(version_str.strip())
    if not m:
        raise ValueError(f"Invalid semantic version: {version_str!r}")
    return int(m.group(1)), int(m.group(2)), int(m.group(3))


def format_semver(ver: Tuple[int, int, int]) -> str:
    return f"{ver[0]}.{ver[1]}.{ver[2]}"


def run_git(repo_root: str, args: List[str]) -> str:
    proc = subprocess.run(
        ["git", *args],
        cwd=repo_root,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        check=True,
    )
    return proc.stdout.strip()


def read_gradle_version(repo_root: str) -> str:
    props_path = os.path.join(repo_root, "gradle.properties")
    with open(props_path, "r", encoding="utf-8") as f:
        text = f.read()
    m = re.search(r"(?m)^version\s*=\s*([^\s#]+)", text)
    if not m:
        raise RuntimeError("Could not find 'version=' in gradle.properties")
    return m.group(1)


def find_latest_tag(repo_root: str) -> Optional[str]:
    raw = run_git(repo_root, ["tag", "--list", "v[0-9]*.[0-9]*.[0-9]*"])
    if not raw:
        return None
    tags: List[Tuple[Tuple[int, int, int], str]] = []
    for line in raw.splitlines():
        tag = line.strip()
        m = TAG_RE.match(tag)
        if m:
            ver = (int(m.group(1)), int(m.group(2)), int(m.group(3)))
            tags.append((ver, tag))
    if not tags:
        return None
    tags.sort(key=lambda item: item[0], reverse=True)
    return tags[0][1]


def collect_commits(repo_root: str, since_tag: Optional[str]) -> List[Tuple[str, str, str]]:
    rev_range = f"{since_tag}..HEAD" if since_tag else "HEAD"
    fmt = "%h%x1f%s%x1f%b%x1e"
    try:
        raw = run_git(repo_root, ["log", rev_range, f"--format={fmt}"])
    except subprocess.CalledProcessError:
        return []
    commits: List[Tuple[str, str, str]] = []
    for record in raw.split("\x1e"):
        record = record.strip("\n\r")
        if not record:
            continue
        parts = record.split("\x1f", 2)
        if len(parts) < 2:
            continue
        short_sha = parts[0].strip()
        subject = parts[1].strip()
        body = parts[2].strip() if len(parts) > 2 else ""
        if subject.startswith("chore(release):"):
            continue
        commits.append((short_sha, subject, body))
    return commits


def determine_bump(
    gradle_version: str,
    latest_tag: Optional[str],
    commits: List[Tuple[str, str, str]],
    requested_bump: str,
) -> Tuple[bool, str, str, str]:
    gradle_tuple = parse_semver(gradle_version)
    if latest_tag:
        tag_tuple = parse_semver(latest_tag[1:])
        base_tuple = max(gradle_tuple, tag_tuple)
        previous_version = format_semver(tag_tuple)
    else:
        base_tuple = gradle_tuple
        previous_version = gradle_version

    if requested_bump == "auto":
        if latest_tag is None:
            return True, "initial", previous_version, gradle_version
        if not commits:
            return False, "none", previous_version, previous_version

        is_major = any(
            BREAKING_SUBJECT_RE.match(subj)
            or "BREAKING CHANGE:" in body
            or "BREAKING-CHANGE:" in body
            for _, subj, body in commits
        )
        if is_major:
            bump_type = "major"
        elif any(FEAT_RE.match(subj) for _, subj, _ in commits):
            bump_type = "minor"
        else:
            bump_type = "patch"
    else:
        bump_type = requested_bump

    major, minor, patch = base_tuple
    if bump_type == "major":
        next_tuple = (major + 1, 0, 0)
    elif bump_type == "minor":
        next_tuple = (major, minor + 1, 0)
    elif bump_type == "patch":
        next_tuple = (major, minor, patch + 1)
    else:
        raise ValueError(f"Unsupported bump type: {bump_type}")

    return True, bump_type, previous_version, format_semver(next_tuple)


def render_changelog_section(
    tag: str,
    date_str: str,
    commits: List[Tuple[str, str, str]],
) -> str:
    breaking: List[str] = []
    features: List[str] = []
    fixes: List[str] = []
    other: List[str] = []

    for sha, subj, body in commits:
        entry = f"- {subj} (`{sha}`)"
        if (
            BREAKING_SUBJECT_RE.match(subj)
            or "BREAKING CHANGE:" in body
            or "BREAKING-CHANGE:" in body
        ):
            breaking.append(entry)
        elif FEAT_RE.match(subj):
            features.append(entry)
        elif FIX_RE.match(subj) or PERF_RE.match(subj):
            fixes.append(entry)
        else:
            other.append(entry)

    lines = [f"## [{tag}] - {date_str}"]
    if breaking:
        lines.append("\n### Breaking Changes")
        lines.extend(breaking)
    if features:
        lines.append("\n### Added & Improved")
        lines.extend(features)
    if fixes:
        lines.append("\n### Fixed")
        lines.extend(fixes)
    if other:
        lines.append("\n### Maintenance")
        lines.extend(other)
    if not (breaking or features or fixes or other):
        lines.append("\n- Release build.")
    return "\n".join(lines) + "\n"


def render_release_notes(
    tag: str,
    bump_type: str,
    previous_version: str,
    commits: List[Tuple[str, str, str]],
) -> str:
    today = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d")
    header = (
        f"## Spirits and Stills {tag}\n\n"
        f"**Release Type:** `{bump_type}`"
        + (f" (from `v{previous_version}`)" if bump_type != "initial" else " (Initial Release)")
        + "\n\n"
        + REQUIREMENTS_BLOCK
        + "\n"
        + render_changelog_section(tag, today, commits)
    )
    return header


def apply_version_updates(
    repo_root: str,
    next_version: str,
    tag: str,
    commits: List[Tuple[str, str, str]],
) -> None:
    props_path = os.path.join(repo_root, "gradle.properties")
    with open(props_path, "r", encoding="utf-8") as f:
        props_text = f.read()
    updated_props = re.sub(
        r"(?m)^(version\s*=\s*)([^\s#]+)",
        rf"\g<1>{next_version}",
        props_text,
        count=1,
    )
    with open(props_path, "w", encoding="utf-8") as f:
        f.write(updated_props)

    doc_path = os.path.join(repo_root, "DOCUMENTATION.md")
    if os.path.isfile(doc_path):
        with open(doc_path, "r", encoding="utf-8") as f:
            doc_text = f.read()
        updated_doc = re.sub(
            r"(?m)^(\*\*Version:\*\*\s*`)[^`]+(`)",
            rf"\g<1>{next_version}\g<2>",
            doc_text,
            count=1,
        )
        with open(doc_path, "w", encoding="utf-8") as f:
            f.write(updated_doc)

    readme_path = os.path.join(repo_root, "README.md")
    if os.path.isfile(readme_path):
        with open(readme_path, "r", encoding="utf-8") as f:
            readme_text = f.read()
        updated_readme = re.sub(
            r"spirits_and_stills-\d+\.\d+\.\d+\.jar",
            f"spirits_and_stills-{next_version}.jar",
            readme_text,
        )
        with open(readme_path, "w", encoding="utf-8") as f:
            f.write(updated_readme)

    changelog_path = os.path.join(repo_root, "CHANGELOG.md")
    today = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%d")
    new_section = render_changelog_section(tag, today, commits)
    if os.path.isfile(changelog_path):
        with open(changelog_path, "r", encoding="utf-8") as f:
            changelog_text = f.read()
    else:
        changelog_text = "# Changelog\n\nAll notable changes to **Spirits and Stills** are documented in this file.\n\n## [Unreleased]\n"

    heading_pattern = re.compile(rf"(?m)^## \[v?{re.escape(next_version)}\]")
    if not heading_pattern.search(changelog_text):
        marker = "## [Unreleased]"
        if marker in changelog_text:
            head, tail = changelog_text.split(marker, 1)
            tail = tail.lstrip("\r\n")
            changelog_text = f"{head}{marker}\n\n{new_section}\n{tail}"
        else:
            changelog_text = f"{changelog_text.rstrip()}\n\n{new_section}"
        with open(changelog_path, "w", encoding="utf-8") as f:
            f.write(changelog_text)


def write_github_outputs(
    output_path: str,
    should_release: bool,
    previous_version: str,
    next_version: str,
    tag: str,
    bump_type: str,
) -> None:
    with open(output_path, "a", encoding="utf-8") as f:
        f.write(f"should_release={'true' if should_release else 'false'}\n")
        f.write(f"previous_version={previous_version}\n")
        f.write(f"next_version={next_version}\n")
        f.write(f"tag={tag}\n")
        f.write(f"bump_type={bump_type}\n")


def main() -> int:
    parser = argparse.ArgumentParser(description="Compute and apply Semantic Versioning for Spirits and Stills.")
    parser.add_argument(
        "--bump",
        choices=["auto", "patch", "minor", "major"],
        default="auto",
        help="Bump strategy (default: auto from Conventional Commits)",
    )
    parser.add_argument("--apply", action="store_true", help="Write updated version and changelog files")
    parser.add_argument("--dry-run", action="store_true", help="Preview calculation without writing files")
    parser.add_argument("--notes-file", help="Path to write formatted Markdown release notes")
    parser.add_argument("--github-output", help="Path to GitHub Actions GITHUB_OUTPUT file")
    args = parser.parse_args()

    repo_root = os.getcwd()
    gradle_version = read_gradle_version(repo_root)
    latest_tag = find_latest_tag(repo_root)
    commits = collect_commits(repo_root, latest_tag)
    should_release, bump_type, prev_version, next_version = determine_bump(
        gradle_version, latest_tag, commits, args.bump
    )
    tag = f"v{next_version}"

    print(
        f"should_release={should_release} bump_type={bump_type} "
        f"previous={prev_version} next={next_version} tag={tag} commits={len(commits)}"
    )

    if args.github_output:
        write_github_outputs(args.github_output, should_release, prev_version, next_version, tag, bump_type)

    if not should_release:
        return 0

    notes = render_release_notes(tag, bump_type, prev_version, commits)
    if args.notes_file and not args.dry_run:
        os.makedirs(os.path.dirname(os.path.abspath(args.notes_file)), exist_ok=True)
        with open(args.notes_file, "w", encoding="utf-8") as f:
            f.write(notes)

    if args.apply and not args.dry_run:
        apply_version_updates(repo_root, next_version, tag, commits)
    elif args.dry_run:
        print("\n--- Release Notes Preview ---\n" + notes)

    return 0


if __name__ == "__main__":
    sys.exit(main())
