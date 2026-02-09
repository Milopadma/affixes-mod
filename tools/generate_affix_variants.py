#!/usr/bin/env python3
import json
import os
import zipfile
from pathlib import Path
from typing import Optional


ROOT = Path(__file__).resolve().parents[1]
VAR_DIR = ROOT / "src/main/resources/Server/Item/Items/AffixVariants"
INTERACTION_DIR = ROOT / "src/main/resources/Server/Item/Interactions/Affix/Pickaxe"
LANG_FILES = [
    ROOT / "src/main/resources/Server/Languages/en-US/affix_tooltips.lang",
    ROOT / "src/main/resources/Server/Languages/en-US/server.lang",
]
DEFAULT_ASSETS_ZIP = Path(
    os.path.expanduser(
        "~/Library/Application Support/Hytale/install/release/package/game/latest/Assets.zip"
    )
)

WEAPON_AFFIXES = [
    "BLUNT",
    "SHARP",
    "TITANIC",
    "CURSED_EDGE",
    "DUELIST",
    "EXECUTIONER",
    "CRACKSHOT",
    "SNIPER",
    "SKIRMISHER",
    "PIERCING",
    "IMPALING",
    "ASSASSINS",
    "BUTCHERS",
    "ARCANE",
]
WEAPON_AFFIXES_NON_BOW = [affix for affix in WEAPON_AFFIXES if affix != "SKIRMISHER"]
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
    "SKIRMISHER": ("Skirmisher's", "#8CF0FF", 1.85, 1.0, 1.00, 1.0, 0.70),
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

WEAPON_STAMINA_VAR_BASE_COSTS = {
    "Guard_Start_StaminaCost": -0.5,
    "Pounce_Stamina_Cost": -4.0,
    "Thrust_StaminaCost": -4.0,
    "Downstrike_StaminaCost": -3.0,
    "Swing_Left_Charged_StaminaCost": -2.0,
    "Swing_Right_Charged_StaminaCost": -2.0,
    "Swing_Up_Left_Charged_StaminaCost": -2.0,
    "Staff_Cast_Summon_StaminaCost": -5.0,
}

WEAPON_FAMILY_STAMINA_VARS = {
    "daggers": ["Guard_Start_StaminaCost", "Pounce_Stamina_Cost"],
    "sword": ["Guard_Start_StaminaCost", "Thrust_StaminaCost"],
    "battleaxe": ["Guard_Start_StaminaCost", "Downstrike_StaminaCost"],
    "mace": [
        "Guard_Start_StaminaCost",
        "Swing_Left_Charged_StaminaCost",
        "Swing_Right_Charged_StaminaCost",
        "Swing_Up_Left_Charged_StaminaCost",
    ],
    "staff": ["Staff_Cast_Summon_StaminaCost"],
    "shortbow": ["Guard_Start_StaminaCost"],
    "crossbow": ["Guard_Start_StaminaCost"],
    "shield": ["Guard_Start_StaminaCost"],
}


def clamp(value: float, minimum: float, maximum: float) -> float:
    return max(minimum, min(maximum, value))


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
        if affix == "SKIRMISHER":
            lines.append('<color is="#7CFF9E">Secondary: Dash</color>')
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


def classify_target(base_id: str, base_item: dict) -> Optional[str]:
    if "Weapon" in base_item:
        return "weapon"
    if "Tool" in base_item:
        return "tool"
    if "Armor" in base_item:
        return "armor"
    if base_id.startswith("Weapon_"):
        return "weapon"
    if base_id.startswith("Tool_"):
        return "tool"
    if base_id.startswith("Armor_"):
        return "armor"
    return None


def apply_stamina_multiplier(node, multiplier: float) -> None:
    if isinstance(node, dict):
        for key, value in node.items():
            if key == "StaminaCost" and isinstance(value, dict):
                current = value.get("Value")
                if isinstance(current, (int, float)):
                    value["Value"] = round(float(current) * multiplier, 3)
            apply_stamina_multiplier(value, multiplier)
    elif isinstance(node, list):
        for item in node:
            apply_stamina_multiplier(item, multiplier)


