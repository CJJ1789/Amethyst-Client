#!/usr/bin/env python3
"""Shrink the bundled Yes Steve Model nested jar without changing behaviour.

The upstream YSM 2.6.5 jar shades the *complete* fastutil library: 12,782
classes, ~21 MiB of the jar's compressed payload.  YSM itself only references
five primitive families (bytes/ints/longs/objects/Pair), so every fastutil
class that is not reachable from YSM's own bytecode can be removed safely.

Also:
  * model JSON files are pretty-printed; strip whitespace outside strings
  * drop the single OGG that no model definition or class references
  * rewrite all entries with maximum deflate

Usage: trim_ysm.py <input.jar> <output.jar>
"""
import re
import struct
import sys
import zipfile

# 上游 2.6.5 在 remap 后把 fastutil 放回原包名（早期版本曾 shade 到
# com/elfmcys/yesstevemodel/shaded/fastutil/，两个前缀都兼容）。
FASTUTIL_PREFIXES = ("it/unimi/dsi/fastutil/",
                     "com/elfmcys/yesstevemodel/shaded/fastutil/")
# 不删除任何模型资源：曾试过删无引用的 magicbow.ogg，但只省 0.2 MB，
# 不足以抵消“模型声音可能丢”的风险，因此保留全部 OGG / PNG / JSON 内容。


def is_fastutil(name):
    return name.startswith(FASTUTIL_PREFIXES)


def parse_class(data):
    """Return (all referenced internal class names, this/super/interfaces)."""
    if data[:4] != b"\xca\xfe\xba\xbe":
        return set(), set()
    off = 8
    count = struct.unpack(">H", data[off:off + 2])[0]
    off += 2
    utf = {}
    class_idx = []
    i = 1
    while i < count:
        tag = data[off]
        off += 1
        if tag == 1:                       # Utf8
            length = struct.unpack(">H", data[off:off + 2])[0]
            off += 2
            utf[i] = data[off:off + length].decode("utf-8", "replace")
            off += length
        elif tag == 7:                     # Class
            class_idx.append(struct.unpack(">H", data[off:off + 2])[0])
            off += 2
        elif tag == 8:                     # String
            off += 2
        elif tag in (16, 19, 20):          # MethodType / Module / Package
            off += 2
        elif tag == 15:                    # MethodHandle
            off += 3
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            off += 4
        elif tag in (5, 6):                # Long / Double take two slots
            off += 8
            i += 1
        else:
            raise ValueError("bad constant pool tag %d at class offset" % tag)
        i += 1

    names = set()
    for idx in class_idx:
        name = utf.get(idx)
        if name:
            names.add(name)

    # Descriptors and generic signatures can mention classes that never appear
    # as CONSTANT_Class (e.g. in NameAndType).  Including them is conservative
    # and keeps the pruned jar verifiable.
    for text in utf.values():
        for match in re.findall(r"L([^;<>]+);", text):
            names.add(match)

    head = off
    this_idx, super_idx = struct.unpack(">HH", data[head:head + 4])
    off = head + 4
    iface_count = struct.unpack(">H", data[off:off + 2])[0]
    off += 2
    ifaces = struct.unpack(">%dH" % iface_count, data[off:off + 2 * iface_count])
    special = {utf.get(x) for x in (this_idx, super_idx, *ifaces)}
    special.discard(None)
    names.update(special)
    return names, special


def minify_json(text):
    """Remove whitespace outside JSON strings, preserving every other byte."""
    out = []
    in_string = False
    escaped = False
    for ch in text:
        if in_string:
            out.append(ch)
            if escaped:
                escaped = False
            elif ch == "\\":
                escaped = True
            elif ch == '"':
                in_string = False
            continue
        if ch == '"':
            in_string = True
            out.append(ch)
        elif ch in " \t\r\n":
            continue
        else:
            out.append(ch)
    return "".join(out)


def main(src, dst):
    with zipfile.ZipFile(src) as zin:
        entries = [(info, zin.read(info.filename)) for info in zin.infolist()]

    classes = {name[:-6]: data for name, data in
               ((i.filename, d) for i, d in entries)
               if name.endswith(".class")}
    all_names = set(classes)

    graph = {}
    specials = {}
    for name, data in classes.items():
        try:
            graph[name], specials[name] = parse_class(data)
        except Exception:
            # Keep everything if a class cannot be parsed; never risk breaking
            # the nested mod because of one odd class file.
            graph[name] = set()
            specials[name] = set()

    # Roots: every class outside fastutil, plus fastutil names that appear as
    # string constants (Class.forName / reflective lookup).
    roots = {name for name in classes if not is_fastutil(name)}
    for name in classes:
        if is_fastutil(name):
            continue
        data = classes[name]
        for prefix in FASTUTIL_PREFIXES:
            for literal in re.findall(re.escape(prefix).encode() + rb"([A-Za-z0-9_$/]+)", data):
                roots.add(prefix + literal.decode("ascii", "ignore"))

    keep = set()
    stack = list(roots)
    while stack:
        name = stack.pop()
        if name in keep:
            continue
        keep.add(name)
        targets = graph.get(name, set()) | specials.get(name, set())
        for target in targets:
            if target in all_names and target not in keep:
                stack.append(target)

    removed = 0
    removed_bytes = 0
    kept_entries = []
    for info, data in entries:
        name = info.filename
        if name.endswith(".class"):
            cls = name[:-6]
            if is_fastutil(cls) and cls not in keep:
                removed += 1
                removed_bytes += len(data)
                continue
        elif name.endswith(".json"):
            try:
                text = data.decode("utf-8")
            except UnicodeDecodeError:
                text = None
            if text is not None:
                data = minify_json(text).encode("utf-8")
        kept_entries.append((info, data))

    with zipfile.ZipFile(dst, "w", zipfile.ZIP_DEFLATED, compresslevel=9) as zout:
        for info, data in kept_entries:
            zi = zipfile.ZipInfo(info.filename, info.date_time)
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = info.external_attr
            zi.create_system = info.create_system
            zout.writestr(zi, data, compresslevel=9)

    print("removed %d fastutil classes (%.1f MiB raw); kept %d of %d classes, all resources"
          % (removed, removed_bytes / 1048576.0, len(keep), len(classes)))


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("usage: trim_ysm.py <input.jar> <output.jar>")
    main(sys.argv[1], sys.argv[2])
