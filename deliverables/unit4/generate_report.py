"""Build the Unit 4 Word report from the adjacent Markdown using the standard library."""

from __future__ import annotations

import re
import argparse
from pathlib import Path
from xml.etree import ElementTree as ET
from zipfile import ZIP_DEFLATED, ZipFile


HERE = Path(__file__).resolve().parent
SOURCE = HERE / "CI_CD_Reflection_Report.md"
OUTPUT = HERE / "CI_CD_Reflection_Report.docx"
W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
R = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
P = "http://schemas.openxmlformats.org/package/2006/relationships"
CT = "http://schemas.openxmlformats.org/package/2006/content-types"
CP = "http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
DC = "http://purl.org/dc/elements/1.1/"
ET.register_namespace("w", W)
ET.register_namespace("r", R)


def tag(namespace: str, name: str) -> str:
    return f"{{{namespace}}}{name}"


def xml(root: ET.Element) -> bytes:
    return ET.tostring(root, encoding="utf-8", xml_declaration=True)


def run(parent: ET.Element, value: str, italic: bool = False, bold: bool = False) -> None:
    item = ET.SubElement(parent, tag(W, "r"))
    props = ET.SubElement(item, tag(W, "rPr"))
    ET.SubElement(props, tag(W, "rFonts"), {tag(W, "ascii"): "Times New Roman", tag(W, "hAnsi"): "Times New Roman"})
    ET.SubElement(props, tag(W, "sz"), {tag(W, "val"): "24"})
    ET.SubElement(props, tag(W, "szCs"), {tag(W, "val"): "24"})
    if italic:
        ET.SubElement(props, tag(W, "i"))
    if bold:
        ET.SubElement(props, tag(W, "b"))
    ET.SubElement(item, tag(W, "t"), {"{http://www.w3.org/XML/1998/namespace}space": "preserve"}).text = value


def add_text(parent: ET.Element, value: str, bold: bool = False) -> None:
    for index, piece in enumerate(re.split(r"(\*[^*]+\*|`[^`]+`)", value)):
        if not piece:
            continue
        if piece.startswith("*") and piece.endswith("*"):
            run(parent, piece[1:-1], italic=True, bold=bold)
        elif piece.startswith("`") and piece.endswith("`"):
            run(parent, piece[1:-1], bold=bold)
        else:
            run(parent, piece, bold=bold)


def paragraph(body: ET.Element, value: str, kind: str, links: list[str]) -> None:
    para = ET.SubElement(body, tag(W, "p"))
    props = ET.SubElement(para, tag(W, "pPr"))
    ET.SubElement(props, tag(W, "spacing"), {tag(W, "line"): "480", tag(W, "lineRule"): "auto", tag(W, "before"): "0", tag(W, "after"): "0"})
    if kind == "title":
        ET.SubElement(props, tag(W, "jc"), {tag(W, "val"): "center"})
        ET.SubElement(props, tag(W, "keepNext"))
    elif kind == "heading":
        ET.SubElement(props, tag(W, "keepNext"))
    elif kind == "reference":
        ET.SubElement(props, tag(W, "ind"), {tag(W, "left"): "720", tag(W, "hanging"): "720"})
    if kind == "reference":
        match = re.search(r"https://\S+$", value)
        if not match:
            raise ValueError(f"Reference has no URL: {value}")
        add_text(para, value[:match.start()])
        url = match.group()
        links.append(url)
        hyperlink = ET.SubElement(para, tag(W, "hyperlink"), {tag(R, "id"): f"rId{len(links)}"})
        run(hyperlink, url)
    else:
        add_text(para, value, bold=kind in {"title", "heading"})


def main(source_path: Path = SOURCE, output_path: Path = OUTPUT, overwrite: bool = False) -> None:
    if output_path.exists() and not overwrite:
        raise FileExistsError(f"Refusing to overwrite {output_path}; pass --force after reviewing the source")
    source = source_path.read_text(encoding="utf-8")
    chunks = [chunk.strip() for chunk in source.split("\n\n") if chunk.strip()]
    if not chunks[0].startswith("# ") or "## References" not in chunks:
        raise ValueError("Expected report title and References heading")
    body_text = [chunk for chunk in chunks[1:chunks.index("## References")] if not chunk.startswith("## ")]
    body_words = len(re.findall(r"\b[\w’'-]+\b", " ".join(body_text)))
    if not 750 <= body_words <= 1000:
        raise ValueError(f"Body count outside requirement: {body_words}")

    document = ET.Element(tag(W, "document"))
    body = ET.SubElement(document, tag(W, "body"))
    links: list[str] = []
    for chunk in chunks:
        if chunk.startswith("# "):
            paragraph(body, chunk[2:], "title", links)
        elif chunk.startswith("## "):
            paragraph(body, chunk[3:], "heading", links)
        else:
            paragraph(body, " ".join(chunk.splitlines()), "reference" if chunks.index(chunk) > chunks.index("## References") else "body", links)
    section = ET.SubElement(body, tag(W, "sectPr"))
    ET.SubElement(section, tag(W, "pgSz"), {tag(W, "w"): "12240", tag(W, "h"): "15840"})
    ET.SubElement(section, tag(W, "pgMar"), {tag(W, "top"): "1440", tag(W, "right"): "1440", tag(W, "bottom"): "1440", tag(W, "left"): "1440", tag(W, "header"): "720", tag(W, "footer"): "720"})

    relationships = ET.Element(tag(P, "Relationships"))
    for index, url in enumerate(links, 1):
        ET.SubElement(relationships, tag(P, "Relationship"), {"Id": f"rId{index}", "Type": "http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink", "Target": url, "TargetMode": "External"})
    root_rels = ET.Element(tag(P, "Relationships"))
    ET.SubElement(root_rels, tag(P, "Relationship"), {"Id": "rId1", "Type": "http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument", "Target": "word/document.xml"})
    ET.SubElement(root_rels, tag(P, "Relationship"), {"Id": "rId2", "Type": "http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties", "Target": "docProps/core.xml"})
    types = ET.Element(tag(CT, "Types"))
    ET.SubElement(types, tag(CT, "Default"), {"Extension": "rels", "ContentType": "application/vnd.openxmlformats-package.relationships+xml"})
    ET.SubElement(types, tag(CT, "Default"), {"Extension": "xml", "ContentType": "application/xml"})
    ET.SubElement(types, tag(CT, "Override"), {"PartName": "/word/document.xml", "ContentType": "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"})
    ET.SubElement(types, tag(CT, "Override"), {"PartName": "/docProps/core.xml", "ContentType": "application/vnd.openxmlformats-package.core-properties+xml"})
    core = ET.Element(tag(CP, "coreProperties"))
    ET.SubElement(core, tag(DC, "title")).text = "CI/CD Reflection Report: Secure IT Support Ticket Classification and Routing System"
    ET.SubElement(core, tag(DC, "subject")).text = "MSIT 5910 Unit 4 reflection"

    with ZipFile(output_path, "w", ZIP_DEFLATED) as package:
        package.writestr("[Content_Types].xml", xml(types))
        package.writestr("_rels/.rels", xml(root_rels))
        package.writestr("word/document.xml", xml(document))
        package.writestr("word/_rels/document.xml.rels", xml(relationships))
        package.writestr("docProps/core.xml", xml(core))
    print(f"Created {output_path.name}; body words: {body_words}; clickable references: {len(links)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=SOURCE)
    parser.add_argument("--output", type=Path, default=OUTPUT)
    parser.add_argument("--force", action="store_true", help="replace an existing output document")
    args = parser.parse_args()
    main(args.source, args.output, args.force)
