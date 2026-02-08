#!/usr/bin/env python3
import json
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
VAR_DIR = ROOT / "src/main/resources/Server/Item/Items/AffixVariants"
LANG_FILES = [
    ROOT / "src/main/resources/Server/Languages/en-US/affix_tooltips.lang",
    ROOT / "src/main/resources/Server/Languages/en-US/server.lang",
]

WEAPON_AFFIXES = [
    "BLUNT",
    "SHARP",
    "TITANIC",
    "CURSED_EDGE",
    "DUELIST",
    "EXECUTIONER",
    "CRACKSHOT",
    "SNIPER",
    "PIERCING",
    "IMPALING",
    "ASSASSINS",
    "BUTCHERS",
    "ARCANE",
]
TOOL_AFFIXES = [
    "RUSTED",
    "SWIFT",
    "HYPERDRIVE",
    "STICKY",
    "MINERS",
    "LUMBERJACKS",
    "DELVERS",
]
ARMOR_AFFIXES = ["FRAGILE", "FORTIFIED", "MYTHIC_PLATE", "WARPED"]

# display, color, dmg, mine, dura, taken, stamina
AFFIX = {
    "BLUNT": ("Blunt", "#A0A0A0", 0.20, 1.0, 1.0, 1.0, 0.85),
    "SHARP": ("Sharp", "#8FCBFF", 2.50, 1.0, 1.0, 1.0, 1.15),
    "TITANIC": ("Titanic", "#FFC46B", 22.0, 1.0, 1.0, 1.0, 1.60),
    "CURSED_EDGE": ("Cursed", "#AA8CFF", 0.60, 1.0, 0.80, 1.10, 1.40),
    "DUELIST": ("Duelist", "#70D8FF", 1.75, 1.0, 1.10, 1.0, 0.90),
    "EXECUTIONER": ("Executioner", "#FF9F7A", 3.50, 1.0, 0.90, 1.05, 1.25),
    "CRACKSHOT": ("Crackshot", "#8FFFB0", 2.20, 1.0, 1.0, 1.0, 0.90),
    "SNIPER": ("Sniper", "#FFD46B", 4.20, 1.0, 0.85, 1.10, 1.20),
    "PIERCING": ("Piercing", "#8FDBFF", 2.00, 1.0, 1.0, 1.0, 0.90),
    "IMPALING": ("Impaling", "#FFB67A", 3.80, 1.0, 0.90, 1.10, 1.20),
    "ASSASSINS": ("Assassin's", "#D08CFF", 2.90, 1.0, 0.95, 1.0, 0.75),
    "BUTCHERS": ("Butcher's", "#FF9A8A", 3.20, 1.0, 0.95, 1.05, 1.15),
    "ARCANE": ("Arcane", "#9F9BFF", 2.40, 1.0, 1.0, 1.0, 0.95),
    "RUSTED": ("Rusted", "#AA9A7A", 1.0, 0.20, 1.0, 1.0, 1.0),
    "SWIFT": ("Swift", "#8FCBFF", 1.0, 3.50, 1.0, 1.0, 1.0),
    "HYPERDRIVE": ("Hyperdrive", "#FFD46B", 1.0, 22.0, 1.0, 1.0, 1.0),
    "STICKY": ("Sticky", "#B8FF8F", 1.0, 0.55, 0.95, 1.0, 1.0),
    "MINERS": ("Miner's", "#7ED6FF", 1.0, 4.60, 1.0, 1.0, 1.0),
    "LUMBERJACKS": ("Lumberjack's", "#95D67E", 1.0, 4.20, 1.0, 1.0, 1.0),
    "DELVERS": ("Delver's", "#8AC6FF", 1.0, 4.00, 1.0, 1.0, 1.0),
    "FRAGILE": ("Fragile", "#FF8D8D", 1.0, 1.0, 0.20, 1.35, 1.0),
    "FORTIFIED": ("Fortified", "#8FCBFF", 1.0, 1.0, 4.00, 0.75, 1.0),
    "MYTHIC_PLATE": ("Mythic", "#CFA8FF", 1.0, 1.0, 22.0, 0.35, 1.0),
    "WARPED": ("Warped", "#AA8CFF", 1.0, 1.0, 0.65, 1.15, 1.0),
}

