"""Draws stories.json as SVG files. Usage: python3 render.py  (standard library only)

A sentence is [actor, activity, "icon|work object", preposition, target]. The target is the
other actor or a second work object. Each actor appears once per story, work objects repeat.
"""
import json
from html import escape
from pathlib import Path

HERE = Path(__file__).parent
OUT = HERE.parent / "images"
APP = "App"
W = 1240
PERSON, BETWEEN, SYSTEM, OBJ1, OBJ2 = 64, 350, 636, 890, 1130
HALF, GAP = 52, 28
ROW, TOP, BAR = 90, 62, 42
INK, ACCENT, GREY, SOFT = "#1e2846", "#008080", "#5b6475", "#eef4fc"

ICONS = {
    "person": '<circle cx="0" cy="-15" r="10"/><path d="M-19 19c0-15 8-21 19-21s19 6 19 21z"/>',
    "computer": '<rect x="-22" y="-20" width="44" height="29" rx="3"/><path d="M-9 20h18M0 9v11"/>',
    "tag": '<path d="M-17-9h20l14 12-14 12h-20z"/><circle cx="-9" cy="3" r="2.5"/>',
    "key": '<circle cx="-9" cy="2" r="7"/><path d="M-2 2h20M12 2v7M18 2v6"/>',
    "lock": '<rect x="-12" y="-3" width="24" height="18" rx="2"/><path d="M-7-3v-5a7 7 0 0 1 14 0v5"/>',
    "card": '<rect x="-19" y="-11" width="38" height="25" rx="3"/><circle cx="-9" cy="-2" r="4"/><path d="M-15 9c0-7 12-7 12 0M3-3h11M3 4h11"/>',
    "msg": '<path d="M-17-12h34v22h-21l-8 7v-7h-5z"/><path d="M-10-5h20M-10 2h13"/>',
    "list": '<rect x="-14" y="-16" width="28" height="33" rx="2"/><path d="M-8-8h16M-8 0h16M-8 8h16"/>',
    "lists": '<path d="M-8-16h24v28"/><rect x="-16" y="-10" width="25" height="28" rx="2"/><path d="M-10-3h13M-10 4h13M-10 11h13"/>',
    "cards": '<path d="M-14-16h34v23"/><rect x="-20" y="-10" width="34" height="24" rx="3"/><circle cx="-11" cy="-2" r="3.6"/><path d="M-16 8c0-6 10-6 10 0M-1-3h10M-1 4h10"/>',
    "menu": '<rect x="-18" y="-14" width="36" height="29" rx="2"/><path d="M-18-6h36M-11 1h22M-11 8h15"/>',
    "bin": '<path d="M-11-9l2 26h18l2-26zM-15-10h30M-5-10v-5h10v5M-3-3v13M3-3v13"/>',
    "form": '<rect x="-15" y="-16" width="30" height="33" rx="2"/><path d="M-9-8h7M2-8h7M-9 0h7M2 0h7M-9 8h7M2 8h7"/>',
    "task": '<rect x="-14" y="-14" width="28" height="28" rx="3"/><path d="M-7 0l5 6L8-6"/>',
    "todo": '<rect x="-14" y="-14" width="28" height="28" rx="3"/>',
    "cal": '<rect x="-15" y="-12" width="30" height="27" rx="2"/><path d="M-15-4h30M-7-16v7M7-16v7"/>',
    "flag": '<path d="M-10 17v-32M-10-14h22l-6 8 6 8h-22"/>',
}


def icon(name, x, y, color=INK):
    return (f'<g transform="translate({x:.0f} {y:.0f})" fill="#fff" stroke="{color}" stroke-width="2.2" '
            f'stroke-linecap="round" stroke-linejoin="round">{ICONS[name]}</g>')


def text(x, y, content, size=18, anchor="middle", color=INK, weight=400, halo="#fff"):
    return (f'<text x="{x:.0f}" y="{y:.0f}" font-size="{size}" font-weight="{weight}" text-anchor="{anchor}" '
            f'fill="{color}" paint-order="stroke" stroke="{halo}" stroke-width="5" '
            f'stroke-linejoin="round">{escape(content)}</text>')


def wrap(content, limit=28):
    lines, line = [], ""
    for word in content.split():
        if line and len(line) + len(word) + 1 > limit:
            lines.append(line)
            line = word
        else:
            line = f"{line} {word}".strip()
    return lines + [line]


def work_object(spec, x, y):
    kind, label = spec.split("|")
    return icon(kind, x, y - 12) + "".join(text(x, y + 28 + 21 * i, line) for i, line in enumerate(wrap(label)))


