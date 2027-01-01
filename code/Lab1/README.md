# Lab 1 - Basic Layout with Jetpack Compose

Static home screen of my SDG 3 app (Standard App: MyFitnessPal), built only with
`Row`, `Column`, `Box`, `Image` and `Text`.

## Why there is no Card / Button / TextField

The lab sheet says to re-create the main screen "using only Row, Column, Box, Image, and Text".
So the card look is made with `Box` + `background` + `clip`, and the text field and the button are
`Box` + `border` / `Box` + `background` with a `Text` inside. `Card`, `Button` and `TextField`
arrive in Lab 2 and Lab 3.

## Where each container is used

| Container | Where | Why |
|---|---|---|
| Column | the whole page | the sections run top to bottom |
| Row | greeting (name + avatar) | the avatar sits beside the text |
| Row | the two metric tiles | they are side by side, each with `weight(1f)` |
| Box | the daily goal card | the star badge has to be drawn on top of the card |
| Box | the avatar | circular clip with centred content |
| Image | the small heart in the goal card | draws a bundled vector/bitmap, not an original asset |

## Authenticity rule

The colours, the type sizes and the icon are my own. No screenshot or asset from
MyFitnessPal is used anywhere in this project.

## Project name

`A206690_SUBOZIHAO_Rimaniza_Lab1` (format: NoMatrik_Nama_Instructor_LabXX).