LEGACY_AFFIX_TARGET = {
    "BLUNT": "weapon",
    "SHARP": "weapon",
    "TITANIC": "weapon",
    "CURSED_EDGE": "weapon",
    "RUSTED": "tool",
    "SWIFT": "tool",
    "HYPERDRIVE": "tool",
    "STICKY": "tool",
    "FRAGILE": "armor",
    "FORTIFIED": "armor",
    "MYTHIC_PLATE": "armor",
    "WARPED": "armor",
}


def pct(mult: float) -> str:
    value = int(round((mult - 1.0) * 100.0))
    sign = "+" if value >= 0 else ""
    return f"{sign}{value}%"


def colored_stat(label: str, mult: float, lower_is_better: bool) -> str:
    good = mult < 1.0 if lower_is_better else mult > 1.0
    color = "#7CFF9E" if good else "#FF6B6B"
    return f"<color is=\"{color}\">{pct(mult)} {label}</color>"


def pretty_base_name(base_id: str) -> str:
    tokens = [part for part in base_id.split("_") if part]
    if len(tokens) >= 3 and tokens[0] in {"Weapon", "Tool", "Armor"}:
        kind = tokens[1]
        material = tokens[2:]
        return " ".join(material + [kind])
    return " ".join(tokens)


def build_tooltip_value(affix: str, target: str) -> str:
    name, color, dmg, mine, dura, taken, stamina = AFFIX[affix]
    lines = [
        f"<color is=\"{color}\"><i>{name}</i></color>",
        "<color is=\"#505050\">----------------</color>",
    ]
    if target == "weapon":
        lines.append(colored_stat("Damage", dmg, lower_is_better=False))
        lines.append(colored_stat("Stamina Drain", stamina, lower_is_better=True))
    elif target == "tool":
        lines.append(colored_stat("Mining Speed", mine, lower_is_better=False))
        lines.append(colored_stat("Durability", dura, lower_is_better=False))
    else:
        lines.append(colored_stat("Damage Taken", taken, lower_is_better=True))
        lines.append(colored_stat("Durability", dura, lower_is_better=False))
    return "\\n".join(lines)


def build_name_value(base_id: str, affix: str) -> str:
    display, _color, *_ = AFFIX[affix]
    return f"{display} {pretty_base_name(base_id)}"


def main() -> None:
    base_info = {}
    for p in VAR_DIR.glob("*.json"):
        stem = p.stem
        if "_Affix_" not in stem:
            continue
        base_id, affix = stem.rsplit("_Affix_", 1)
        info = base_info.setdefault(base_id, {"template": p, "target": None})
        if info["target"] is None and affix in LEGACY_AFFIX_TARGET:
            info["target"] = LEGACY_AFFIX_TARGET[affix]

    entries = {}
    for base_id, info in base_info.items():
        target = info["target"]
        if target is None:
            continue

        template = json.loads(info["template"].read_text(encoding="utf-8"))
        if target == "weapon":
            affixes = WEAPON_AFFIXES
        elif target == "tool":
            affixes = TOOL_AFFIXES
        else:
            affixes = ARMOR_AFFIXES

        for affix in affixes:
            variant_id = f"{base_id}_Affix_{affix}"
            variant_path = VAR_DIR / f"{variant_id}.json"
            lower = variant_id.lower()
            desc_key = f"server.tooltip.generated.affix.{lower}"
            name_value = build_name_value(base_id, affix)

            data = dict(template)
            translation = dict(data.get("TranslationProperties") or {})
            translation["Description"] = desc_key
            translation["Name"] = name_value
            data["TranslationProperties"] = translation
            variant_path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

            tooltip_value = build_tooltip_value(affix, target)
            entries[desc_key] = tooltip_value
            entries[desc_key.replace("server.tooltip.", "tooltip.")] = tooltip_value

    text = "\n".join(f"{k} = {entries[k]}" for k in sorted(entries)) + "\n"
    for path in LANG_FILES:
        path.write_text(text, encoding="utf-8")

    print(f"Generated {len(entries)} lang entries")
    print(f"Variants total: {len(list(VAR_DIR.glob('*.json')))}")


if __name__ == "__main__":
    main()
