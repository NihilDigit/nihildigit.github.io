"""Fetch live GitHub figures and print `--input key=value` flags for Typst CV builds.

Falls back silently on network/API errors so Typst uses its built-in defaults.
"""

from __future__ import annotations

import json
import os
import sys
import urllib.parse
import urllib.request

REPOS = ("open-ani/animeko", "NihilDigit/piko", "NihilDigit/bilby")
EXCLUDED_PRS = {"https://github.com/open-ani/animeko/pull/3160"}
PACKAGE_ASSET_SUFFIXES = (
    ".apk",
    ".aab",
    ".msi",
    ".exe",
    ".msix",
    ".zip",
    ".7z",
    ".ipa",
    ".dmg",
    ".pkg",
    ".appimage",
    ".deb",
    ".rpm",
    ".tar.gz",
    ".tar.xz",
    ".patch",
    ".delta",
)


def is_package_asset(name: str) -> bool:
    low = name.lower()
    return any(low.endswith(ext) for ext in PACKAGE_ASSET_SUFFIXES)


def gh_get(url: str) -> object | None:
    headers = {
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
        "User-Agent": "nihildigit-portfolio-cv",
    }
    token = os.environ.get("GITHUB_TOKEN")
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = urllib.request.Request(url, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=12) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except Exception as exc:
        print(f"[cv-inputs] {url}: {exc}", file=sys.stderr)
        return None


def main() -> None:
    inputs: dict[str, int] = {}

    for repo in REPOS:
        data = gh_get(f"https://api.github.com/repos/{repo}")
        if isinstance(data, dict) and isinstance(data.get("stargazers_count"), int):
            key = repo.split("/")[1] + "_stars"
            inputs[key] = data["stargazers_count"]

    # Release downloads for piko & bilby (installers + delta/app packages only)
    for repo_name, out_key in (("NihilDigit/piko", "piko_downloads"), ("NihilDigit/Bilby", "bilby_downloads")):
        total_dl = 0
        ok_dl = False
        for page in range(1, 10):
            rels = gh_get(
                f"https://api.github.com/repos/{repo_name}/releases?per_page=100&page={page}"
            )
            if not isinstance(rels, list):
                break
            ok_dl = True
            for rel in rels:
                for asset in rel.get("assets", []) if isinstance(rel, dict) else []:
                    name = str(asset.get("name", ""))
                    if is_package_asset(name):
                        total_dl += int(asset.get("download_count", 0))
            if len(rels) < 100:
                break
        if ok_dl and total_dl > 0:
            inputs[out_key] = total_dl

    # Merged PR count in open-ani
    q = urllib.parse.quote("org:open-ani type:pr is:merged author:NihilDigit")
    search = gh_get(f"https://api.github.com/search/issues?q={q}&per_page=100")
    if isinstance(search, dict) and isinstance(search.get("items"), list):
        merged = [
            it
            for it in search["items"]
            if isinstance(it, dict) and it.get("html_url") not in EXCLUDED_PRS
        ]
        if merged:
            inputs["animeko_merged"] = len(merged)

    print(" ".join(f"--input {k}={v}" for k, v in inputs.items()))


if __name__ == "__main__":
    main()