def arrow(x1, x2, y, label, number=None):
    """A horizontal arrow from x1 to x2, with the sentence number at its start."""
    step = 1 if x2 > x1 else -1
    parts = [f'<path d="M{x1} {y}H{x2 - 2 * step}" stroke="{INK}" stroke-width="1.7" fill="none" marker-end="url(#tip)"/>']
    if number:
        x1 += 17 * step
        parts.append(f'<circle cx="{x1}" cy="{y}" r="14" fill="{ACCENT}"/>'
                     f'<text x="{x1}" y="{y + 6}" font-size="17" font-weight="700" '
                     f'text-anchor="middle" fill="#fff">{number}</text>')
        parts.append(text((x1 + 14 * step + x2) / 2, y - 8, label, 18, color=ACCENT, weight=700))
    else:
        parts.append(text((x1 + x2) / 2, y - 8, label, 17, color=GREY))
    return "".join(parts)


def actor(kind, name, x, top, bottom):
    """One actor per story: a tall box, so that each of its sentences can start on its own row."""
    middle = (top + bottom) / 2
    return (f'<rect x="{x - HALF}" y="{top}" width="{2 * HALF}" height="{bottom - top}" rx="10" fill="{SOFT}" stroke="{ACCENT}" stroke-width="1.6"/>'
            + icon(kind, x, middle - 12, ACCENT) + text(x, middle + 32, name, 18, weight=700, halo=SOFT))


def panel(story, top):
    sentences = story["sentences"]
    person = next(s[0] for s in sentences if s[0] != APP)
    height = TOP + len(sentences) * ROW + 10
    parts = []
    for i, sentence in enumerate(sentences):
        who, verb, thing = sentence[:3]
        y = top + TOP + i * ROW + 22
        if who == person:
            parts += [arrow(PERSON + HALF, BETWEEN - GAP, y, verb, i + 1), work_object(thing, BETWEEN, y + 12),
                      arrow(BETWEEN + GAP, SYSTEM - HALF, y, sentence[3])]
        elif len(sentence) == 5 and sentence[4] == person:
            parts += [arrow(SYSTEM - HALF, BETWEEN + GAP, y, verb, i + 1), work_object(thing, BETWEEN, y + 12),
                      arrow(BETWEEN - GAP, PERSON + HALF, y, sentence[3])]
        else:
            parts += [arrow(SYSTEM + HALF, OBJ1 - GAP, y, verb, i + 1), work_object(thing, OBJ1, y + 12)]
            if len(sentence) == 5:
                parts += [arrow(OBJ1 + GAP, OBJ2 - GAP, y, sentence[3]), work_object(sentence[4], OBJ2, y + 12)]
    frame = (f'<rect x="3" y="{top + 3}" width="{W - 6}" height="{height - 8}" rx="6" fill="#fff" stroke="#b9c6da"/>'
             f'<path d="M4 {top + BAR}V{top + 9}q0-5 5-5H{W - 9}q5 0 5 5V{top + BAR}z" fill="{SOFT}"/>'
             f'<path d="M3 {top + BAR}H{W - 3}" stroke="#b9c6da"/>'
             + text(18, top + 30, story["title"], 20, "start", INK, 700, SOFT))
    if story.get("note"):
        frame += text(W - 18, top + 30, story["note"], 17, "end", GREY, 400, SOFT)
    low, high = top + BAR + 12, top + height - 17
    return (frame + "".join(parts) + actor("person", person, PERSON, low, high)
            + actor("computer", "To-Do App", SYSTEM, low, high)), height


def main():
    OUT.mkdir(exist_ok=True)
    for name, stories in json.loads((HERE / "stories.json").read_text("utf-8")).items():
        top, parts = 0, []
        for story in stories:
            drawing, height = panel(story, top)
            parts.append(drawing)
            top += height
        (OUT / f"domain-{name}.svg").write_text(
            f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {top}" width="{W}" height="{top}" '
            f'font-family="Arial, \'Liberation Sans\', Helvetica, sans-serif"><defs><marker id="tip" '
            f'viewBox="0 0 10 10" refX="9" refY="5" markerWidth="8" markerHeight="8" orient="auto">'
            f'<path d="M0 0L10 5L0 10z" fill="{INK}"/></marker></defs>'
            f'<rect width="100%" height="100%" fill="#fff"/>{"".join(parts)}</svg>\n', "utf-8")


if __name__ == "__main__":
    main()
