"""Pisahkan pack Sketchfab "Musical Symbols / Notes" menjadi 3 GLB simbol.

Jalankan dengan Blender (headless):

    blender --background --factory-startup \
        --python scripts/split_note_symbols.py -- \
        docs/design/assets/models/note_symbols.glb \
        app/src/main/assets/models

Tiap simbol dipusatkan, dinormalisasi agar dimensi terbesar = 1,0, lalu
diekspor sebagai GLB satu mesh/material.
"""

import os
import sys

import bpy

ITEMS = {
    "Plane.002__0": "note_eighth.glb",       # ♪
    "Plane.001__0": "note_beamed.glb",        # ♫
    "Plane.006__0": "note_beamed_four.glb",   # ♬
}


def main() -> None:
    args = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
    src = args[0] if len(args) > 0 else "docs/design/assets/models/note_symbols.glb"
    out_dir = args[1] if len(args) > 1 else "app/src/main/assets/models"
    os.makedirs(out_dir, exist_ok=True)

    for obj_name, out_name in ITEMS.items():
        bpy.ops.wm.read_factory_settings(use_empty=True)
        bpy.ops.import_scene.gltf(filepath=src)
        obj = bpy.data.objects.get(obj_name)
        if obj is None:
            raise SystemExit(f"missing object {obj_name} in {src}")
        bpy.ops.object.select_all(action="DESELECT")
        obj.select_set(True)
        bpy.context.view_layer.objects.active = obj
        bpy.ops.object.parent_clear(type="CLEAR_KEEP_TRANSFORM")
        bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
        bpy.ops.object.origin_set(type="ORIGIN_GEOMETRY", center="BOUNDS")
        obj.location = (0.0, 0.0, 0.0)
        bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
        max_dim = max(obj.dimensions)
        if max_dim > 0:
            s = 1.0 / max_dim
            obj.scale = (s, s, s)
            bpy.ops.object.transform_apply(location=True, rotation=True, scale=True)
        bpy.ops.export_scene.gltf(
            filepath=os.path.join(out_dir, out_name),
            export_format="GLB",
            use_selection=True,
            export_apply=True,
        )
        print(f"exported {obj_name} -> {out_name}")


if __name__ == "__main__":
    main()
