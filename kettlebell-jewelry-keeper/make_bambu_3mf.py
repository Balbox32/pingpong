"""Pack the STLs into a Bambu Studio project: body on filament 1, letter on filament 2.

usage: python3 make_bambu_3mf.py <letter.stl> <out.3mf> [title]
"""
import os
import sys
import zipfile

import trimesh

HERE = os.path.dirname(os.path.abspath(__file__))


def mesh_xml(oid, name, m):
    v = "".join(f'<vertex x="{a:.4f}" y="{b:.4f}" z="{c:.4f}"/>' for a, b, c in m.vertices)
    t = "".join(f'<triangle v1="{a}" v2="{b}" v3="{c}"/>' for a, b, c in m.faces)
    return (f'<object id="{oid}" name="{name}" type="model"><mesh><vertices>{v}</vertices>'
            f'<triangles>{t}</triangles></mesh></object>')


def main(letter_stl, out, title="Kettlebell Jewelry Keeper - M"):
    top = trimesh.load(os.path.join(HERE, "stl/kettlebell_top.stl"))
    cup = trimesh.load(os.path.join(HERE, "stl/kettlebell_cup.stl"))
    letter = trimesh.load(letter_stl)

    objs = [
        mesh_xml(1, "top body", top),
        mesh_xml(2, "M letter", letter),
        '<object id="3" name="Kettlebell top" type="model"><components>'
        '<component objectid="1"/><component objectid="2"/></components></object>',
        mesh_xml(4, "cup", cup),
        '<object id="5" name="Kettlebell cup" type="model"><components>'
        '<component objectid="4"/></components></object>',
    ]
    model = ('<?xml version="1.0" encoding="UTF-8"?>\n'
             '<model unit="millimeter" xml:lang="en-US" '
             'xmlns="http://schemas.microsoft.com/3dmanufacturing/core/2015/02">'
             f'<metadata name="Title">{title}</metadata>'
             '<metadata name="Application">BambuStudio-01.10.00.00</metadata>'
             f'<resources>{"".join(objs)}</resources><build>'
             # both parts fit an A1 mini (180 mm) plate as well as the 256 mm ones
             '<item objectid="3" transform="1 0 0 0 1 0 0 0 1 100 100 0" printable="1"/>'
             '<item objectid="5" transform="1 0 0 0 1 0 0 0 1 152 100 0" printable="1"/>'
             '</build></model>')
    cfg = ('<?xml version="1.0" encoding="UTF-8"?>\n<config>'
           '<object id="3"><metadata key="name" value="Kettlebell top"/><metadata key="extruder" value="1"/>'
           '<part id="1" subtype="normal_part"><metadata key="name" value="top body"/>'
           '<metadata key="extruder" value="1"/></part>'
           '<part id="2" subtype="normal_part"><metadata key="name" value="M letter"/>'
           '<metadata key="extruder" value="2"/></part></object>'
           '<object id="5"><metadata key="name" value="Kettlebell cup"/><metadata key="extruder" value="1"/>'
           '<part id="4" subtype="normal_part"><metadata key="name" value="cup"/>'
           '<metadata key="extruder" value="1"/></part></object>'
           '</config>')
    ct = ('<?xml version="1.0" encoding="UTF-8"?>\n'
          '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
          '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
          '<Default Extension="model" ContentType="application/vnd.ms-package.3dmanufacturing-3dmodel+xml"/>'
          '<Default Extension="png" ContentType="image/png"/></Types>')
    rels = ('<?xml version="1.0" encoding="UTF-8"?>\n'
            '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
            '<Relationship Target="/3D/3dmodel.model" Id="rel0" '
            'Type="http://schemas.microsoft.com/3dmanufacturing/2013/01/3dmodel"/></Relationships>')

    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", ct)
        z.writestr("_rels/.rels", rels)
        z.writestr("3D/3dmodel.model", model)
        z.writestr("Metadata/model_settings.config", cfg)


if __name__ == "__main__":
    main(*sys.argv[1:])