def inject_daggers_stamina_overrides(data: dict, multiplier: float) -> None:
    interaction_vars = data.setdefault("InteractionVars", {})
    interaction_vars["Pounce_StaminaCondition"] = {
        "Interactions": [
            {
                "Parent": "Weapon_Daggers_Primary_Pounce_StaminaCondition",
                "Costs": {"Stamina": round(0.1 * multiplier, 3)},
            }
        ]
    }
    interaction_vars["Pounce_Stamina_Cost"] = {
        "Interactions": [
            {"Type": "ApplyEffect", "EffectId": "Stamina_Broken_Immune"},
            {
                "Type": "ChangeStat",
                "StatModifiers": {"Stamina": round(-4.0 * multiplier, 3)},
            },
        ]
    }
    interaction_vars["Guard_Start_StaminaCost"] = {
        "Interactions": [
            {
                "Type": "ChangeStat",
                "StatModifiers": {"Stamina": round(-0.5 * multiplier, 3)},
            }
        ]
    }
    interaction_vars["Guard_Bash"] = {
        "Type": "Serial",
        "Interactions": [
            {"Type": "ApplyEffect", "EffectId": "Stamina_Broken_Immune"},
            {
                "Type": "ChangeStat",
                "StatModifiers": {"Stamina": round(-2.0 * multiplier, 3)},
                "Effects": {
                    "ItemAnimationId": "GuardBash",
                    "WorldSoundEventId": "SFX_Light_Melee_T1_Shove",
                    "LocalSoundEventId": "SFX_Sword_T1_Shove_Local",
                },
                "RunTime": 0.167,
                "Next": {
                    "Type": "ChangeStat",
                    "Behaviour": "Set",
                    "StatModifiers": {"StaminaRegenDelay": -1.5},
                    "Next": {
                        "Type": "Replace",
                        "Var": "Guard_Bash_Selector",
                        "DefaultOk": True,
                        "DefaultValue": {
                            "Interactions": ["Weapon_Daggers_Secondary_Guard_Bash_Selector"]
                        },
                    },
                },
            },
        ],
    }


def get_weapon_family(base_id: str) -> Optional[str]:
    if base_id.startswith("Weapon_Daggers_"):
        return "daggers"
    if base_id.startswith("Weapon_Sword_") or base_id.startswith("Weapon_Longsword_"):
        return "sword"
    if base_id.startswith("Weapon_Battleaxe_"):
        return "battleaxe"
    if base_id.startswith("Weapon_Mace_"):
        return "mace"
    if base_id.startswith("Weapon_Staff_"):
        return "staff"
    if base_id.startswith("Weapon_Shortbow_"):
        return "shortbow"
    if base_id.startswith("Weapon_Crossbow_"):
        return "crossbow"
    if base_id.startswith("Weapon_Shield_"):
        return "shield"
    return None


def get_weapon_affixes_for_base(base_id: str) -> list[str]:
    family = get_weapon_family(base_id)
    if family in {"shortbow", "crossbow"}:
        return WEAPON_AFFIXES
    return WEAPON_AFFIXES_NON_BOW


def inject_generic_weapon_stamina_cost_overrides(
    data: dict, base_id: str, multiplier: float
) -> None:
    family = get_weapon_family(base_id)
    if family is None:
        return
    vars_to_inject = WEAPON_FAMILY_STAMINA_VARS.get(family, [])
    interaction_vars = data.setdefault("InteractionVars", {})
    for var_name in vars_to_inject:
        if var_name in interaction_vars:
            continue
        base_cost = WEAPON_STAMINA_VAR_BASE_COSTS.get(var_name)
        if base_cost is None:
            continue
        interaction_vars[var_name] = {
            "Interactions": [
                {"Type": "ApplyEffect", "EffectId": "Stamina_Broken_Immune"},
                {
                    "Type": "ChangeStat",
                    "StatModifiers": {
                        "Stamina": round(float(base_cost) * float(multiplier), 3)
                    },
                },
            ]
        }


def inject_bow_dash_override(data: dict, base_id: str, affix: str) -> None:
    if affix != "SKIRMISHER":
        return
    if not (base_id.startswith("Weapon_Shortbow_") or base_id.startswith("Weapon_Crossbow_")):
        return
    interactions = dict(data.get("Interactions") or {})
    interactions["Secondary"] = "Daggers_Bash"
    data["Interactions"] = interactions


def normalize_pickaxe_primary_interaction(
    data: dict, base_id: str, mining_multiplier: float
) -> None:
    if not base_id.startswith("Tool_Pickaxe_"):
        return

    swing_speed = clamp(float(mining_multiplier), 0.25, 4.0)
    base_cooldown = 0.25
    cooldown = round(clamp(base_cooldown / swing_speed, 0.05, 0.75), 3)

    interactions = dict(data.get("Interactions") or {})
    interactions["Primary"] = {
        "Cooldown": {
            "Id": "Pickaxe_Mining",
            "Cooldown": cooldown,
        },
        "Interactions": ["Pickaxe_Attack"],
    }
    data["Interactions"] = interactions


