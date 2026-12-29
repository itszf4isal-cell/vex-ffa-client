"""Generates every texture, model, blockstate and sound. All art and audio is original."""
import json, os, random, subprocess, wave
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", "shuden")
for d in ("textures/block", "models/block", "blockstates", "sounds", "lang"):
    os.makedirs(os.path.join(A, d), exist_ok=True)
FONT = subprocess.check_output(["fc-match", "-f", "%{file}", "Noto Sans CJK JP:bold"]).decode()
font = lambda n: ImageFont.truetype(FONT, n)
random.seed(8)
blocks = {}  # name -> kind

def js(path, obj):
    with open(os.path.join(A, path), "w") as f: json.dump(obj, f, ensure_ascii=False, separators=(",", ":"))
def tex(name, im): im.convert("RGB").save(os.path.join(A, "textures/block", name + ".png"))
def flat(c, noise=6, size=64):
    a = np.array(c, float) + np.random.default_rng(len(c) + sum(c)).normal(0, noise, (size, size, 1))
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8))
def tiles(c, grout, n=4):
    im = flat(c, 3); d = ImageDraw.Draw(im); s = 64 // n
    for i in range(n):
        d.line([(0, i*s), (63, i*s)], fill=grout); d.line([(i*s, 0), (i*s, 63)], fill=grout)
        d.line([(0, i*s+1), (63, i*s+1)], fill=tuple(min(255, v+25) for v in c))  # glaze highlight
    return im
def text(d, xy, t, size, fill): d.text(xy, t, font=font(size), fill=fill, anchor="mm")

def element(frm, to, key="#t", uv=None):
    return {"from": frm, "to": to, "faces": {f: {"texture": key, "uv": uv or [0, 0, 16, 16]}
            for f in ("north", "south", "east", "west", "up", "down")}}
def block(name, textures, elements=None, kind="solid"):
    elements = elements or [element([0, 0, 0], [16, 16, 16])]
    textures = {**textures}; textures.setdefault("particle", next(iter(textures.values())))
    js(f"models/block/{name}.json", {"textures": textures, "elements": elements})
    js(f"blockstates/{name}.json", {"variants": {"": {"model": f"shuden:block/{name}"}}})
    blocks[name] = kind
def cube(name, im, kind="solid"):
    tex(name, im); block(name, {"t": f"shuden:block/{name}"}, kind=kind)

# Architecture: deep green lower tiles, ivory upper tiles, dark terrazzo floor, red guide line.
cube("tile_green", tiles((38, 82, 68), (20, 40, 34)))
cube("tile_cream", tiles((214, 208, 190), (150, 145, 132)))
floor = tiles((66, 64, 62), (40, 39, 38), 2); cube("floor", floor, "floor")
g = floor.copy(); d = ImageDraw.Draw(g)
d.rectangle([0, 22, 63, 41], fill=(150, 44, 40))
for y in (26, 31, 36): d.line([(0, y), (63, y)], fill=(188, 74, 62), width=2)
cube("guide_line", g, "floor")
s = floor.copy(); d = ImageDraw.Draw(s)
for _ in range(22):
    x, y, r = random.randint(4, 60), random.randint(4, 60), random.randint(3, 11)
    d.ellipse([x-r, y-r, x+r, y+r], fill=(12, 9, 10))
cube("floor_stain", s, "floor")
cube("ceiling", tiles((178, 180, 178), (120, 122, 122), 2))
cube("black", flat((4, 4, 5), 1))
for name, c, kind in (("light_on", (244, 250, 255), "light"), ("light_off", (88, 92, 96), "solid"), ("light_red", (210, 30, 24), "redlight")):
    im = flat((150, 152, 150), 3); d = ImageDraw.Draw(im)
    for y in (16, 40): d.rounded_rectangle([3, y, 60, y+9], 4, fill=c)
    cube(name, im, kind)
for half, label in (("upper", "関係者"), ("lower", "以外禁止")):
    im = flat((112, 122, 128), 4); d = ImageDraw.Draw(im)
    d.rectangle([3, 0, 60, 63], outline=(62, 68, 74), width=3)
    if half == "upper":
        d.rectangle([20, 10, 43, 32], fill=(30, 36, 40)); text(d, (32, 50), label, 13, (235, 235, 225))
    else:
        text(d, (32, 12), label, 11, (235, 235, 225)); d.rectangle([46, 26, 56, 31], fill=(40, 40, 40))
    cube("door_" + half, im)
for name, top, label in (("stairs_up", (190, 190, 170), "この先"), ("stairs_down", (40, 40, 44), "戻る")):
    im = flat((20, 20, 22), 2); d = ImageDraw.Draw(im)
    for i in range(8):
        v = 40 + i*14 if name == "stairs_up" else 150 - i*16
        d.rectangle([i*2, 56-i*7, 63-i*2, 62-i*7], fill=(v, v, v))
    text(d, (32, 8), label, 13, top)
    cube(name, im)

