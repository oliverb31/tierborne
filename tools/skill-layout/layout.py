"""Generate and geometrically audit the display-only skill tree coordinates."""
import argparse
import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
TREES = json.loads((ROOT / 'build/audit-validation-runtime/skill-layouts.json').read_text())


def arrange(nodes):
    children = {n['id']: [] for n in nodes}
    joins = [n for n in nodes if len(n['parents']) > 1]
    for n in nodes:
        if len(n['parents']) == 1:
            children[n['parents'][0]].append(n['id'])
    positions = {}
    cursor = 0

    def place(key, depth):
        nonlocal cursor
        if key == 'doctor_adrenaline':
            cursor += 220
        kids = children[key]
        if kids:
            for child in kids:
                place(child, depth + 1)
            x = (positions[kids[0]][0] + positions[kids[-1]][0]) / 2
        else:
            x = cursor
            cursor += 110
        positions[key] = [x, depth * 160]

    def size(key):
        return 1 + sum(size(child) for child in children[key])

    root = next(n['id'] for n in nodes if n['root'])
    for small in (True, False):
        cursor = 0
        keys = [key for key in children[root] if (size(key) <= 5) == small]
        group = {}
        positions = group
        for key in keys:
            place(key, 1)
            cursor += 110
        if group:
            center = (min(p[0] for p in group.values()) + max(p[0] for p in group.values())) / 2
            group = {key: [p[0] - center, -p[1] - 70 if small else p[1]] for key, p in group.items()}
        if small:
            upper = group
        else:
            positions = upper | group
    positions[root] = [0, 0]
    for n in joins:
        parents = [positions[p] for p in n['parents']]
        depth = max(p[1] for p in parents)
        if n['id'] != 'doctor_field_medic':
            for parent in n['parents']:
                positions[parent][1] = depth
        positions[n['id']] = [sum(p[0] for p in parents) / len(parents), depth + 160]
        if n['id'] == 'ranger_natures_roots':
            positions[n['id']][1] += 110
        if n['id'] == 'doctor_field_medic':
            positions[n['id']][0] = (positions['doctor_purge'][0]
                                    + positions['doctor_adrenaline_duration_1'][0]) / 2
        for child in children[n['id']]:
            positions[child] = [positions[n['id']][0], depth + 320]
    origin = positions[next(n['id'] for n in nodes if n['root'])]
    return {key: [round(x - origin[0], 3), round(y - origin[1], 3)]
            for key, (x, y) in positions.items()}


def distance_segment(p, a, b):
    dx, dy = b[0] - a[0], b[1] - a[1]
    length = dx * dx + dy * dy
    if length == 0:
        return math.dist(p, a)
    t = max(0, min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / length))
    return math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dy)


def cross(a, b, c):
    return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])


def audit(nodes, pos):
    issues = []
    for i, a in enumerate(nodes):
        for b in nodes[i + 1:]:
            if math.dist(pos[a['id']], pos[b['id']]) < 70:
                issues.append(('nodes', a['id'], b['id']))
    edges = [(p, n['id']) for n in nodes for p in n['parents']]
    for a, b in edges:
        for n in nodes:
            if n['id'] not in (a, b) and distance_segment(pos[n['id']], pos[a], pos[b]) < 38:
                issues.append(('edge-node', a, b, n['id']))
    for i, (a, b) in enumerate(edges):
        for c, d in edges[i + 1:]:
            if len({a, b, c, d}) < 4:
                shared = next(iter({a, b} & {c, d}))
                first = b if a == shared else a
                second = d if c == shared else c
                origin, p, q = pos[shared], pos[first], pos[second]
                dot = sum((p[i] - origin[i]) * (q[i] - origin[i]) for i in (0, 1))
                if abs(cross(origin, p, q)) < .0001 and dot > 0:
                    issues.append(('shared-edge-overlap', a, b, c, d))
                continue
            p, q, r, s = [pos[k] for k in (a, b, c, d)]
            if cross(p, q, r) * cross(p, q, s) <= 0 and cross(r, s, p) * cross(r, s, q) <= 0:
                if max(min(p[0], q[0]), min(r[0], s[0])) <= min(max(p[0], q[0]), max(r[0], s[0])) and max(min(p[1], q[1]), min(r[1], s[1])) <= min(max(p[1], q[1]), max(r[1], s[1])):
                    issues.append(('edges', a, b, c, d))
    return issues


