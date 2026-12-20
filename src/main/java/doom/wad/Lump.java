// Ported from linuxdoom-1.10/w_wad.h (lumpinfo_t)
// Copyright (C) 1993-1996 by id Software, Inc. Licensed under the GNU GPL v2 (see LICENSE).
package doom.wad;

/**
 * One entry of a WAD's directory: a name of up to 8 characters and where its data is in the file.
 *
 * @param name in upper case, as WADs store it
 * @param position where the data starts, in bytes from the start of the file
 * @param size how many bytes of data
 */
public record Lump(String name, int position, int size) {}