def poster(design, bg, head, sub, ink, art):
    im = Image.new("RGB", (128, 128), bg); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 127, 127], outline=(200, 200, 200), width=4)
    art(d); text(d, (64, 24), head, 18, ink); text(d, (64, 112), sub, 12, ink)
    for c in range(2):
        for r in range(2):
            part = im.crop((c*64, r*64, c*64+64, r*64+64)); n = f"poster_{design}_{c}{r}"
            for suffix, img in (("", part), ("_flip", part.rotate(180))):
                tex(n + suffix, img)
                block(n + suffix, {"t": f"shuden:block/{n}{suffix}"}, [element([0, 0, 0], [16, 16, 1])], "panel")
def ramen(d):
    d.pieslice([22, 22, 106, 98], 0, 180, fill=(245, 240, 230)); d.ellipse([22, 50, 106, 70], fill=(214, 150, 60))
    for x in range(34, 90, 8): d.arc([x, 52, x+18, 66], 0, 180, fill=(250, 220, 120), width=2)
    d.ellipse([70, 52, 88, 66], fill=(250, 250, 240)); d.ellipse([75, 56, 83, 62], fill=(240, 160, 20))
def aquarium(d):
    for x, y, k in ((30, 52, 1), (78, 70, 1.4), (84, 44, .7)):
        d.ellipse([x, y, x+30*k, y+15*k], fill=(250, 170, 60))
        d.polygon([(x, y+7*k), (x-12*k, y), (x-12*k, y+15*k)], fill=(250, 170, 60))
        d.ellipse([x+22*k, y+4*k, x+26*k, y+8*k], fill=(10, 10, 20))
def bus(d):
    d.ellipse([88, 36, 110, 58], fill=(250, 240, 190)); d.rounded_rectangle([20, 58, 108, 90], 8, fill=(220, 224, 232))
    for x in range(26, 96, 18): d.rectangle([x, 64, x+13, 74], fill=(50, 70, 110))
    for x in (32, 82): d.ellipse([x, 82, x+16, 98], fill=(20, 20, 24))
def eyes(d):
    for cx in (40, 88):
        d.ellipse([cx-20, 50, cx+20, 80], fill=(235, 232, 225)); d.ellipse([cx-9, 55, cx+9, 75], fill=(20, 10, 10))
poster("ramen", (176, 40, 34), "深夜らーめん", "駅から徒歩三分", (255, 244, 220), ramen)
poster("aquarium", (20, 90, 140), "よるの水族館", "金曜は二十一時まで", (230, 245, 255), aquarium)
poster("bus", (26, 30, 66), "夜行バス", "朝にはもう海のまち", (240, 240, 250), bus)
poster("eyes", (26, 30, 66), "夜行バス", "みています", (240, 240, 250), eyes)
poster("blank", (232, 230, 224), "", "", (0, 0, 0), lambda d: None)

# Floor signs (B7 .. ground), normal and mirrored.
for n in range(8):
    im = Image.new("RGB", (64, 64), (24, 26, 30)); d = ImageDraw.Draw(im)
    d.rectangle([0, 0, 63, 63], outline=(220, 220, 210), width=2)
    text(d, (32, 26), f"B{n}" if n else "地上", 28, (245, 245, 235)); text(d, (32, 50), "出口へ" if n else "出口", 12, (110, 220, 150))
    for suffix, img in (("", im), ("_mirror", im.transpose(Image.FLIP_LEFT_RIGHT))):
        name = f"sign{n}{suffix}"; tex(name, img)
        block(name, {"t": f"shuden:block/{name}"}, [element([7, 0, 0], [9, 16, 16])], "panel")

metal = flat((60, 62, 66), 4); tex("metal", metal)
lens = flat((15, 15, 18), 1); ImageDraw.Draw(lens).ellipse([24, 24, 40, 40], fill=(230, 30, 30)); tex("lens", lens)
wood = flat((126, 88, 52), 9); tex("wood", wood)
for name, body, eye in (("camera_s", [5, 6, 0, 11, 11, 9], [6, 7, 9, 10, 10, 10]),
                        ("camera_e", [4, 6, 3, 13, 11, 9], [13, 7, 4, 14, 10, 8]),
                        ("camera_w", [3, 6, 3, 12, 11, 9], [2, 7, 4, 3, 10, 8])):
    block(name, {"t": "shuden:block/metal", "l": "shuden:block/lens"},
          [element(body[:3], body[3:]), element(eye[:3], eye[3:], "#l"), element([7, 8, 0], [9, 10, 4])], "panel")
seat = [element([0, 7, 2], [16, 9, 12], "#w"), element([0, 9, 1], [16, 16, 3], "#w"),
        element([1, 0, 3], [3, 7, 11]), element([13, 0, 3], [15, 7, 11])]
