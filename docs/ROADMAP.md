# Roadmap

Every file of `reference/DOOM/linuxdoom-1.10/`, in the order we port it: each phase only needs the ones before it.
Mark a file when its Java version and tests are done. Classes live in `src/main/java/doom/...`; names may change when
we reach them.

## Phase 1: foundations

Small files with no dependencies. At the end: the arithmetic of the whole game.

- [x] `m_fixed` → `doom.math.Fixed`: 16.16 fixed-point numbers
- [x] `doomtype.h`: `byte`, `boolean`, `MAXINT`: read only, Java's own types replace it
- [x] `m_random` → `doom.math.Random`: the 256-value random table
- [x] `m_bbox` → `doom.math.BoundingBox`
- [x] `tables` → `doom.math.Angle`, `doom.math.Tables`: angles and sine, tangent tables
- [x] `m_argv` → `doom.app.Arguments`
- [x] `m_swap`: read only, `java.nio.ByteBuffer` with `ByteOrder.LITTLE_ENDIAN` replaces it

## Phase 2: the WAD file

At the end: a program that lists the contents of `doom1.wad`.

- [x] `z_zone`: read only, replaced by the garbage collector (docs/adr/0002)
- [x] `w_wad` → `doom.wad.WadFile`
- [x] `doomdata.h` → `doom.wad.MapFormat`: maps as they are stored

## Phase 3: pictures

At the end: the title screen saved as an image file.

- [x] `v_video` → `doom.video.Screen`: the 320x200 screen and patches
- [ ] `doomdef`, `doomstat`: split between the files that use each part

## Phase 4: window and input

At the end: the title screen in a window, with the JDK's AWT (no library to add).

- [x] `i_video` → `doom.platform.Window`
- [x] `i_system`, `i_main` → `doom.platform.SystemClock`, `doom.Main`
- [x] `d_event.h` → `doom.app.Event`

## Phase 5: the renderer

At the end: walking through E1M1 in 3D, without collisions.

- [ ] `r_defs.h`, `r_state.h`, `r_local.h`, `d_textur.h` → `doom.play` for the map (Level, Sector, Line...), the rest in `doom.render`
- [ ] `p_setup` → `doom.play.MapLoader`: all but the reject table, which comes with the monsters
- [x] `r_data` → `doom.render.Textures`, `Flats`, `SpritePicture` and `Lights`: the textures with the posts of their columns, the flats, the sprite pictures (R_InitSpriteLumps) and the colormaps
- [ ] `r_draw` → `doom.render.Draw`: the wall column and the floor span, with their light, are done
- [ ] `r_main` → `doom.render.View`: the camera, R_PointToAngle, R_PointToDist, R_ScaleFromGlobalAngle and the light tables (scalelight and zlight, in `Lights`) are done
- [x] `r_bsp` → `doom.render.Bsp`, `BoxEdges`, `ColumnClipper` and `Walls`: the order of the subsectors, skipping what is out of view, and which columns of each wall can be seen
- [x] `r_segs` → `doom.render.Walls`, `WallParts` and `WallPiece`: textured walls of one and two sides, lined up with their offsets and pegging flags, with their light, marking the floors and ceilings they leave free, gratings, and the silhouettes that hide the things behind them
- [x] `r_plane`, `r_sky` → `doom.render.Planes` and `Plane`: visplanes, floors and ceilings by rows, and the sky by columns
- [ ] `r_things` → `doom.render.Sprites`, `VisSprite` and `SpriteFrames`: R_InitSpriteDefs, R_AddSprites, R_ProjectSprite, R_SortVisSprites, R_DrawSprite, R_DrawVisSprite, R_DrawMaskedColumn (`Draw.maskedColumn`) and R_DrawMasked are done; the weapon of the player (R_DrawPlayerSprites) comes later

## Phase 6: the simulation

At the end: the game can be played.

- [x] `info` → `doom.play.Info`, with `State`, `ObjectInfo` and `ObjectFlag`: states and kinds of things, copied by `scripts/generate-info.sh`
- [x] `d_think.h`, `p_tick` → `doom.play.Thinker`, `Thinkers` and `World`
- [ ] `d_ticcmd.h`, `d_player.h`, `d_items` → `doom.play.Player`
- [ ] `p_local.h`, `p_mobj` → `doom.play.MapObject`: P_SpawnMapThing, P_SetMobjState and the states of P_MobjThinker are done; momentum and weight come later
- [ ] `p_maputl`, `p_map`, `p_sight` → `doom.play`: movement, collisions and line of sight. The block map (`BlockMap`), with its lines and its things, and P_TryMove against the walls and the solid things (`Movement`) are done
- [ ] `p_user`, `p_pspr` → `doom.play`: the player and the weapons
- [ ] `p_inter`, `p_enemy` → `doom.play`: damage, items and monsters
- [ ] `p_spec`, `p_doors`, `p_floor`, `p_ceilng`, `p_plats`, `p_lights`, `p_switch`, `p_telept` → `doom.play`: the lights that change by themselves (`Specials` and `SectorLights`), the animated flats and textures (`doom.render.Animations`) and the walls that scroll are done; those that a switch changes come later

## Phase 7: the game around it

At the end: menus, status bar, levels one after another, saved games.

- [ ] `g_game`, `d_main` → `doom.game`
- [ ] `st_lib`, `st_stuff` → `doom.ui.StatusBar`
- [ ] `hu_lib`, `hu_stuff` → `doom.ui.Messages`
- [ ] `m_menu`, `m_misc`, `m_cheat` → `doom.ui`
- [ ] `d_englsh.h`, `d_french.h`, `dstrings` → `doom.ui.Strings`
- [ ] `am_map` → `doom.ui.Automap`
- [ ] `wi_stuff`, `f_finale`, `f_wipe` → `doom.ui`
- [ ] `p_saveg` → `doom.game.SavedGame`

## Phase 8: sound

At the end: sound effects and music, with Java Sound.

- [ ] `s_sound`, `sounds` → `doom.sound`
- [ ] `i_sound` → `doom.platform.Sound`
