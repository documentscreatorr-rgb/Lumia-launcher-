package com.example

import com.example.data.LumiaPreferencesRepository
import com.example.model.MetroTile
import com.example.model.TileKind
import com.example.model.TileSize
import com.example.model.packMetroTiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun metroGridPacker_hasNoOverlapsIn4ColumnMode() {
    val tiles = LumiaPreferencesRepository.defaultLumiaTiles()
    val result = packMetroTiles(tiles, columns = 4)
    assertEquals(tiles.size, result.placements.size)
    assertNoOverlaps(result.placements.map { p -> listOf(p.col, p.row, p.colSpan, p.rowSpan) }, 4)
  }

  @Test
  fun metroGridPacker_hasNoOverlapsIn6ColumnMode() {
    val tiles = LumiaPreferencesRepository.defaultLumiaTiles()
    val result = packMetroTiles(tiles, columns = 6)
    assertEquals(tiles.size, result.placements.size)
    assertNoOverlaps(result.placements.map { p -> listOf(p.col, p.row, p.colSpan, p.rowSpan) }, 6)
  }

  @Test
  fun tileSize_cyclesCleanly() {
    assertEquals(TileSize.MEDIUM, TileSize.SMALL.next())
    assertEquals(TileSize.WIDE, TileSize.MEDIUM.next())
    assertEquals(TileSize.SMALL, TileSize.WIDE.next())
  }

  @Test
  fun metroGridPacker_packsFourSmallTilesInOneRow() {
    val smalls =
      (1..4).map { idx ->
        MetroTile("t$idx", "Tile $idx", TileKind.PHONE, TileSize.SMALL)
      }
    val result = packMetroTiles(smalls, columns = 4)
    assertEquals(1, result.totalRows)
    assertTrue(result.placements.all { it.row == 0 })
  }

  private fun assertNoOverlaps(rects: List<List<Int>>, maxCols: Int) {
    val seen = mutableSetOf<Pair<Int, Int>>()
    for (rect in rects) {
      val (col, row, w, h) = rect
      assertTrue(col >= 0 && col + w <= maxCols)
      for (r in row until row + h) {
        for (c in col until col + w) {
          assertFalse("Overlap at ($c, $r)", seen.contains(c to r))
          seen.add(c to r)
        }
      }
    }
  }
}
