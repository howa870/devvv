#!/usr/bin/env python3
"""Index decoded Instagram resources/smali for UI features (mic button, media viewer, save/download)."""
import os, re, sys, collections

root, out = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)

res_dirs = [os.path.join(d, "res") for d, _, _ in os.walk(root) if os.path.basename(d) == "" ]
public = None
for d, _, files in os.walk(root):
    if os.path.basename(d) == "values" and "public.xml" in files and os.path.basename(os.path.dirname(d)) == "res":
        public = os.path.join(d, "public.xml"); break
smali_dirs = sorted(os.path.join(root, d) for d in os.listdir(root) if d.startswith("smali"))
if not public:
    for d, _, files in os.walk(root):
        if "public.xml" in files: public = os.path.join(d, "public.xml"); break
print("public.xml:", public, "smali dirs:", len(smali_dirs))

pat = re.compile(r"(mic|voice|audio|record|composer|send_button|direct_.*(media|photo|video|visual)|"
                 r"save|download|share_media|media_viewer|message_content|reply_bar|thread_view|comment|row_feed|clips_|title_logo|feed_tab|caption|profile_header|reel_viewer|action_bar)", re.I)
ids = {}
for m in re.finditer(r'<public type="id" name="([^"]+)" id="(0x[0-9a-fA-F]+)"', open(public, encoding="utf-8").read()):
    if pat.search(m.group(1)):
        ids[m.group(2).lower()] = m.group(1)
print("matching ids:", len(ids))
with open(os.path.join(out, "ids.txt"), "w") as f:
    for h, n in sorted(ids.items(), key=lambda x: x[1]):
        f.write(f"{h} {n}\n")

str_pat = re.compile(r'const-string(?:/jumbo)? [vp]\d+, "([^"]*(?:voice|audio|download|save|saved|vanish|ephemeral|replay|disappear|view_mode|archived_media_timestamp)[^"]*)"', re.I)
hex_pat = re.compile(r"0x7f[0-9a-f]{6}")
seen_pat = re.compile(r'const-string(?:/jumbo)? [vp]\d+, "([^"]*(?:/seen/?|mark_seen|mark_as_seen|mark_as_read|seen_state|story_seen|reel_seen|viewed_reels|read_receipt|typing_indicator|stories/reel|reel_media_seen|media/seen)[^"]*)"', re.I)
by_seen = collections.defaultdict(list)
view_once = []
call_pats = ["Landroid/media/AudioRecord;->read", "Landroid/media/AudioTrack;->write", "Landroid/media/AudioRecord;-><init>",
             "Landroid/media/AudioTrack;-><init>", "Landroid/media/AudioTrack$Builder", "Landroid/media/AudioRecord$Builder",
             "JavaAudioDeviceModule", "WebRtcAudioRecord", "WebRtcAudioTrack", "org/webrtc/audio", "Lcom/facebook/webrtc",
             "AAudio", "Landroid/media/projection/MediaProjection;->",
             "Landroid/graphics/Typeface;->create", "Landroid/graphics/Typeface;->createFromAsset", "Landroid/graphics/Typeface;->createFromFile",
             "Landroid/graphics/Typeface;->setDefault", "Landroid/content/res/Resources;->getFont", "Landroidx/core/content/res/ResourcesCompat;->getFont",
             "Landroid/widget/TextView;->setTypeface", "Landroidx/emoji2/text/EmojiCompat", "Landroidx/emoji/text/EmojiCompat",
             "Landroid/graphics/Paint;->setTypeface", "Landroid/text/TextPaint;->setTypeface"]
by_call = collections.defaultdict(list)
by_id = collections.defaultdict(list)
by_str = collections.defaultdict(list)
for sd in smali_dirs:
    for d, _, files in os.walk(sd):
        for fn in files:
            if not fn.endswith(".smali"): continue
            p = os.path.join(d, fn)
            rel = os.path.relpath(p, root)
            try: t = open(p, encoding="utf-8", errors="ignore").read()
            except Exception: continue
            for h in set(x.lower() for x in hex_pat.findall(t)):
                if h in ids: by_id[h].append(rel)
            for cp in call_pats:
                if cp in t: by_call[cp].append(rel)
            if '"view_mode"' in t:
                view_once.append(rel + " " + ",".join(k for k in ("seen_count", "archived_media_timestamp", "voice", "audio", "replayable", "once") if k in t))
            for s in set(seen_pat.findall(t)):
                by_seen[s[:120]].append(rel)
            for s in set(str_pat.findall(t)):
                by_str[s[:90]].append(rel)

with open(os.path.join(out, "id_users.txt"), "w") as f:
    for h in sorted(by_id, key=lambda x: ids[x]):
        fl = by_id[h]
        f.write(f"{ids[h]} {h} ({len(fl)} files): " + ", ".join(fl[:6]) + "\n")
with open(os.path.join(out, "strings.txt"), "w") as f:
    for s in sorted(by_str):
        fl = by_str[s]
        f.write(f"{s!r} ({len(fl)}): " + ", ".join(fl[:4]) + "\n")
with open(os.path.join(out, "strings_seen.txt"), "w") as f:
    for s_ in sorted(by_seen):
        fl = by_seen[s_]
        f.write(f"{s_!r} ({len(fl)}): " + ", ".join(fl[:5]) + "\n")
with open(os.path.join(out, "calls.txt"), "w") as f:
    for cp in call_pats:
        fl = by_call.get(cp, [])
        f.write(f"{cp} ({len(fl)}): " + ", ".join(fl[:25]) + "\n")
with open(os.path.join(out, "view_once.txt"), "w") as f:
    f.write("\n".join(sorted(view_once)) + "\n")
print("done")
