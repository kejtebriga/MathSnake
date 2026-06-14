# Math Snake

Izobraževalna igrica v stilu klasične kače, kjer kača pobira pravilne matematične rezultate. Namenjena otrokom za vadbo seštevanja, odštevanja in poštevanke.

Projekt je nastal v okviru predmeta **Programiranje 2** na Fakulteti za matematiko in fiziko Univerze v Ljubljani.

## Pravila igre

- Pred začetkom izbereš **vrsto računa** (Mešano, Seštevanje, Odštevanje, Množenje) in **težavnost** (Lahka, Srednja, Težka)
- Na vrhu zaslona se prikaže račun (npr. `7 × 8 = ?`)
- Na polju so 4 številke — ena je pravilna, tri so napačne
- S puščicami na tipkovnici (`←` `↑` `→` `↓`) premikaš kačo proti pravi številki
- **Pravilna številka:** +1 točka, kača zraste, igra postane malo hitrejša
- **Napačna številka:** −1 življenje, kača se skrči
- **Trk vase:** −1 življenje, kača se vrne na začetek
- **Rob polja:** kača preide na drugi strani (brez sten)
- Začneš s 5 življenji — ko jih izgubiš vsa, je konec igre

## Zagon

```bash
javac -encoding UTF-8 MathSnake.java
java MathSnake
```

Potrebna je nameščena Java (JDK 8 ali novejša).

## Struktura

```
MathSnake.java   — vsa koda v eni datoteki
  ├── MathSnake     — JFrame z nastavitvenim panelom (JComboBox, JButton) in glavno zanko
  ├── GamePanel     — JPanel z igralnim poljem, implementira KeyListener in MouseListener
  ├── Cell          — ena celica na mreži (x, y)
  └── NumberItem    — številka na polju z vrednostjo in oznako pravilnosti
```


