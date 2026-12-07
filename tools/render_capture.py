"""Rend une sortie texte reelle dans une image de type terminal.

Le contenu n'est pas invente : il provient des fichiers de docs/logs produits
par Maven. Le rendu sert uniquement a obtenir une capture lisible pour le
rapport LaTeX.
"""
from __future__ import annotations

import sys
import textwrap
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

FONT = r"C:\Windows\Fonts\consola.ttf"
FONT_BOLD = r"C:\Windows\Fonts\consolab.ttf"
LARGEUR_CARACTERE = 11.2
TAILLE_POLICE = 18
HAUTEUR_LIGNE = 27


def couleur_ligne(ligne: str) -> tuple[int, int, int]:
    if any(mot in ligne for mot in ("BUILD SUCCESS", "SUCCES", "TESTS OK", "DEMO OK")):
        return (120, 235, 145)
    if any(mot in ligne for mot in ("BUILD FAILURE", "EXCEPTION", "REFUS", "[ERROR]")):
        return (255, 135, 125)
    if "Tests run:" in ligne:
        return (255, 220, 120)
    if ligne.strip().startswith("==="):
        return (125, 210, 255)
    if "Capture" in ligne:
        return (170, 180, 195)
    return (222, 228, 235)


def filtrer_test(texte: str) -> str:
    garde: list[str] = []
    for ligne in texte.splitlines():
        propre = ligne.rstrip()
        if not propre:
            continue
        if any(mot in propre for mot in (
                "Downloading from", "Downloaded from", "Progress (", "Downloading:",
                "Downloaded:")):
            continue
        if "Downloading" in propre or "Downloaded" in propre:
            continue
        garde.append(propre)
    return "\n".join(garde)


def rendre(entree: Path, sortie: Path, titre: str, commande: str,
           filtre_test: bool = False, largeur_caracteres: int = 118) -> None:
    texte = entree.read_text(encoding="utf-8-sig").replace("\t", "    ")
    if filtre_test:
        texte = filtrer_test(texte)

    lignes: list[str] = []
    for ligne in texte.splitlines():
        if not ligne:
            lignes.append("")
            continue
        morceaux = textwrap.wrap(
            ligne, width=largeur_caracteres, replace_whitespace=False,
            drop_whitespace=False, break_long_words=True, break_on_hyphens=False)
        lignes.extend(morceaux or [""])

    police = ImageFont.truetype(FONT, TAILLE_POLICE)
    police_gras = ImageFont.truetype(FONT_BOLD, TAILLE_POLICE)
    largeur_max = max(
        [len(ligne) for ligne in lignes] + [len(commande), len(titre), 70])
    largeur = int(largeur_max * LARGEUR_CARACTERE) + 76
    hauteur = 118 + HAUTEUR_LIGNE * len(lignes) + 50

    image = Image.new("RGB", (largeur, hauteur), (14, 21, 30))
    dessin = ImageDraw.Draw(image)

    dessin.rounded_rectangle((0, 0, largeur, 48), radius=0, fill=(27, 39, 53))
    for i, couleur in enumerate(((255, 95, 86), (255, 189, 46), (39, 201, 63))):
        dessin.ellipse((22 + i * 28, 17, 36 + i * 28, 31), fill=couleur)
    dessin.text((120, 14), titre, font=police_gras, fill=(235, 240, 246))

    dessin.text((28, 64), "$ " + commande, font=police_gras, fill=(140, 220, 255))
    dessin.line((24, 94, largeur - 24, 94), fill=(50, 68, 86), width=1)

    y = 112
    for ligne in lignes:
        dessin.text((28, y), ligne, font=police, fill=couleur_ligne(ligne))
        y += HAUTEUR_LIGNE

    pied = f"Sortie reelle : {entree.as_posix()}  |  rendu pour le rapport"
    dessin.text((28, hauteur - 30), pied, font=police, fill=(120, 135, 150))
    image.save(sortie)


if __name__ == "__main__":
    tache = sys.argv[1]
    if tache == "tests":
        rendre(Path("docs/logs/mvn-test-final.txt"), Path("docs/images/tests.png"),
               "mvn clean test - resultat des 37 tests",
               "mvn clean test", filtre_test=True)
    elif tache == "demo":
        rendre(Path("docs/logs/demo-final.txt"), Path("docs/images/demo.png"),
               "mvn exec:java - scenario de demonstration",
               "mvn -q exec:java")
    elif tache == "structure":
        rendre(Path("docs/logs/structure.txt"), Path("docs/images/structure.png"),
               "Structure reelle du projet", "tree (filtre target/.git)",
               largeur_caracteres=105)
    else:
        raise SystemExit("tache inconnue")