def normalize_pickaxe_interaction_vars(data: dict, base_id: str) -> None:
    if not base_id.startswith("Tool_Pickaxe_"):
        return
    interaction_vars = data.setdefault("InteractionVars", {})
    interaction_vars.pop("Pickaxe_Mine", None)


def resolve_assets_zip() -> Path:
    env_path = os.getenv("HYTALE_ASSETS_ZIP")
    if env_path:
        p = Path(env_path)
        if p.exists():
            return p
    if DEFAULT_ASSETS_ZIP.exists():
        return DEFAULT_ASSETS_ZIP
    raise FileNotFoundError(
        "Assets.zip not found. Set HYTALE_ASSETS_ZIP or install Hytale assets."
    )


def load_base_items_from_assets(assets_zip: Path, base_ids: set[str]) -> dict[str, dict]:
    by_base: dict[str, dict] = {}
    wanted = {f"{base}.json" for base in base_ids}
    with zipfile.ZipFile(assets_zip) as zf:
        for name in zf.namelist():
            if not name.startswith("Server/Item/Items/") or not name.endswith(".json"):
                continue
            filename = name.split("/")[-1]
            if filename not in wanted:
                continue
            base_id = filename[:-5]
            if base_id in by_base:
                continue
            by_base[base_id] = json.loads(zf.read(name).decode("utf-8"))
    return by_base


def main() -> None:
    base_ids = set()
    fallback_templates = {}
    for p in VAR_DIR.glob("*.json"):
        stem = p.stem
        if "_Affix_" not in stem:
            continue
        base_id, _affix = stem.rsplit("_Affix_", 1)
        if base_id.startswith("Weapon_Arrow_"):
            continue
        base_ids.add(base_id)
        if base_id not in fallback_templates:
            fallback_templates[base_id] = p

    # Cleanup stale non-bow Skirmisher variants from previous generations.
    for p in VAR_DIR.glob("*_Affix_SKIRMISHER.json"):
        stem = p.stem
        if "_Affix_" not in stem:
            continue
        base_id, _ = stem.rsplit("_Affix_", 1)
        family = get_weapon_family(base_id)
        if family not in {"shortbow", "crossbow"}:
            p.unlink()

    assets_zip = resolve_assets_zip()
    base_templates = load_base_items_from_assets(assets_zip, base_ids)

    entries = {}
    for base_id in sorted(base_ids):
        template = base_templates.get(base_id)
        if template is None:
            fallback = fallback_templates.get(base_id)
            if fallback is not None:
                template = json.loads(fallback.read_text(encoding="utf-8"))
        if template is None:
            # Keep generation resilient if a base cannot be found in Assets.zip.
            continue
        target = classify_target(base_id, template)
        if target is None:
            continue
        if target == "weapon":
            affixes = get_weapon_affixes_for_base(base_id)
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
            # Deep copy via JSON round-trip to avoid mutating the shared template.
            data = json.loads(json.dumps(data))
            translation = dict(data.get("TranslationProperties") or {})
            translation["Description"] = desc_key
            translation["Name"] = name_value
            data["TranslationProperties"] = translation

            if target == "weapon":
                stamina_multiplier = AFFIX[affix][6]
                apply_stamina_multiplier(data, stamina_multiplier)
                inject_generic_weapon_stamina_cost_overrides(
                    data, base_id, stamina_multiplier
                )
                inject_bow_dash_override(data, base_id, affix)
                if base_id.startswith("Weapon_Daggers_"):
                    inject_daggers_stamina_overrides(data, stamina_multiplier)
            elif target == "tool":
                normalize_pickaxe_primary_interaction(
                    data, base_id, AFFIX[affix][3]
                )
                normalize_pickaxe_interaction_vars(data, base_id)

            variant_path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

            tooltip_value = build_tooltip_value(affix, target)
            entries[desc_key] = tooltip_value
            entries[desc_key.replace("server.tooltip.", "tooltip.")] = tooltip_value

    text = "\n".join(f"{k} = {entries[k]}" for k in sorted(entries)) + "\n"
    for path in LANG_FILES:
        path.write_text(text, encoding="utf-8")

    INTERACTION_DIR.mkdir(parents=True, exist_ok=True)
    for path in INTERACTION_DIR.glob("Affix_Pickaxe_*.json"):
        path.unlink()

    print(f"Generated {len(entries)} lang entries")
    print(f"Variants total: {len(list(VAR_DIR.glob('*.json')))}")


if __name__ == "__main__":
    main()