def audit_badges(nodes, positions, zoom):
    """Match the screen's fixed minimum badge sizes as well as scaled node positions."""
    positions = {key: [math.floor(x * zoom + .5), math.floor(y * zoom + .5)]
                 for key, (x, y) in positions.items()}
    issues = []
    for n in nodes:
        x, y = positions[n['id']]
        radius = max(10, math.floor((35 if n['root'] else 25) * zoom + .5))
        size = max(12, math.floor(15 * zoom + .5))
        left, top = x + max(8, radius // 2), y + max(7, radius // 2)
        # Conservatively enclose the chamfered square, its border/flash, badge and line thickness.
        margin = 4 + max(1, math.floor(zoom + .5))
        right = max(x + radius + margin, left + size + 2 if not n['root'] else x)
        bottom = max(y + radius + margin, top + size + 2 if not n['root'] else y)
        left, top = x - radius - margin, y - radius - margin
        corners = [(left, top), (right, top), (right, bottom), (left, bottom)]
        for child in nodes:
            for parent in child['parents']:
                if n['id'] in (parent, child['id']):
                    continue
                a, b = positions[parent], positions[child['id']]
                if any(cross(a, b, c) * cross(a, b, d) <= 0
                       and cross(c, d, a) * cross(c, d, b) <= 0
                       and max(min(a[0], b[0]), min(c[0], d[0])) <= min(max(a[0], b[0]), max(c[0], d[0]))
                       and max(min(a[1], b[1]), min(c[1], d[1])) <= min(max(a[1], b[1]), max(c[1], d[1]))
                       for c, d in zip(corners, corners[1:] + corners[:1])):
                    issues.append(('edge-node-outline-or-badge', zoom, parent, child['id'], n['id']))
    return issues


def previews(name, nodes, positions):
    import matplotlib
    matplotlib.use('Agg')
    import matplotlib.pyplot as plt
    from matplotlib.patches import Circle
    fig, ax = plt.subplots(figsize=(18, 7))
    fig.patch.set_facecolor('#111a26')
    ax.set_facecolor('#111a26')
    for n in nodes:
        x, y = positions[n['id']]
        for parent in n['parents']:
            px, py = positions[parent]
            ax.plot([px, x], [py, y], color='#78909c', linewidth=1, zorder=1)
        ax.add_patch(Circle((x, y), 35 if n['root'] else 25,
                            facecolor='#111a26', edgecolor='#35d6d0', zorder=2))
        ax.text(x, y, str(nodes.index(n) + 1), color='white', fontsize=6,
                ha='center', va='center', zorder=3)
    ax.autoscale()
    ax.set_aspect('equal')
    ax.invert_yaxis()
    ax.axis('off')
    ax.set_title(name + ' — revised skill tree', color='white')
    fig.tight_layout()
    fig.savefig(ROOT / f'build/skill-layout-{name.lower()}.png', dpi=120)
    plt.close(fig)


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('--generate', action='store_true')
    parser.add_argument('--previews', action='store_true')
    args = parser.parse_args()
    resource = ROOT / 'src/main/resources/assets/tierborne/skill_tree_layout.json'
    saved = json.loads(resource.read_text()) if resource.exists() else {}
    result = {}
    failures = 0
    for name, nodes in TREES.items():
        pos = arrange(nodes) if args.generate else {n['id']: saved[n['id']] for n in nodes}
        old = {n['id']: [n['x'] * 90, n['y'] * 70] for n in nodes}
        issues = audit(nodes, pos)
        for zoom in [i / 20 for i in range(7 if name == 'Mage' else 12, 37)]:
            issues.extend(audit_badges(nodes, pos, zoom))
        print(name, 'before', len(audit(nodes, old)), 'after', len(issues))
        for issue in issues:
            print(' ', issue)
        failures += len(issues)
        result.update(pos)
        if args.previews:
            previews(name, nodes, pos)
    assert failures == 0, 'Skill layout has collisions'
    if args.generate:
        entries = [f'  {json.dumps(key)}: {json.dumps(value)}' for key, value in result.items()]
        resource.write_text('{\n' + ',\n'.join(entries) + '\n}\n')
    print(f'PASS: {len(result)} nodes across {len(TREES)} trees')