flip = [element([e["from"][0], 16-e["to"][1], e["from"][2]], [e["to"][0], 16-e["from"][1], e["to"][2]], e["faces"]["up"]["texture"]) for e in seat]
wt = {"t": "shuden:block/metal", "w": "shuden:block/wood"}
block("bench", wt, seat, "panel"); block("bench_flip", wt, flip, "panel")
block("bin", {"t": "shuden:block/metal", "l": "shuden:block/black"},
      [element([3, 0, 3], [13, 13, 13]), element([4, 13, 4], [12, 14, 12], "#l")], "panel")

# The night cleaner: each body part is modelled around its joint at (8,8,8).
cube("uniform", flat((72, 94, 112), 6), "part"); cube("trousers", flat((40, 46, 56), 5), "part")
skin = flat((214, 172, 142), 4); tex("skin", skin)
face = skin.copy(); d = ImageDraw.Draw(face)
for x in (17, 39): d.rectangle([x, 24, x+9, 29], fill=(28, 20, 18))
d.line([(24, 49), (40, 49)], fill=(110, 60, 55), width=3); tex("face", face)
tex("mophead", flat((190, 188, 172), 24))
t = lambda **k: {x: f"shuden:block/{y}" for x, y in k.items()}
block("npc_leg_l", t(t="trousers", s="black"), [element([6, -3, 6], [10, 8, 10]), element([6, -4, 6], [12, -2, 10], "#s")], "part")
block("npc_leg_r", t(t="trousers", s="black"), [element([6, -3, 6], [10, 8, 10]), element([6, -4, 6], [12, -2, 10], "#s")], "part")
block("npc_torso", t(t="uniform"), [element([5, 8, 4.5], [11, 19, 11.5])], "part")
arm = [element([6.5, 0, 6.5], [9.5, 9.5, 9.5]), element([6.8, -2, 6.8], [9.2, 0, 9.2], "#s")]
block("npc_arm_l", t(t="uniform", s="skin"), arm, "part")
block("npc_arm_r", t(t="uniform", s="skin", w="wood", m="mophead"),
      arm + [element([7.5, -12, 9], [8.5, 8, 10], "#w"), element([5, -13, 7], [13, -11, 12], "#m")], "part")
head = element([4.5, 8, 4.5], [11.5, 15, 11.5]); head["faces"]["east"]["texture"] = "#f"
block("npc_head", t(t="skin", f="face", c="uniform"),
      [head, element([4, 14, 4], [12, 16, 12], "#c"), element([11, 14, 5], [13.5, 15, 11], "#c")], "part")

# ---- audio ----
SR = 44100
rng = np.random.default_rng(8)
def low(x, k): return np.convolve(x, np.ones(k)/k, "same")
def ogg(name, x, peak=0.6):
    x = x / np.max(np.abs(x)) * peak
    with wave.open("/tmp/s.wav", "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes((x*32767).astype(np.int16).tobytes())
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", "/tmp/s.wav", "-c:a", "libvorbis", os.path.join(A, "sounds", name + ".ogg")], check=True)
sec = lambda s: np.arange(int(SR*s))/SR
for i in range(3):
    tt = sec(.16); ogg(f"step{i}", low(rng.normal(0, 1, len(tt)), 6+i*3)*np.exp(-tt*45) + .5*np.sin(2*np.pi*(95+i*12)*tt)*np.exp(-tt*30), .5)
tt = sec(10); fade = np.minimum(1, np.minimum(tt, 10-tt))
ogg("ambience", (low(rng.normal(0, 1, len(tt)), 90)*1.6 + .12*np.sin(2*np.pi*100*tt) + .05*np.sin(2*np.pi*200*tt))*fade, .3)
tt = sec(8); env = np.sin(np.pi*tt/8)**2
ogg("train", (low(rng.normal(0, 1, len(tt)), 300)*4 + .2*np.sin(2*np.pi*47*tt))*env*(1+.5*np.sin(2*np.pi*6*tt)), .35)
tt = sec(.6); ogg("buzz", np.sign(np.sin(2*np.pi*120*tt))*(rng.random(len(tt)) > .3)*np.exp(-tt*4), .2)
tt = sec(1.2); ogg("door", np.sin(2*np.pi*(180*tt+40*np.sin(2*np.pi*3*tt)))*np.sin(np.pi*tt/1.2), .3)
events = {"step": ["step0", "step1", "step2"], "ambience": ["ambience"], "train": ["train"], "buzz": ["buzz"], "door": ["door"]}
js("sounds.json", {k: {"sounds": [f"shuden:{n}" for n in v]} for k, v in events.items()})
js("lang/en_us.json", {f"block.shuden.{n}": n.replace("_", " ").title() for n in blocks})
js("lang/ja_jp.json", {f"block.shuden.{n}": n for n in blocks})
with open(os.path.join(ROOT, "shuden_blocks.txt"), "w") as f:
    f.writelines(f"{n} {k}\n" for n, k in blocks.items())
print(len(blocks), "blocks")
